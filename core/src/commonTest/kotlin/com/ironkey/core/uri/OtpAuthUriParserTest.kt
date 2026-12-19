package com.ironkey.core.uri

import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OtpAuthUriParserTest {
    @Test
    fun `parses standard TOTP URI with issuer and parameters`() {
        val uri =
            "otpauth://totp/GitHub:octocat%40github.com" +
                "?secret=JBSWY3DPEHPK3PXP&issuer=GitHub&algorithm=SHA256&digits=8&period=60"
        val account = OtpAuthUriParser.parse(uri)
        assertEquals("GitHub", account.issuer)
        assertEquals("octocat@github.com", account.label)
        assertEquals("JBSWY3DPEHPK3PXP", account.secretBase32)
        assertEquals(OtpType.TOTP, account.type)
        assertEquals(OtpAlgorithm.SHA256, account.algorithm)
        assertEquals(8, account.digits)
        assertEquals(60, account.periodSeconds)
    }

    @Test
    fun `parses HOTP URI with counter`() {
        val uri = "otpauth://hotp/Legacy:alice?secret=JBSWY3DPEHPK3PXP&counter=42"
        val account = OtpAuthUriParser.parse(uri)
        assertEquals(OtpType.HOTP, account.type)
        assertEquals(42L, account.counter)
        assertEquals("Legacy", account.issuer)
        assertEquals("alice", account.label)
    }

    @Test
    fun `round-trips URI`() {
        val original =
            OtpAuthUriParser.parse(
                "otpauth://totp/Acme:bob%40acme.org" +
                    "?secret=JBSWY3DPEHPK3PXP&issuer=Acme&algorithm=SHA1&digits=6&period=30",
            )
        val serialized = OtpAuthUriParser.toUri(original)
        val reparsed = OtpAuthUriParser.parse(serialized)
        assertEquals(original, reparsed)
    }

    @Test
    fun `rejects missing secret`() {
        assertFailsWith<IllegalArgumentException> {
            OtpAuthUriParser.parse("otpauth://totp/Acme:bob?issuer=Acme")
        }
    }
}
