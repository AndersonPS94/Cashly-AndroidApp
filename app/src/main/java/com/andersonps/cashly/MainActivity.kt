package com.andersonps.cashly

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.andersonps.cashly.presentation.util.NotificationHelper
import com.andersonps.cashly.presentation.util.ReminderWorker
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.first
import com.andersonps.cashly.presentation.MainViewModel
import com.andersonps.cashly.presentation.navigation.CashlyNavGraph
import com.andersonps.cashly.presentation.navigation.Screen
import com.andersonps.cashly.presentation.theme.CashlyTheme
import com.andersonps.cashly.presentation.util.BiometricAuthenticator
import com.andersonps.cashly.presentation.util.SoundEffectHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        NotificationHelper.createNotificationChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        lifecycleScope.launch {
            if (viewModel.isNotificationsEnabled.first()) {
                ReminderWorker.scheduleAll(this@MainActivity)
                com.andersonps.cashly.data.worker.BudgetWorker.schedule(this@MainActivity)
            }
        }

        enableEdgeToEdge()
        setContent {
            val currencyCode by viewModel.currencyCode.collectAsState()
            val themeMode by viewModel.themeMode.collectAsState()
            val primaryColor by viewModel.primaryColor.collectAsState()
            val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
            
            var isAuthenticated by remember { mutableStateOf(false) }
            val context = LocalContext.current
            val haptic = LocalHapticFeedback.current
            val biometricAuthenticator = remember { BiometricAuthenticator(context) }

            val biometricTitle = stringResource(R.string.biometric_title)
            val biometricSubtitle = stringResource(R.string.biometric_subtitle)

            LaunchedEffect(isBiometricEnabled) {
                if (isBiometricEnabled) {
                    biometricAuthenticator.authenticate(
                        activity = this@MainActivity,
                        title = biometricTitle,
                        subtitle = biometricSubtitle,
                        onSuccess = { isAuthenticated = true },
                        onError = { /* Handle error */ },
                        onFailed = { /* Failed attempt */ }
                    )
                } else {
                    isAuthenticated = true
                }
            }

            val windowSizeClass = calculateWindowSizeClass(this)
            val useNavRail = windowSizeClass.widthSizeClass > WindowWidthSizeClass.Compact

            CashlyTheme(
                currencyCode = currencyCode,
                themeMode = themeMode,
                primaryColorLong = primaryColor,
                windowSizeClass = windowSizeClass
            ) {
                if (isAuthenticated) {
                    val navController = rememberNavController()
                    val items = listOf(
                        Screen.Dashboard,
                        Screen.Transactions,
                        Screen.Categories
                    )
                    
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    val showNav = items.any { it.route == currentDestination?.route }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        if (showNav && useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                header = {
                                    Box(
                                        modifier = Modifier.padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("💰", style = MaterialTheme.typography.headlineSmall)
                                    }
                                }
                            ) {
                                items.forEach { screen ->
                                    val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                    NavigationRailItem(
                                        icon = { 
                                            screen.icon?.let { 
                                                Icon(it, contentDescription = null) 
                                            } 
                                        },
                                        label = { Text(stringResource(screen.resourceId)) },
                                        selected = isSelected,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            SoundEffectHelper.playNavigation(context)
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            contentWindowInsets = WindowInsets.navigationBars,
                            bottomBar = {
                                if (showNav && !useNavRail) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 8.dp,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        items.forEach { screen ->
                                            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                            NavigationBarItem(
                                                icon = { 
                                                    screen.icon?.let { 
                                                        Icon(
                                                            it, 
                                                            contentDescription = null,
                                                            tint = if (isSelected) MaterialTheme.colorScheme.primary 
                                                                   else MaterialTheme.colorScheme.onSurfaceVariant
                                                        ) 
                                                    } 
                                                },
                                                label = { Text(stringResource(screen.resourceId)) },
                                                selected = isSelected,
                                                colors = NavigationBarItemDefaults.colors(
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    SoundEffectHelper.playNavigation(context)
                                                    navController.navigate(screen.route) {
                                                        popUpTo(navController.graph.findStartDestination().id) {
                                                            saveState = true
                                                        }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            CashlyNavGraph(
                                navController = navController,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
