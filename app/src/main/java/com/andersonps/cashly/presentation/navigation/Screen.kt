package com.andersonps.cashly.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.andersonps.cashly.R

sealed class Screen(val route: String, @StringRes val resourceId: Int, val icon: ImageVector?) {
    object Splash : Screen("splash", R.string.splash, null)
    object Onboarding : Screen("onboarding", R.string.welcome, null)
    object Dashboard : Screen("dashboard", R.string.nav_dashboard, Icons.Default.Home)
    object Transactions : Screen("transactions", R.string.nav_transactions, Icons.AutoMirrored.Filled.List)
    object Categories : Screen("categories", R.string.nav_categories, Icons.Default.Category)
    object Settings : Screen("settings", R.string.nav_settings, Icons.Default.Settings)
    object AddTransaction : Screen("add_transaction?type={type}&id={id}", R.string.add_transaction, null) {
        fun createRoute(type: String = "EXPENSE", id: Int = -1) = "add_transaction?type=$type&id=$id"
    }
    object AddCategory : Screen("add_category?id={id}", R.string.add_category, null) {
        fun createRoute(id: Int = -1) = "add_category?id=$id"
    }
}
