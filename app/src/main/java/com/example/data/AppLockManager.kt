package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class AppLockManager(private val context: Context) {
    private val PIN_KEY = stringPreferencesKey("app_lock_pin")
    private val IS_LOCKED_KEY = booleanPreferencesKey("is_app_locked")
    private val LOCKED_APPS_KEY = stringSetPreferencesKey("locked_apps")
    private val RGB_EFFECT_KEY = booleanPreferencesKey("rgb_effect_enabled")
    private val COLOR_SCHEME_KEY = stringPreferencesKey("color_scheme")

    val hasPin: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PIN_KEY] != null
    }

    val isLocked: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOCKED_KEY] ?: true
    }

    val lockedApps: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[LOCKED_APPS_KEY] ?: emptySet()
    }

    val isRgbEffectEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[RGB_EFFECT_KEY] ?: false
    }
    
    val colorScheme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[COLOR_SCHEME_KEY] ?: "Default"
    }

    suspend fun setPin(pin: String) {
        context.dataStore.edit { preferences ->
            preferences[PIN_KEY] = pin
        }
    }

    suspend fun checkPin(pin: String): Boolean {
        var isValid = false
        context.dataStore.edit { preferences ->
            if (preferences[PIN_KEY] == pin) {
                isValid = true
            }
        }
        return isValid
    }

    suspend fun toggleAppLock(packageName: String, lock: Boolean) {
        context.dataStore.edit { preferences ->
            val current = preferences[LOCKED_APPS_KEY]?.toMutableSet() ?: mutableSetOf()
            if (lock) current.add(packageName) else current.remove(packageName)
            preferences[LOCKED_APPS_KEY] = current
        }
    }

    suspend fun toggleRgbEffect(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[RGB_EFFECT_KEY] = enabled
        }
    }

    suspend fun setColorScheme(scheme: String) {
        context.dataStore.edit { preferences ->
            preferences[COLOR_SCHEME_KEY] = scheme
        }
    }
}
