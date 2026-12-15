package com.phothutaw.nativeapp.data.store

import android.content.Context
import android.content.SharedPreferences

// Simple SharedPreferences-backed store for test build.
// get() auto-initializes from the application context on first use,
// so it can never throw "not initialized" (which previously crashed
// the Login screen's LaunchedEffect on cold start).
class TokenStore private constructor(private val prefs: SharedPreferences) {

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun saveCredentials(username: String, password: String) {
        prefs.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_PASSWORD, password)
            .putBoolean(KEY_REMEMBER, true)
            .apply()
    }

    fun getSavedUsername(): String? = prefs.getString(KEY_USERNAME, null)
    fun getSavedPassword(): String? = prefs.getString(KEY_PASSWORD, null)
    fun getRememberMe(): Boolean = prefs.getBoolean(KEY_REMEMBER, false)

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USERNAME = "remember_username"
        private const val KEY_PASSWORD = "remember_password"
        private const val KEY_REMEMBER = "remember_me"

        @Volatile
        private var INSTANCE: TokenStore? = null

        @Volatile
        private var appContext: Context? = null

        fun init(context: Context) {
            appContext = context.applicationContext
            val prefs = context.applicationContext
                .getSharedPreferences("ptt_auth", Context.MODE_PRIVATE)
            INSTANCE = TokenStore(prefs)
        }

        fun get(): TokenStore {
            INSTANCE?.let { return it }
            val ctx = appContext
                ?: throw IllegalStateException("TokenStore not initialized. Call TokenStore.init(context) first.")
            val prefs = ctx.applicationContext
                .getSharedPreferences("ptt_auth", Context.MODE_PRIVATE)
            val created = TokenStore(prefs)
            INSTANCE = created
            return created
        }
    }
}
