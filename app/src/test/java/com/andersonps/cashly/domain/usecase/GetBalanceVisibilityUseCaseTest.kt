package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class GetBalanceVisibilityUseCaseTest {

    private lateinit var repository: UserPreferencesRepository
    private lateinit var getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase

    @Before
    fun setUp() {
        repository = mockk()
        getBalanceVisibilityUseCase = GetBalanceVisibilityUseCase(repository)
    }

    @Test
    fun `invoke should return balance visibility from repository`() = runBlocking {
        // Given
        val isVisible = true
        every { repository.isBalanceVisible() } returns flowOf(isVisible)

        // When
        val result = getBalanceVisibilityUseCase().first()

        // Then
        assertThat(result).isEqualTo(isVisible)
    }
}
