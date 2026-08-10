package com.andersonps.cashly.presentation.screens.transactions

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import java.util.Locale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.content.FileProvider
import android.content.Intent
import android.net.Uri
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.components.*
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.presentation.util.hapticClickable
import com.andersonps.cashly.presentation.util.bounceClick
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TransactionsScreen(
    onNavigateBack: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it.asString(context))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is TransactionsEvent.ShareReport -> {
                    shareFile(context, event.file)
                }
                is TransactionsEvent.ShowError -> {
                    snackbarHostState.showSnackbar(event.uiText.asString(context))
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            FilterBottomSheetContent(
                uiState = uiState,
                onYearSelected = viewModel::onYearSelected,
                onMonthSelected = viewModel::onMonthSelected,
                onDaySelected = viewModel::onDaySelected,
                onCategorySelected = viewModel::onCategorySelected,
                onTypeSelected = viewModel::onTypeSelected,
                onGenerateReport = { viewModel.onGenerateReport(context) },
                onClearFilters = {
                    viewModel.onYearSelected(null)
                    viewModel.onMonthSelected(null)
                    viewModel.onDaySelected(null)
                    viewModel.onCategorySelected(null)
                    viewModel.onTypeSelected(null)
                }
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.nav_transactions), 
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) 
                },
                actions = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundEffectHelper.playClick(context)
                        showFilterSheet = true
                    }) {
                        Icon(Icons.Default.FilterList, contentDescription = stringResource(R.string.filter_icon_desc), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        SoundEffectHelper.playClick(context)
                        onSettingsClick()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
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
        Column(modifier = Modifier.padding(paddingValues)) {
            // Search Bar
            TextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(stringResource(R.string.search_placeholder), color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )

            if (uiState.isLoading) {
                LoadingState()
            } else if (uiState.transactions.isEmpty()) {
                EmptyState(message = stringResource(R.string.no_transactions_found))
            } else {
                val groupedTransactions = uiState.transactions
                    .sortedByDescending { it.date }
                    .groupBy { it.date.toLocalDate() }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp)
                ) {
                    var firstItemShown = false
                    groupedTransactions.forEach { (date, transactions) ->
                        stickyHeader {
                            DateHeader(date = date)
                        }
                        items(transactions, key = { it.id }) { transaction ->
                            val category = uiState.categories.find { it.id == transaction.categoryId }
                            val generalCategoryName = stringResource(R.string.general_category)
                            
                            val isFirst = !firstItemShown
                            firstItemShown = true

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
                                onDelete = { viewModel.onDeleteTransaction(transaction) },
                                onEdit = { onEditTransaction(transaction.id) },
                                onClick = { onEditTransaction(transaction.id) },
                                showHint = isFirst
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesignFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            SoundEffectHelper.playClick(context)
            onClick()
        },
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        shape = CircleShape,
        modifier = Modifier.bounceClick()
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FilterBottomSheetContent(
    uiState: TransactionsUiState,
    onYearSelected: (Int?) -> Unit,
    onMonthSelected: (Int?) -> Unit,
    onDaySelected: (Int?) -> Unit,
    onCategorySelected: (Int?) -> Unit,
    onTypeSelected: (TransactionType?) -> Unit,
    onGenerateReport: () -> Unit,
    onClearFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.filters_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = onClearFilters) {
                Text(stringResource(R.string.clear_all))
            }
        }

        // Transaction Type
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.type_label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DesignFilterChip(selected = uiState.selectedType == null, label = stringResource(R.string.all)) { onTypeSelected(null) }
                DesignFilterChip(selected = uiState.selectedType == TransactionType.INCOME, label = stringResource(R.string.income)) { onTypeSelected(TransactionType.INCOME) }
                DesignFilterChip(selected = uiState.selectedType == TransactionType.EXPENSE, label = stringResource(R.string.expenses)) { onTypeSelected(TransactionType.EXPENSE) }
            }
        }

        // Date Selectors (Year, Month, Day)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.date_label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterDropdown(
                    label = uiState.selectedYear?.toString() ?: stringResource(R.string.year_label),
                    options = (2020..2030).map { it.toString() },
                    onOptionSelected = { onYearSelected(it.toInt()) }
                )
                FilterDropdown(
                    label = uiState.selectedMonth?.let { 
                        java.time.Month.of(it).name.lowercase().replaceFirstChar { char -> char.uppercase() } 
                    } ?: stringResource(R.string.month_label),
                    options = (1..12).map { 
                        java.time.Month.of(it).name.lowercase().replaceFirstChar { char -> char.uppercase() } 
                    },
                    onOptionSelected = { onMonthSelected(java.time.Month.valueOf(it.uppercase()).value) }
                )
                
                val daysInMonth = remember(uiState.selectedYear, uiState.selectedMonth) {
                    val year = uiState.selectedYear ?: LocalDate.now().year
                    val month = uiState.selectedMonth ?: 1
                    try {
                        java.time.YearMonth.of(year, month).lengthOfMonth()
                    } catch (e: Exception) {
                        31
                    }
                }
                
                FilterDropdown(
                    label = uiState.selectedDay?.toString() ?: stringResource(R.string.day_label),
                    options = (1..daysInMonth).map { it.toString() },
                    onOptionSelected = { onDaySelected(it.toInt()) }
                )
            }
        }

        // Categories
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.category_label), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DesignFilterChip(
                    selected = uiState.selectedCategoryId == null,
                    label = stringResource(R.string.all_categories)
                ) { onCategorySelected(null) }
                
                uiState.categories.forEach { category ->
                    DesignFilterChip(
                        selected = uiState.selectedCategoryId == category.id,
                        label = getLocalizedCategoryName(category.name, category.icon, category.isDefault)
                    ) { onCategorySelected(category.id) }
                }
            }
        }

        // Report Section
        if (uiState.selectedMonth != null && uiState.selectedYear != null) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Button(
                onClick = onGenerateReport,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.generate_report))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDropdown(
    label: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    
    Box {
        Surface(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                SoundEffectHelper.playClick(context)
                expanded = true
            },
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(12.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DateHeader(date: LocalDate) {
    val displayDate = when (date) {
        LocalDate.now() -> stringResource(R.string.today)
        LocalDate.now().minusDays(1) -> stringResource(R.string.yesterday)
        else -> date.format(DateTimeFormatter.ofPattern("dd MMMM, yyyy", java.util.Locale.getDefault())).uppercase()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = displayDate,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
    }
}

private fun shareFile(context: android.content.Context, file: File) {
    val uri: Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.export_data_chooser)))
}
