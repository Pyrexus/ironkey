package com.ironkey.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AccountEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class IronKeyDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
}
