package com.salim.asanaksms.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.reflect.TypeToken
import com.salim.asanaksms.data.api.RetrofitClient
import com.salim.asanaksms.data.model.SentLogEntry

data class AccountCredentials(
    val username: String = "",
    val password: String = "",
    val defaultSource: String = ""
) {
    val isConfigured: Boolean
        get() = username.isNotBlank() && password.isNotBlank()
}

class CredentialsStore(context: Context) {

    private val prefs: SharedPreferences = createSecurePrefs(context)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences(FALLBACK_PREFS_FILE, Context.MODE_PRIVATE)
        }
    }

    fun loadCredentials(): AccountCredentials {
        return AccountCredentials(
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            password = prefs.getString(KEY_PASSWORD, "") ?: "",
            defaultSource = prefs.getString(KEY_SOURCE, "") ?: ""
        )
    }

    fun saveCredentials(credentials: AccountCredentials) {
        prefs.edit()
            .putString(KEY_USERNAME, credentials.username.trim())
            .putString(KEY_PASSWORD, credentials.password)
            .putString(KEY_SOURCE, credentials.defaultSource.trim())
            .apply()
    }

    fun loadHistory(): List<SentLogEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SentLogEntry>>() {}.type
            RetrofitClient.gson.fromJson(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun appendHistory(entry: SentLogEntry) {
        val updated = (listOf(entry) + loadHistory()).take(40)
        prefs.edit()
            .putString(KEY_HISTORY, RetrofitClient.gson.toJson(updated))
            .apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    companion object {
        private const val PREFS_FILE = "asanak_secure_prefs"
        private const val FALLBACK_PREFS_FILE = "asanak_prefs_fallback"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
        private const val KEY_SOURCE = "default_source"
        private const val KEY_HISTORY = "sent_history"
    }
}
