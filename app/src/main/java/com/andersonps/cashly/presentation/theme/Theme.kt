package com.andersonps.cashly.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalCurrencyCode = staticCompositionLocalOf { "BRL" }
val LocalIsDark = staticCompositionLocalOf { false }

object CashlyTheme {
    val spacing: Spacing
        @Composable
        get() = LocalSpacing.current
    val dimensions: Dimensions
        @Composable
        get() = LocalDimensions.current
}

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF005322),
    onPrimaryContainer = PrimaryDark,
    secondary = IncomeBlueDesign,
    onSecondary = Color.White,
    tertiary = TertiaryDark,
    onTertiary = Color.Black,
    surface = NeutralDark,
    onSurface = TertiaryDark,
    background = SecondaryDark,
    onBackground = TertiaryDark,
    error = ExpenseRedDesign,
    onError = Color.White,
    surfaceContainer = NeutralDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = Color.White,
    primaryContainer = SecondaryLight,
    onPrimaryContainer = Color.Black,
    secondary = IncomeBlueDesign,
    onSecondary = Color.White,
    tertiary = TertiaryLight,
    onTertiary = Color.White,
    surface = NeutralLight,
    onSurface = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    error = ExpenseRedDesign,
    onError = Color.White,
    surfaceContainer = NeutralLight
)

@Composable
fun CashlyTheme(
    themeMode: String = "SYSTEM",
    currencyCode: String = "BRL",
    primaryColorLong: Long = 0xFF2E7D32,
    dynamicColor: Boolean = false,
    windowSizeClass: WindowSizeClass? = null,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val primaryColor = Color(primaryColorLong)
    
    val spacing = when (windowSizeClass?.widthSizeClass) {
        WindowWidthSizeClass.Compact -> Spacing(medium = 12.dp, large = 16.dp)
        WindowWidthSizeClass.Medium -> Spacing(medium = 16.dp, large = 24.dp)
        WindowWidthSizeClass.Expanded -> Spacing(medium = 24.dp, large = 32.dp)
        else -> Spacing()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme(
            primary = primaryColor,
            onPrimary = if (primaryColor.luminance() > 0.5f) Color.Black else Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.2f),
            onPrimaryContainer = primaryColor,
            secondary = IncomeBlueDesign,
            onSecondary = Color.White,
            tertiary = TertiaryDark,
            onTertiary = Color.Black,
            surface = NeutralDark,
            onSurface = TertiaryDark,
            background = SecondaryDark,
            onBackground = TertiaryDark,
            error = ExpenseRedDesign,
            onError = Color.White,
            surfaceContainer = NeutralDark
        )
        else -> lightColorScheme(
            primary = primaryColor,
            onPrimary = if (primaryColor.luminance() > 0.5f) Color.Black else Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.1f),
            onPrimaryContainer = primaryColor,
            secondary = IncomeBlueDesign,
            onSecondary = Color.White,
            tertiary = TertiaryLight,
            onTertiary = Color.White,
            surface = NeutralLight,
            onSurface = Color.Black,
            background = Color.White,
            onBackground = Color.Black,
            error = ExpenseRedDesign,
            onError = Color.White,
            surfaceContainer = NeutralLight
        )
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalCurrencyCode provides currencyCode,
        LocalIsDark provides darkTheme,
        LocalSpacing provides spacing,
        LocalDimensions provides Dimensions()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
