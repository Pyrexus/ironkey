package com.ironkey.core.backup

import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class IronKeyBackupCodecTest {
    @Test
    fun `encrypted backup round-trips accounts and rejects wrong password`() {
        val accounts =
            listOf(
            OtpAccount(
                issuer = "GitHub",
                label = "octocat",
                secretBase32 = "JBSWY3DPEHPK3PXP",
                type = OtpType.TOTP,
                algorithm = OtpAlgorithm.SHA256,
                digits = 6,
                periodSeconds = 30,
                group = "Dev",
                pinned = true,
                sortOrder = 1,
            ),
            OtpAccount(
                issuer = "Vault",
                label = "admin",
                secretBase32 = "MZXW6YTBOI",
                type = OtpType.HOTP,
                counter = 7L,
                group = "Work",
                pinned = false,
                sortOrder = 2,
            ),
        )

        val password = "correct-horse-battery-staple".toCharArray()
        val blob = IronKeyBackupCodec.exportEncrypted(accounts, password, iterations = 10_000)
        val restored = IronKeyBackupCodec.importEncrypted(blob, password)

        assertEquals(accounts, restored)

        assertFailsWith<Exception> {
            IronKeyBackupCodec.importEncrypted(blob, "wrong-password".toCharArray())
        }
    }
}
