package com.ironkey.core.migration

import com.ironkey.core.encoding.Base32
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import com.ironkey.core.uri.OtpAuthUriParser

/**
 * Pure Kotlin parser for Google Authenticator `otpauth-migration://offline?data=...` URIs.
 * Decodes the protobuf `MigrationPayload` wire format without external protobuf dependencies.
 */
object GoogleAuthMigrationParser {

    fun parse(uri: String): List<OtpAccount> {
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
                dataParam = OtpAuthUriParser.percentDecode(pair.substring(eq + 1))
                break
            }
        }
        val base64Data = dataParam?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("Missing 'data' parameter in migration URI")

        val payloadBytes = decodeBase64(base64Data)
        return decodeMigrationPayload(payloadBytes)
    }

    internal fun decodeMigrationPayload(bytes: ByteArray): List<OtpAccount> {
        val reader = ProtoReader(bytes)
        val accounts = mutableListOf<OtpAccount>()

        while (reader.hasRemaining()) {
            val tag = reader.readVarint()
            val fieldNumber = (tag ushr 3).toInt()
            val wireType = (tag and 0x07).toInt()
            when (fieldNumber) {
                1 -> {
                    require(wireType == 2) { "Expected length-delimited field for OtpParameters" }
                    val entryBytes = reader.readBytes()
                    accounts.add(decodeOtpParameters(entryBytes))
                }
                else -> reader.skipField(wireType)
            }
        }
        return accounts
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

            when (fieldNumber) {
                1 -> secret = reader.readBytes()
                2 -> name = reader.readBytes().decodeToString()
                3 -> issuer = reader.readBytes().decodeToString()
                4 -> algorithm = when (reader.readVarint().toInt()) {
                    2 -> OtpAlgorithm.SHA256
                    3 -> OtpAlgorithm.SHA512
                    else -> OtpAlgorithm.SHA1
                }
                5 -> digits = when (reader.readVarint().toInt()) {
                    2 -> 8
                    else -> 6
                }
                6 -> type = when (reader.readVarint().toInt()) {
                    1 -> OtpType.HOTP
                    else -> OtpType.TOTP
                }
                7 -> counter = reader.readVarint()
                else -> reader.skipField(wireType)
            }
        }

        require(secret.isNotEmpty()) { "Migration entry missing secret" }

        val cleanLabel = if (issuer.isNotBlank() && name.startsWith("$issuer:")) {
            name.substringAfter("$issuer:").trim()
        } else {
            name.trim()
        }

        return OtpAccount(
            issuer = issuer.trim(),
            label = cleanLabel.ifEmpty { issuer.ifEmpty { "Account" } },
            secretBase32 = Base32.encode(secret),
            type = type,
            algorithm = algorithm,
            digits = digits,
            periodSeconds = 30,
            counter = counter,
        )
    }

    private class ProtoReader(private val data: ByteArray) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < data.size

        fun readVarint(): Long {
            var result = 0L
            var shift = 0
            while (pos < data.size) {
                val b = data[pos++].toInt() and 0xFF
                result = result or ((b and 0x7F).toLong() shl shift)
                if ((b and 0x80) == 0) return result
                shift += 7
                require(shift < 64) { "Malformed varint" }
            }
            throw IllegalArgumentException("Unexpected end of protobuf stream")
        }

        fun readBytes(): ByteArray {
            val length = readVarint().toInt()
            require(length >= 0 && pos + length <= data.size) { "Invalid protobuf length: $length" }
            val out = data.copyOfRange(pos, pos + length)
            pos += length
            return out
        }

        fun skipField(wireType: Int) {
            when (wireType) {
                0 -> readVarint()
                1 -> pos += 8
                2 -> {
                    val len = readVarint().toInt()
                    pos += len
                }
                5 -> pos += 4
                else -> throw IllegalArgumentException("Unsupported protobuf wire type: $wireType")
            }
            require(pos <= data.size) { "Protobuf field out of bounds" }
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
