package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.CategoryBudgetProgress
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.util.CurrencyUtils
import com.andersonps.cashly.core.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.presentation.util.hapticClickable

@Composable
fun BudgetCard(
    budgets: List<CategoryBudgetProgress>,
    modifier: Modifier = Modifier,
    onBudgetClick: (Category) -> Unit = {}
) {
    if (budgets.isEmpty()) return

    val currencyCode = LocalCurrencyCode.current
    val expenseBudgets = budgets.filter { it.category.type == TransactionType.EXPENSE }
    
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.monthly_budgets),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
                
                if (expenseBudgets.isNotEmpty()) {
                    val totalBudget = expenseBudgets.sumOf { it.budget }
                    val totalSpent = expenseBudgets.sumOf { it.spent }
                    Text(
                        text = "Total: ${CurrencyUtils.formatCurrency(totalSpent, currencyCode)} / ${CurrencyUtils.formatCurrency(totalBudget, currencyCode)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (totalSpent > totalBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            budgets.forEach { budget ->
                BudgetItem(
                    progress = budget,
                    onClick = { onBudgetClick(budget.category) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BudgetItem(
    progress: CategoryBudgetProgress,
    onClick: () -> Unit = {}
) {
    val currencyCode = LocalCurrencyCode.current
    val progressColor = when {
        progress.percent >= 1.0f -> Color(0xFFE57373) // Red
        progress.percent >= 0.8f -> Color(0xFFFFB74D) // Yellow/Orange
        else -> Color(0xFF81C784) // Green
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .hapticClickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = Color(progress.category.color).copy(alpha = 0.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconMapper.map(progress.category.icon),
                            contentDescription = null,
                            tint = Color(progress.category.color),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = getLocalizedCategoryName(progress.category.name, progress.category.icon, progress.category.isDefault),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${CurrencyUtils.formatCurrency(progress.spent, currencyCode)} / ${CurrencyUtils.formatCurrency(progress.budget, currencyCode)}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.percent },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = progressColor,
            trackColor = progressColor.copy(alpha = 0.2f)
        )
    }
}
