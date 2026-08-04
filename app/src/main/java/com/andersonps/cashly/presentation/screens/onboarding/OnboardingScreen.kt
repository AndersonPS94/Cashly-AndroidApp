package com.andersonps.cashly.presentation.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Currency
import com.andersonps.cashly.presentation.screens.settings.CurrencyItem
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.hapticClickable
import com.andersonps.cashly.presentation.util.bounceClick

@Composable
fun OnboardingScreen(
    onNavigateToDashboard: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableStateOf(0) }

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
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = if (currentStep == 0) stringResource(R.string.welcome_title) else stringResource(R.string.personalize_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = if (currentStep == 0) stringResource(R.string.choose_currency_desc) else stringResource(R.string.choose_theme_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (currentStep == 0) {
                    CurrencySelection(
                        currencies = uiState.currencies,
                        selectedCode = uiState.selectedCurrencyCode,
                        onSelect = { viewModel.onCurrencySelected(it) }
                    )
                } else {
                    ThemeSelection(
                        selectedMode = uiState.selectedThemeMode,
                        onSelect = { viewModel.onThemeSelected(it) }
                    )
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playClick(context)
                    if (currentStep == 0) {
                        currentStep = 1
                    } else {
                        viewModel.onFinishOnboarding()
                        onNavigateToDashboard()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .bounceClick(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (currentStep == 0) stringResource(R.string.continue_btn) else stringResource(R.string.get_started_btn))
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
