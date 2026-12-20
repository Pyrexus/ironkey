package com.ironkey.core.migration

import com.ironkey.core.encoding.Base32
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType

/**
 * Pure Kotlin parser for Google Authenticator `otpauth-migration://offline?data=...` URIs.
 * Decodes the protobuf `MigrationPayload` wire format without external protobuf dependencies.
 */
object GoogleAuthMigrationParser {

    data class Batch(
        val accounts: List<OtpAccount>,
        val batchIndex: Int,
        val batchSize: Int,
        val batchId: Long,
    )

    fun parse(uri: String): List<OtpAccount> {
        return parseBatch(uri).accounts
    }

    fun parseBatch(uri: String): Batch {
        val trimmed = uri.trim()
        require(trimmed.startsWith("otpauth-migration://", ignoreCase = true)) {
            "URI must start with otpauth-migration://"
        }
        val queryStart = trimmed.indexOf('?')
        require(queryStart >= 0) { "Missing query parameters in migration URI" }

        val query = trimmed.substring(queryStart + 1)
        var dataParam: String? = null
        for (pair in query.split('&')) {
            val eq = pair.indexOf('=')
            if (eq > 0 && pair.substring(0, eq).equals("data", ignoreCase = true)) {
                dataParam = percentDecodeBase64(pair.substring(eq + 1))
                break
            }
        }
        val base64Data = dataParam?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("Missing 'data' parameter in migration URI")

        val payloadBytes = decodeBase64(base64Data)
        return decodeMigrationBatch(payloadBytes)
    }

    internal fun decodeMigrationPayload(bytes: ByteArray): List<OtpAccount> {
        return decodeMigrationBatch(bytes).accounts
    }

    internal fun decodeMigrationBatch(bytes: ByteArray): Batch {
        val reader = ProtoReader(bytes)
        val accounts = mutableListOf<OtpAccount>()
        var batchIndex = 0
        var batchSize = 1
        var batchId = 0L

        while (reader.hasRemaining()) {
            val tag = reader.readVarint()
            val fieldNumber = (tag ushr 3).toInt()
            val wireType = (tag and 0x07).toInt()
            require(fieldNumber > 0) { "Invalid protobuf field number" }
            when (fieldNumber) {
                1 -> {
                    require(wireType == 2) { "Expected length-delimited field for OtpParameters" }
                    val entryBytes = reader.readBytes()
                    accounts.add(decodeOtpParameters(entryBytes))
                }
                3 -> {
                    require(wireType == 0) { "Expected varint for batch size" }
                    val parsedSize = reader.readVarint().toInt()
                    if (parsedSize > 0) {
                        batchSize = parsedSize
                    }
                }
                4 -> {
                    require(wireType == 0) { "Expected varint for batch index" }
                    batchIndex = reader.readVarint().toInt()
                }
                5 -> {
                    require(wireType == 0) { "Expected varint for batch ID" }
                    batchId = reader.readVarint()
                }
                else -> reader.skipField(wireType)
            }
        }
        require(batchSize > 0) { "Migration batch size must be positive" }
        require(batchIndex in 0 until batchSize) { "Migration batch index is out of range" }
        return Batch(accounts, batchIndex, batchSize, batchId)
    }

    private fun decodeOtpParameters(bytes: ByteArray): OtpAccount {
        val reader = ProtoReader(bytes)
        var secret = ByteArray(0)
        var name = ""
        var issuer = ""
        var algorithm = OtpAlgorithm.SHA1
        var digits = 6
        var type = OtpType.TOTP
        var counter = 0L

        while (reader.hasRemaining()) {
            val tag = reader.readVarint()
            val fieldNumber = (tag ushr 3).toInt()
            val wireType = (tag and 0x07).toInt()
            require(fieldNumber > 0) { "Invalid protobuf field number" }
            when (fieldNumber) {
                1 -> {
                    require(wireType == 2) { "Expected bytes for secret" }
                    secret = reader.readBytes()
                }
                2 -> {
                    require(wireType == 2) { "Expected bytes for account name" }
                    name = reader.readBytes().decodeToString()
                }
                3 -> {
                    require(wireType == 2) { "Expected bytes for issuer" }
                    issuer = reader.readBytes().decodeToString()
                }
                4 -> {
                    require(wireType == 0) { "Expected varint for algorithm" }
                    algorithm = decodeAlgorithm(reader.readVarint().toInt())
                }
                5 -> {
                    require(wireType == 0) { "Expected varint for digits" }
                    digits = if (reader.readVarint().toInt() == 2) 8 else 6
                }
                6 -> {
                    require(wireType == 0) { "Expected varint for OTP type" }
                    type = if (reader.readVarint().toInt() == 1) OtpType.HOTP else OtpType.TOTP
                }
                7 -> {
                    require(wireType == 0) { "Expected varint for counter" }
                    counter = reader.readVarint()
                }
                else -> reader.skipField(wireType)
            }
        }

        require(secret.isNotEmpty()) { "Migration entry missing secret" }
        val (resolvedIssuer, resolvedLabel) = resolveIssuerAndLabel(issuer, name)
        return OtpAccount(
            issuer = resolvedIssuer,
            label = resolvedLabel.ifEmpty { resolvedIssuer.ifEmpty { "Account" } },
            secretBase32 = Base32.encode(secret),
            type = type,
            algorithm = algorithm,
            digits = digits,
            periodSeconds = 30,
            counter = counter,
        )
    }

