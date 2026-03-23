package com.smartreply.wear.service

import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.smartreply.shared.MessageSerializer
import com.smartreply.shared.WearableConstants
import com.smartreply.wear.WearApp

/**
 * Receives suggestion messages from the phone and delivers them to the watch UI.
 */
class WatchWearableListenerService : WearableListenerService() {

    override fun onMessageReceived(event: MessageEvent) {
        Log.d(TAG, "Message received: ${event.path}")

        when (event.path) {
            WearableConstants.PATH_SUGGESTIONS_RESPONSE -> {
                try {
                    val suggestions = MessageSerializer.deserializeSuggestions(event.data)
                    val app = application as WearApp
                    app.onNewMessage(suggestions)
                    Log.d(TAG, "Suggestions delivered to UI: ${suggestions.suggestions}")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse suggestions", e)
                }
            }
        }
    }

    companion object {
        private const val TAG = "WatchWearableListener"
    }
}
