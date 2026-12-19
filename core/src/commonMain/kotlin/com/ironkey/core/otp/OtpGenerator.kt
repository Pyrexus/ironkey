package com.ironkey.core.otp

import com.ironkey.core.crypto.Hmac
import com.ironkey.core.encoding.Base32
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType

/**
 * Generates RFC 4226 (HOTP) and RFC 6238 (TOTP) one-time passwords.
 */
object OtpGenerator {
    private val POW10 = intArrayOf(
        1,
        10,
        100,
        1_000,
        10_000,
        100_000,
        1_000_000,
        10_000_000,
        100_000_000,
    )

    fun generateHotp(
        secret: ByteArray,
        counter: Long,
        digits: Int = 6,
        algorithm: OtpAlgorithm = OtpAlgorithm.SHA1,
    ): String {
        require(digits in 6..8) { "Digits must be 6..8, got $digits" }
        require(counter >= 0L) { "Counter must be >= 0, got $counter" }

        val counterBytes = ByteArray(8) { i ->
            ((counter ushr ((7 - i) * 8)) and 0xFF).toByte()
        }
        val hmac = Hmac.compute(algorithm, secret, counterBytes)
        val offset = hmac[hmac.size - 1].toInt() and 0x0F
        val binary =
            ((hmac[offset].toInt() and 0x7F) shl 24) or
                ((hmac[offset + 1].toInt() and 0xFF) shl 16) or
                ((hmac[offset + 2].toInt() and 0xFF) shl 8) or
                (hmac[offset + 3].toInt() and 0xFF)

        val otp = binary % POW10[digits]
        return otp.toString().padStart(digits, '0')
    }

    fun generateTotp(
        secret: ByteArray,
        epochSeconds: Long,
        periodSeconds: Int = 30,
        digits: Int = 6,
        algorithm: OtpAlgorithm = OtpAlgorithm.SHA1,
    ): String {
        require(periodSeconds > 0) { "Period must be positive, got $periodSeconds" }
        val step = Math.floorDiv(epochSeconds, periodSeconds.toLong())
        return generateHotp(secret, step, digits, algorithm)
    }

    fun generateForAccount(
        account: OtpAccount,
        epochSeconds: Long,
    ): String {
        val secretBytes = Base32.decode(account.secretBase32)
        return when (account.type) {
            OtpType.TOTP -> generateTotp(
                secret = secretBytes,
                epochSeconds = epochSeconds,
                periodSeconds = account.periodSeconds,
                digits = account.digits,
                algorithm = account.algorithm,
            )
            OtpType.HOTP -> generateHotp(
                secret = secretBytes,
                counter = account.counter,
                digits = account.digits,
                algorithm = account.algorithm,
            )
        }
    }

    fun generateNextTotp(
        account: OtpAccount,
        epochSeconds: Long,
    ): String {
        require(account.type == OtpType.TOTP) { "Next code preview is only valid for TOTP" }
        return generateForAccount(account, epochSeconds + account.periodSeconds)
    }

    /**
     * Formats a code with a space separator for readability (e.g. "123 456" or "1234 5678").
     */
    fun formatCode(code: String): String =
        when (code.length) {
            6 -> "${code.substring(0, 3)} ${code.substring(3)}"
            7 -> "${code.substring(0, 3)} ${code.substring(3)}"
            8 -> "${code.substring(0, 4)} ${code.substring(4)}"
            else -> code
        }

    fun remainingSeconds(epochMillis: Long, periodSeconds: Int): Int {
        val periodMillis = periodSeconds * 1000L
        val elapsedMillis = Math.floorMod(epochMillis, periodMillis)
        val remainingMillis = periodMillis - elapsedMillis
        return ((remainingMillis + 999L) / 1000L).toInt().coerceIn(1, periodSeconds)
    }

    fun progressFraction(epochMillis: Long, periodSeconds: Int): Float {
        val periodMillis = periodSeconds * 1000L
        val elapsedMillis = Math.floorMod(epochMillis, periodMillis)
        return 1f - (elapsedMillis.toFloat() / periodMillis.toFloat())
    }
}
