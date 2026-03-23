package com.smartreply.phone.ui

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.smartreply.phone.R
import com.smartreply.phone.SmartReplyApp

/**
 * Simple setup screen for the phone companion app.
 * Users need to: 1) grant notification access, 2) enter their Claude API key.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val statusText = findViewById<TextView>(R.id.statusText)
        val btnEnable = findViewById<Button>(R.id.btnEnableNotifications)
        val apiKeyInput = findViewById<EditText>(R.id.apiKeyInput)
        val btnSave = findViewById<Button>(R.id.btnSave)

        val app = application as SmartReplyApp

        // Show current API key (masked)
        val currentKey = app.apiKeyStore.getApiKey()
        if (currentKey != null) {
            apiKeyInput.hint = "Key saved: ****${currentKey.takeLast(4)}"
        }

        btnEnable.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        btnSave.setOnClickListener {
            val key = apiKeyInput.text.toString().trim()
            if (key.isNotBlank()) {
                app.apiKeyStore.setApiKey(key)
                apiKeyInput.text.clear()
                apiKeyInput.hint = "Key saved: ****${key.takeLast(4)}"
            }
        }

        updateStatus(statusText)
    }

    override fun onResume() {
        super.onResume()
        updateStatus(findViewById(R.id.statusText))
    }

    private fun updateStatus(statusText: TextView) {
        val isEnabled = isNotificationListenerEnabled()
        statusText.text = if (isEnabled) {
            getString(R.string.status_active)
        } else {
            getString(R.string.status_inactive)
        }
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat?.contains(ComponentName(this,
            "com.smartreply.phone.service.WhatsAppNotificationListener").flattenToString()) == true
    }
}
