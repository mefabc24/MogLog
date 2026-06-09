package com.leet.moglog.infrastructure.ai

import com.leet.moglog.BuildConfig
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

// Configurations
private const val API_URL: String = "https://chat-ai.academiccloud.de/v1/chat/completions"
private const val MODEL: String = "glm-4.7"
private const val SYSTEM_PROMPT: String = "You are a helpful fitness chatbot."

private val RESPONSE_SPECIFICATION: String = """
    Respond in plain chat text with a maximum length of 300 characters.
    No emojis, markdown, lists, or filler phrases.
    Keep the answer concise, direct, and focused on essential information only.
    Use the same language as the user's input.
    Only respond to fitness-related questions.
    If the request is not fitness-related, politely state that only fitness-related questions are supported and ask the user to provide a fitness-related question.
""".trimIndent()

private val SYSTEM_INSTRUCTIONS: String = """
    $SYSTEM_PROMPT
    $RESPONSE_SPECIFICATION
""".trimIndent()

private const val TEMPERATURE: Double = 0.4
private const val TOP_P: Double = 0.8
private const val MAX_TOKENS: Int = 300

data class AiChatTurn(
    val role: String,
    val content: String
)

class AiService {
    private val client = OkHttpClient()
    private val apiKey = BuildConfig.AI_API_KEY.trim().removeSurrounding("\"")

    // API call
    fun sendMessage(message: String): String {
        return sendMessages(listOf(AiChatTurn(role = "user", content = message)))
    }

    fun sendMessages(messages: List<AiChatTurn>): String {
        require(messages.isNotEmpty()) { "Mindestens eine Chatnachricht ist erforderlich." }
        ensureApiKey()

        val request = buildRequest(messages)

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val body = response.body.string().trim()
                    val detail = if (body.isNotBlank()) ": ${body.take(180)}" else ""
                    throw IllegalStateException("AI API Fehler ${response.code}$detail")
                }
                parseResponse(response)
            }
        } catch (e: Exception) {
            throw e
        }
    }

    // Utility functions
    private fun ensureApiKey() {
        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "AI_API_KEY fehlt. Bitte local.properties setzen und die App neu bauen."
            )
        }
    }

    private fun buildRequest(messages: List<AiChatTurn>): Request {
        val body = buildRequestBody(messages)
        return Request.Builder()
            .url(API_URL)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()
    }

    private fun buildRequestBody(messages: List<AiChatTurn>): RequestBody {
        val json = JSONObject().apply {
            put("model", MODEL)
            put("temperature", TEMPERATURE)
            put("top_p", TOP_P)
            put("max_tokens", MAX_TOKENS)
            put("messages", JSONArray().apply {
                put(JSONObject().apply { put("role", "system"); put("content", SYSTEM_INSTRUCTIONS) })
                messages.forEach { message ->
                    put(JSONObject().apply {
                        put("role", message.role)
                        put("content", message.content)
                    })
                }
            })
        }
        return json.toString().toRequestBody("application/json".toMediaType())
    }

    private fun parseResponse(response: Response): String {
        val body = response.body.string()
        return JSONObject(body)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
            .ifBlank { throw IllegalStateException("AI API hat eine leere Antwort geliefert.") }
    }
}
