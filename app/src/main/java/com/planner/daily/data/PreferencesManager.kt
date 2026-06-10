package com.planner.daily.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class AppThemeMode(val key: String) {
    LIGHT("light"), DARK("dark");
    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: LIGHT
    }
}

class PreferencesManager(private val context: Context) {
    private val agreementKey = booleanPreferencesKey("agreement_accepted")
    private val themeKey = stringPreferencesKey("theme_mode")

    val agreementAccepted: Flow<Boolean> = context.dataStore.data.map { it[agreementKey] ?: false }
    val themeMode: Flow<AppThemeMode> = context.dataStore.data.map { AppThemeMode.fromKey(it[themeKey]) }

    suspend fun setAgreementAccepted(accepted: Boolean) {
        context.dataStore.edit { it[agreementKey] = accepted }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.key }
    }
}
