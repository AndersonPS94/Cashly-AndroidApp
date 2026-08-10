package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.core.theme.LocalIsDark
import com.andersonps.cashly.presentation.util.getLocalizedCategoryName
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import com.andersonps.cashly.presentation.util.hapticClickable

@Composable
fun DesignSegmentedToggle(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDark.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            ToggleButton(
                text = stringResource(R.string.expenses),
                isSelected = selectedType == TransactionType.EXPENSE,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playToggle(context)
                    onTypeSelected(TransactionType.EXPENSE)
                },
                modifier = Modifier.weight(1f)
            )
            ToggleButton(
                text = stringResource(R.string.income),
                isSelected = selectedType == TransactionType.INCOME,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    SoundEffectHelper.playToggle(context)
                    onTypeSelected(TransactionType.INCOME)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun DesignCategoryItem(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDark.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .size(72.dp)
                .hapticClickable(
                    hapticType = HapticFeedbackType.TextHandleMove,
                    onClick = onClick
                ),
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) {
                Color(category.color)
            } else {
                if (isDark) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = IconMapper.map(category.icon),
                    contentDescription = null,
                    tint = if (isSelected) {
                        if (isDark) Color.Black else Color.White
                    } else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = getLocalizedCategoryName(category.name, category.icon, category.isDefault),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) {
                if (isDark) Color.White else Color.Black
            } else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun ToggleButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDark.current
    Surface(
        modifier = modifier
            .height(44.dp)
            .hapticClickable(
                hapticType = HapticFeedbackType.LongPress,
                onClick = onClick
            ),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = if (isSelected) {
                    if (isDark) Color.Black else Color.White
                } else Color.Gray,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
