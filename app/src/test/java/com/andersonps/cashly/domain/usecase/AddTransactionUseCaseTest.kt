package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

class AddTransactionUseCaseTest {

    private lateinit var repository: CashlyRepository
    private lateinit var addTransactionUseCase: AddTransactionUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        addTransactionUseCase = AddTransactionUseCase(repository)
    }

    @Test
    fun `invoke should call repository addTransaction`() = runBlocking {
        // Given
        val transaction = Transaction(
            id = 1,
            title = "Lunch",
            amount = 25.0,
            date = LocalDateTime.now(),
            type = TransactionType.EXPENSE,
            categoryId = 1
        )

        // When
        addTransactionUseCase(transaction)

        // Then
        coVerify(exactly = 1) { repository.addTransaction(transaction) }
    }
}
