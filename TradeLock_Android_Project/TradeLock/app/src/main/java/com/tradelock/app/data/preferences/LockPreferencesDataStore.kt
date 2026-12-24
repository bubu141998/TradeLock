package com.tradelock.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tradelock.app.domain.model.EnforcementMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tradelock_prefs")

class LockPreferencesDataStore(private val context: Context) {

    val enforcementMode: Flow<EnforcementMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[KEY_ENFORCEMENT_MODE] ?: EnforcementMode.WHOLE_APP_BLOCK.name
        runCatching { EnforcementMode.valueOf(raw) }.getOrDefault(EnforcementMode.WHOLE_APP_BLOCK)
    }

    val defaultDurationMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_DEFAULT_DURATION_MIN] ?: 180 // Default: 3 Hours
    }

    val lastActiveLockExpiryMillis: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[KEY_LAST_EXPIRY_MILLIS] ?: 0L
    }

    val bypassDisclosureAccepted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_BYPASS_ACK] ?: false
    }

    suspend fun setEnforcementMode(mode: EnforcementMode) {
        context.dataStore.edit { it[KEY_ENFORCEMENT_MODE] = mode.name }
    }

    suspend fun setDefaultDurationMinutes(minutes: Int) {
        context.dataStore.edit { it[KEY_DEFAULT_DURATION_MIN] = minutes }
    }

    suspend fun setLastActiveLockExpiry(expiryMillis: Long) {
        context.dataStore.edit { it[KEY_LAST_EXPIRY_MILLIS] = expiryMillis }
    }

    suspend fun setBypassDisclosureAccepted(accepted: Boolean) {
        context.dataStore.edit { it[KEY_BYPASS_ACK] = accepted }
    }

    companion object {
        private val KEY_ENFORCEMENT_MODE = stringPreferencesKey("enforcement_mode")
        private val KEY_DEFAULT_DURATION_MIN = intPreferencesKey("default_duration_min")
        private val KEY_LAST_EXPIRY_MILLIS = longPreferencesKey("last_expiry_millis")
        private val KEY_BYPASS_ACK = booleanPreferencesKey("bypass_disclosure_ack")
    }
}
