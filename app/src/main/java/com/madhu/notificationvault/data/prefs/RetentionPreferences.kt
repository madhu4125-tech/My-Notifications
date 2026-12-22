package com.madhu.notificationvault.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nhv_settings")

class RetentionPreferences(private val context: Context) {

    companion object {
        const val DEFAULT_RETENTION_DAYS = 30
        const val KEEP_FOREVER = 0
        val RETENTION_OPTIONS = listOf(7, 14, 30, 90, KEEP_FOREVER)
        private val KEY_RETENTION_DAYS = intPreferencesKey("retention_days")
    }

    val retentionDays: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_RETENTION_DAYS] ?: DEFAULT_RETENTION_DAYS
    }

    suspend fun setRetentionDays(days: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_RETENTION_DAYS] = days
        }
    }
}