    private fun decodeAlgorithm(code: Int): OtpAlgorithm =
        when (code) {
            2 -> OtpAlgorithm.SHA256
            3 -> OtpAlgorithm.SHA512
            else -> OtpAlgorithm.SHA1
        }

    private fun resolveIssuerAndLabel(issuer: String, name: String): Pair<String, String> {
        val trimmedName = name.trim()
        val trimmedIssuer = issuer.trim()
        return when {
            trimmedIssuer.isNotEmpty() && trimmedName.startsWith("$trimmedIssuer:") ->
                trimmedIssuer to trimmedName.substringAfter("$trimmedIssuer:").trim()
            trimmedIssuer.isEmpty() && trimmedName.contains(':') -> {
                val colonIdx = trimmedName.indexOf(':')
                trimmedName.substring(0, colonIdx).trim() to trimmedName.substring(colonIdx + 1).trim()
            }
            else -> trimmedIssuer to trimmedName
        }
    }

    private fun percentDecodeBase64(input: String): String {
        val sb = StringBuilder(input.length)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch == '%' && i + 2 < input.length) {
                val hex = input.substring(i + 1, i + 3).toIntOrNull(16)
                if (hex != null) {
                    sb.append(hex.toChar())
                    i += 3
                    continue
                }
            }
            // Preserve '+' as Base64 character; spaces in query-decoded Base64 also map to '+'
            sb.append(if (ch == ' ') '+' else ch)
            i++
        }
        return sb.toString()
    }

    private class ProtoReader(private val data: ByteArray) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < data.size

        fun readVarint(): Long {
            var result = 0L
            var shift = 0
            while (pos < data.size) {
                val b = data[pos++].toInt() and 0xFF
                if (shift == 63) require((b and 0x7E) == 0) { "Malformed varint" }
                result = result or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return result
                shift += 7
                require(shift < 64) { "Malformed varint" }
            }
            throw IllegalArgumentException("Unexpected end of protobuf stream")
        }

        fun readBytes(): ByteArray {
            val rawLength = readVarint()
            require(rawLength in 0..Int.MAX_VALUE.toLong()) { "Invalid protobuf length: $rawLength" }
            val length = rawLength.toInt()
            require(length >= 0 && length <= data.size - pos) { "Invalid protobuf length: $length" }
            val out = data.copyOfRange(pos, pos + length)
            pos += length
            return out
        }

        fun skipField(wireType: Int) {
            when (wireType) {
                0 -> readVarint()
                1 -> skipBytes(8)
                2 -> {
                    val rawLength = readVarint()
                    require(rawLength in 0..Int.MAX_VALUE.toLong()) { "Invalid protobuf length: $rawLength" }
                    skipBytes(rawLength.toInt())
                }
                5 -> skipBytes(4)
                else -> throw IllegalArgumentException("Unsupported protobuf wire type: $wireType")
            }
        }

        private fun skipBytes(length: Int) {
            require(length <= data.size - pos) { "Protobuf field out of bounds" }
            pos += length
        }
    }

    private val BASE64_DECODE = IntArray(256) { -1 }.apply {
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
            .forEachIndexed { idx, ch -> this[ch.code] = idx }
        this['-'.code] = 62
        this['_'.code] = 63
    }

    internal fun decodeBase64(input: String): ByteArray {
        val clean = input.filter { !it.isWhitespace() && it != '=' }
        val out = ByteArray((clean.length * 3) / 4)
        var buffer = 0
        var bits = 0
        var outIdx = 0
        for (ch in clean) {
            val code = ch.code
            val v = if (code < 256) BASE64_DECODE[code] else -1
            require(v >= 0) { "Invalid Base64 character: '$ch'" }
            buffer = (buffer shl 6) or v
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out[outIdx++] = ((buffer ushr bits) and 0xFF).toByte()
            }
        }
        return out.copyOf(outIdx)
    }
}
