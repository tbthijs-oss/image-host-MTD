package com.smartreply.phone.data

import android.content.Context
import androidx.core.content.edit

class ApiKeyStore(context: Context) {
    private val prefs = context.getSharedPreferences("smart_reply_prefs", Context.MODE_PRIVATE)

    fun getApiKey(): String? = prefs.getString(KEY_API_KEY, null).takeIf { !it.isNullOrBlank() }

    fun setApiKey(key: String) {
        prefs.edit { putString(KEY_API_KEY, key) }
    }

    companion object {
        private const val KEY_API_KEY = "claude_api_key"
    }
}
