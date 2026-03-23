package com.smartreply.phone.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.google.android.gms.wearable.Wearable
import com.smartreply.phone.SmartReplyApp
import com.smartreply.phone.data.ReplyGenerator
import com.smartreply.shared.MessageSerializer
import com.smartreply.shared.SuggestedReplies
import com.smartreply.shared.WearableConstants
import com.smartreply.shared.WhatsAppMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Listens for incoming WhatsApp notifications, extracts message data,
 * generates smart replies, and forwards everything to the watch.
 */
class WhatsAppNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var replyGenerator: ReplyGenerator

    // Cache active notification keys for replying
    private val activeNotifications = mutableMapOf<String, StatusBarNotification>()

    override fun onCreate() {
        super.onCreate()
        val app = application as SmartReplyApp
        replyGenerator = ReplyGenerator(app.apiKeyStore)
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != WHATSAPP_PACKAGE) return

        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        // Skip group summaries
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return

        // Skip system notifications (e.g., "2 new messages")
        if (sender == "WhatsApp" || text.contains("new messages")) return

        val notificationKey = sbn.key
        activeNotifications[notificationKey] = sbn

        val conversationId = sender.hashCode().toString()
        val app = application as SmartReplyApp

        val message = WhatsAppMessage(
            sender = sender,
            text = text,
            conversationId = conversationId,
            notificationKey = notificationKey
        )

        // Store the incoming message
        app.messageStore.addMessage(message)

        scope.launch {
            try {
                // Get conversation history for context
                val history = app.messageStore.getHistory(conversationId)

                // Get user's writing style from all conversations
                val myStyle = app.messageStore.getAllMyMessages(limit = 30)

                // Generate smart replies
                val suggestions = replyGenerator.generateReplies(message, history, myStyle)

                // Send suggestions to watch
                val suggestedReplies = SuggestedReplies(
                    conversationId = conversationId,
                    notificationKey = notificationKey,
                    sender = sender,
                    messageText = text,
                    suggestions = suggestions
                )

                sendToWatch(suggestedReplies)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing notification", e)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        activeNotifications.remove(sbn.key)
    }

    private suspend fun sendToWatch(suggestedReplies: SuggestedReplies) {
        try {
            val data = MessageSerializer.serializeSuggestions(suggestedReplies)
            val nodes = Wearable.getNodeClient(this).connectedNodes.await()

            for (node in nodes) {
                Wearable.getMessageClient(this)
                    .sendMessage(node.id, WearableConstants.PATH_SUGGESTIONS_RESPONSE, data)
                    .await()
                Log.d(TAG, "Sent suggestions to watch node: ${node.displayName}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send to watch", e)
        }
    }

    /**
     * Called by PhoneWearableListenerService when the user selects a reply on the watch.
     * Uses the notification's RemoteInput to send the reply through WhatsApp.
     */
    fun sendReply(notificationKey: String, replyText: String): Boolean {
        val sbn = activeNotifications[notificationKey] ?: return false
        val notification = sbn.notification

        // Find the reply action with RemoteInput
        val replyAction = notification.actions?.firstOrNull { action ->
            action.remoteInputs?.isNotEmpty() == true
        } ?: return false

        val remoteInput = replyAction.remoteInputs?.firstOrNull() ?: return false

        // Build the reply intent
        val intent = android.content.Intent()
        val bundle = android.os.Bundle()
        bundle.putCharSequence(remoteInput.resultKey, replyText)
        android.app.RemoteInput.addResultsToIntent(arrayOf(remoteInput), intent, bundle)

        try {
            replyAction.actionIntent.send(this, 0, intent)
            Log.d(TAG, "Reply sent via WhatsApp notification: $replyText")

            // Store our reply in message history
            val app = application as SmartReplyApp
            val extras = sbn.notification.extras
            val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "Unknown"
            val conversationId = sender.hashCode().toString()

            app.messageStore.addMessage(
                WhatsAppMessage(
                    sender = "Me",
                    text = replyText,
                    conversationId = conversationId,
                    notificationKey = notificationKey,
                    isFromMe = true
                )
            )
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send reply", e)
            return false
        }
    }

    companion object {
        private const val TAG = "WhatsAppListener"
        private const val WHATSAPP_PACKAGE = "com.whatsapp"

        // Singleton reference for PhoneWearableListenerService to access
        var instance: WhatsAppNotificationListener? = null
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        Log.d(TAG, "NotificationListener connected")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        instance = null
        Log.d(TAG, "NotificationListener disconnected")
    }
}
