package com.ironkey.core.otp

import com.ironkey.core.model.OtpAlgorithm
import kotlin.test.Test
import kotlin.test.assertEquals

class OtpGeneratorTest {
    // RFC 4226 Appendix D — Secret: "12345678901234567890"
    private val rfc4226Secret = "12345678901234567890".encodeToByteArray()

    @Test
    fun `RFC 4226 Appendix D HOTP test vectors`() {
        val expected =
            listOf(
            "755224",
            "287082",
            "359152",
            "969429",
            "338314",
            "254676",
            "287922",
            "162583",
            "399871",
            "520489",
        )
        expected.forEachIndexed { counter, expectedOtp ->
            val actual = OtpGenerator.generateHotp(
                secret = rfc4226Secret,
                counter = counter.toLong(),
                digits = 6,
                algorithm = OtpAlgorithm.SHA1,
            )
            assertEquals(expectedOtp, actual, "Mismatch at HOTP counter $counter")
        }
    }

    // RFC 6238 Appendix B — 8-digit TOTP test vectors
    private val rfc6238SecretSha1 = "12345678901234567890".encodeToByteArray()
    private val rfc6238SecretSha256 = "12345678901234567890123456789012".encodeToByteArray()
    private val rfc6238SecretSha512 =
        "1234567890123456789012345678901234567890123456789012345678901234".encodeToByteArray()

    @Test
    fun `RFC 6238 Appendix B TOTP test vectors`() {
        data class Vector(
            val time: Long,
            val expected: String,
            val algorithm: OtpAlgorithm,
            val secret: ByteArray,
        )

        val vectors =
            listOf(
            Vector(59L, "94287082", OtpAlgorithm.SHA1, rfc6238SecretSha1),
            Vector(59L, "46119246", OtpAlgorithm.SHA256, rfc6238SecretSha256),
            Vector(59L, "90693936", OtpAlgorithm.SHA512, rfc6238SecretSha512),
            Vector(1111111109L, "07081804", OtpAlgorithm.SHA1, rfc6238SecretSha1),
            Vector(1111111109L, "68084774", OtpAlgorithm.SHA256, rfc6238SecretSha256),
            Vector(1111111109L, "25091201", OtpAlgorithm.SHA512, rfc6238SecretSha512),
            Vector(1111111111L, "14050471", OtpAlgorithm.SHA1, rfc6238SecretSha1),
            Vector(1111111111L, "67062674", OtpAlgorithm.SHA256, rfc6238SecretSha256),
            Vector(1111111111L, "99943326", OtpAlgorithm.SHA512, rfc6238SecretSha512),
            Vector(1234567890L, "89005924", OtpAlgorithm.SHA1, rfc6238SecretSha1),
            Vector(1234567890L, "91819424", OtpAlgorithm.SHA256, rfc6238SecretSha256),
            Vector(1234567890L, "93441116", OtpAlgorithm.SHA512, rfc6238SecretSha512),
            Vector(2000000000L, "69279037", OtpAlgorithm.SHA1, rfc6238SecretSha1),
            Vector(2000000000L, "90698825", OtpAlgorithm.SHA256, rfc6238SecretSha256),
            Vector(2000000000L, "38618901", OtpAlgorithm.SHA512, rfc6238SecretSha512),
            Vector(20000000000L, "65353130", OtpAlgorithm.SHA1, rfc6238SecretSha1),
            Vector(20000000000L, "77737706", OtpAlgorithm.SHA256, rfc6238SecretSha256),
            Vector(20000000000L, "47863826", OtpAlgorithm.SHA512, rfc6238SecretSha512),
        )

        for (v in vectors) {
            val actual = OtpGenerator.generateTotp(
                secret = v.secret,
                epochSeconds = v.time,
                periodSeconds = 30,
                digits = 8,
                algorithm = v.algorithm,
            )
            assertEquals(v.expected, actual, "Mismatch at time=${v.time}, alg=${v.algorithm}")
        }
    }

    @Test
    fun `formatCode groups 6 and 8 digit codes`() {
        assertEquals("123 456", OtpGenerator.formatCode("123456"))
        assertEquals("123 4567", OtpGenerator.formatCode("1234567"))
        assertEquals("1234 5678", OtpGenerator.formatCode("12345678"))
    }
}
