package com.tradelock.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tradelock.app.ui.screens.AccountsScreen
import com.tradelock.app.ui.screens.ActiveLockScreen
import com.tradelock.app.ui.screens.DashboardScreen
import com.tradelock.app.ui.screens.EmergencyAccessScreen
import com.tradelock.app.ui.screens.HistoryScreen
import com.tradelock.app.ui.screens.LockSetupScreen
import com.tradelock.app.ui.screens.SchedulesScreen
import com.tradelock.app.ui.screens.SettingsPermissionsScreen
import com.tradelock.app.ui.screens.SplashScreen
import com.tradelock.app.ui.theme.ObsidianBg
import com.tradelock.app.ui.theme.SurfaceSlate
import com.tradelock.app.ui.viewmodel.TradeLockViewModel

@Composable
fun TradeLockNavHost(viewModel: TradeLockViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    val showBottomBar = route in setOf("dashboard", "accounts", "lock_setup", "schedules", "history")

    Scaffold(
        containerColor = ObsidianBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = SurfaceSlate) {
                    NavigationBarItem(
                        selected = route == "dashboard",
                        onClick = { navController.navigate("dashboard") },
                        icon = { Icon(Icons.Default.Dashboard, null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = route == "accounts",
                        onClick = { navController.navigate("accounts") },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, null) },
                        label = { Text("Accounts") }
                    )
                    NavigationBarItem(
                        selected = route == "lock_setup",
                        onClick = { navController.navigate("lock_setup") },
                        icon = { Icon(Icons.Default.Lock, null) },
                        label = { Text("Lock") }
                    )
                    NavigationBarItem(
                        selected = route == "schedules",
                        onClick = { navController.navigate("schedules") },
                        icon = { Icon(Icons.Default.Schedule, null) },
                        label = { Text("Auto") }
                    )
                    NavigationBarItem(
                        selected = route == "history",
                        onClick = { navController.navigate("history") },
                        icon = { Icon(Icons.Default.History, null) },
                        label = { Text("History") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(padding)
        ) {
            composable("splash") {
                SplashScreen {
                    navController.navigate("dashboard") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
            composable("dashboard") {
                DashboardScreen(
                    state = state,
                    onQuickLock = { navController.navigate("lock_setup") },
                    onOpenActiveSession = { id -> navController.navigate("active_lock/$id") },
                    onOpenEmergencySession = { id -> navController.navigate("emergency/$id") },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }
            composable("accounts") {
                AccountsScreen(
                    state = state,
                    onAddAccount = viewModel::addAccount,
                    onUpdateAccount = viewModel::updateAccount,
                    onDeleteAccount = viewModel::deleteAccount
                )
            }
            composable("lock_setup") {
                LockSetupScreen(state = state) { account, minutes ->
                    viewModel.startManualLock(account, minutes) { sessionId ->
                        navController.navigate("active_lock/$sessionId")
                    }
                }
            }
            composable(
                "active_lock/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("sessionId") ?: return@composable
                val session = state.activeSessions.firstOrNull { it.id == id }
                ActiveLockScreen(
                    session = session,
                    nowMillis = state.nowMillis,
                    onEmergencyUnlock = { s ->
                        viewModel.useEmergencyUnlock(s) {
                            navController.navigate("emergency/${s.id}") {
                                popUpTo("active_lock/${s.id}") { inclusive = true }
                            }
                        }
                    },
                    onBack = { navController.navigate("dashboard") }
                )
            }
            composable(
                "emergency/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("sessionId") ?: return@composable
                val session = state.activeSessions.firstOrNull { it.id == id }
                EmergencyAccessScreen(
                    session = session,
                    nowMillis = state.nowMillis,
                    onLockAgain = { s ->
                        viewModel.lockAgain(s) {
                            navController.navigate("active_lock/${s.id}") {
                                popUpTo("emergency/${s.id}") { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable("schedules") {
                SchedulesScreen(
                    state = state,
                    onAddSchedule = viewModel::addSchedule,
                    onToggleSchedule = viewModel::toggleSchedule,
                    onDeleteSchedule = viewModel::deleteSchedule
                )
            }
            composable("history") {
                HistoryScreen(state = state)
            }
            composable("settings") {
                SettingsPermissionsScreen(
                    state = state,
                    onSelectMode = viewModel::setEnforcementMode,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
