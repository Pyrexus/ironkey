package com.ironkey.core.encoding

/**
 * RFC 4648 Base32 encoder and decoder (case-insensitive, ignores whitespace and hyphens).
 */
object Base32 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
    private val DECODE_TABLE = IntArray(128) { -1 }.apply {
        ALPHABET.forEachIndexed { index, ch ->
            this[ch.code] = index
            this[ch.lowercaseChar().code] = index
        }
    }

    /**
     * Normalizes a Base32 string by stripping whitespace, hyphens, and trailing '=' padding,
     * and converting to uppercase.
     */
    fun normalize(input: String): String =
        buildString(input.length) {
            for (ch in input) {
                if (!ch.isWhitespace() && ch != '-' && ch != '=') {
                    append(ch.uppercaseChar())
                }
            }
        }

    /**
     * Decodes a Base32 string into raw bytes.
     * Throws [IllegalArgumentException] on invalid characters or malformed length.
     */
    fun decode(input: String): ByteArray {
        val clean = normalize(input)
        if (clean.isEmpty()) return ByteArray(0)

        val output = ByteArray((clean.length * 5) / 8)
        var buffer = 0
        var bitsLeft = 0
        var outIndex = 0

        for (ch in clean) {
            val code = ch.code
            val value = if (code < DECODE_TABLE.size) DECODE_TABLE[code] else -1
            require(value >= 0) { "Invalid Base32 character: '$ch'" }

            buffer = (buffer shl 5) or value
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                output[outIndex++] = ((buffer ushr bitsLeft) and 0xFF).toByte()
            }
        }
        return output.copyOf(outIndex)
    }

    /**
     * Encodes raw bytes to unpadded RFC 4648 Base32 uppercase string.
     */
    fun encode(data: ByteArray, pad: Boolean = false): String {
        if (data.isEmpty()) return ""
        val sb = StringBuilder(((data.size + 4) / 5) * 8)
        var buffer = 0
        var bitsLeft = 0

        for (b in data) {
            buffer = (buffer shl 8) or (b.toInt() and 0xFF)
            bitsLeft += 8
            while (bitsLeft >= 5) {
                bitsLeft -= 5
                sb.append(ALPHABET[(buffer ushr bitsLeft) and 0x1F])
            }
        }
        if (bitsLeft > 0) {
            sb.append(ALPHABET[(buffer shl (5 - bitsLeft)) and 0x1F])
        }
        if (pad) {
            while (sb.length % 8 != 0) {
                sb.append('=')
            }
        }
        return sb.toString()
    }
}
