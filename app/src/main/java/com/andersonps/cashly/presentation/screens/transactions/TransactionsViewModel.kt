package com.andersonps.cashly.presentation.screens.transactions

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.usecase.DeleteTransactionUseCase
import com.andersonps.cashly.domain.usecase.GetCategoriesUseCase
import com.andersonps.cashly.domain.usecase.GetTransactionsUseCase
import com.andersonps.cashly.domain.util.Resource
import com.andersonps.cashly.core.util.UiText
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.util.PdfGenerator
import com.andersonps.cashly.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

sealed class TransactionsEvent {
    data class ShareReport(val file: File) : TransactionsEvent()
    data class ShowError(val uiText: UiText) : TransactionsEvent()
}

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val selectedYear: Int? = null,
    val selectedMonth: Int? = null,
    val selectedDay: Int? = null,
    val selectedCategoryId: Int? = null,
    val selectedType: TransactionType? = null,
    val searchQuery: String = "",
    val error: UiText? = null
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
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _selectedYear = MutableStateFlow<Int?>(null)
    private val _selectedMonth = MutableStateFlow<Int?>(null)
    private val _selectedDay = MutableStateFlow<Int?>(null)
    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    private val _selectedType = MutableStateFlow<TransactionType?>(null)
    private val _searchQuery = MutableStateFlow("")

    private val _events = MutableSharedFlow<TransactionsEvent>()
    val events = _events.asSharedFlow()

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
    ) { transactionsRes, categoriesRes, filters ->
        when {
            transactionsRes is Resource.Error -> {
                TransactionsUiState(
                    error = transactionsRes.message ?: UiText.StringResource(R.string.unknown_error),
                    isLoading = false
                )
            }
            categoriesRes is Resource.Error -> {
                TransactionsUiState(
                    error = categoriesRes.message ?: UiText.StringResource(R.string.unknown_error),
                    isLoading = false
                )
            }
            transactionsRes is Resource.Loading || categoriesRes is Resource.Loading || 
            transactionsRes.data == null || categoriesRes.data == null -> {
                TransactionsUiState(isLoading = true)
            }
            else -> {
                val transactions = transactionsRes.data!!
                val categories = categoriesRes.data!!
                
                val filtered = transactions.filter { tx ->
                    val matchesYear = filters.year == null || tx.date.year == filters.year
                    val matchesMonth = filters.month == null || tx.date.monthValue == filters.month
                    val matchesDay = filters.day == null || tx.date.dayOfMonth == filters.day
                    val matchesCategory = filters.categoryId == null || tx.categoryId == filters.categoryId
                    val matchesType = filters.type == null || tx.type == filters.type
                    
                    val category = categories.find { it.id == tx.categoryId }
                    val localizedCatName = category?.let { getLocalizedCategoryName(context, it.name, it.icon, it.isDefault) }
                    
                    val matchesQuery = filters.query.isEmpty() || 
                        tx.title.contains(filters.query, ignoreCase = true) ||
                        localizedCatName?.contains(filters.query, ignoreCase = true) == true
                    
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
                    searchQuery = filters.query,
                    error = null
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionsUiState(isLoading = true)
    )

    fun onYearSelected(year: Int?) {
        _selectedYear.value = year
        validateDay()
    }

    fun onMonthSelected(month: Int?) {
        _selectedMonth.value = month
        validateDay()
    }

    private fun validateDay() {
        val day = _selectedDay.value ?: return
        val month = _selectedMonth.value ?: return
        val year = _selectedYear.value ?: LocalDate.now().year
        
        val maxDays = try {
            YearMonth.of(year, month).lengthOfMonth()
        } catch (e: Exception) {
            31
        }
        
        if (day > maxDays) {
            _selectedDay.value = maxDays
        }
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
            val result = deleteTransactionUseCase(transaction)
            if (result is Resource.Error) {
                _events.emit(TransactionsEvent.ShowError(result.message ?: UiText.StringResource(R.string.unknown_error)))
            }
        }
    }

    fun onGenerateReport(context: Context) {
        val state = uiState.value
        val month = state.selectedMonth ?: return
        val year = state.selectedYear ?: return

        viewModelScope.launch {
            try {
                val pdfGenerator = PdfGenerator(context)
                val file = pdfGenerator.generateMonthlyReport(
                    transactions = state.transactions,
                    categories = state.categories,
                    month = month,
                    year = year
                )

                if (file != null) {
                    _events.emit(TransactionsEvent.ShareReport(file))
                } else {
                    _events.emit(TransactionsEvent.ShowError(UiText.StringResource(R.string.unknown_error)))
                }
            } catch (e: Exception) {
                _events.emit(TransactionsEvent.ShowError(UiText.DynamicString(e.message ?: "Failed to generate report")))
            }
        }
    }
}
