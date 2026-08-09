package com.andersonps.cashly.presentation.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.presentation.screens.settings.CurrencyItem
import com.andersonps.cashly.presentation.screens.settings.ToggleOption
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.hapticClickable
import com.andersonps.cashly.presentation.util.bounceClick
import com.andersonps.cashly.presentation.theme.LocalIsDark

@Composable
fun OnboardingScreen(
    onNavigateToDashboard: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableStateOf(0) }
    val totalSteps = 4

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Progress Indicator
            LinearProgressIndicator(
                progress = { (currentStep + 1).toFloat() / totalSteps },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = when (currentStep) {
                    0 -> stringResource(R.string.welcome_title)
                    1 -> stringResource(R.string.app_theme)
                    2 -> stringResource(R.string.settings_display)
                    else -> stringResource(R.string.settings_budgeting)
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
            
            Text(
                text = when (currentStep) {
                    0 -> stringResource(R.string.choose_currency_desc)
                    1 -> stringResource(R.string.settings_brand_color_desc)
                    2 -> stringResource(R.string.settings_display_description)
                    else -> stringResource(R.string.settings_budgeting_description)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally { it } + fadeIn() togetherWith
                                    slideOutHorizontally { -it } + fadeOut()
                        } else {
                            slideInHorizontally { -it } + fadeIn() togetherWith
                                    slideOutHorizontally { it } + fadeOut()
                        }
                    },
                    label = "step"
                ) { step ->
                    when (step) {
                        0 -> CurrencySelection(
                            currencies = uiState.currencies,
                            selectedCode = uiState.selectedCurrencyCode,
                            onSelect = { viewModel.onCurrencySelected(it) }
                        )
                        1 -> AppearanceSelection(
                            selectedMode = uiState.selectedThemeMode,
                            onThemeSelect = { viewModel.onThemeSelected(it) },
                            selectedColor = uiState.selectedPrimaryColor,
                            onColorSelect = { viewModel.onPrimaryColorSelected(it) }
                        )
                        2 -> PreferencesSelection(
                            isNotificationsEnabled = uiState.isNotificationsEnabled,
                            onNotificationsToggle = viewModel::onNotificationsToggled,
                            isBiometricEnabled = uiState.isBiometricEnabled,
                            onBiometricToggle = viewModel::onBiometricToggled,
                            isBalanceVisible = uiState.isBalanceVisible,
                            onBalanceToggle = viewModel::onBalanceVisibilityToggled,
                            isMasked = uiState.isSensitiveInfoMasked,
                            onMaskToggle = viewModel::onSensitiveInfoMaskedToggled
                        )
                        3 -> BudgetingSelection(
                            threshold = uiState.budgetThreshold,
                            onThresholdChange = viewModel::onBudgetThresholdChanged
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playClick(context)
                    if (currentStep < totalSteps - 1) {
                        currentStep++
                    } else {
                        viewModel.onFinishOnboarding(onSuccess = onNavigateToDashboard)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(20.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (currentStep < totalSteps - 1) stringResource(R.string.continue_btn) else stringResource(R.string.get_started_btn),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AppearanceSelection(
    selectedMode: String,
    onThemeSelect: (String) -> Unit,
    selectedColor: Long,
    onColorSelect: (Long) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier.verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        ThemeSelection(selectedMode, onThemeSelect)
        
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        
        Text(
            text = stringResource(R.string.settings_brand_color),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        val availableColors = listOf(
            0xFF2E7D32, 0xFFE74C3C, 0xFF3498DB, 0xFFF39C12,
            0xFF9B59B6, 0xFF1ABC9C, 0xFF34495E, 0xFFD81B60
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(availableColors) { colorValue ->
                Box(
                    modifier = Modifier
                        .size(if (selectedColor == colorValue) 56.dp else 48.dp)
                        .background(Color(colorValue), CircleShape)
                        .hapticClickable { onColorSelect(colorValue) }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedColor == colorValue) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PreferencesSelection(
    isNotificationsEnabled: Boolean,
    onNotificationsToggle: (Boolean) -> Unit,
    isBiometricEnabled: Boolean,
    onBiometricToggle: (Boolean) -> Unit,
    isBalanceVisible: Boolean,
    onBalanceToggle: (Boolean) -> Unit,
    isMasked: Boolean,
    onMaskToggle: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ToggleOption(
            label = stringResource(R.string.settings_enable_notifications),
            checked = isNotificationsEnabled,
            onCheckedChange = onNotificationsToggle
        )
        ToggleOption(
            label = stringResource(R.string.lock_with_biometrics),
            checked = isBiometricEnabled,
            onCheckedChange = onBiometricToggle
        )
        ToggleOption(
            label = stringResource(R.string.settings_show_balance),
            checked = isBalanceVisible,
            onCheckedChange = onBalanceToggle
        )
        ToggleOption(
            label = stringResource(R.string.settings_mask_sensitive_info),
            checked = isMasked,
            onCheckedChange = onMaskToggle
        )
    }
}

@Composable
fun BudgetingSelection(
    threshold: Float,
    onThresholdChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    stringResource(R.string.settings_budget_threshold_desc, (threshold * 100).toInt()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Slider(
                    value = threshold,
                    onValueChange = onThresholdChange,
                    valueRange = 0.5f..1f,
                    steps = 9
                )
            }
        }
    }
}

@Composable
fun CurrencySelection(
    currencies: List<Currency>,
    selectedCode: String,
    onSelect: (String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(currencies) { currency ->
            CurrencyItem(
                currency = currency,
                isSelected = currency.code == selectedCode,
                onClick = { onSelect(currency.code) }
            )
        }
    }
}

@Composable
fun ThemeSelection(
    selectedMode: String,
    onSelect: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ThemeItem(
            label = stringResource(R.string.system_default),
            mode = "SYSTEM",
            isSelected = selectedMode == "SYSTEM",
            onClick = { onSelect("SYSTEM") }
        )
        ThemeItem(
            label = stringResource(R.string.light_mode),
            mode = "LIGHT",
            isSelected = selectedMode == "LIGHT",
            onClick = { onSelect("LIGHT") }
        )
        ThemeItem(
            label = stringResource(R.string.dark_mode),
            mode = "DARK",
            isSelected = selectedMode == "DARK",
            onClick = { onSelect("DARK") }
        )
    }
}

@Composable
fun ThemeItem(
    label: String,
    mode: String,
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
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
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

