package com.mindvault.database

import android.content.Context
import androidx.room.*
import androidx.lifecycle.LiveData
import com.mindvault.models.JournalEntry
import com.mindvault.models.Transaction
import com.mindvault.models.ChatMessage

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllEntries(userId: String): LiveData<List<JournalEntry>>

    @Insert
    suspend fun insert(entry: JournalEntry)

    @Delete
    suspend fun delete(entry: JournalEntry)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllTransactions(userId: String): LiveData<List<Transaction>>

    @Insert
    suspend fun insert(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND amount < 0")
    suspend fun getTotalSpending(userId: String): Double?

    @Query("SELECT category, SUM(ABS(amount)) as total FROM transactions WHERE userId = :userId AND amount < 0 GROUP BY category ORDER BY total DESC")
    suspend fun getSpendingByCategory(userId: String): List<CategorySpending>
}

data class CategorySpending(val category: String, val total: Double)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE userId = :userId ORDER BY timestamp ASC")
    fun getAllMessages(userId: String): LiveData<List<ChatMessage>>

    @Insert
    suspend fun insert(message: ChatMessage)

    @Query("DELETE FROM chat_messages WHERE userId = :userId")
    suspend fun clearHistory(userId: String)
}

@Database(
    entities = [JournalEntry::class, Transaction::class, ChatMessage::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun transactionDao(): TransactionDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mindvault_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}