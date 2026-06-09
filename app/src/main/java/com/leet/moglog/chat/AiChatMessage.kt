package com.leet.moglog.chat

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "ai_chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = AiChatSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class AiChatMessage(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val sessionId: UUID,
    val role: String,
    val content: String,
    val createdAtEpochMillis: Long = System.currentTimeMillis()
)
