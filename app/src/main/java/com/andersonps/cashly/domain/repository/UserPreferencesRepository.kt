package com.andersonps.cashly.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun getCurrencyCode(): Flow<String>
    suspend fun setCurrencyCode(code: String)
    fun getThemeMode(): Flow<String>
    suspend fun setThemeMode(mode: String)
    fun isOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)
    fun isBiometricEnabled(): Flow<Boolean>
    suspend fun setBiometricEnabled(enabled: Boolean)
    fun isBalanceVisible(): Flow<Boolean>
    suspend fun setBalanceVisible(visible: Boolean)
    fun isNotificationsEnabled(): Flow<Boolean>
    suspend fun setNotificationsEnabled(enabled: Boolean)
    fun getLanguage(): Flow<String>
    suspend fun setLanguage(language: String)
    fun getBudgetThreshold(): Flow<Float>
    suspend fun setBudgetThreshold(threshold: Float)
    fun isSensitiveInfoMasked(): Flow<Boolean>
    suspend fun setSensitiveInfoMasked(masked: Boolean)
    fun getPrimaryColor(): Flow<Long>
    suspend fun setPrimaryColor(color: Long)
}
