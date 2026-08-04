package com.andersonps.cashly.presentation.util

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

@Composable
fun Modifier.hapticClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: androidx.compose.ui.semantics.Role? = null,
    playSound: Boolean = true,
    hapticType: HapticFeedbackType = HapticFeedbackType.TextHandleMove,
    onClick: () -> Unit
): Modifier {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    return this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role
    ) {
        haptic.performHapticFeedback(hapticType)
        if (playSound) {
            SoundEffectHelper.playClick(context)
        }
        onClick()
    }
}
