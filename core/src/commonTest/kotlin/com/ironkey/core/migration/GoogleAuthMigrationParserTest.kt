package com.ironkey.core.migration

import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlin.test.Test
import kotlin.test.assertEquals

class GoogleAuthMigrationParserTest {

    @Test
    fun `parses Google Authenticator migration payload`() {
        // Minimal protobuf MigrationPayload with 1 OtpParameters:
        // secret="Hello!" (6 bytes: 48 65 6c 6c 6f 21 -> JBSWY3DPEBQQ), name="alice@example.com", issuer="Example",
        // algorithm=SHA1(1), digits=SIX(1), type=TOTP(2)
        val entry = byteArrayOf(
            0x0A, 0x06, 0x48, 0x65, 0x6C, 0x6C, 0x6F, 0x21, // field 1: secret
            0x12, 0x11, // field 2: name (17 bytes)
        ) + "alice@example.com".encodeToByteArray() + byteArrayOf(
            0x1A, 0x07, // field 3: issuer (7 bytes)
        ) + "Example".encodeToByteArray() + byteArrayOf(
            0x20, 0x01, // field 4: algorithm = SHA1
            0x28, 0x01, // field 5: digits = 6
            0x30, 0x02, // field 6: type = TOTP
        )
        val payload = byteArrayOf(0x0A, entry.size.toByte()) + entry
        val accounts = GoogleAuthMigrationParser.decodeMigrationPayload(payload)

        assertEquals(1, accounts.size)
        val acc = accounts.first()
        assertEquals("Example", acc.issuer)
        assertEquals("alice@example.com", acc.label)
        assertEquals("JBSWY3DPEBQQ", acc.secretBase32)
        assertEquals(OtpAlgorithm.SHA1, acc.algorithm)
        assertEquals(6, acc.digits)
        assertEquals(OtpType.TOTP, acc.type)
    }
}
