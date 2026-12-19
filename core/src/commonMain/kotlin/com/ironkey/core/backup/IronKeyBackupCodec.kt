package com.ironkey.core.backup

import com.ironkey.core.model.OtpAccount
import com.ironkey.core.uri.OtpAuthUriParser

/**
 * Platform-backed PBKDF2-HMAC-SHA256 + AES-256-GCM encryption primitives.
 */
expect object PlatformAesGcm {
    fun randomBytes(count: Int): ByteArray
    fun deriveKeyPbkdf2Sha256(password: CharArray, salt: ByteArray, iterations: Int, keyLengthBytes: Int): ByteArray
    fun encryptAesGcm(key: ByteArray, iv: ByteArray, plaintext: ByteArray, aad: ByteArray): ByteArray
    fun decryptAesGcm(key: ByteArray, iv: ByteArray, ciphertextWithTag: ByteArray, aad: ByteArray): ByteArray
}

/**
 * Encrypted backup codec (`IRONKEY1` binary format: Magic + Version + Iterations + Salt + IV + AES-GCM ciphertext).
 */
object IronKeyBackupCodec {
    private val MAGIC = "IRONKEY1".encodeToByteArray()
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BYTES = 32
    private const val DEFAULT_ITERATIONS = 210_000

    fun exportEncrypted(
        accounts: List<OtpAccount>,
        password: CharArray,
        iterations: Int = DEFAULT_ITERATIONS,
    ): ByteArray {
        require(password.isNotEmpty()) { "Backup password must not be empty" }
        val plaintext = serializeAccounts(accounts).encodeToByteArray()
        val salt = PlatformAesGcm.randomBytes(SALT_BYTES)
        val iv = PlatformAesGcm.randomBytes(IV_BYTES)
        val key = PlatformAesGcm.deriveKeyPbkdf2Sha256(password, salt, iterations, KEY_BYTES)
        val header = buildHeader(iterations, salt, iv)
        val ciphertext = PlatformAesGcm.encryptAesGcm(key, iv, plaintext, header)
        key.fill(0)
        plaintext.fill(0)
        return header + ciphertext
    }

    fun importEncrypted(
        blob: ByteArray,
        password: CharArray,
    ): List<OtpAccount> {
        val headerSize = MAGIC.size + 4 + SALT_BYTES + IV_BYTES
        require(blob.size > headerSize) { "Invalid or truncated IronKey backup" }
        for (i in MAGIC.indices) {
            require(blob[i] == MAGIC[i]) { "Not a valid IronKey backup file" }
        }
        val iterOffset = MAGIC.size
        val iterations =
            ((blob[iterOffset].toInt() and 0xFF) shl 24) or
                ((blob[iterOffset + 1].toInt() and 0xFF) shl 16) or
                ((blob[iterOffset + 2].toInt() and 0xFF) shl 8) or
                (blob[iterOffset + 3].toInt() and 0xFF)
        require(iterations in 10_000..2_000_000) { "Unsupported KDF iteration count: $iterations" }

        val saltStart = iterOffset + 4
        val ivStart = saltStart + SALT_BYTES
        val salt = blob.copyOfRange(saltStart, ivStart)
        val iv = blob.copyOfRange(ivStart, headerSize)
        val header = blob.copyOfRange(0, headerSize)
        val ciphertext = blob.copyOfRange(headerSize, blob.size)

        val key = PlatformAesGcm.deriveKeyPbkdf2Sha256(password, salt, iterations, KEY_BYTES)
        return try {
            val plaintext = PlatformAesGcm.decryptAesGcm(key, iv, ciphertext, header)
            val content = plaintext.decodeToString()
            plaintext.fill(0)
            deserializeAccounts(content)
        } finally {
            key.fill(0)
        }
    }

    private fun buildHeader(iterations: Int, salt: ByteArray, iv: ByteArray): ByteArray {
        val header = ByteArray(MAGIC.size + 4 + SALT_BYTES + IV_BYTES)
        MAGIC.copyInto(header, 0)
        val off = MAGIC.size
        header[off] = ((iterations ushr 24) and 0xFF).toByte()
        header[off + 1] = ((iterations ushr 16) and 0xFF).toByte()
        header[off + 2] = ((iterations ushr 8) and 0xFF).toByte()
        header[off + 3] = (iterations and 0xFF).toByte()
        salt.copyInto(header, off + 4)
        iv.copyInto(header, off + 4 + SALT_BYTES)
        return header
    }

    private fun serializeAccounts(accounts: List<OtpAccount>): String =
        accounts.joinToString("\n") { acc ->
            val meta = listOf(
                OtpAuthUriParser.toUri(acc),
                acc.group.replace("\t", " "),
                acc.pinned.toString(),
                acc.sortOrder.toString(),
            )
            meta.joinToString("\t")
        }

    private fun deserializeAccounts(content: String): List<OtpAccount> {
        if (content.isBlank()) return emptyList()
        return content.lineSequence()
            .filter { it.isNotBlank() }
            .map { line ->
                val parts = line.split('\t')
                val base = OtpAuthUriParser.parse(parts[0])
                base.copy(
                    group = parts.getOrElse(1) { "" },
                    pinned = parts.getOrElse(2) { "false" }.toBooleanStrictOrNull() ?: false,
                    sortOrder = parts.getOrElse(3) { "0" }.toIntOrNull() ?: 0,
                )
            }
            .toList()
    }
}
