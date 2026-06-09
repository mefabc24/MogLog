package com.leet.moglog.chat

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "ai_chat_sessions")
data class AiChatSession(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val title: String = "New chat",
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis
)
