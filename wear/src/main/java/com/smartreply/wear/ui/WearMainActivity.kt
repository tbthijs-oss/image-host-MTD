package com.smartreply.wear.ui

import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.smartreply.wear.WearApp

class WearMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as WearApp
        val vibrator = getSystemService(Vibrator::class.java)

        setContent {
            val currentMessage by app.incomingMessages.collectAsState()
            val replySentTimestamp by app.replySentEvent.collectAsState()

            SmartReplyWatchScreen(
                currentMessage = currentMessage,
                replySentTimestamp = replySentTimestamp,
                onReplySelected = { reply ->
                    // Haptic feedback on tap
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                    // Send reply back to phone via Wearable Data Layer
                    WatchReplySender.sendReply(this, reply)
                    app.onReplySent()
                },
                onDismiss = {
                    app.clearCurrentMessage()
                }
            )
        }
    }
}
