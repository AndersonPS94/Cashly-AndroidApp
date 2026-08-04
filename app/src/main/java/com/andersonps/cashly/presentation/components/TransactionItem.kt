package com.andersonps.cashly.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.presentation.theme.CashlyTheme
import com.andersonps.cashly.presentation.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.util.CurrencyUtils
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.presentation.util.hapticClickable
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionItem(
    transaction: Transaction,
    categoryName: String,
    categoryIcon: String,
    categoryColor: Long,
    onDelete: () -> Unit,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val currencyCode = LocalCurrencyCode.current
    val haptic = LocalHapticFeedback.current
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM", java.util.Locale.getDefault()) }

    val dismissState = rememberSwipeToDismissBoxState()
    
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onDelete()
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color by animateColorAsState(
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    else -> Color.Transparent
                }, label = "dismiss_color"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(CashlyTheme.dimensions.cornerLarge))
                    .background(color)
                    .padding(horizontal = CashlyTheme.spacing.large),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        },
        modifier = modifier.padding(vertical = CashlyTheme.spacing.extraSmall)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .hapticClickable { onClick() },
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(CashlyTheme.dimensions.cornerLarge),
            shadowElevation = CashlyTheme.dimensions.elevationSmall
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(CashlyTheme.spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Icon
                Surface(
                    modifier = Modifier.size(CashlyTheme.dimensions.iconLarge),
                    shape = CircleShape,
                    color = Color(categoryColor).copy(alpha = 0.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = IconMapper.map(categoryIcon),
                            contentDescription = null,
                            tint = Color(categoryColor),
                            modifier = Modifier.size(CashlyTheme.dimensions.iconSmall)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(CashlyTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(CashlyTheme.spacing.extraSmall))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(CashlyTheme.dimensions.cornerSmall)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = getLocalizedCategoryName(categoryName, categoryIcon).uppercase(),
                                modifier = Modifier.padding(horizontal = CashlyTheme.spacing.small, vertical = CashlyTheme.spacing.extraSmall / 2),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            if (transaction.attachmentPath != null) {
                                Icon(
                                    Icons.Default.AttachFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp).padding(end = CashlyTheme.spacing.extraSmall),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    val color = if (transaction.type == TransactionType.INCOME)
                        MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                    val prefix = if (transaction.type == TransactionType.INCOME) "+" else "-"
                    
                    Text(
                        text = prefix + CurrencyUtils.formatCurrency(transaction.amount, currencyCode),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        text = transaction.date.format(dateFormatter),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
