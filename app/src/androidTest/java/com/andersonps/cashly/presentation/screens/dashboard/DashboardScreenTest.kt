package com.andersonps.cashly.presentation.screens.dashboard

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.andersonps.cashly.domain.model.DashboardData
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.theme.CashlyTheme
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime

class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dashboardScreen_displaysAppName() {
        val uiState = DashboardUiState.Success(
            data = createDummyDashboardData()
        )

        composeTestRule.setContent {
            CashlyTheme {
                DashboardContent(
                    uiState = uiState,
                    onSeeAllTransactions = {},
                    onAddTransaction = {},
                    onEditTransaction = {},
                    onSettingsClick = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onToggleBalanceVisibility = {},
                    onDeleteTransaction = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Cashly").assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_clickingAddFab_triggersNavigation() {
        var addTransactionClicked = false
        val uiState = DashboardUiState.Success(
            data = createDummyDashboardData()
        )

        composeTestRule.setContent {
            CashlyTheme {
                DashboardContent(
                    uiState = uiState,
                    onSeeAllTransactions = {},
                    onAddTransaction = { addTransactionClicked = true },
                    onEditTransaction = {},
                    onSettingsClick = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onToggleBalanceVisibility = {},
                    onDeleteTransaction = {}
                )
            }
        }

        // FAB has content description "Add" (from R.string.add)
        composeTestRule.onNodeWithContentDescription("Add").performClick()
        assert(addTransactionClicked)
    }

    @Test
    fun dashboardScreen_displaysBalanceCard() {
        val uiState = DashboardUiState.Success(
            data = createDummyDashboardData()
        )

        composeTestRule.setContent {
            CashlyTheme {
                DashboardContent(
                    uiState = uiState,
                    onSeeAllTransactions = {},
                    onAddTransaction = {},
                    onEditTransaction = {},
                    onSettingsClick = {},
                    onPreviousMonth = {},
                    onNextMonth = {},
                    onToggleBalanceVisibility = {},
                    onDeleteTransaction = {}
                )
            }
        }

        // BalanceCard has text "TOTAL BALANCE" (from R.string.total_balance)
        composeTestRule.onNodeWithText("TOTAL BALANCE", ignoreCase = true).assertIsDisplayed()
    }

    private fun createDummyDashboardData() = DashboardData(
        balance = 1000.0,
        totalIncome = 1500.0,
        totalExpense = 500.0,
        recentTransactions = listOf(
            Transaction(
                id = 1,
                title = "Test Transaction",
                amount = 100.0,
                date = LocalDateTime.now(),
                type = TransactionType.EXPENSE,
                categoryId = 1
            )
        ),
        categorySpending = emptyMap(),
        monthlyHistory = emptyMap()
    )
}
