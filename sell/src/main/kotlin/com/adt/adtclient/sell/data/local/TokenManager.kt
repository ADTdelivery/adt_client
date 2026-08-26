package com.adt.adtclient.sell.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Manages secure token storage using EncryptedSharedPreferences
 */
class TokenManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveToken(token: String) {
        sharedPreferences.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return sharedPreferences.getString(KEY_TOKEN, null)
    }

    fun saveUser(userId: Int, userName: String, userLogin: String) {
        sharedPreferences.edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USER_NAME, userName)
            putString(KEY_USER_LOGIN, userLogin)
            apply()
        }
    }

    fun getUserId(): Int {
        return sharedPreferences.getInt(KEY_USER_ID, -1)
    }

    fun getUserName(): String? {
        return sharedPreferences.getString(KEY_USER_NAME, null)
    }

    fun getUserLogin(): String? {
        return sharedPreferences.getString(KEY_USER_LOGIN, null)
    }

    fun saveTokenExpiry(expiry: String) {
        sharedPreferences.edit().putString(KEY_TOKEN_EXPIRY, expiry).apply()
    }

    fun getTokenExpiry(): String? {
        return sharedPreferences.getString(KEY_TOKEN_EXPIRY, null)
    }

    fun clearAll() {
        sharedPreferences.edit().clear().apply()
    }

    fun hasValidToken(): Boolean {
        return getToken() != null && getUserId() != -1
    }

    companion object {
        private const val PREFS_NAME = "secure_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_LOGIN = "user_login"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
    }
}
