package com.smartreply.phone

import android.app.Application
import com.smartreply.phone.data.MessageStore
import com.smartreply.phone.data.ApiKeyStore

class SmartReplyApp : Application() {
    lateinit var messageStore: MessageStore
        private set
    lateinit var apiKeyStore: ApiKeyStore
        private set

    override fun onCreate() {
        super.onCreate()
        messageStore = MessageStore(this)
        apiKeyStore = ApiKeyStore(this)
    }
}
