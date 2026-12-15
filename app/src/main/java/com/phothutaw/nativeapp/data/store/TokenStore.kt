package com.phothutaw.nativeapp.data.store

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

object TokenStore {
    // Keys for DataStore preferences
    private val TOKEN_KEY = preferencesKey<String>("auth_token")
    private val USERNAME_KEY = preferencesKey<String>("remember_username")
    private val PASSWORD_KEY = preferencesKey<String>("remember_password") // PLAINTEXT - acceptable for test build only
    private val REMEMBER_ME_KEY = preferencesKey<Boolean>("remember_me")

    private var dataStore: androidx.datastore.preferences.PreferencesDataStore? = null
    private val _tokenFlow = MutableStateFlow<String?>(null)
    private val _usernameFlow = MutableStateFlow<String?>(null)
    private val _passwordFlow = MutableStateFlow<String?>(null)
    private val _rememberMeFlow = MutableStateFlow<Boolean>(false)

    val tokenFlow = _tokenFlow.asStateFlow()
    val usernameFlow = _usernameFlow.asStateFlow()
    val passwordFlow = _passwordFlow.asStateFlow()
    val rememberMeFlow = _rememberMeFlow.asStateFlow()

    fun init(context: Context) {
        if (dataStore == null) {
            dataStore = PreferenceDataStoreFactory.create("pho_thu_taw_prefs", context)
            // Load initial values
            loadInitialValues(context)
        }
    }

    private fun loadInitialValues(context: Context) {
        if (dataStore == null) return
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val prefs = dataStore!!.data.firstOrNull().await()
                if (prefs != null) {
                    _tokenFlow.value = prefs[TOKEN_KEY]
                    _usernameFlow.value = prefs[USERNAME_KEY]
                    _passwordFlow.value = prefs[PASSWORD_KEY]
                    _rememberMeFlow.value = prefs[REMEMBER_ME_KEY] ?: false
                }
            } catch (e: Exception) {
                // Ignore load errors
            }
        }
    }

    private suspend fun updateAndNotify(update: suspend (Preferences.MutablePreferences) -> Unit) {
        dataStore?.let { store ->
            store.edit(update).await()
            // Refresh flows
            val prefs = store.data.firstOrNull().await()
            if (prefs != null) {
                _tokenFlow.value = prefs[TOKEN_KEY]
                _usernameFlow.value = prefs[USERNAME_KEY]
                _passwordFlow.value = prefs[PASSWORD_KEY]
                _rememberMeFlow.value = prefs[REMEMBER_ME_KEY] ?: false
            }
        }
    }

    // Token
    suspend fun saveToken(token: String) {
        updateAndNotify { it[TOKEN_KEY] = token }
    }

    suspend fun getToken(): String? = _tokenFlow.value

    suspend fun clearToken() {
        updateAndNotify { it[TOKEN_KEY] = null }
    }

    // Remember me credentials (PLAINTEXT - test build only, not for production)
    suspend fun saveCredentials(username: String, password: String) {
        updateAndNotify {
            it[USERNAME_KEY] = username
            it[PASSWORD_KEY] = password
            it[REMEMBER_ME_KEY] = true
        }
    }

    suspend fun getSavedUsername(): String? = _usernameFlow.value

    suspend fun getSavedPassword(): String? = _passwordFlow.value

    suspend fun getRememberMe(): Boolean = _rememberMeFlow.value

    suspend fun clearCredentials() {
        updateAndNotify {
            it[USERNAME_KEY] = null
            it[PASSWORD_KEY] = null
            it[REMEMBER_ME_KEY] = false
        }
    }

    // Clear all auth data (logout)
    suspend fun logout() {
        updateAndNotify {
            it[TOKEN_KEY] = null
            it[USERNAME_KEY] = null
            it[PASSWORD_KEY] = null
            it[REMEMBER_ME_KEY] = false
        }
    }
}