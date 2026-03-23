package com.smartreply.wear

import android.app.Application
import com.smartreply.shared.SuggestedReplies
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class WearApp : Application() {
    private val _incomingMessages = MutableStateFlow<SuggestedReplies?>(null)
    val incomingMessages: StateFlow<SuggestedReplies?> = _incomingMessages

    private val _replySentEvent = MutableStateFlow(0L)
    val replySentEvent: StateFlow<Long> = _replySentEvent

    fun onNewMessage(suggestions: SuggestedReplies) {
        _incomingMessages.value = suggestions
    }

    fun onReplySent() {
        _replySentEvent.value = System.currentTimeMillis()
        // Clear the current message after a short delay is handled in UI
    }

    fun clearCurrentMessage() {
        _incomingMessages.value = null
    }
}
