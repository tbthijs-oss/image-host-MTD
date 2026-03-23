package com.smartreply.shared

import com.google.gson.Gson

data class WhatsAppMessage(
    val sender: String,
    val text: String,
    val conversationId: String,
    val notificationKey: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean = false
)

data class SuggestedReplies(
    val conversationId: String,
    val notificationKey: String,
    val sender: String,
    val messageText: String,
    val suggestions: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)

data class ReplyAction(
    val notificationKey: String,
    val replyText: String,
    val conversationId: String
)

object MessageSerializer {
    private val gson = Gson()

    fun serializeMessage(msg: WhatsAppMessage): ByteArray =
        gson.toJson(msg).toByteArray(Charsets.UTF_8)

    fun deserializeMessage(data: ByteArray): WhatsAppMessage =
        gson.fromJson(String(data, Charsets.UTF_8), WhatsAppMessage::class.java)

    fun serializeSuggestions(replies: SuggestedReplies): ByteArray =
        gson.toJson(replies).toByteArray(Charsets.UTF_8)

    fun deserializeSuggestions(data: ByteArray): SuggestedReplies =
        gson.fromJson(String(data, Charsets.UTF_8), SuggestedReplies::class.java)

    fun serializeReply(reply: ReplyAction): ByteArray =
        gson.toJson(reply).toByteArray(Charsets.UTF_8)

    fun deserializeReply(data: ByteArray): ReplyAction =
        gson.fromJson(String(data, Charsets.UTF_8), ReplyAction::class.java)
}
