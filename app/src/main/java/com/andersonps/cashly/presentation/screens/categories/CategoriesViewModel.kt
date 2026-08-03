package com.andersonps.cashly.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.usecase.AddCategoryUseCase
import com.andersonps.cashly.domain.usecase.GetCategoriesUseCase
import com.andersonps.cashly.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val isLoading: Boolean = false
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase
) : ViewModel() {

    private val _selectedType = MutableStateFlow(TransactionType.EXPENSE)

    val uiState: StateFlow<CategoriesUiState> = combine(
        getCategoriesUseCase(),
        _selectedType
    ) { categories, type ->
        CategoriesUiState(
            categories = categories.filter { it.type == type },
            selectedType = type,
            isLoading = false
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CategoriesUiState(isLoading = true)
        )

    fun onTypeSelected(type: TransactionType) {
        _selectedType.value = type
    }

    fun addCategory(name: String, icon: String, color: Long, type: TransactionType, budget: Double? = null) {
        viewModelScope.launch {
            addCategoryUseCase(
                Category(
                    name = name,
                    icon = icon,
                    color = color,
                    type = type,
                    monthlyBudget = budget
                )
            )
        }
    }

    fun updateBudget(category: Category, newBudget: Double?) {
        viewModelScope.launch {
            addCategoryUseCase(category.copy(monthlyBudget = newBudget))
        }
    }
}
