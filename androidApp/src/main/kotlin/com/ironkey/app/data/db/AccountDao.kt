package com.ironkey.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query(
        """
        SELECT * FROM accounts
        WHERE (:query = '' OR issuer LIKE '%' || :query || '%' OR label LIKE '%' || :query || '%' OR groupName LIKE '%' || :query || '%')
          AND (:groupName = '' OR groupName = :groupName)
        ORDER BY pinned DESC,
          CASE WHEN :sortByIssuer = 1 THEN LOWER(issuer) END ASC,
          CASE WHEN :sortByIssuer = 0 THEN sortOrder END ASC,
          id ASC
        """,
    )
    fun observeAccounts(
        query: String,
        groupName: String,
        sortByIssuer: Boolean,
    ): Flow<List<AccountEntity>>

    @Query("SELECT DISTINCT groupName FROM accounts WHERE groupName != '' ORDER BY LOWER(groupName) ASC")
    fun observeGroups(): Flow<List<String>>

    @Query("SELECT * FROM accounts ORDER BY pinned DESC, sortOrder ASC, id ASC")
    suspend fun getAllOnce(): List<AccountEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM accounts")
    suspend fun maxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<AccountEntity>)

    @Update
    suspend fun update(entity: AccountEntity)

    @Query("UPDATE accounts SET pinned = :pinned WHERE id = :id")
    suspend fun setPinned(
        id: Long,
        pinned: Boolean,
    )

    @Query("UPDATE accounts SET counter = counter + 1 WHERE id = :id")
    suspend fun incrementCounter(id: Long)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteById(id: Long)
}
