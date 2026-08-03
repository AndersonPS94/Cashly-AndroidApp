package com.andersonps.cashly.presentation.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.presentation.util.CsvExporter
import com.andersonps.cashly.presentation.util.hapticClickable
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var showClearDataDialog by remember { mutableStateOf(false) }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(stringResource(R.string.settings_clear_data)) },
            text = { Text(stringResource(R.string.settings_clear_data_warning)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onClearAllData()
                        showClearDataDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.settings_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.settings), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.settings_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Currency Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.preferred_currency),
                    description = stringResource(R.string.currency_description)
                )
            }
            items(uiState.currencies) { currency ->
                CurrencyItem(
                    currency = currency,
                    isSelected = currency.code == uiState.selectedCurrencyCode,
                    onClick = { viewModel.onCurrencySelected(currency.code) }
                )
            }

            // Theme Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.app_theme),
                    description = stringResource(R.string.theme_description)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeOption(
                        label = stringResource(R.string.system_default),
                        isSelected = uiState.selectedThemeMode == "SYSTEM",
                        onClick = { viewModel.onThemeSelected("SYSTEM") }
                    )
                    ThemeOption(
                        label = stringResource(R.string.light_mode),
                        isSelected = uiState.selectedThemeMode == "LIGHT",
                        onClick = { viewModel.onThemeSelected("LIGHT") }
                    )
                    ThemeOption(
                        label = stringResource(R.string.dark_mode),
                        isSelected = uiState.selectedThemeMode == "DARK",
                        onClick = { viewModel.onThemeSelected("DARK") }
                    )
                }
            }

            // Display Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_display),
                    description = stringResource(R.string.settings_display_description)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleOption(
                        label = stringResource(R.string.settings_show_balance),
                        description = stringResource(R.string.settings_show_balance_desc),
                        checked = uiState.isBalanceVisible,
                        onCheckedChange = viewModel::onBalanceVisibilityToggled
                    )
                    ToggleOption(
                        label = stringResource(R.string.settings_mask_sensitive_info),
                        description = stringResource(R.string.settings_mask_sensitive_info_desc),
                        checked = uiState.isSensitiveInfoMasked,
                        onCheckedChange = viewModel::onSensitiveInfoMaskedToggled
                    )
                }
            }

            // Budgeting Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_budgeting),
                    description = stringResource(R.string.settings_budgeting_description)
                )
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.settings_budget_threshold_desc, (uiState.budgetThreshold * 100).toInt()),
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = uiState.budgetThreshold,
                            onValueChange = viewModel::onBudgetThresholdChanged,
                            valueRange = 0.5f..1f,
                            steps = 9
                        )
                    }
                }
            }

            // Security Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_security),
                    description = stringResource(R.string.settings_security_desc)
                )
            }
            item {
                ToggleOption(
                    label = stringResource(R.string.lock_with_biometrics),
                    checked = uiState.isBiometricEnabled,
                    onCheckedChange = viewModel::onBiometricToggled
                )
            }

            // Notifications Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_notifications),
                    description = stringResource(R.string.settings_notifications_description)
                )
            }
            item {
                ToggleOption(
                    label = stringResource(R.string.settings_enable_notifications),
                    checked = uiState.isNotificationsEnabled,
                    onCheckedChange = viewModel::onNotificationsToggled
                )
            }

            // Language Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_language),
                    description = stringResource(R.string.settings_language_description)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LanguageOption(
                        label = stringResource(R.string.settings_english),
                        isSelected = uiState.selectedLanguage == "en",
                        onClick = { viewModel.onLanguageSelected("en") }
                    )
                    LanguageOption(
                        label = stringResource(R.string.settings_portuguese),
                        isSelected = uiState.selectedLanguage == "pt",
                        onClick = { viewModel.onLanguageSelected("pt") }
                    )
                }
            }

            // Data Management
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_data_management),
                    description = stringResource(R.string.settings_data_management_description)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ButtonOption(
                        label = stringResource(R.string.settings_export_data),
                        onClick = {
                            scope.launch {
                                val csv = viewModel.exportData()
                                CsvExporter.exportAndShare(context, csv)
                            }
                        }
                    )
                    ButtonOption(
                        label = stringResource(R.string.settings_clear_data),
                        onClick = { showClearDataDialog = true },
                        isError = true
                    )
                }
            }

            // About Section
            item {
                SettingsHeader(
                    title = stringResource(R.string.settings_about),
                    description = stringResource(R.string.settings_developer)
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${stringResource(R.string.settings_version)}: 1.0.0 (Build 1)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        stringResource(R.string.settings_privacy_policy),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { /* Link */ }
                    )
                    Text(
                        stringResource(R.string.settings_terms_of_service),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { /* Link */ }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SettingsHeader(title: String, description: String) {
    Column {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun ToggleOption(
    label: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontWeight = FontWeight.Bold)
                if (description != null) {
                    Text(description, style = MaterialTheme.typography.bodySmall)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCheckedChange(it)
                }
            )
        }
    }
}

@Composable
fun ButtonOption(
    label: String,
    onClick: () -> Unit,
    isError: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .hapticClickable(onClick = onClick),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                label,
                fontWeight = FontWeight.Bold,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LanguageOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .hapticClickable(onClick = onClick),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ThemeOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .hapticClickable(onClick = onClick),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun CurrencyItem(
    currency: Currency,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .hapticClickable(onClick = onClick),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(currency.flag, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(currency.name, fontWeight = FontWeight.Bold)
                Text("${currency.code} (${currency.symbol})", style = MaterialTheme.typography.bodySmall)
            }
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
