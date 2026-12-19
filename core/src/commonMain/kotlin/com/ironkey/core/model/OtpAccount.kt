package com.ironkey.core.model

/**
 * Domain model for an OTP account entry.
 */
data class OtpAccount(
    val id: Long = 0L,
    val issuer: String,
    val label: String,
    val secretBase32: String,
    val type: OtpType = OtpType.TOTP,
    val algorithm: OtpAlgorithm = OtpAlgorithm.SHA1,
    val digits: Int = 6,
    val periodSeconds: Int = 30,
    val counter: Long = 0L,
    val group: String = "",
    val pinned: Boolean = false,
    val sortOrder: Int = 0,
) {
    init {
        require(digits in 6..8) { "Digits must be 6, 7, or 8, got $digits" }
        require(periodSeconds > 0) { "Period must be positive, got $periodSeconds" }
        require(counter >= 0L) { "Counter must be non-negative, got $counter" }
    }
}
