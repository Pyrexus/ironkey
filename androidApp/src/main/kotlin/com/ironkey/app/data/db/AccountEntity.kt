package com.ironkey.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts",
    indices = [
        Index(value = ["issuer"]),
        Index(value = ["label"]),
        Index(value = ["groupName"]),
        Index(value = ["pinned", "sortOrder"]),
    ],
)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val issuer: String,
    val label: String,
    val encryptedSecretBase32: String,
    val type: String,
    val algorithm: String,
    val digits: Int,
    val periodSeconds: Int,
    val counter: Long,
    val groupName: String,
    val pinned: Boolean,
    val sortOrder: Int,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
