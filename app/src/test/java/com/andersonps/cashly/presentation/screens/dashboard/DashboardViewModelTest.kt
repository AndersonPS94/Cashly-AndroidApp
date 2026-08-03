package com.andersonps.cashly.presentation.screens.dashboard

import app.cash.turbine.test
import com.andersonps.cashly.domain.model.*
import com.andersonps.cashly.domain.usecase.*
import com.google.common.truth.Truth.assertThat
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getDashboardDataUseCase: GetDashboardDataUseCase
    private lateinit var getExchangeRatesUseCase: GetExchangeRatesUseCase
    private lateinit var getCurrencyCodeUseCase: GetCurrencyCodeUseCase
    private lateinit var getBalanceVisibilityUseCase: GetBalanceVisibilityUseCase
    private lateinit var setBalanceVisibilityUseCase: SetBalanceVisibilityUseCase
    private lateinit var deleteTransactionUseCase: DeleteTransactionUseCase

    private lateinit var viewModel: DashboardViewModel

    private val mockDashboardData = DashboardData(
        balance = 1000.0,
        totalIncome = 1500.0,
        totalExpense = 500.0,
        recentTransactions = emptyList(),
        categorySpending = emptyMap(),
        monthlyHistory = emptyMap(),
        balanceEvolution = emptyMap(),
        categoryBudgets = emptyList()
    )

    private val mockExchangeRates = listOf(
        ExchangeRate("USD", "US Dollar", 1.0, 0.0, 0L, "test")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getDashboardDataUseCase = mockk()
        getExchangeRatesUseCase = mockk()
        getCurrencyCodeUseCase = mockk()
        getBalanceVisibilityUseCase = mockk()
        setBalanceVisibilityUseCase = mockk()
        deleteTransactionUseCase = mockk()

        every { getCurrencyCodeUseCase() } returns flowOf("USD")
        every { getBalanceVisibilityUseCase() } returns flowOf(true)
        every { getDashboardDataUseCase(any()) } returns flowOf(mockDashboardData)
        every { getExchangeRatesUseCase(any()) } returns flowOf(mockExchangeRates)

        viewModel = DashboardViewModel(
            getDashboardDataUseCase,
            getExchangeRatesUseCase,
            getCurrencyCodeUseCase,
            getBalanceVisibilityUseCase,
            setBalanceVisibilityUseCase,
            deleteTransactionUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should be Loading`() = runTest {
        assertThat(viewModel.uiState.value).isEqualTo(DashboardUiState.Loading)
    }

    @Test
    fun `Success state should contain data from use cases`() = runTest {
        viewModel.uiState.test {
            // First emission is Loading (initialValue)
            assertThat(awaitItem()).isEqualTo(DashboardUiState.Loading)
            
            // Second emission should be Success
            val state = awaitItem()
            assertThat(state).isInstanceOf(DashboardUiState.Success::class.java)
            val successState = state as DashboardUiState.Success
            assertThat(successState.data).isEqualTo(mockDashboardData)
            assertThat(successState.exchangeRates).isEqualTo(mockExchangeRates)
            assertThat(successState.isBalanceVisible).isTrue()
        }
    }

    @Test
    fun `onNextMonth should trigger new data fetch for next month`() = runTest {
        val initialMonth = YearMonth.now()
        val nextMonth = initialMonth.plusMonths(1)

        viewModel.uiState.test {
            awaitItem() // Loading
            awaitItem() // Success initial

            viewModel.onNextMonth()
            
            val state = awaitItem()
            assertThat(state).isInstanceOf(DashboardUiState.Success::class.java)
            val successState = state as DashboardUiState.Success
            assertThat(successState.selectedMonth).isEqualTo(nextMonth)
            
            verify { getDashboardDataUseCase(nextMonth) }
        }
    }

    @Test
    fun `onPreviousMonth should trigger new data fetch for previous month`() = runTest {
        val initialMonth = YearMonth.now()
        val prevMonth = initialMonth.minusMonths(1)

        viewModel.uiState.test {
            awaitItem() // Loading
            awaitItem() // Success initial

            viewModel.onPreviousMonth()
            
            val state = awaitItem()
            assertThat(state).isInstanceOf(DashboardUiState.Success::class.java)
            val successState = state as DashboardUiState.Success
            assertThat(successState.selectedMonth).isEqualTo(prevMonth)
            
            verify { getDashboardDataUseCase(prevMonth) }
        }
    }

    @Test
    fun `onToggleBalanceVisibility should call setBalanceVisibilityUseCase`() = runTest {
        coEvery { setBalanceVisibilityUseCase(any()) } just Runs

        viewModel.uiState.test {
            awaitItem() // Loading
            awaitItem() // Success

            viewModel.onToggleBalanceVisibility()
            advanceUntilIdle()

            coVerify { setBalanceVisibilityUseCase(false) }
        }
    }

    @Test
    fun `onDeleteTransaction should call deleteTransactionUseCase`() = runTest {
        val transaction = Transaction(
            id = 1,
            title = "Test",
            amount = 10.0,
            date = LocalDateTime.now(),
            type = TransactionType.EXPENSE,
            categoryId = 1
        )
        coEvery { deleteTransactionUseCase(transaction) } just Runs

        viewModel.onDeleteTransaction(transaction)
        advanceUntilIdle()

        coVerify { deleteTransactionUseCase(transaction) }
    }
}
