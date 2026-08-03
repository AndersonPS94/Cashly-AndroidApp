package com.andersonps.cashly.presentation.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.usecase.DeleteTransactionUseCase
import com.andersonps.cashly.domain.usecase.GetCategoriesUseCase
import com.andersonps.cashly.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val selectedYear: Int? = null,
    val selectedMonth: Int? = null,
    val selectedDay: Int? = null,
    val selectedCategoryId: Int? = null,
    val selectedType: TransactionType? = null,
    val searchQuery: String = ""
)

data class FilterParams(
    val year: Int?,
    val month: Int?,
    val day: Int?,
    val categoryId: Int?,
    val type: TransactionType?,
    val query: String
)

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    private val _selectedYear = MutableStateFlow<Int?>(null)
    private val _selectedMonth = MutableStateFlow<Int?>(null)
    private val _selectedDay = MutableStateFlow<Int?>(null)
    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    private val _selectedType = MutableStateFlow<TransactionType?>(null)
    private val _searchQuery = MutableStateFlow("")

    private val dateFilters = combine(_selectedYear, _selectedMonth, _selectedDay) { y, m, d ->
        Triple(y, m, d)
    }

    private val otherFilters = combine(_selectedCategoryId, _selectedType, _searchQuery) { c, t, q ->
        Triple(c, t, q)
    }

    private val filterParams = combine(dateFilters, otherFilters) { date, other ->
        FilterParams(date.first, date.second, date.third, other.first, other.second, other.third)
    }

    val uiState: StateFlow<TransactionsUiState> = combine(
        getTransactionsUseCase(),
        getCategoriesUseCase(),
        filterParams
    ) { transactions, categories, filters ->
        val filtered = transactions.filter { tx ->
            val matchesYear = filters.year == null || tx.date.year == filters.year
            val matchesMonth = filters.month == null || tx.date.monthValue == filters.month
            val matchesDay = filters.day == null || tx.date.dayOfMonth == filters.day
            val matchesCategory = filters.categoryId == null || tx.categoryId == filters.categoryId
            val matchesType = filters.type == null || tx.type == filters.type
            val matchesQuery = filters.query.isEmpty() || 
                tx.title.contains(filters.query, ignoreCase = true) ||
                categories.find { it.id == tx.categoryId }?.name?.contains(filters.query, ignoreCase = true) == true
            
            matchesYear && matchesMonth && matchesDay && matchesCategory && matchesType && matchesQuery
        }
        TransactionsUiState(
            transactions = filtered,
            categories = categories,
            isLoading = false,
            selectedYear = filters.year,
            selectedMonth = filters.month,
            selectedDay = filters.day,
            selectedCategoryId = filters.categoryId,
            selectedType = filters.type,
            searchQuery = filters.query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionsUiState(isLoading = true)
    )

    fun onYearSelected(year: Int?) {
        _selectedYear.value = year
    }

    fun onMonthSelected(month: Int?) {
        _selectedMonth.value = month
    }

    fun onDaySelected(day: Int?) {
        _selectedDay.value = day
    }

    fun onCategorySelected(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun onTypeSelected(type: TransactionType?) {
        _selectedType.value = type
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onDeleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}
