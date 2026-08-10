package com.andersonps.cashly.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.DashboardData
import com.andersonps.cashly.domain.model.ExchangeRate
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.usecase.AddCategoryUseCase
import com.andersonps.cashly.domain.usecase.DeleteTransactionUseCase
import com.andersonps.cashly.domain.usecase.GetBalanceVisibilityUseCase
import com.andersonps.cashly.domain.usecase.GetCurrencyCodeUseCase
import com.andersonps.cashly.domain.usecase.GetDashboardDataUseCase
import com.andersonps.cashly.domain.usecase.GetExchangeRatesUseCase
import com.andersonps.cashly.domain.usecase.SetBalanceVisibilityUseCase
import com.andersonps.cashly.domain.util.Resource
import com.andersonps.cashly.core.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

sealed interface DashboardUiState {
    object Loading : DashboardUiState
    data class Success(
        val data: DashboardData,
        val exchangeRates: List<ExchangeRate> = emptyList(),
        val selectedMonth: YearMonth = YearMonth.now(),
        val isBalanceVisible: Boolean = true
    ) : DashboardUiState
    data class Error(val uiText: UiText) : DashboardUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val getExchangeRatesUseCase: GetExchangeRatesUseCase,
    private val getCurrencyCodeUseCase: GetCurrencyCodeUseCase,
    private val getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase,
    private val setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val addCategoryUseCase: AddCategoryUseCase
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    val selectedMonth = _selectedMonth.asStateFlow()

    val uiState: StateFlow<DashboardUiState> = combine(
        _selectedMonth,
        getCurrencyCodeUseCase(),
        getBalanceVisibilityUseCase()
    ) { month, currencyCode, isBalanceVisible ->
        Triple(month, currencyCode, isBalanceVisible)
    }.flatMapLatest { (month, currencyCode, isBalanceVisible) ->
        combine(
            getDashboardDataUseCase(month),
            getExchangeRatesUseCase(currencyCode)
        ) { dashboardRes, exchangeRatesRes ->
            when {
                dashboardRes is Resource.Error -> {
                    DashboardUiState.Error(dashboardRes.message ?: UiText.StringResource(R.string.unknown_error))
                }
                dashboardRes is Resource.Loading || (dashboardRes.data == null) -> {
                    DashboardUiState.Loading
                }
                else -> {
                    DashboardUiState.Success(
                        data = dashboardRes.data!!,
                        exchangeRates = exchangeRatesRes.data ?: emptyList(),
                        selectedMonth = month,
                        isBalanceVisible = isBalanceVisible
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState.Loading
    )

    fun onPreviousMonth() {
        _selectedMonth.update { it.minusMonths(1) }
    }

    fun onNextMonth() {
        _selectedMonth.update { it.plusMonths(1) }
    }

    fun onDeleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }

    fun onToggleBalanceVisibility() {
        viewModelScope.launch {
            val currentState = uiState.value
            if (currentState is DashboardUiState.Success) {
                setBalanceVisibilityUseCase(!currentState.isBalanceVisible)
            }
        }
    }

    fun updateBudget(category: Category, newBudget: Double?) {
        viewModelScope.launch {
            addCategoryUseCase(category.copy(monthlyBudget = newBudget))
        }
    }
}
