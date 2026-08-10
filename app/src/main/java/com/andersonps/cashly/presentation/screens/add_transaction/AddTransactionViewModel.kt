package com.andersonps.cashly.presentation.screens.add_transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.RecurrenceInterval
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.usecase.*
import com.andersonps.cashly.presentation.util.ReminderWorker
import com.andersonps.cashly.domain.util.Resource
import com.andersonps.cashly.core.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class AddTransactionUiState(
    val id: Int? = null,
    val title: String = "",
    val amount: String = "",
    val note: String = "",
    val date: LocalDateTime = LocalDateTime.now(),
    val type: TransactionType = TransactionType.EXPENSE,
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val attachmentPath: String? = null,
    val isRecurring: Boolean = false,
    val recurrenceInterval: RecurrenceInterval = RecurrenceInterval.NONE,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val amountError: Int? = null,
    val titleError: Int? = null,
    val error: UiText? = null
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val addTransactionUseCase: AddTransactionUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getTransactionByIdUseCase: GetTransactionByIdUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val isNotificationsEnabledUseCase: IsNotificationsEnabledUseCase,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    private var allCategories: List<Category> = emptyList()
    private val transactionId: Int = savedStateHandle.get<Int>("id") ?: -1
    private val initialType: String? = savedStateHandle.get<String>("type")

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                // Apply initial type if provided (e.g. from deep link)
                initialType?.let { typeStr ->
                    try {
                        val type = TransactionType.valueOf(typeStr.uppercase())
                        _uiState.update { it.copy(type = type) }
                    } catch (e: Exception) {}
                }

                // Load categories first
                getCategoriesUseCase().collect { resource ->
                    if (resource is Resource.Success) {
                        allCategories = resource.data ?: emptyList()
                        
                        // If editing, load transaction
                        if (transactionId != -1) {
                            val txResource = getTransactionByIdUseCase(transactionId)
                            if (txResource is Resource.Success) {
                                val tx = txResource.data
                                tx?.let { 
                                    _uiState.update { it.copy(
                                        id = tx.id,
                                        title = tx.title,
                                        amount = tx.amount.toString(),
                                        note = tx.note,
                                        date = tx.date,
                                        type = tx.type,
                                        attachmentPath = tx.attachmentPath,
                                        isRecurring = tx.isRecurring,
                                        recurrenceInterval = tx.recurrenceInterval
                                    ) }
                                }
                            }
                        }
                        updateFilteredCategories()
                    } else if (resource is Resource.Error) {
                        _uiState.update { it.copy(error = resource.message ?: UiText.StringResource(R.string.unknown_error)) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = UiText.StringResource(R.string.unknown_error)) }
            }
        }
    }

    private fun updateFilteredCategories() {
        val filtered = allCategories.filter { it.type == _uiState.value.type }
        _uiState.update { it.copy(
            categories = filtered,
            selectedCategory = filtered.find { cat -> cat.id == it.selectedCategory?.id } 
                ?: filtered.find { cat -> 
                    // Try to match by loaded transaction categoryId
                    if (transactionId != -1) {
                        // This part is tricky because I need the tx.categoryId which I don't have here easily unless I store it in state
                        false 
                    } else false
                }
                ?: filtered.firstOrNull()
        ) }
        
        // Refinement: if editing, set the correct category
        if (transactionId != -1) {
            viewModelScope.launch {
                val txResource = getTransactionByIdUseCase(transactionId)
                if (txResource is Resource.Success) {
                    val tx = txResource.data
                    tx?.let { 
                        val cat = allCategories.find { it.id == tx.categoryId }
                        if (cat != null) {
                            _uiState.update { it.copy(selectedCategory = cat) }
                        }
                    }
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = null) }
    }

    fun onAmountChange(amount: String) {
        if (amount.all { it.isDigit() || it == '.' }) {
            _uiState.update { it.copy(amount = amount, amountError = null) }
        }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onDateChange(date: LocalDateTime) {
        // Adjust the time to be the current time when changing the date
        val now = LocalDateTime.now()
        val adjustedDate = date.withHour(now.hour)
            .withMinute(now.minute)
            .withSecond(now.second)
            .withNano(now.nano)
        _uiState.update { it.copy(date = adjustedDate) }
    }

    fun onAttachmentChange(path: String?) {
        _uiState.update { it.copy(attachmentPath = path) }
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.update { it.copy(type = type) }
        updateFilteredCategories()
    }

    fun onCategorySelected(category: Category) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onRecurrenceChange(isRecurring: Boolean) {
        _uiState.update { it.copy(
            isRecurring = isRecurring,
            recurrenceInterval = if (isRecurring) RecurrenceInterval.MONTHLY else RecurrenceInterval.NONE
        ) }
    }

    fun onIntervalChange(interval: RecurrenceInterval) {
        _uiState.update { it.copy(recurrenceInterval = interval) }
    }

    private fun calculateNextOccurrence(current: LocalDateTime, interval: RecurrenceInterval): LocalDateTime {
        return when (interval) {
            RecurrenceInterval.DAILY -> current.plusDays(1)
            RecurrenceInterval.WEEKLY -> current.plusWeeks(1)
            RecurrenceInterval.MONTHLY -> current.plusMonths(1)
            RecurrenceInterval.YEARLY -> current.plusYears(1)
            RecurrenceInterval.NONE -> current
        }
    }

    fun saveTransaction() {
        val state = _uiState.value
        val amountValue = state.amount.toDoubleOrNull()
        
        var hasError = false
        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = R.string.error_title_required) }
            hasError = true
        }
        if (amountValue == null || amountValue <= 0) {
            _uiState.update { it.copy(amountError = R.string.error_invalid_amount) }
            hasError = true
        }

        if (hasError) return

        val categoryId = state.selectedCategory?.id ?: 0

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isSaving = true) }
                val transaction = Transaction(
                    id = state.id ?: 0,
                    title = state.title,
                    amount = amountValue!!,
                    date = state.date,
                    type = state.type,
                    categoryId = categoryId,
                    note = state.note,
                    attachmentPath = state.attachmentPath,
                    isRecurring = state.isRecurring,
                    recurrenceInterval = state.recurrenceInterval,
                    nextOccurrence = if (state.isRecurring) calculateNextOccurrence(state.date, state.recurrenceInterval) else null
                )
                
                if (state.id == null) {
                    addTransactionUseCase(transaction)
                } else {
                    updateTransactionUseCase(transaction)
                }

                // Ensure reminders are scheduled if enabled
                if (isNotificationsEnabledUseCase().first()) {
                    ReminderWorker.scheduleAll(context)
                }

                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = UiText.StringResource(R.string.unknown_error)) }
            }
        }
    }
}
