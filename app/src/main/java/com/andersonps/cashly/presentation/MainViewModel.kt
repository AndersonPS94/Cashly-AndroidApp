package com.andersonps.cashly.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.usecase.GetCurrencyCodeUseCase
import com.andersonps.cashly.domain.usecase.GetPrimaryColorUseCase
import com.andersonps.cashly.domain.usecase.GetThemeModeUseCase
import com.andersonps.cashly.domain.usecase.IsBiometricEnabledUseCase
import com.andersonps.cashly.domain.usecase.IsNotificationsEnabledUseCase
import com.andersonps.cashly.domain.usecase.IsOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    getCurrencyCodeUseCase: GetCurrencyCodeUseCase,
    getThemeModeUseCase: GetThemeModeUseCase,
    getPrimaryColorUseCase: GetPrimaryColorUseCase,
    isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    isBiometricEnabledUseCase: IsBiometricEnabledUseCase,
    isNotificationsEnabledUseCase: IsNotificationsEnabledUseCase
) : ViewModel() {
    val currencyCode: StateFlow<String> = getCurrencyCodeUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "BRL"
        )

    val themeMode: StateFlow<String> = getThemeModeUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "SYSTEM"
        )

    val primaryColor: StateFlow<Long> = getPrimaryColorUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0xFF2E7D32
        )

    val isOnboardingCompleted: StateFlow<Boolean?> = isOnboardingCompletedUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val isBiometricEnabled: StateFlow<Boolean> = isBiometricEnabledUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val isNotificationsEnabled: StateFlow<Boolean> = isNotificationsEnabledUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )
}
