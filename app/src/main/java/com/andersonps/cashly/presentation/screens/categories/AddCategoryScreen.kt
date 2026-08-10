package com.andersonps.cashly.presentation.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.components.DesignCategoryItem
import com.andersonps.cashly.presentation.components.DesignSegmentedToggle
import com.andersonps.cashly.presentation.components.IconMapper
import com.andersonps.cashly.presentation.theme.LocalIsDark
import com.andersonps.cashly.presentation.util.hapticClickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategoryScreen(
    categoryId: Int = -1,
    onNavigateBack: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDark.current
    val uiState by viewModel.uiState.collectAsState()
    
    var name by remember { mutableStateOf("") }
    var subcategory by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("category") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedColor by remember { mutableStateOf(0xFFE74C3C) }
    
    val scrollState = rememberScrollState()

    // Initialize state if editing
    LaunchedEffect(uiState.categories, categoryId) {
        if (categoryId != -1) {
            val category = uiState.categories.find { it.id == categoryId }
            category?.let {
                name = it.name
                subcategory = it.subcategory ?: ""
                budget = it.monthlyBudget?.toString() ?: ""
                selectedIcon = it.icon
                selectedType = it.type
                selectedColor = it.color
            }
        }
    }

    val icons = listOf(
        "localcafe", "restaurant", "shopping", "transport", "bus",
        "home", "fitness", "celebration", "flight", "medical_services",
        "school", "sports_esports", "pets", "movie", "electric_bolt",
        "water_drop", "router", "work", "business", "trending_up", "note",
        "savings", "wallet", "bank", "credit_card", "shopping_cart",
        "store", "build", "shield", "key", "phone", "tv", "computer",
        "book", "library", "gift", "checkroom", "face", "group", "church",
        "volunteer_activism", "spa", "self_improvement", "construction",
        "apartment", "hotel", "directions_bike", "directions_transit",
        "local_gas_station", "cleaning_services", "visibility"
    )

    val expenseColors = listOf(
        0xFFE74C3C, 0xFFC0392B, 0xFFE67E22, 0xFFD35400, 0xFFF1C40F,
        0xFFF39C12, 0xFF9B59B6, 0xFF8E44AD, 0xFF34495E, 0xFF2C3E50,
        0xFFE91E63, 0xFFAD1457, 0xFFFF5722, 0xFFBF360C, 0xFFFFC107,
        0xFFFFA000, 0xFF9C27B0, 0xFF6A1B9A, 0xFF607D8B, 0xFF455A64,
        0xFF795548, 0xFF4E342E, 0xFF000000, 0xFF37474F, 0xFFD81B60
    )
    
    val incomeColors = listOf(
        0xFF2ECC71, 0xFF27AE60, 0xFF1ABC9C, 0xFF16A085, 0xFF3498DB,
        0xFF2980B9, 0xFF95A5A6, 0xFF7F8C8D, 0xFFBDC3C7, 0xFFECF0F1,
        0xFF4CAF50, 0xFF2E7D32, 0xFF009688, 0xFF00695C, 0xFF2196F3,
        0xFF1565C0, 0xFF00BCD4, 0xFF00838F, 0xFF8BC34A, 0xFF558B2F,
        0xFFCDDC39, 0xFFAFB42B, 0xFFFFFFFF, 0xFFB0BEC5, 0xFF00ACC1
    )

    val colors = if (selectedType == TransactionType.EXPENSE) expenseColors else incomeColors

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        if (categoryId == -1) stringResource(R.string.new_category_title) else stringResource(R.string.edit_category_title), 
                        style = MaterialTheme.typography.titleLarge, 
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onNavigateBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            Box(modifier = Modifier.padding(16.dp).padding(bottom = 16.dp)) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (categoryId == -1) {
                            viewModel.addCategory(
                                name, 
                                selectedIcon, 
                                selectedColor, 
                                selectedType,
                                budget.toDoubleOrNull(),
                                subcategory.ifBlank { null }
                            )
                        } else {
                            val category = uiState.categories.find { it.id == categoryId }
                            category?.let {
                                viewModel.updateCategory(
                                    it.copy(
                                        name = name,
                                        subcategory = subcategory.ifBlank { null },
                                        icon = selectedIcon,
                                        color = selectedColor,
                                        type = selectedType,
                                        monthlyBudget = budget.toDoubleOrNull()
                                    )
                                )
                            }
                        }
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    enabled = name.isNotBlank()
                ) {
                    Text(
                        if (categoryId == -1) stringResource(R.string.create_category_btn) else stringResource(R.string.update_category_btn), 
                        style = MaterialTheme.typography.titleMedium, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Toggle at the top
            DesignSegmentedToggle(
                selectedType = selectedType,
                onTypeSelected = { 
                    selectedType = it 
                    // Only change color if it's a new category or we are explicitly changing types
                    if (categoryId == -1) {
                        selectedColor = if (it == TransactionType.EXPENSE) 0xFFE74C3C else 0xFF2ECC71
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Large Preview Icon
            Surface(
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                color = Color(selectedColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = IconMapper.map(selectedIcon),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = if (isDark) Color.Black else Color.DarkGray
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.tap_to_change_icon),
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Icon Selector Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = if (isDark) Color(0xFF1E1E1E) else Color.White,
                shadowElevation = if (isDark) 0.dp else 2.dp
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .height(240.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(icons) { iconName ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .hapticClickable { selectedIcon = iconName },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = IconMapper.map(iconName),
                                contentDescription = null,
                                tint = if (selectedIcon == iconName) {
                                    MaterialTheme.colorScheme.primary
                                } else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Category Name Section
            LabelText(stringResource(R.string.category_name_label))
            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.category_name_placeholder), color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) Color(0xFF1E1E1E) else Color.White,
                    unfocusedContainerColor = if (isDark) Color(0xFF1E1E1E) else Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Subcategory Section
            LabelText(stringResource(R.string.subcategory_label))
            TextField(
                value = subcategory,
                onValueChange = { subcategory = it },
                placeholder = { Text(stringResource(R.string.subcategory_placeholder), color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) Color(0xFF1E1E1E) else Color.White,
                    unfocusedContainerColor = if (isDark) Color(0xFF1E1E1E) else Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Monthly Budget Section
            LabelText(stringResource(R.string.monthly_budget_label))
            TextField(
                value = budget,
                onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) budget = it },
                placeholder = { Text(stringResource(R.string.budget_placeholder), color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) Color(0xFF1E1E1E) else Color.White,
                    unfocusedContainerColor = if (isDark) Color(0xFF1E1E1E) else Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Color Selector Card
            LabelText(stringResource(R.string.brand_color_label))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = if (isDark) Color(0xFF1E1E1E) else Color.White,
                shadowElevation = if (isDark) 0.dp else 2.dp
            ) {
                LazyRow(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(colors) { colorValue ->
                        Box(
                            modifier = Modifier
                                .size(if (selectedColor == colorValue) 56.dp else 48.dp)
                                .background(Color(colorValue), CircleShape)
                                .hapticClickable { selectedColor = colorValue }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedColor == colorValue) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
private fun LabelText(text: String) {
    val isDark = LocalIsDark.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    )
}
