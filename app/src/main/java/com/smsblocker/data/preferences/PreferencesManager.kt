package com.smsblocker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

/**
 * PreferencesManager
 * 
 * Manages app settings using DataStore.
 * Stores:
 * - Whether SMS blocking is enabled/disabled
 * - Whether the app has been set as default SMS app
 * - First launch flag for onboarding
 */

// Extension property for DataStore instance
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sms_blocker_preferences"
)

class PreferencesManager(private val context: Context) {
    
    companion object {
        // Preference keys
        private val BLOCKING_ENABLED = booleanPreferencesKey("blocking_enabled")
        private val IS_DEFAULT_SMS_APP = booleanPreferencesKey("is_default_sms_app")
        private val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
        private val SHOW_NOTIFICATIONS = booleanPreferencesKey("show_notifications")
    }
    
    /**
     * Flow of blocking enabled state
     * UI observes this to show current toggle state
     */
    val isBlockingEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[BLOCKING_ENABLED] ?: true // Default: blocking enabled
    }
    
    /**
     * Flow of default SMS app state
     */
    val isDefaultSmsApp: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_DEFAULT_SMS_APP] ?: false
    }
    
    /**
     * Flow for first launch check
     */
    val isFirstLaunch: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[FIRST_LAUNCH] ?: true
    }
    
    /**
     * Set blocking enabled state
     */
    suspend fun setBlockingEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[BLOCKING_ENABLED] = enabled
        }
    }
    
    /**
     * Set default SMS app state
     */
    suspend fun setDefaultSmsApp(isDefault: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_DEFAULT_SMS_APP] = isDefault
        }
    }
    
    /**
     * Mark first launch complete
     */
    suspend fun setFirstLaunchComplete() {
        context.dataStore.edit { preferences ->
            preferences[FIRST_LAUNCH] = false
        }
    }
    
    /**
     * Synchronous check if blocking is enabled
     * Used by BroadcastReceiver which runs on main thread briefly
     */
    fun isBlockingEnabledSync(): Boolean {
        return runBlocking {
            context.dataStore.data.first()[BLOCKING_ENABLED] ?: true
        }
    }
}
