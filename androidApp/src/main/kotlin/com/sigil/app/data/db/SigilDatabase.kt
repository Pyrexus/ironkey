package com.sigil.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AccountEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class SigilDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
}
