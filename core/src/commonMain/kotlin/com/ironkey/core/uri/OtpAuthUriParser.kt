package com.ironkey.core.uri

import com.ironkey.core.encoding.Base32
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType

/**
 * Parses and serializes standard `otpauth://` URIs.
 */
object OtpAuthUriParser {

    fun parse(uri: String): OtpAccount {
        val trimmed = uri.trim()
        require(trimmed.startsWith("otpauth://", ignoreCase = true)) {
            "URI must start with otpauth://"
        }

        val withoutScheme = trimmed.substring("otpauth://".length)
        val slashIndex = withoutScheme.indexOf('/')
        require(slashIndex > 0) { "Missing OTP type in URI" }

        val typeHost = withoutScheme.substring(0, slashIndex)
        val type = OtpType.fromUriHost(typeHost)

        val rest = withoutScheme.substring(slashIndex + 1)
        val queryIndex = rest.indexOf('?')
        val rawLabel = if (queryIndex >= 0) rest.substring(0, queryIndex) else rest
        val rawQuery = if (queryIndex >= 0) rest.substring(queryIndex + 1) else ""

        val decodedLabel = percentDecode(rawLabel).trim()
        val (labelIssuer, accountName) = splitLabel(decodedLabel)

        val params = parseQuery(rawQuery)
        val secretRaw = params["secret"]?.takeIf { it.isNotBlank() }
            ?: throw IllegalArgumentException("Missing required 'secret' parameter")
        val normalizedSecret = Base32.normalize(secretRaw)
        // Validate Base32 decoding
        require(Base32.decode(normalizedSecret).isNotEmpty()) {
            "Secret decodes to empty bytes"
        }

        val queryIssuer = params["issuer"]?.trim().orEmpty()
        val issuer = queryIssuer.ifEmpty { labelIssuer }
        val algorithm = OtpAlgorithm.fromUriName(params["algorithm"])
        val digits = params["digits"]?.toIntOrNull() ?: 6
        require(digits in 6..8) { "Unsupported digits: $digits" }

        val period = params["period"]?.toIntOrNull() ?: 30
        require(period > 0) { "Period must be positive: $period" }

        val counter = if (type == OtpType.HOTP) {
            params["counter"]?.toLongOrNull()
                ?: throw IllegalArgumentException("HOTP URI requires 'counter' parameter")
        } else {
            params["counter"]?.toLongOrNull() ?: 0L
        }

        return OtpAccount(
            issuer = issuer,
            label = accountName.ifEmpty { issuer.ifEmpty { "Account" } },
            secretBase32 = normalizedSecret,
            type = type,
            algorithm = algorithm,
            digits = digits,
            periodSeconds = period,
            counter = counter,
        )
    }

    fun toUri(account: OtpAccount): String {
        val labelPart = if (account.issuer.isNotBlank()) {
            "${percentEncode(account.issuer)}:${percentEncode(account.label)}"
        } else {
            percentEncode(account.label)
        }
        val params = buildList {
            add("secret=${account.secretBase32}")
            if (account.issuer.isNotBlank()) {
                add("issuer=${percentEncode(account.issuer)}")
            }
            add("algorithm=${account.algorithm.uriName}")
            add("digits=${account.digits}")
            if (account.type == OtpType.TOTP) {
                add("period=${account.periodSeconds}")
            } else {
                add("counter=${account.counter}")
            }
        }
        return "otpauth://${account.type.uriHost}/$labelPart?${params.joinToString("&")}"
    }

    private fun splitLabel(label: String): Pair<String, String> {
        val colonIndex = label.indexOf(':')
        return if (colonIndex >= 0) {
            label.substring(0, colonIndex).trim() to label.substring(colonIndex + 1).trim()
        } else {
            "" to label
        }
    }

    private fun parseQuery(query: String): Map<String, String> {
        if (query.isBlank()) return emptyMap()
        val result = linkedMapOf<String, String>()
        for (pair in query.split('&')) {
            if (pair.isEmpty()) continue
            val eqIndex = pair.indexOf('=')
            val key = if (eqIndex >= 0) percentDecode(pair.substring(0, eqIndex)) else percentDecode(pair)
            val value = if (eqIndex >= 0) percentDecode(pair.substring(eqIndex + 1)) else ""
            result[key.lowercase()] = value
        }
        return result
    }

    internal fun percentDecode(input: String): String {
        val bytes = ArrayList<Byte>(input.length)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch == '%' && i + 2 < input.length -> {
                    val hex = input.substring(i + 1, i + 3).toIntOrNull(16)
                    if (hex != null) {
                        bytes.add(hex.toByte())
                        i += 3
                    } else {
                        bytes.addAll(ch.toString().encodeToByteArray().toList())
                        i++
                    }
                }
                ch == '+' -> {
                    bytes.add(' '.code.toByte())
                    i++
                }
                else -> {
                    bytes.addAll(ch.toString().encodeToByteArray().toList())
                    i++
                }
            }
        }
        return bytes.toByteArray().decodeToString()
    }

    internal fun percentEncode(input: String): String {
        val bytes = input.encodeToByteArray()
        val sb = StringBuilder(bytes.size)
        for (b in bytes) {
            val c = b.toInt() and 0xFF
            val isUnreserved =
                (c in 'A'.code..'Z'.code) ||
                    (c in 'a'.code..'z'.code) ||
                    (c in '0'.code..'9'.code) ||
                    c == '-'.code || c == '_'.code || c == '.'.code || c == '~'.code
            if (isUnreserved) {
                sb.append(c.toChar())
            } else {
                sb.append('%')
                sb.append(HEX[c ushr 4])
                sb.append(HEX[c and 0x0F])
            }
        }
        return sb.toString()
    }

    private const val HEX = "0123456789ABCDEF"
}
