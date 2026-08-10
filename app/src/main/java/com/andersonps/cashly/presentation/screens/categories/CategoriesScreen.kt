package com.andersonps.cashly.presentation.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.components.BudgetEditDialog
import com.andersonps.cashly.presentation.components.DesignSegmentedToggle
import com.andersonps.cashly.presentation.components.EmptyState
import com.andersonps.cashly.presentation.components.IconMapper
import com.andersonps.cashly.presentation.components.LoadingState
import com.andersonps.cashly.presentation.theme.CashlyTheme
import com.andersonps.cashly.presentation.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.theme.LocalIsDark
import com.andersonps.cashly.presentation.util.CurrencyUtils
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.presentation.util.hapticClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onNavigateBack: () -> Unit,
    onAddCategory: (Int?) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isDark = LocalIsDark.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it.asString(context))
        }
    }

    if (showBudgetDialog && categoryToEdit != null) {
        BudgetEditDialog(
            category = categoryToEdit!!,
            onDismiss = { showBudgetDialog = false },
            onConfirm = { newBudget ->
                viewModel.updateBudget(categoryToEdit!!, newBudget)
                showBudgetDialog = false
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.nav_categories), 
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) 
                },
                actions = {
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
                    onAddCategory(null)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = if (isDark) Color.Black else Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_category))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Segmented Toggle
            DesignSegmentedToggle(
                selectedType = uiState.selectedType,
                onTypeSelected = { viewModel.onTypeSelected(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isLoading) {
                LoadingState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        HeroCard()
                    }

                    items(uiState.categories) { category ->
                        CategoryItem(
                            category = category,
                            onClick = {
                                categoryToEdit = category
                                showBudgetDialog = true
                            },
                            onEdit = {
                                onAddCategory(category.id)
                            },
                            onDelete = {
                                viewModel.deleteCategory(category)
                            }
                        )
                    }

                    if (uiState.categories.isEmpty()) {
                        item {
                            EmptyState(message = stringResource(R.string.no_categories_yet_desc))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeroCard() {
    val gradientColors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
    val contentColor = MaterialTheme.colorScheme.onPrimary

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(gradientColors))
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.financial_structure),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.7f),
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.organize_flows),
                    style = MaterialTheme.typography.headlineSmall,
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 32.sp
                )
            }
        }
    }
}

@Composable
fun CategoryItem(
    category: Category,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .hapticClickable(
                hapticType = HapticFeedbackType.TextHandleMove,
                onClick = onClick
            ),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = Color(category.color).copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = IconMapper.map(category.icon),
                        contentDescription = null,
                        tint = Color(category.color),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                val localizedName = getLocalizedCategoryName(category.name, category.icon)
                Text(
                    text = localizedName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                category.subcategory?.let { sub ->
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                }
                category.monthlyBudget?.let { budget ->
                    Text(
                        text = stringResource(R.string.monthly_budgets) + ": " + CurrencyUtils.formatCurrency(budget, LocalCurrencyCode.current),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (category.subcategory == null) {
                    Text(
                        text = getMockSubtitle(localizedName),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (!category.isDefault) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = stringResource(R.string.edit),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun DesignSegmentedToggle(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit
) {
    val isDark = LocalIsDark.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            ToggleButton(
                text = stringResource(R.string.expenses),
                isSelected = selectedType == TransactionType.EXPENSE,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playToggle(context)
                    onTypeSelected(TransactionType.EXPENSE)
                },
                modifier = Modifier.weight(1f)
            )
            ToggleButton(
                text = stringResource(R.string.income),
                isSelected = selectedType == TransactionType.INCOME,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playToggle(context)
                    onTypeSelected(TransactionType.INCOME)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ToggleButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDark.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val selectedColor = if (isDark) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.primary
    }
    
    val contentColor = if (isSelected) {
        if (isDark) MaterialTheme.colorScheme.onPrimaryContainer else Color.White
    } else Color.Gray

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            SoundEffectHelper.playToggle(context)
            onClick()
        },
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) selectedColor else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun getMockSubtitle(localizedName: String): String {
    return when (localizedName) {
        stringResource(R.string.category_food) -> stringResource(R.string.subtitle_food)
        stringResource(R.string.category_transport) -> stringResource(R.string.subtitle_transport)
        stringResource(R.string.category_shopping) -> stringResource(R.string.subtitle_shopping)
        stringResource(R.string.category_rent) -> stringResource(R.string.subtitle_rent)
        stringResource(R.string.category_salary) -> stringResource(R.string.subtitle_salary)
        stringResource(R.string.category_freelance) -> stringResource(R.string.subtitle_freelance)
        stringResource(R.string.category_investments) -> stringResource(R.string.subtitle_investments)
        stringResource(R.string.category_gifts) -> stringResource(R.string.subtitle_gifts)
        stringResource(R.string.category_bonus) -> stringResource(R.string.subtitle_bonus)
        stringResource(R.string.category_refund) -> stringResource(R.string.subtitle_refund)
        else -> stringResource(R.string.subtitle_generic, localizedName)
    }
}
