package com.andersonps.cashly.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.usecase.AddCategoryUseCase
import com.andersonps.cashly.domain.usecase.GetCategoriesUseCase
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.util.UiText
import com.andersonps.cashly.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.andersonps.cashly.domain.usecase.UpdateCategoryUseCase
import com.andersonps.cashly.domain.usecase.DeleteCategoryUseCase

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val isLoading: Boolean = false,
    val error: UiText? = null
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addCategoryUseCase: AddCategoryUseCase,
    private val updateCategoryUseCase: UpdateCategoryUseCase,
    private val deleteCategoryUseCase: DeleteCategoryUseCase
) : ViewModel() {

    private val _selectedType = MutableStateFlow(TransactionType.EXPENSE)

    val uiState: StateFlow<CategoriesUiState> = combine(
        getCategoriesUseCase(),
        _selectedType
    ) { categories, type ->
        CategoriesUiState(
            categories = categories.filter { it.type == type },
            selectedType = type,
            isLoading = false,
            error = null
        )
    }.catch {
        emit(CategoriesUiState(error = UiText.StringResource(R.string.unknown_error)))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CategoriesUiState(isLoading = true)
    )

    fun onTypeSelected(type: TransactionType) {
        _selectedType.value = type
    }

    fun addCategory(name: String, icon: String, color: Long, type: TransactionType, budget: Double? = null, subcategory: String? = null) {
        viewModelScope.launch {
            try {
                addCategoryUseCase(
                    Category(
                        name = name,
                        icon = icon,
                        color = color,
                        type = type,
                        monthlyBudget = budget,
                        subcategory = subcategory
                    )
                )
            } catch (e: Exception) {
                // Error handling
            }
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            try {
                updateCategoryUseCase(category)
            } catch (e: Exception) {
                // Error handling
            }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            try {
                deleteCategoryUseCase(category)
            } catch (e: Exception) {
                // Error handling
            }
        }
    }

    fun updateBudget(category: Category, newBudget: Double?) {
        viewModelScope.launch {
            try {
                updateCategoryUseCase(category.copy(monthlyBudget = newBudget))
            } catch (e: Exception) {
                // Error handling
            }
        }
    }
}
