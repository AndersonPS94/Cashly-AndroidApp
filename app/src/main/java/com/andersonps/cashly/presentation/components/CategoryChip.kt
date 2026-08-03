package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.andersonps.cashly.domain.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    FilterChip(
        selected = isSelected,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        label = {
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelLarge
            )
        },
        leadingIcon = {
            Text(text = category.icon)
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(category.color).copy(alpha = 0.2f),
            selectedLabelColor = Color(category.color),
            selectedLeadingIconColor = Color(category.color)
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            selectedBorderColor = Color(category.color),
            selectedBorderWidth = 2.dp
        ),
        modifier = modifier.padding(horizontal = 4.dp)
    )
}
