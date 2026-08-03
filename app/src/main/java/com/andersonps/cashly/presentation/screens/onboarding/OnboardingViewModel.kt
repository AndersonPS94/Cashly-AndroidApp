package com.andersonps.cashly.presentation.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.domain.model.supportedCurrencies
import com.andersonps.cashly.domain.usecase.SetCurrencyCodeUseCase
import com.andersonps.cashly.domain.usecase.SetOnboardingCompletedUseCase
import com.andersonps.cashly.domain.usecase.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val selectedCurrencyCode: String = "BRL",
    val selectedThemeMode: String = "SYSTEM",
    val currencies: List<Currency> = supportedCurrencies
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val setCurrencyCodeUseCase: SetCurrencyCodeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onCurrencySelected(code: String) {
        _uiState.update { it.copy(selectedCurrencyCode = code) }
    }

    fun onThemeSelected(mode: String) {
        _uiState.update { it.copy(selectedThemeMode = mode) }
    }

    fun onFinishOnboarding() {
        viewModelScope.launch {
            setCurrencyCodeUseCase(_uiState.value.selectedCurrencyCode)
            setThemeModeUseCase(_uiState.value.selectedThemeMode)
            setOnboardingCompletedUseCase(true)
        }
    }
}
