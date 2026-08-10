package com.andersonps.cashly.presentation.components


import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.core.theme.CashlyTheme
import com.andersonps.cashly.core.theme.LocalCurrencyCode
import com.andersonps.cashly.presentation.util.CurrencyUtils
import com.andersonps.cashly.presentation.util.hapticClickable
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.filled.Edit
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionItem(
    transaction: Transaction,
    categoryName: String,
    categoryIcon: String,
    categoryColor: Long,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
    showHint: Boolean = false,
    onClick: () -> Unit = {},
) {
    val currencyCode = LocalCurrencyCode.current
    val haptic = LocalHapticFeedback.current
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM", java.util.Locale.getDefault()) }

    val dismissState = rememberSwipeToDismissBoxState()
    var isHintAnimating by remember { mutableStateOf(false) }
    var hintOffset by remember { mutableStateOf(0.dp) }

    val animatedHintOffset by animateDpAsState(
        targetValue = hintOffset,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "hint_offset"
    )

    // Peek animation logic (Tutorial)
    LaunchedEffect(showHint) {
        if (showHint) {
            isHintAnimating = true
            delay(500.milliseconds)
            
            // Peek Edit
            hintOffset = 60.dp
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(600.milliseconds)
            
            // Back to center
            hintOffset = 0.dp
            delay(300.milliseconds)
            
            // Peek Delete
            hintOffset = (-60).dp
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(600.milliseconds)
            
            // Back to center
            hintOffset = 0.dp
            delay(300.milliseconds)
            isHintAnimating = false
        }
    }
    
    LaunchedEffect(dismissState.currentValue) {
        if (isHintAnimating) return@LaunchedEffect
        
        when (dismissState.currentValue) {
            SwipeToDismissBoxValue.EndToStart -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onDelete()
                dismissState.snapTo(SwipeToDismissBoxValue.Settled)
            }
            SwipeToDismissBoxValue.StartToEnd -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onEdit()
                dismissState.snapTo(SwipeToDismissBoxValue.Settled)
            }
            else -> {}
        }
    }

    Box(modifier = modifier.padding(vertical = CashlyTheme.spacing.extraSmall)) {
        // Manual Background for Tutorial Peek
        if (isHintAnimating && animatedHintOffset != 0.dp) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(CashlyTheme.dimensions.cornerLarge))
            ) {
                if (animatedHintOffset > 0.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.5f)
                            .background(Color(0xFF2196F3))
                            .padding(start = 24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Icon(Icons.Default.Edit, null, tint = Color.White)
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.5f)
                            .background(Color(0xFFF44336))
                            .padding(end = 24.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Icon(Icons.Default.Delete, null, tint = Color.White)
                    }
                }
            }
        }

        SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = true,
            backgroundContent = {
                val direction = dismissState.dismissDirection
                val scale by animateFloatAsState(
                    if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 1.25f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "icon_scale"
                )
                val rotation by animateFloatAsState(
                    if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) 15f else 0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                    label = "icon_rotation"
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(CashlyTheme.dimensions.cornerLarge))
                ) {
                    // Left side (Edit - Blue)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(Color(0xFF2196F3))
                            .padding(start = 24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (direction == SwipeToDismissBoxValue.StartToEnd) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.edit),
                                tint = Color.White,
                                modifier = Modifier
                                    .scale(scale)
                                    .graphicsLayer { rotationZ = rotation }
                            )
                        }
                    }

                    // Right side (Delete - Red)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(Color(0xFFF44336))
                            .padding(end = 24.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (direction == SwipeToDismissBoxValue.EndToStart) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete),
                                tint = Color.White,
                                modifier = Modifier
                                    .scale(scale)
                                    .graphicsLayer { rotationZ = -rotation }
                            )
                        }
                    }
                }
            },
            modifier = Modifier.offset(x = animatedHintOffset)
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
                                    text = categoryName.uppercase(),
                                    modifier = Modifier.padding(
                                        horizontal = CashlyTheme.spacing.small,
                                        vertical = CashlyTheme.spacing.extraSmall / 2
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                if (transaction.attachmentPath != null) {
                                    Icon(
                                        Icons.Default.AttachFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp)
                                            .padding(end = CashlyTheme.spacing.extraSmall),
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
                            text = if (isVisible) {
                                prefix + CurrencyUtils.formatCurrency(
                                    transaction.amount,
                                    currencyCode
                                )
                            } else {
                                "••••••"
                            },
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
}
