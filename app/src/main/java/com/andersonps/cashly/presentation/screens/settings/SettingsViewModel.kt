package com.andersonps.cashly.presentation.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.domain.model.supportedCurrencies
import com.andersonps.cashly.domain.usecase.*
import com.andersonps.cashly.presentation.util.ReminderWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val selectedCurrencyCode: String = "BRL",
    val selectedThemeMode: String = "SYSTEM",
    val isBiometricEnabled: Boolean = false,
    val isBalanceVisible: Boolean = true,
    val isNotificationsEnabled: Boolean = true,
    val selectedLanguage: String = "en",
    val budgetThreshold: Float = 0.8f,
    val isSensitiveInfoMasked: Boolean = false,
    val currencies: List<Currency> = supportedCurrencies
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getCurrencyCodeUseCase: GetCurrencyCodeUseCase,
    private val setCurrencyCodeUseCase: SetCurrencyCodeUseCase,
    private val getThemeModeUseCase: GetThemeModeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val isBiometricEnabledUseCase: IsBiometricEnabledUseCase,
    private val setBiometricEnabledUseCase: SetBiometricEnabledUseCase,
    private val getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase,
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
    private val isNotificationsEnabledUseCase: IsNotificationsEnabledUseCase,
    private val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase,
    private val getLanguageUseCase: GetLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase,
    private val getBudgetThresholdUseCase: GetBudgetThresholdUseCase,
    private val setBudgetThresholdUseCase: SetBudgetThresholdUseCase,
    private val isSensitiveInfoMaskedUseCase: IsSensitiveInfoMaskedUseCase,
    private val setSensitiveInfoMaskedUseCase: SetSensitiveInfoMaskedUseCase,
    private val clearAllDataUseCase: ClearAllDataUseCase,
    private val exportDataUseCase: ExportDataUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
            getCurrencyCodeUseCase(),
            getThemeModeUseCase(),
            isBiometricEnabledUseCase(),
            getBalanceVisibilityUseCase()
        ) { currency, theme, biometric, balanceVisible ->
            listOf(currency, theme, biometric, balanceVisible)
        },
        combine(
            isNotificationsEnabledUseCase(),
            getLanguageUseCase(),
            getBudgetThresholdUseCase(),
            isSensitiveInfoMaskedUseCase()
        ) { notifications, language, threshold, masked ->
            listOf(notifications, language, threshold, masked)
        }
    ) { firstList, secondList ->
        SettingsUiState(
            selectedCurrencyCode = firstList[0] as String,
            selectedThemeMode = firstList[1] as String,
            isBiometricEnabled = firstList[2] as Boolean,
            isBalanceVisible = firstList[3] as Boolean,
            isNotificationsEnabled = secondList[0] as Boolean,
            selectedLanguage = secondList[1] as String,
            budgetThreshold = secondList[2] as Float,
            isSensitiveInfoMasked = secondList[3] as Boolean
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsUiState()
        )

    fun onCurrencySelected(code: String) {
        viewModelScope.launch {
            setCurrencyCodeUseCase(code)
        }
    }

    fun onThemeSelected(mode: String) {
        viewModelScope.launch {
            setThemeModeUseCase(mode)
        }
    }

    fun onBiometricToggled(enabled: Boolean) {
        viewModelScope.launch {
            setBiometricEnabledUseCase(enabled)
        }
    }

    fun onBalanceVisibilityToggled(visible: Boolean) {
        viewModelScope.launch {
            setBalanceVisibilityUseCase(visible)
        }
    }

    fun onNotificationsToggled(enabled: Boolean) {
        viewModelScope.launch {
            setNotificationsEnabledUseCase(enabled)
            if (enabled) {
                ReminderWorker.scheduleAll(context)
            } else {
                ReminderWorker.cancelAll(context)
            }
        }
    }

    fun onLanguageSelected(language: String) {
        viewModelScope.launch {
            setLanguageUseCase(language)
        }
    }

    fun onBudgetThresholdChanged(threshold: Float) {
        viewModelScope.launch {
            setBudgetThresholdUseCase(threshold)
        }
    }

    fun onSensitiveInfoMaskedToggled(masked: Boolean) {
        viewModelScope.launch {
            setSensitiveInfoMaskedUseCase(masked)
        }
    }

    fun onClearAllData() {
        viewModelScope.launch {
            clearAllDataUseCase()
        }
    }

    suspend fun exportData(): String {
        return exportDataUseCase()
    }
}
