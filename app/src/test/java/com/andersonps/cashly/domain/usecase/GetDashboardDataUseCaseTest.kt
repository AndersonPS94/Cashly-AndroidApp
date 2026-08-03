package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.YearMonth

class GetDashboardDataUseCaseTest {

    private lateinit var repository: CashlyRepository
    private lateinit var getDashboardDataUseCase: GetDashboardDataUseCase

    @Before
    fun setUp() {
        repository = mockk()
        getDashboardDataUseCase = GetDashboardDataUseCase(repository)
    }

    @Test
    fun `invoke should filter transactions by month and calculate dashboard data correctly`() = runBlocking {
        // Given
        val targetMonth = YearMonth.of(2026, 8)
        
        val category1 = Category(id = 1, name = "Food", icon = "", color = 0, monthlyBudget = 500.0)
        val category2 = Category(id = 2, name = "Salary", icon = "", color = 0, type = TransactionType.INCOME)
        val categories = listOf(category1, category2)

        val transactions = listOf(
            // Target month income
            Transaction(1, "Salary", 5000.0, LocalDateTime.of(2026, 8, 1, 10, 0), TransactionType.INCOME, 2),
            // Target month expense
            Transaction(2, "Dinner", 50.0, LocalDateTime.of(2026, 8, 2, 20, 0), TransactionType.EXPENSE, 1),
            Transaction(3, "Groceries", 150.0, LocalDateTime.of(2026, 8, 5, 15, 0), TransactionType.EXPENSE, 1),
            // Different month
            Transaction(4, "Old item", 100.0, LocalDateTime.of(2026, 7, 31, 23, 59), TransactionType.EXPENSE, 1),
            Transaction(5, "Future item", 200.0, LocalDateTime.of(2026, 9, 1, 0, 0), TransactionType.EXPENSE, 1)
        )

        every { repository.getTransactions() } returns flowOf(transactions)
        every { repository.getCategories() } returns flowOf(categories)

        // When
        val dashboardData = getDashboardDataUseCase(targetMonth).first()

        // Then
        // 1. Filtering: only transactions from 2026-08 should be considered
        // Total Income: 5000.0
        // Total Expense: 50.0 + 150.0 = 200.0
        // Balance: 5000.0 - 200.0 = 4800.0
        
        assertThat(dashboardData.totalIncome).isEqualTo(5000.0)
        assertThat(dashboardData.totalExpense).isEqualTo(200.0)
        assertThat(dashboardData.balance).isEqualTo(4800.0)
        
        // Check category spending for Food (ID 1)
        val foodSpending = dashboardData.categorySpending[category1]
        assertThat(foodSpending).isEqualTo(200.0)

        // Check category budgets
        val foodBudget = dashboardData.categoryBudgets.find { it.category.id == 1 }
        assertThat(foodBudget).isNotNull()
        assertThat(foodBudget?.spent).isEqualTo(200.0)
        assertThat(foodBudget?.budget).isEqualTo(500.0)
        assertThat(foodBudget?.percent).isEqualTo(0.4f)

        // Check balance evolution for 2026-08-02
        // Aug 1: +5000 -> 5000
        // Aug 2: -50 -> 4950
        // Aug 3: no trans -> 4950
        // Aug 4: no trans -> 4950
        // Aug 5: -150 -> 4800
        assertThat(dashboardData.balanceEvolution[1]).isEqualTo(5000.0)
        assertThat(dashboardData.balanceEvolution[2]).isEqualTo(4950.0)
        assertThat(dashboardData.balanceEvolution[5]).isEqualTo(4800.0)
    }
}
