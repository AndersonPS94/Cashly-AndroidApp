package com.andersonps.cashly.presentation.screens.categories

import app.cash.turbine.test
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.usecase.AddCategoryUseCase
import com.andersonps.cashly.domain.usecase.DeleteCategoryUseCase
import com.andersonps.cashly.domain.usecase.GetCategoriesUseCase
import com.andersonps.cashly.domain.usecase.UpdateCategoryUseCase
import com.andersonps.cashly.domain.util.Resource
import com.andersonps.cashly.util.MainDispatcherRule
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CategoriesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: CategoriesViewModel
    private val getCategoriesUseCase: GetCategoriesUseCase = mockk()
    private val addCategoryUseCase: AddCategoryUseCase = mockk()
    private val updateCategoryUseCase: UpdateCategoryUseCase = mockk()
    private val deleteCategoryUseCase: DeleteCategoryUseCase = mockk()

    private val categoriesFlow = MutableStateFlow<Resource<List<Category>>>(Resource.Loading())

    @Before
    fun setUp() {
        every { getCategoriesUseCase() } returns categoriesFlow
        viewModel = CategoriesViewModel(
            getCategoriesUseCase,
            addCategoryUseCase,
            updateCategoryUseCase,
            deleteCategoryUseCase
        )
    }

    @Test
    fun `initial state should reflect loading from use case`() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.isLoading).isTrue()
        }
    }

    @Test
    fun `when categories are loaded, uiState should be success`() = runTest {
        val categories = listOf(
            Category(id = 1, name = "Food", icon = "food", color = 0xFF0000, type = TransactionType.EXPENSE)
        )
        
        viewModel.uiState.test {
            // Initial loading
            assertThat(awaitItem().isLoading).isTrue()
            
            // Emit success
            categoriesFlow.value = Resource.Success(categories)
            
            val state = awaitItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.categories).isEqualTo(categories)
        }
    }

    @Test
    fun `when filtering by type, uiState should only show categories of that type`() = runTest {
        val expenseCat = Category(id = 1, name = "Food", icon = "food", color = 0xFF0000, type = TransactionType.EXPENSE)
        val incomeCat = Category(id = 2, name = "Salary", icon = "money", color = 0x00FF00, type = TransactionType.INCOME)
        val categories = listOf(expenseCat, incomeCat)
        
        categoriesFlow.value = Resource.Success(categories)
        
        viewModel.uiState.test {
            // Skip initial loading and first success (EXPENSE is default)
            skipItems(1) 
            val state = awaitItem()
            assertThat(state.categories).containsExactly(expenseCat)
            
            // Switch to INCOME
            viewModel.onTypeSelected(TransactionType.INCOME)
            
            val newState = awaitItem()
            assertThat(newState.categories).containsExactly(incomeCat)
            assertThat(newState.selectedType).isEqualTo(TransactionType.INCOME)
        }
    }

    @Test
    fun `when addCategory fails, error should be set in uiState`() = runTest {
        coEvery { addCategoryUseCase(any()) } returns Resource.Error(mockk(relaxed = true))
        
        viewModel.uiState.test {
            skipItems(1) // Loading
            
            viewModel.addCategory("Test", "icon", 0L, TransactionType.EXPENSE)
            
            val state = awaitItem()
            assertThat(state.error).isNotNull()
        }
    }
}
