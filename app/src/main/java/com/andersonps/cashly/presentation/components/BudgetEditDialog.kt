package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Category

@Composable
fun BudgetEditDialog(
    category: Category,
    onDismiss: () -> Unit,
    onConfirm: (Double?) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var budgetText by remember { mutableStateOf(category.monthlyBudget?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_budget_title, category.name)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.monthly_budget_label),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null || it == ".") budgetText = it },
                    label = { Text(stringResource(R.string.amount)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onConfirm(budgetText.toDoubleOrNull())
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
