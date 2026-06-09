package com.leet.moglog.chat

import java.util.UUID

class AiChatRepository(private val dao: AiChatDao) {
    suspend fun listSessions(): List<AiChatSession> = dao.listSessions()

    suspend fun getOrCreateLatestSession(): AiChatSession {
        return dao.getLatestSession() ?: createSession()
    }

    suspend fun createSession(): AiChatSession {
        val session = AiChatSession()
        dao.upsertSession(session)
        return session
    }

    suspend fun listMessages(sessionId: UUID): List<AiChatMessage> {
        return dao.listMessages(sessionId)
    }

    suspend fun addMessage(sessionId: UUID, role: String, content: String): AiChatMessage {
        val message = AiChatMessage(
            sessionId = sessionId,
            role = role,
            content = content
        )
        dao.insertMessage(message)

        val now = System.currentTimeMillis()
        if (role == ROLE_USER && dao.countMessages(sessionId) <= 1) {
            dao.updateSessionTitleAndTimestamp(
                id = sessionId,
                title = content.toChatTitle(),
                updatedAtEpochMillis = now
            )
        } else {
            dao.touchSession(sessionId, now)
        }

        return message
    }

    suspend fun deleteSession(sessionId: UUID) {
        dao.getSession(sessionId)?.let { dao.deleteSession(it) }
    }

    private fun String.toChatTitle(): String {
        return trim()
            .replace(Regex("\\s+"), " ")
            .take(36)
            .ifBlank { "New chat" }
    }

    companion object {
        const val ROLE_ASSISTANT = "assistant"
        const val ROLE_USER = "user"
    }
}
