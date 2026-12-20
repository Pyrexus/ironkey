package com.ironkey.core.migration

import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GoogleAuthMigrationParserTest {
    @Test
    fun `parses Google Authenticator migration payload`() {
        // Minimal protobuf MigrationPayload with 1 OtpParameters:
        // secret="Hello!", name="alice@example.com", issuer="Example", SHA1, 6 digits, TOTP
        val entry =
            byteArrayOf(0x0A, 0x06, 0x48, 0x65, 0x6C, 0x6C, 0x6F, 0x21, 0x12, 0x11) +
                "alice@example.com".encodeToByteArray() +
                byteArrayOf(0x1A, 0x07) +
                "Example".encodeToByteArray() +
                byteArrayOf(0x20, 0x01, 0x28, 0x01, 0x30, 0x02)
        val payload = byteArrayOf(0x0A, entry.size.toByte()) + entry
        val accounts = GoogleAuthMigrationParser.decodeMigrationPayload(payload)

        assertEquals(1, accounts.size)
        val acc = accounts.first()
        assertEquals("Example", acc.issuer)
        assertEquals("alice@example.com", acc.label)
        assertEquals("JBSWY3DPEE", acc.secretBase32)
        assertEquals(OtpAlgorithm.SHA1, acc.algorithm)
        assertEquals(6, acc.digits)
        assertEquals(OtpType.TOTP, acc.type)
    }

    @Test
    fun `reads multi QR batch metadata for sequential imports`() {
        val first = GoogleAuthMigrationParser.decodeMigrationBatch(batchPayload(index = 0, label = "first"))
        val second = GoogleAuthMigrationParser.decodeMigrationBatch(batchPayload(index = 1, label = "second"))

        assertEquals(0, first.batchIndex)
        assertEquals(1, second.batchIndex)
        assertEquals(2, first.batchSize)
        assertEquals(first.batchSize, second.batchSize)
        assertEquals(73L, first.batchId)
        assertEquals(first.batchId, second.batchId)
        assertEquals("first", first.accounts.single().label)
        assertEquals("second", second.accounts.single().label)
    }

    @Test
    fun `rejects batch index outside declared batch size`() {
        assertFailsWith<IllegalArgumentException> {
            GoogleAuthMigrationParser.decodeMigrationBatch(batchPayload(index = 2, label = "invalid"))
        }
    }

    @Test
    fun `parses full migration uri with unescaped plus and multiple accounts`() {
        val firstEntry = byteArrayOf(0x0A, 0x06) + "Hello!".encodeToByteArray() +
            byteArrayOf(0x12, 0x0E) + "GitHub:octocat".encodeToByteArray() +
            byteArrayOf(0x20, 0x02, 0x28, 0x02, 0x30, 0x02) // SHA256, 8 digits, TOTP
        val secondEntry = byteArrayOf(0x0A, 0x05) + "World".encodeToByteArray() +
            byteArrayOf(0x12, 0x0A) + "dev@hq.org".encodeToByteArray() +
            byteArrayOf(0x1A, 0x04) + "Acme".encodeToByteArray() +
            byteArrayOf(0x20, 0x03, 0x28, 0x01, 0x30, 0x01, 0x38, 0x07) // SHA512, 6 digits, HOTP, counter=7
        val payload = byteArrayOf(0x0A, firstEntry.size.toByte()) + firstEntry +
            byteArrayOf(0x0A, secondEntry.size.toByte()) + secondEntry
        val base64 = encodeBase64(payload)
        // Ensure literal '+' works in addition to '%2B'
        val uri = "otpauth-migration://offline?data=$base64"
        val accounts = GoogleAuthMigrationParser.parse(uri)

        assertEquals(2, accounts.size)
        assertEquals("GitHub", accounts[0].issuer)
        assertEquals("octocat", accounts[0].label)
        assertEquals(OtpAlgorithm.SHA256, accounts[0].algorithm)
        assertEquals(8, accounts[0].digits)
        assertEquals(OtpType.TOTP, accounts[0].type)

        assertEquals("Acme", accounts[1].issuer)
        assertEquals("dev@hq.org", accounts[1].label)
        assertEquals(OtpAlgorithm.SHA512, accounts[1].algorithm)
        assertEquals(6, accounts[1].digits)
        assertEquals(OtpType.HOTP, accounts[1].type)
        assertEquals(7L, accounts[1].counter)
    }

    private fun encodeBase64(bytes: ByteArray): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val sb = StringBuilder()
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else 0
            val chunk = (b0 shl 16) or (b1 shl 8) or b2
            sb.append(alphabet[(chunk ushr 18) and 0x3F])
            sb.append(alphabet[(chunk ushr 12) and 0x3F])
            sb.append(if (i + 1 < bytes.size) alphabet[(chunk ushr 6) and 0x3F] else '=')
            sb.append(if (i + 2 < bytes.size) alphabet[chunk and 0x3F] else '=')
            i += 3
        }
        return sb.toString()
    }

    private fun batchPayload(index: Int, label: String): ByteArray {
        val entry = byteArrayOf(0x0A, 0x06) + "Hello!".encodeToByteArray() +
            byteArrayOf(0x12, label.length.toByte()) + label.encodeToByteArray() +
            byteArrayOf(0x1A, 0x07) + "Example".encodeToByteArray() +
            byteArrayOf(0x20, 0x01, 0x28, 0x01, 0x30, 0x02)
        return byteArrayOf(0x0A, entry.size.toByte()) + entry +
            byteArrayOf(0x18, 0x02, 0x20, index.toByte(), 0x28, 0x49)
    }
}
