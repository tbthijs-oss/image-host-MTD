package com.smartreply.phone.service

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.smartreply.shared.MessageSerializer
import com.smartreply.shared.WearableConstants

/**
 * Receives reply selections from the watch and forwards them to WhatsApp
 * via the NotificationListenerService.
 */
class PhoneWearableListenerService : WearableListenerService() {

    override fun onMessageReceived(event: MessageEvent) {
        when (event.path) {
            WearableConstants.PATH_SEND_REPLY -> handleReply(event)
        }
    }

    private fun handleReply(event: MessageEvent) {
        try {
            val reply = MessageSerializer.deserializeReply(event.data)
            Log.d(TAG, "Received reply from watch: ${reply.replyText}")

            val listener = WhatsAppNotificationListener.instance
            if (listener != null) {
                val success = listener.sendReply(reply.notificationKey, reply.replyText)
                if (success) {
                    Log.d(TAG, "Reply sent successfully via WhatsApp")
                } else {
                    Log.w(TAG, "Failed to send reply — notification may have been dismissed")
                }
            } else {
                Log.w(TAG, "NotificationListener not active")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling reply from watch", e)
        }
    }

    companion object {
        private const val TAG = "PhoneWearableListener"
    }
}
