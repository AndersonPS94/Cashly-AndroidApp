package com.andersonps.cashly.presentation.screens.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.domain.model.supportedCurrencies
import com.andersonps.cashly.domain.usecase.*
import com.andersonps.cashly.presentation.util.ReminderWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val selectedCurrencyCode: String = "BRL",
    val selectedThemeMode: String = "SYSTEM",
    val selectedPrimaryColor: Long = 0xFF2E7D32,
    val isBiometricEnabled: Boolean = false,
    val isBalanceVisible: Boolean = true,
    val isNotificationsEnabled: Boolean = true,
    val budgetThreshold: Float = 0.8f,
    val isSensitiveInfoMasked: Boolean = false,
    val isLoading: Boolean = false,
    val currencies: List<Currency> = supportedCurrencies
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val setCurrencyCodeUseCase: SetCurrencyCodeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val setPrimaryColorUseCase: SetPrimaryColorUseCase,
    private val setBiometricEnabledUseCase: SetBiometricEnabledUseCase,
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
    private val setNotificationsEnabledUseCase: SetNotificationsEnabledUseCase,
    private val setBudgetThresholdUseCase: SetBudgetThresholdUseCase,
    private val setSensitiveInfoMaskedUseCase: SetSensitiveInfoMaskedUseCase,
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onCurrencySelected(code: String) {
        _uiState.update { it.copy(selectedCurrencyCode = code) }
    }

    fun onThemeSelected(mode: String) {
        _uiState.update { it.copy(selectedThemeMode = mode) }
    }

    fun onPrimaryColorSelected(color: Long) {
        _uiState.update { it.copy(selectedPrimaryColor = color) }
    }

    fun onBiometricToggled(enabled: Boolean) {
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun onBalanceVisibilityToggled(visible: Boolean) {
        _uiState.update { it.copy(isBalanceVisible = visible) }
    }

    fun onNotificationsToggled(enabled: Boolean) {
        _uiState.update { it.copy(isNotificationsEnabled = enabled) }
    }

    fun onBudgetThresholdChanged(threshold: Float) {
        _uiState.update { it.copy(budgetThreshold = threshold) }
    }

    fun onSensitiveInfoMaskedToggled(masked: Boolean) {
        _uiState.update { it.copy(isSensitiveInfoMasked = masked) }
    }

    fun onFinishOnboarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val state = _uiState.value
                setCurrencyCodeUseCase(state.selectedCurrencyCode)
                setThemeModeUseCase(state.selectedThemeMode)
                setPrimaryColorUseCase(state.selectedPrimaryColor)
                setBiometricEnabledUseCase(state.isBiometricEnabled)
                setBalanceVisibilityUseCase(state.isBalanceVisible)
                setNotificationsEnabledUseCase(state.isNotificationsEnabled)
                setBudgetThresholdUseCase(state.budgetThreshold)
                setSensitiveInfoMaskedUseCase(state.isSensitiveInfoMasked)
                setOnboardingCompletedUseCase(true)
                
                if (state.isNotificationsEnabled) {
                    ReminderWorker.scheduleAll(context)
                }
                onSuccess()
            } catch (e: Exception) {
                // In a real app, we might want to show an error message
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
