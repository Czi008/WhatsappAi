package com.example.whatsappai

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.whatsappai.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    lateinit var securePrefs: EncryptedSharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        securePrefs = EncryptedSharedPreferences.create(
            this, "secure_prefs", masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences

        binding.etApiKey.setText(securePrefs.getString("gemini_api_key", ""))

        binding.btnSaveKey.setOnClickListener {
            val key = binding.etApiKey.text.toString().trim()
            if (key.startsWith("AIza")) {
                securePrefs.edit().putString("gemini_api_key", key).apply()
                Toast.makeText(this, "Key محفوظ ہو گئی ✅", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Key درست نہیں (AIza سے شروع ہونی چاہیے)", Toast.LENGTH_LONG).show()
            }
        }

        binding.btnNotificationAccess.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        binding.btnSpeak.setOnClickListener {
            val text = binding.tvSummary.text.toString()
            if (text.isNotBlank()) TtsManager.speak(this, text)
        }

        WhatsAppListener.onSummaryReady = { summary ->
            runOnUiThread { binding.tvSummary.text = summary }
        }
    }

    override fun onResume() {
        super.onResume()
        val last = securePrefs.getString("last_summary", null)
        if (last != null) binding.tvSummary.text = last
    }
}
