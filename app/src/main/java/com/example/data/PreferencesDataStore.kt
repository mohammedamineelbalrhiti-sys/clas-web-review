package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.clasPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "clas_ui_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val IS_PREGNANCY_MODE = booleanPreferencesKey("is_pregnancy_mode")
        val PREGNANCY_WEEK = intPreferencesKey("pregnancy_week")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val SELECTED_PLAN = stringPreferencesKey("selected_plan")
    }

    val preferencesFlow: Flow<AppPreferences> = context.clasPrefsDataStore.data.map { prefs ->
        val planName = prefs[Keys.SELECTED_PLAN] ?: SubscriptionPlan.ANNUAL.name
        val plan = runCatching { SubscriptionPlan.valueOf(planName) }.getOrDefault(SubscriptionPlan.ANNUAL)
        AppPreferences(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
            isPregnancyMode = prefs[Keys.IS_PREGNANCY_MODE] ?: false,
            pregnancyWeek = prefs[Keys.PREGNANCY_WEEK] ?: 18,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            selectedPlan = plan,
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.clasPrefsDataStore.edit { it[Keys.IS_DARK_THEME] = enabled }
    }

    suspend fun setPregnancyMode(enabled: Boolean) {
        context.clasPrefsDataStore.edit { it[Keys.IS_PREGNANCY_MODE] = enabled }
    }

    suspend fun setPregnancyWeek(week: Int) {
        context.clasPrefsDataStore.edit { it[Keys.PREGNANCY_WEEK] = week.coerceIn(4, 40) }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.clasPrefsDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setSelectedPlan(plan: SubscriptionPlan) {
        context.clasPrefsDataStore.edit { it[Keys.SELECTED_PLAN] = plan.name }
    }
}
