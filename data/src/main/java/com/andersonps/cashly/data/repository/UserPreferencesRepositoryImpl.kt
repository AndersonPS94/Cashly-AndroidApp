package com.andersonps.cashly.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    private object PreferencesKeys {
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val BALANCE_VISIBLE = booleanPreferencesKey("balance_visible")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LANGUAGE = stringPreferencesKey("language")
        val BUDGET_THRESHOLD = androidx.datastore.preferences.core.floatPreferencesKey("budget_threshold")
        val SENSITIVE_INFO_MASKED = booleanPreferencesKey("sensitive_info_masked")
        val PRIMARY_COLOR = androidx.datastore.preferences.core.longPreferencesKey("primary_color")
    }

    override fun getCurrencyCode(): Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.CURRENCY_CODE] ?: "BRL"
    }

    override suspend fun setCurrencyCode(code: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.CURRENCY_CODE] = code
        }
    }

    override fun getThemeMode(): Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.THEME_MODE] ?: "SYSTEM"
    }

    override suspend fun setThemeMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode
        }
    }

    override fun isOnboardingCompleted(): Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    override fun isBiometricEnabled(): Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.BIOMETRIC_ENABLED] ?: false
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.BIOMETRIC_ENABLED] = enabled
        }
    }

    override fun isBalanceVisible(): Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.BALANCE_VISIBLE] ?: true
    }

    override suspend fun setBalanceVisible(visible: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.BALANCE_VISIBLE] = visible
        }
    }

    override fun isNotificationsEnabled(): Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    override fun getLanguage(): Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.LANGUAGE] ?: "en"
    }

    override suspend fun setLanguage(language: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language
        }
    }

    override fun getBudgetThreshold(): Flow<Float> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.BUDGET_THRESHOLD] ?: 0.8f
    }

    override suspend fun setBudgetThreshold(threshold: Float) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.BUDGET_THRESHOLD] = threshold
        }
    }

    override fun isSensitiveInfoMasked(): Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.SENSITIVE_INFO_MASKED] ?: false
    }

    override suspend fun setSensitiveInfoMasked(masked: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SENSITIVE_INFO_MASKED] = masked
        }
    }

    override fun getPrimaryColor(): Flow<Long> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.PRIMARY_COLOR] ?: 0xFF2E7D32 // Default Green
    }

    override suspend fun setPrimaryColor(color: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.PRIMARY_COLOR] = color
        }
    }
}
