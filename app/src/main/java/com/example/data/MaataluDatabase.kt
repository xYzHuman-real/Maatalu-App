package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

@Database(
    entities = [SentMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MaataluDatabase : RoomDatabase() {
    abstract fun sentMessageDao(): SentMessageDao

    companion object {
        @Volatile
        private var INSTANCE: MaataluDatabase? = null

        fun getInstance(context: Context): MaataluDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MaataluDatabase::class.java,
                    "maatalu_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class MessageHistoryRepository(private val dao: SentMessageDao) {
    val sentMessages: Flow<List<SentMessageEntity>> = dao.getAllMessages()
        .catch { emit(emptyList()) }

    suspend fun saveSentMessage(message: SentMessageEntity): Long = dao.insertMessage(message)

    suspend fun deleteMessage(id: Long) = dao.deleteMessageById(id)

    suspend fun clearHistory() = dao.clearAll()
}
