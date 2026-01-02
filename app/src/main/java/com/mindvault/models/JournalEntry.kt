package com.mindvault.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val content: String,
    val aiAnalysis: String = "",
    val timestamp: Long = System.currentTimeMillis()
)