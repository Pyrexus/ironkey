package com.ironkey.app.data.repository

import com.ironkey.app.data.db.AccountDao
import com.ironkey.app.data.db.AccountEntity
import com.ironkey.app.data.prefs.SortMode
import com.ironkey.app.security.KeystoreCrypto
import com.ironkey.core.backup.IronKeyBackupCodec
import com.ironkey.core.migration.GoogleAuthMigrationParser
import com.ironkey.core.model.OtpAccount
import com.ironkey.core.model.OtpAlgorithm
import com.ironkey.core.model.OtpType
import com.ironkey.core.uri.OtpAuthUriParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AccountRepository(
    private val dao: AccountDao,
    private val crypto: KeystoreCrypto,
) {
    data class ImportSummary(val imported: Int, val skippedDuplicates: Int)
    fun observeAccounts(
        query: String,
        group: String,
        sortMode: SortMode,
    ): Flow<List<OtpAccount>> =
        dao.observeAccounts(
            query = query.trim(),
            groupName = group,
            sortByIssuer = sortMode == SortMode.ISSUER,
        ).map { list ->
            withContext(Dispatchers.Default) {
                list.map { it.toDomain() }
            }
        }

    fun observeGroups(): Flow<List<String>> = dao.observeGroups()

    suspend fun addAccount(account: OtpAccount): Long =
        withContext(Dispatchers.IO) {
            val nextOrder = if (account.sortOrder > 0) account.sortOrder else dao.maxSortOrder() + 1
            dao.insert(account.copy(sortOrder = nextOrder).toEntity())
        }

    suspend fun importUri(rawUri: String): Int =
        withContext(Dispatchers.IO) {
            val trimmed = rawUri.trim()
            val accounts =
                when {
                    trimmed.startsWith("otpauth-migration://", ignoreCase = true) ->
                        GoogleAuthMigrationParser.parse(trimmed)
                    trimmed.startsWith("otpauth://", ignoreCase = true) ->
                        listOf(OtpAuthUriParser.parse(trimmed))
                    else -> throw IllegalArgumentException("Unsupported URI scheme")
                }
            var order = dao.maxSortOrder()
            val entities =
                accounts.map { acc ->
                    order += 1
                    acc.copy(sortOrder = order).toEntity()
                }
            dao.insertAll(entities)
            entities.size
        }

    suspend fun importAccounts(accounts: List<OtpAccount>): ImportSummary = withContext(Dispatchers.IO) {
        val existingKeys = dao.getAllOnce().map { it.toDomain().identityKey() }.toMutableSet()
        val imported = mutableListOf<OtpAccount>()
        accounts.forEach { account ->
            if (existingKeys.add(account.identityKey())) imported += account
        }
        var order = dao.maxSortOrder()
        val entities = imported.map { account ->
            order += 1
            account.copy(id = 0L, sortOrder = order).toEntity()
        }
        if (entities.isNotEmpty()) dao.insertAll(entities)
        ImportSummary(imported.size, accounts.size - imported.size)
    }

    suspend fun duplicateIdentityKeys(accounts: List<OtpAccount>): Set<String> = withContext(Dispatchers.IO) {
        val existingKeys = dao.getAllOnce().map { it.toDomain().identityKey() }.toSet()
        accounts.mapNotNull { account -> account.identityKey().takeIf { it in existingKeys } }.toSet()
    }

    suspend fun updateAccount(account: OtpAccount) =
        withContext(Dispatchers.IO) {
            dao.update(account.toEntity())
        }

    suspend fun setPinned(
        id: Long,
        pinned: Boolean,
    ) = withContext(Dispatchers.IO) {
        dao.setPinned(id, pinned)
    }

    suspend fun incrementHotp(id: Long) =
        withContext(Dispatchers.IO) {
            dao.incrementCounter(id)
        }

    suspend fun deleteAccount(id: Long) =
        withContext(Dispatchers.IO) {
            dao.deleteById(id)
        }

    suspend fun exportEncryptedBackup(password: CharArray): ByteArray = withContext(Dispatchers.Default) {
        val accounts = withContext(Dispatchers.IO) { dao.getAllOnce() }.map { it.toDomain() }
        IronKeyBackupCodec.exportEncrypted(accounts, password)
    }

    suspend fun importEncryptedBackup(blob: ByteArray, password: CharArray): Int = withContext(Dispatchers.Default) {
        val accounts = IronKeyBackupCodec.importEncrypted(blob, password)
        withContext(Dispatchers.IO) {
            var order = dao.maxSortOrder()
            val entities = accounts.map { acc ->
                order += 1
                acc.copy(id = 0L, sortOrder = order).toEntity()
            }
            dao.insertAll(entities)
            entities.size
        }
    }

    private fun AccountEntity.toDomain(): OtpAccount =
        OtpAccount(
            id = id,
            issuer = issuer,
            label = label,
            secretBase32 = crypto.decrypt(encryptedSecretBase32),
            type = OtpType.valueOf(type),
            algorithm = OtpAlgorithm.valueOf(algorithm),
            digits = digits,
            periodSeconds = periodSeconds,
            counter = counter,
            group = groupName,
            pinned = pinned,
            sortOrder = sortOrder,
        )

    private fun OtpAccount.identityKey(): String =
        issuer.trim().lowercase() + "|" + label.trim().lowercase() + "|" + secretBase32.uppercase()

    private fun OtpAccount.toEntity(): AccountEntity =
        AccountEntity(
            id = id,
            issuer = issuer.trim(),
            label = label.trim(),
            encryptedSecretBase32 = crypto.encrypt(secretBase32),
            type = type.name,
            algorithm = algorithm.name,
            digits = digits,
            periodSeconds = periodSeconds,
            counter = counter,
            groupName = group.trim(),
            pinned = pinned,
            sortOrder = sortOrder,
        )
}
