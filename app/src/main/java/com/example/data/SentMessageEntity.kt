package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sent_messages")
data class SentMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val contactId: String,
    val contactName: String,
    val contactRelation: String,
    val originalText: String,
    val originalLanguageCode: String,
    val translatedText: String,
    val sendingLanguageCode: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isSimulated: Boolean = true
)
