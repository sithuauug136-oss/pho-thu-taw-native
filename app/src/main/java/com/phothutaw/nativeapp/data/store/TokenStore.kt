package com.phothutaw.nativeapp.data.store

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.PreferenceDataStoreFactory
import androidx.datastore.preferences.PreferencesSerializer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first

class TokenStore private constructor(
    private val dataStore: androidx.datastore.preferences.PreferencesDataStore
) {
    private val TOKEN_KEY = stringPreferencesKey("auth_token")
    private val USERNAME_KEY = stringPreferencesKey("remember_username")
    private val PASSWORD_KEY = stringPreferencesKey("remember_password")
    private val REMEMBER_ME_KEY = booleanPreferencesKey("remember_me")

    suspend fun saveToken(token: String) {
        dataStore.edit { it[TOKEN_KEY] = token }
    }

    suspend fun getToken(): String? {
        return dataStore.data.first()[TOKEN_KEY]
    }

    suspend fun saveCredentials(username: String, password: String) {
        dataStore.edit {
            it[USERNAME_KEY] = username
            it[PASSWORD_KEY] = password
            it[REMEMBER_ME_KEY] = true
        }
    }

    suspend fun getSavedUsername(): String? {
        return dataStore.data.first()[USERNAME_KEY]
    }

    suspend fun getSavedPassword(): String? {
        return dataStore.data.first()[PASSWORD_KEY]
    }

    suspend fun getRememberMe(): Boolean {
        return dataStore.data.first()[REMEMBER_ME_KEY] ?: false
    }

    suspend fun clear() {
        dataStore.edit {
            it[TOKEN_KEY] = null
            it[USERNAME_KEY] = null
            it[PASSWORD_KEY] = null
            it[REMEMBER_ME_KEY] = false
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: TokenStore? = null

        fun init(context: Context) {
            if (INSTANCE == null) {
                synchronized(this) {
                    if (INSTANCE == null) {
                        val dataStore = PreferenceDataStoreFactory.create(
                            produceFile = { context.filesDir.resolve("datastore/ptt_auth.preferences_pb") },
                            serializer = PreferencesSerializer,
                            scope = CoroutineScope(Dispatchers.IO)
                        )
                        INSTANCE = TokenStore(dataStore)
                    }
                }
            }
        }

        fun get(): TokenStore {
            return INSTANCE ?: throw IllegalStateException("TokenStore not initialized. Call TokenStore.init(context) first.")
        }
    }
}