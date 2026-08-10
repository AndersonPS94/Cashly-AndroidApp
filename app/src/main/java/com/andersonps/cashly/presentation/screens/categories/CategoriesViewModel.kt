package com.andersonps.cashly.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.usecase.AddCategoryUseCase
import com.andersonps.cashly.domain.usecase.GetCategoriesUseCase
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.core.util.UiText
import com.andersonps.cashly.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.andersonps.cashly.domain.usecase.UpdateCategoryUseCase
import com.andersonps.cashly.domain.usecase.DeleteCategoryUseCase
import com.andersonps.cashly.domain.util.Resource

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
    private val _error = MutableStateFlow<UiText?>(null)

    val uiState: StateFlow<CategoriesUiState> = combine(
        getCategoriesUseCase(),
        _selectedType,
        _error
    ) { resource, type, actionError ->
        when (resource) {
            is Resource.Success -> {
                CategoriesUiState(
                    categories = resource.data?.filter { it.type == type } ?: emptyList(),
                    selectedType = type,
                    isLoading = false,
                    error = actionError
                )
            }
            is Resource.Error -> {
                CategoriesUiState(
                    error = actionError ?: resource.message ?: UiText.StringResource(R.string.unknown_error),
                    isLoading = false,
                    selectedType = type
                )
            }
            is Resource.Loading -> {
                CategoriesUiState(
                    isLoading = true,
                    selectedType = type,
                    error = actionError
                )
            }
        }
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
            val result = addCategoryUseCase(
                Category(
                    name = name,
                    icon = icon,
                    color = color,
                    type = type,
                    monthlyBudget = budget,
                    subcategory = subcategory
                )
            )
            if (result is Resource.Error) {
                _error.value = result.message
            }
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            val result = updateCategoryUseCase(category)
            if (result is Resource.Error) {
                _error.value = result.message
            }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            val result = deleteCategoryUseCase(category)
            if (result is Resource.Error) {
                _error.value = result.message
            }
        }
    }

    fun updateBudget(category: Category, newBudget: Double?) {
        viewModelScope.launch {
            val result = updateCategoryUseCase(category.copy(monthlyBudget = newBudget))
            if (result is Resource.Error) {
                _error.value = result.message
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
