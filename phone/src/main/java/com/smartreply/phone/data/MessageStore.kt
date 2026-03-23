package com.smartreply.phone.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smartreply.shared.WhatsAppMessage

/**
 * Stores message history per conversation for style learning.
 * Uses SharedPreferences with JSON serialization for simplicity.
 * In production, consider Room for larger datasets.
 */
class MessageStore(context: Context) {
    private val prefs = context.getSharedPreferences("message_history", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val lock = Any()

    fun addMessage(message: WhatsAppMessage) {
        synchronized(lock) {
            val history = getHistory(message.conversationId).toMutableList()
            history.add(message)
            // Keep last 100 messages per conversation for context
            val trimmed = if (history.size > MAX_HISTORY) {
                history.takeLast(MAX_HISTORY)
            } else {
                history
            }
            prefs.edit()
                .putString(message.conversationId, gson.toJson(trimmed))
                .apply()
        }
    }

    fun getHistory(conversationId: String): List<WhatsAppMessage> {
        val json = prefs.getString(conversationId, null) ?: return emptyList()
        val type = object : TypeToken<List<WhatsAppMessage>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getRecentMyMessages(conversationId: String, limit: Int = 20): List<WhatsAppMessage> {
        return getHistory(conversationId).filter { it.isFromMe }.takeLast(limit)
    }

    fun getAllMyMessages(limit: Int = 50): List<WhatsAppMessage> {
        val allMessages = mutableListOf<WhatsAppMessage>()
        for (key in prefs.all.keys) {
            allMessages.addAll(getHistory(key).filter { it.isFromMe })
        }
        return allMessages.sortedByDescending { it.timestamp }.take(limit)
    }

    companion object {
        private const val MAX_HISTORY = 100
    }
}
