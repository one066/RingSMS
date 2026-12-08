package com.one066.smsnotify.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.one066.smsnotify.ui.theme.AppThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sms_notify_settings")

class SettingsStore(private val context: Context) {
    private val keyServiceEnabled = booleanPreferencesKey("service_enabled")
    private val keySeededBuiltinV1 = booleanPreferencesKey("seeded_builtin_v1")
    private val keyThemePreset = stringPreferencesKey("theme_preset")
    private val keyHideLockScreenDetails = booleanPreferencesKey("hide_lock_screen_details")

    val isServiceEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyServiceEnabled] ?: true
    }

    val hasSeededBuiltinV1: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keySeededBuiltinV1] ?: false
    }

    val selectedTheme: Flow<AppThemePreset> = context.dataStore.data.map { prefs ->
        AppThemePreset.fromName(prefs[keyThemePreset])
    }

    val hideLockScreenDetails: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyHideLockScreenDetails] ?: true
    }

    suspend fun setServiceEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyServiceEnabled] = enabled
        }
    }

    suspend fun markSeededBuiltinV1() {
        context.dataStore.edit { prefs ->
            prefs[keySeededBuiltinV1] = true
        }
    }

    suspend fun setSelectedTheme(preset: AppThemePreset) {
        context.dataStore.edit { prefs ->
            prefs[keyThemePreset] = preset.name
        }
    }

    suspend fun setHideLockScreenDetails(hide: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyHideLockScreenDetails] = hide
        }
    }
}
