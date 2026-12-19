package com.ironkey.core.model

/**
 * Supported HMAC hash algorithms for HOTP (RFC 4226) and TOTP (RFC 6238).
 */
enum class OtpAlgorithm(
    val uriName: String,
    val blockSizeBytes: Int,
    val digestSizeBytes: Int,
) {
    SHA1(uriName = "SHA1", blockSizeBytes = 64, digestSizeBytes = 20),
    SHA256(uriName = "SHA256", blockSizeBytes = 64, digestSizeBytes = 32),
    SHA512(uriName = "SHA512", blockSizeBytes = 128, digestSizeBytes = 64),
    ;

    companion object {
        fun fromUriName(raw: String?): OtpAlgorithm =
            when (raw?.trim()?.uppercase()) {
                null, "", "SHA1", "SHA-1" -> SHA1
                "SHA256", "SHA-256" -> SHA256
                "SHA512", "SHA-512" -> SHA512
                else -> throw IllegalArgumentException("Unsupported OTP algorithm: $raw")
            }
    }
}
