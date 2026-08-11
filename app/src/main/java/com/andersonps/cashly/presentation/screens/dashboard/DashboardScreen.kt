package com.andersonps.cashly.presentation.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.presentation.components.*
import com.andersonps.cashly.core.theme.CashlyTheme
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.bounceClick

import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    onSeeAllTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    DashboardContent(
        uiState = uiState,
        onSeeAllTransactions = onSeeAllTransactions,
        onAddTransaction = onAddTransaction,
        onEditTransaction = onEditTransaction,
        onSettingsClick = onSettingsClick,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onToggleBalanceVisibility = viewModel::onToggleBalanceVisibility,
        onDeleteTransaction = viewModel::onDeleteTransaction,
        onUpdateBudget = viewModel::updateBudget
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    onSeeAllTransactions: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleBalanceVisibility: () -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    onUpdateBudget: (Category, Double?) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }
    
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    if (showBudgetDialog && categoryToEdit != null) {
        BudgetEditDialog(
            category = categoryToEdit!!,
            onDismiss = { showBudgetDialog = false },
            onConfirm = { newBudget ->
                onUpdateBudget(categoryToEdit!!, newBudget)
                showBudgetDialog = false
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playClick(context)
                    onAddTransaction()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add))
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (uiState) {
                is DashboardUiState.Loading -> LoadingState()
                is DashboardUiState.Error -> EmptyState(
                    title = stringResource(R.string.error),
                    message = uiState.uiText.asString()
                )
                is DashboardUiState.Success -> {
                    val data = uiState.data
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = CashlyTheme.spacing.medium,
                            end = CashlyTheme.spacing.medium,
                            top = CashlyTheme.spacing.medium,
                            bottom = 80.dp // Keep space for FAB/BottomBar
                        ),
                        verticalArrangement = Arrangement.spacedBy(CashlyTheme.spacing.medium)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = onSettingsClick) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = stringResource(R.string.settings),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        item {
                            MonthSelector(
                                currentMonth = uiState.selectedMonth.format(monthFormatter),
                                onPrevious = onPreviousMonth,
                                onNext = onNextMonth
                            )
                        }

                        item {
                            BalanceCard(
                                modifier = Modifier.bounceClick(),
                                balance = data.balance,
                                income = data.totalIncome,
                                expense = data.totalExpense,
                                isBalanceVisible = uiState.isBalanceVisible,
                                onToggleVisibility = onToggleBalanceVisibility
                            )
                        }

                        item {
                            LineChartCard(
                                modifier = Modifier.bounceClick(),
                                data = data.balanceEvolution,
                                isVisible = uiState.isBalanceVisible
                            )
                        }

                        item {
                            BudgetCard(
                                modifier = Modifier.bounceClick(),
                                budgets = data.categoryBudgets,
                                onBudgetClick = { category ->
                                    categoryToEdit = category
                                    showBudgetDialog = true
                                }
                            )
                        }

                        item {
                            ExchangeRateCard(
                                modifier = Modifier.bounceClick(),
                                rates = uiState.exchangeRates,
                                isVisible = uiState.isBalanceVisible
                            )
                        }

                        stickyHeader {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(vertical = CashlyTheme.spacing.small),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.recent_transactions),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = onSeeAllTransactions) {
                                    Text(
                                        stringResource(R.string.see_all),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (data.recentTransactions.isEmpty()) {
                            item { EmptyState(message = stringResource(R.string.no_transactions_yet)) }
                        } else {
                            itemsIndexed(data.recentTransactions, key = { _, transaction -> transaction.id }) { index, transaction ->
                                val category = data.categorySpending.keys.find { it.id == transaction.categoryId }
                                val generalCategoryName = stringResource(R.string.general_category)
                                TransactionItem(
                                    modifier = Modifier
                                        .animateItem()
                                        .bounceClick(),
                                    transaction = transaction,
                                    categoryName = getLocalizedCategoryName(
                                        name = category?.name ?: generalCategoryName,
                                        icon = category?.icon ?: "💰",
                                        isDefault = category?.isDefault ?: true
                                    ),
                                    categoryIcon = category?.icon ?: "💰",
                                    categoryColor = category?.color ?: 0xFF9E9E9E,
                                    onDelete = { onDeleteTransaction(transaction) },
                                    onEdit = { onEditTransaction(transaction.id) },
                                    isVisible = uiState.isBalanceVisible,
                                    onClick = { onEditTransaction(transaction.id) },
                                    showHint = index == 0
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun MonthSelector(
    currentMonth: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(CashlyTheme.dimensions.cornerMedium)
    ) {
        Row(
            modifier = Modifier.padding(CashlyTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                SoundEffectHelper.playNavigation(context)
                onPrevious()
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.nav_prev_month),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            AnimatedContent(
                targetState = currentMonth,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInVertically { height -> height } + fadeIn() togetherWith
                                slideOutVertically { height -> -height } + fadeOut()
                    } else {
                        slideInVertically { height -> -height } + fadeIn() togetherWith
                                slideOutVertically { height -> height } + fadeOut()
                    }.using(
                        SizeTransform(clip = false)
                    )
                },
                label = "month"
            ) { targetMonth ->
                Text(
                    text = targetMonth,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                SoundEffectHelper.playNavigation(context)
                onNext()
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.nav_next_month),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
