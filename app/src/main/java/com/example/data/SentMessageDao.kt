package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SentMessageDao {
    @Query("SELECT * FROM sent_messages ORDER BY timestampMillis DESC")
    fun getAllMessages(): Flow<List<SentMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SentMessageEntity): Long

    @Query("DELETE FROM sent_messages WHERE id = :id")
    suspend fun deleteMessageById(id: Long)

    @Query("DELETE FROM sent_messages")
    suspend fun clearAll()
}
