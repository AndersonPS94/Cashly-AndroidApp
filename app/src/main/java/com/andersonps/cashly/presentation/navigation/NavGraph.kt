package com.andersonps.cashly.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.andersonps.cashly.presentation.MainViewModel
import com.andersonps.cashly.presentation.screens.dashboard.DashboardScreen
import com.andersonps.cashly.presentation.screens.onboarding.OnboardingScreen
import com.andersonps.cashly.presentation.screens.transactions.TransactionsScreen
import com.andersonps.cashly.presentation.screens.add_transaction.AddTransactionScreen
import com.andersonps.cashly.presentation.screens.categories.AddCategoryScreen
import com.andersonps.cashly.presentation.screens.categories.CategoriesScreen
import com.andersonps.cashly.presentation.screens.settings.SettingsScreen
import com.andersonps.cashly.presentation.screens.splash.SplashScreen

import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink

@Composable
fun CashlyNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val isOnboardingCompleted by mainViewModel.isOnboardingCompleted.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(400)
            ) + fadeIn(animationSpec = tween(400))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = tween(400)
            ) + fadeOut(animationSpec = tween(400))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(400)
            ) + fadeIn(animationSpec = tween(400))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(400)
            ) + fadeOut(animationSpec = tween(400))
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                isOnboardingCompleted = isOnboardingCompleted,
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onSeeAllTransactions = { navController.navigate(Screen.Transactions.route) },
                onAddTransaction = { navController.navigate(Screen.AddTransaction.createRoute()) },
                onEditTransaction = { id -> navController.navigate(Screen.AddTransaction.createRoute(id = id)) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Transactions.route) {
            TransactionsScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddTransaction = { navController.navigate(Screen.AddTransaction.createRoute()) },
                onEditTransaction = { id -> navController.navigate(Screen.AddTransaction.createRoute(id = id)) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(
            route = Screen.AddTransaction.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("type") {
                    type = NavType.StringType
                    defaultValue = "EXPENSE"
                }
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "cashly://add_transaction?type={type}&id={id}" }
            )
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "EXPENSE"
            AddTransactionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Categories.route) {
            CategoriesScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddCategory = { id -> 
                    navController.navigate(Screen.AddCategory.createRoute(id = id ?: -1))
                },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.AddCategory.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            AddCategoryScreen(
                categoryId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
