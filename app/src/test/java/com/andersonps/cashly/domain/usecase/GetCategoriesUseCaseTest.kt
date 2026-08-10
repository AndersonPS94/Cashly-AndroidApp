package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.util.Resource
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class GetCategoriesUseCaseTest {

    private lateinit var getCategoriesUseCase: GetCategoriesUseCase
    private val repository: CashlyRepository = mockk()

    @Before
    fun setUp() {
        getCategoriesUseCase = GetCategoriesUseCase(repository)
    }

    @Test
    fun `invoke should return categories from repository`() = runTest {
        // Given
        val categories = listOf(
            Category(id = 1, name = "Food", icon = "food", color = 0xFF0000, type = TransactionType.EXPENSE),
            Category(id = 2, name = "Salary", icon = "money", color = 0x00FF00, type = TransactionType.INCOME)
        )
        every { repository.getCategories() } returns flowOf(Resource.Success(categories))

        // When
        val result = getCategoriesUseCase()

        // Then
        result.collect { resource ->
            if (resource is Resource.Success) {
                assertThat(resource.data).isEqualTo(categories)
            }
        }
    }

    @Test
    fun `invoke should return error when repository fails`() = runTest {
        // Given
        every { repository.getCategories() } returns flowOf(Resource.Error(mockk()))

        // When
        val result = getCategoriesUseCase()

        // Then
        result.collect { resource ->
            assertThat(resource).isInstanceOf(Resource.Error::class.java)
        }
    }
}
