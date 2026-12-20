package com.ironkey.core.migration

import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AuthenticatorImportParserTest {
    @Test
    fun parsesAegisJsonExport() {
        val aegisJson =
            """{"db":{"entries":[{"name":"GitHub:alice","info":{"secret":"JBSWY3DPEHPK3PXP",""" +
                """"issuer":"GitHub","algo":"SHA1","digits":6,"period":30,"type":"totp"}}]}}"""
        val accounts = AuthenticatorImportParser.parse(aegisJson)

        assertEquals(1, accounts.size)
        assertEquals("GitHub", accounts.single().issuer)
        assertEquals("alice", accounts.single().label)
        assertEquals("JBSWY3DPEHPK3PXP", accounts.single().secretBase32)
    }

    @Test
    fun parsesTwoFasJsonExport() {
        val twoFasJson =
            """{"services":[{"name":"Example","otp":{"account":"admin@example.org",""" +
                """"issuer":"Example","secret":"MZXW6YTBOI","algorithm":"SHA256",""" +
                """"digits":8,"period":60,"tokenType":"TOTP"}}]}"""
        val accounts = AuthenticatorImportParser.parse(twoFasJson)

        assertEquals("Example", accounts.single().issuer)
        assertEquals("admin@example.org", accounts.single().label)
        assertEquals(OtpAlgorithm.SHA256, accounts.single().algorithm)
        assertEquals(8, accounts.single().digits)
        assertEquals(60, accounts.single().periodSeconds)
    }

    @Test
    fun parsesAndOtpJsonExport() {
        val andOtpJson =
            """[{"label":"Legacy:operator","secret":"JBSWY3DPEHPK3PXP",""" +
                """"type":"HOTP","counter":12,"algorithm":"SHA512","digits":8}]"""
        val accounts = AuthenticatorImportParser.parse(andOtpJson)

        assertEquals(OtpType.HOTP, accounts.single().type)
        assertEquals(12L, accounts.single().counter)
        assertEquals(OtpAlgorithm.SHA512, accounts.single().algorithm)
        assertEquals("Legacy", accounts.single().issuer)
        assertEquals("operator", accounts.single().label)
    }

    @Test
    fun parsesPlainOtpauthUriList() {
        val uriList =
            "otpauth://totp/One:alice?secret=JBSWY3DPEHPK3PXP&issuer=One\n" +
                "otpauth://hotp/Two:bob?secret=MZXW6YTBOI&issuer=Two&counter=4"
        val accounts = AuthenticatorImportParser.parse(uriList)

        assertEquals(2, accounts.size)
        assertEquals(OtpType.HOTP, accounts.last().type)
        assertEquals(4L, accounts.last().counter)
    }

    @Test
    fun rejectsJsonWithoutSupportedSecretRecords() {
        assertFailsWith<IllegalArgumentException> {
            AuthenticatorImportParser.parse("""{"services":[]}""")
        }
    }
}
