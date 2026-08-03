package com.andersonps.cashly.presentation.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.domain.model.supportedCurrencies
import com.andersonps.cashly.domain.usecase.*
import com.andersonps.cashly.presentation.util.ReminderWorker
import com.andersonps.cashly.presentation.util.UiText
import com.andersonps.cashly.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val selectedCurrencyCode: String = "BRL",
    val selectedThemeMode: String = "SYSTEM",
    val isBiometricEnabled: Boolean = false,
    val isBalanceVisible: Boolean = true,
    val isNotificationsEnabled: Boolean = true,
    val budgetThreshold: Float = 0.8f,
    val isSensitiveInfoMasked: Boolean = false,
    val currencies: List<Currency> = supportedCurrencies,
    val error: UiText? = null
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
            getBudgetThresholdUseCase(),
            isSensitiveInfoMaskedUseCase()
        ) { notifications, threshold, masked ->
            listOf(notifications, threshold, masked)
        }
    ) { firstList, secondList ->
        SettingsUiState(
            selectedCurrencyCode = firstList[0] as String,
            selectedThemeMode = firstList[1] as String,
            isBiometricEnabled = firstList[2] as Boolean,
            isBalanceVisible = firstList[3] as Boolean,
            isNotificationsEnabled = secondList[0] as Boolean,
            budgetThreshold = secondList[1] as Float,
            isSensitiveInfoMasked = secondList[2] as Boolean,
            error = null
        )
    }.catch {
        emit(SettingsUiState(error = UiText.StringResource(R.string.unknown_error)))
    }.stateIn(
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
            try {
                clearAllDataUseCase()
            } catch (e: Exception) {
                // We could add an error event here
            }
        }
    }

    suspend fun exportData(): String {
        return try {
            exportDataUseCase()
        } catch (e: Exception) {
            ""
        }
    }
}
