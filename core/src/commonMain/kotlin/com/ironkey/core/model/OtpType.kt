package com.ironkey.core.model

/**
 * Supported One-Time Password modes.
 */
enum class OtpType(val uriHost: String) {
    TOTP("totp"),
    HOTP("hotp"),
    ;

    companion object {
        fun fromUriHost(host: String?): OtpType =
            when (host?.trim()?.lowercase()) {
                "totp" -> TOTP
                "hotp" -> HOTP
                else -> throw IllegalArgumentException("Unsupported OTP type: $host")
            }
    }
}
