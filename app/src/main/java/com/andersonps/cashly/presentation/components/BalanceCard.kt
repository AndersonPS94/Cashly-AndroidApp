package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.andersonps.cashly.R
import com.andersonps.cashly.presentation.theme.CashlyTheme
import com.andersonps.cashly.presentation.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.theme.LocalIsDark
import com.andersonps.cashly.presentation.util.CurrencyUtils

@Composable
fun BalanceCard(
    balance: Double,
    income: Double = 0.0,
    expense: Double = 0.0,
    isBalanceVisible: Boolean = true,
    onToggleVisibility: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currencyCode = LocalCurrencyCode.current
    val haptic = LocalHapticFeedback.current

    val isDark = LocalIsDark.current
    val gradientColors = if (isDark) {
        listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceContainer)
    } else {
        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
    }

    val contentColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CashlyTheme.dimensions.cornerLarge),
        elevation = CardDefaults.cardElevation(defaultElevation = CashlyTheme.dimensions.elevationMedium)
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(colors = gradientColors))
                .padding(CashlyTheme.spacing.large)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.total_balance),
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleVisibility()
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isBalanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isBalanceVisible) stringResource(R.string.hide_balance_desc) else stringResource(R.string.show_balance_desc),
                            tint = contentColor.copy(alpha = 0.7f)
                        )
                    }
                }
                Text(
                    text = if (isBalanceVisible) CurrencyUtils.formatCurrency(balance, currencyCode) else "••••",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp
                    ),
                    color = contentColor
                )
                
                Spacer(modifier = Modifier.height(CashlyTheme.spacing.large))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceItem(
                        label = stringResource(R.string.income),
                        amount = income,
                        icon = "↑",
                        color = if (isDark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        isVisible = isBalanceVisible,
                        contentColor = contentColor
                    )
                    BalanceItem(
                        label = stringResource(R.string.expenses),
                        amount = expense,
                        icon = "↓",
                        color = MaterialTheme.colorScheme.error,
                        isVisible = isBalanceVisible,
                        contentColor = contentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceItem(
    label: String,
    amount: Double,
    icon: String,
    color: Color,
    isVisible: Boolean,
    contentColor: Color
) {
    val currencyCode = LocalCurrencyCode.current
    
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor.copy(alpha = 0.7f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = icon,
                color = color,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(CashlyTheme.spacing.extraSmall))
            Text(
                text = if (isVisible) CurrencyUtils.formatCurrency(amount, currencyCode) else "••••",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor
            )
        }
    }
}
