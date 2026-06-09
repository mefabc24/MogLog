package com.leet.moglog.chat

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import java.util.UUID

@Dao
interface AiChatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: AiChatSession)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiChatMessage)

    @Query("SELECT * FROM ai_chat_sessions ORDER BY updatedAtEpochMillis DESC")
    suspend fun listSessions(): List<AiChatSession>

    @Query("SELECT * FROM ai_chat_sessions ORDER BY updatedAtEpochMillis DESC LIMIT 1")
    suspend fun getLatestSession(): AiChatSession?

    @Query("SELECT * FROM ai_chat_sessions WHERE id = :id")
    suspend fun getSession(id: UUID): AiChatSession?

    @Query("SELECT * FROM ai_chat_messages WHERE sessionId = :sessionId ORDER BY createdAtEpochMillis ASC")
    suspend fun listMessages(sessionId: UUID): List<AiChatMessage>

    @Query("SELECT COUNT(*) FROM ai_chat_messages WHERE sessionId = :sessionId")
    suspend fun countMessages(sessionId: UUID): Int

    @Query("UPDATE ai_chat_sessions SET title = :title, updatedAtEpochMillis = :updatedAtEpochMillis WHERE id = :id")
    suspend fun updateSessionTitleAndTimestamp(
        id: UUID,
        title: String,
        updatedAtEpochMillis: Long
    )

    @Query("UPDATE ai_chat_sessions SET updatedAtEpochMillis = :updatedAtEpochMillis WHERE id = :id")
    suspend fun touchSession(id: UUID, updatedAtEpochMillis: Long)

    @Delete
    suspend fun deleteSession(session: AiChatSession)
}
