package com.smartreply.wear.ui

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.Wearable
import com.smartreply.shared.MessageSerializer
import com.smartreply.shared.ReplyAction
import com.smartreply.shared.WearableConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Sends the user's selected reply chip back to the phone app
 * via the Wearable Data Layer.
 */
object WatchReplySender {
    private const val TAG = "WatchReplySender"

    fun sendReply(context: Context, reply: ReplyAction) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val data = MessageSerializer.serializeReply(reply)
                val nodes = Wearable.getNodeClient(context).connectedNodes.await()

                for (node in nodes) {
                    Wearable.getMessageClient(context)
                        .sendMessage(node.id, WearableConstants.PATH_SEND_REPLY, data)
                        .await()
                    Log.d(TAG, "Reply sent to phone node: ${node.displayName}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send reply to phone", e)
            }
        }
    }
}
