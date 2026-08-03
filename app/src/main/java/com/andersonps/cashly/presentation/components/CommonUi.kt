package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.theme.ExpenseRed
import com.andersonps.cashly.presentation.theme.IncomeGreen
import com.andersonps.cashly.presentation.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.util.CurrencyUtils

@Composable
fun AmountText(
    amount: Double,
    type: TransactionType?,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleLarge
) {
    val currencyCode = LocalCurrencyCode.current
    val color = when (type) {
        TransactionType.INCOME -> IncomeGreen
        TransactionType.EXPENSE -> ExpenseRed
        null -> MaterialTheme.colorScheme.onSurface
    }
    
    val prefix = when (type) {
        TransactionType.INCOME -> "+"
        TransactionType.EXPENSE -> "-"
        null -> ""
    }

    Text(
        text = prefix + CurrencyUtils.formatCurrency(amount, currencyCode),
        style = style.copy(fontWeight = FontWeight.Bold),
        color = color,
        modifier = modifier
    )
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        action?.invoke()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeExpenseToggle(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = selectedType == TransactionType.INCOME,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTypeSelected(TransactionType.INCOME)
            },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
        ) {
            Text(stringResource(R.string.income))
        }
        SegmentedButton(
            selected = selectedType == TransactionType.EXPENSE,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onTypeSelected(TransactionType.EXPENSE)
            },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
        ) {
            Text(stringResource(R.string.expenses))
        }
    }
}
