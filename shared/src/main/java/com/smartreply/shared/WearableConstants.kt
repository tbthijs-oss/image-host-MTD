package com.smartreply.shared

/**
 * Shared constants for phone-watch communication via Wearable Data Layer API.
 */
object WearableConstants {
    // Message paths
    const val PATH_WHATSAPP_MESSAGE = "/whatsapp/message"
    const val PATH_SEND_REPLY = "/whatsapp/reply"
    const val PATH_REQUEST_SUGGESTIONS = "/whatsapp/request_suggestions"
    const val PATH_SUGGESTIONS_RESPONSE = "/whatsapp/suggestions"

    // Data keys
    const val KEY_SENDER = "sender"
    const val KEY_MESSAGE_TEXT = "message_text"
    const val KEY_NOTIFICATION_KEY = "notification_key"
    const val KEY_REPLY_TEXT = "reply_text"
    const val KEY_SUGGESTIONS = "suggestions"
    const val KEY_TIMESTAMP = "timestamp"
    const val KEY_CONVERSATION_ID = "conversation_id"
}
