package com.smartreply.phone.data

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.smartreply.shared.WhatsAppMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Generates smart reply suggestions using the Claude API.
 * Analyzes the user's writing style from message history and produces
 * contextually appropriate reply chips.
 */
class ReplyGenerator(private val apiKeyStore: ApiKeyStore) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    suspend fun generateReplies(
        incomingMessage: WhatsAppMessage,
        conversationHistory: List<WhatsAppMessage>,
        myStyleMessages: List<WhatsAppMessage>
    ): List<String> = withContext(Dispatchers.IO) {
        val apiKey = apiKeyStore.getApiKey()
        if (apiKey.isNullOrBlank()) {
            return@withContext defaultReplies()
        }

        try {
            val prompt = buildPrompt(incomingMessage, conversationHistory, myStyleMessages)
            callClaudeApi(apiKey, prompt)
        } catch (e: Exception) {
            e.printStackTrace()
            defaultReplies()
        }
    }

    private fun buildPrompt(
        incoming: WhatsAppMessage,
        history: List<WhatsAppMessage>,
        styleMessages: List<WhatsAppMessage>
    ): String {
        val historyText = history.takeLast(15).joinToString("\n") { msg ->
            val who = if (msg.isFromMe) "Me" else msg.sender
            "$who: ${msg.text}"
        }

        val styleExamples = styleMessages.takeLast(20).joinToString("\n") { "- ${it.text}" }

        return """You are a smart reply assistant for a messaging app on a smartwatch.

Given the conversation below and the user's writing style examples, generate exactly 4 short reply suggestions.

RULES:
- Each reply must be under 60 characters (fits on a watch screen)
- Match the user's typical writing style (capitalization, punctuation, emoji usage, tone)
- Suggestions should cover different intents: acknowledgment, question, agreement/disagreement, specific response
- Be natural, not robotic. These are casual WhatsApp messages.
- Output ONLY a JSON array of 4 strings, nothing else

USER'S WRITING STYLE EXAMPLES:
$styleExamples

RECENT CONVERSATION:
$historyText

LATEST MESSAGE FROM ${incoming.sender}:
${incoming.text}

Reply with a JSON array of exactly 4 suggested replies:"""
    }

    private fun callClaudeApi(apiKey: String, prompt: String): List<String> {
        val requestBody = gson.toJson(
            mapOf(
                "model" to "claude-haiku-4-5-20251001",
                "max_tokens" to 200,
                "messages" to listOf(
                    mapOf("role" to "user", "content" to prompt)
                )
            )
        )

        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string() ?: return defaultReplies()

        if (!response.isSuccessful) {
            return defaultReplies()
        }

        return parseClaudeResponse(body)
    }

    private fun parseClaudeResponse(responseBody: String): List<String> {
        return try {
            val json = JsonParser.parseString(responseBody).asJsonObject
            val content = json.getAsJsonArray("content")
            val text = content[0].asJsonObject.get("text").asString.trim()

            // Extract JSON array from the response text
            val arrayStart = text.indexOf('[')
            val arrayEnd = text.lastIndexOf(']')
            if (arrayStart == -1 || arrayEnd == -1) return defaultReplies()

            val arrayJson = text.substring(arrayStart, arrayEnd + 1)
            val parsed = JsonParser.parseString(arrayJson).asJsonArray
            parsed.map { it.asString }.take(4)
        } catch (e: Exception) {
            e.printStackTrace()
            defaultReplies()
        }
    }

    private fun defaultReplies() = listOf("Ok", "Got it", "Sure!", "Let me check")
}
