package com.example.whatsappai

import android.app.Notification
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WhatsAppListener : NotificationListenerService() {

    companion object {
        var onSummaryReady: ((String) -> Unit)? = null
    }

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn?.packageName != "com.whatsapp") return

        val extras = sbn.notification.extras
        val chatName = extras.getString(Notification.EXTRA_TITLE) ?: "Unknown"

        val messages = extras.getParcelableArray(Notification.EXTRA_MESSAGES)
        val msgList = mutableListOf<String>()

        if (messages != null) {
            for (p in messages) {
                val b = p as Bundle
                val sender = b.getString("sender") ?: chatName
                val text = b.getString("text") ?: ""
                if (text.isNotBlank()) msgList.add("$sender: $text")
            }
        } else {
            val big = extras.getString(Notification.EXTRA_BIG_TEXT)
            val txt = big ?: extras.getString(Notification.EXTRA_TEXT) ?: return
            msgList.add("$chatName: $txt")
        }

        if (msgList.isEmpty()) return

        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        val prefs = EncryptedSharedPreferences.create(
            this, "secure_prefs", masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences

        val apiKey = prefs.getString("gemini_api_key", null) ?: return

        scope.launch {
            val chatLog = msgList.joinToString("\n")
            val result = GeminiManager(apiKey).summarizeAndReply(chatLog)
            prefs.edit().putString("last_summary", result).apply()
            onSummaryReady?.invoke(result)
        }
    }
}
