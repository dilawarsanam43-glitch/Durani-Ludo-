package com.durani.aipi.data.repository

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores Facebook page access tokens using AES256-GCM encrypted SharedPreferences.
 * No password is ever stored by this app — only OAuth tokens issued by Facebook,
 * which the user can revoke at any time from their Facebook account settings.
 */
@Singleton
class SecureTokenStore @Inject constructor(
    @ApplicationContext context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "durani_secure_tokens",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun savePageToken(pageId: String, token: String) {
        prefs.edit().putString("page_token_$pageId", token).apply()
    }

    fun getPageToken(pageId: String): String? = prefs.getString("page_token_$pageId", null)

    fun saveUserAccessToken(token: String) {
        prefs.edit().putString("user_access_token", token).apply()
    }

    fun getUserAccessToken(): String? = prefs.getString("user_access_token", null)

    fun saveGeminiApiKey(apiKey: String) {
        prefs.edit().putString("gemini_api_key", apiKey).apply()
    }

    fun getGeminiApiKey(): String? = prefs.getString("gemini_api_key", null)

    fun saveFacebookAppId(appId: String) {
        prefs.edit().putString("fb_app_id", appId).apply()
    }

    fun getFacebookAppId(): String? = prefs.getString("fb_app_id", null)

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
