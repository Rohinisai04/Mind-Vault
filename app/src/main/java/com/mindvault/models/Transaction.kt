package com.mindvault.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val description: String,
    val amount: Double,
    val category: String,
    val categoryEmoji: String,
    val timestamp: Long = System.currentTimeMillis()
)