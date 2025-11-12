package com.example.optihome.ai.presentation.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.optihome.ai.presentation.ui.auth.LoginScreen
import com.example.optihome.ai.presentation.ui.auth.RegisterScreen
import com.example.optihome.ai.presentation.ui.dashboard.DashboardScreen
import com.example.optihome.ai.presentation.ui.devices.DeviceDiscoveryScreen
import com.example.optihome.ai.presentation.ui.devices.DeviceListScreen
import com.example.optihome.ai.presentation.ui.energy.EnergyMonitorScreen

/**
 * Navigation Graph for OptiHome AI
 * Defines all app routes and navigation logic
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = "login"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Authentication Flow
        composable("login") {
            LoginScreen(navController = navController)
        }

        composable("register") {
            RegisterScreen(navController = navController)
        }

        // Main App Flow
        composable("dashboard") {
            DashboardScreen(navController = navController)
        }

        composable("devices") {
            DeviceListScreen(navController = navController)
        }

        composable("add_device") {
            DeviceDiscoveryScreen(navController = navController)
        }

        composable(
            route = "device_details/{deviceId}",
            arguments = listOf(navArgument("deviceId") { type = NavType.LongType })
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getLong("deviceId") ?: 0L
            // DeviceDetailsScreen(navController = navController, deviceId = deviceId)
        }

        composable("energy_details") {
            EnergyMonitorScreen(navController = navController)
        }

        composable("automation") {
            // AutomationRulesScreen(navController = navController)
        }

        composable("create_rule") {
            // CreateRuleScreen(navController = navController)
        }

        composable(
            route = "edit_rule/{ruleId}",
            arguments = listOf(navArgument("ruleId") { type = NavType.LongType })
        ) { backStackEntry ->
            val ruleId = backStackEntry.arguments?.getLong("ruleId") ?: 0L
            // EditRuleScreen(navController = navController, ruleId = ruleId)
        }

        composable("notifications") {
            // NotificationsScreen(navController = navController)
        }

        composable("ai_predictions") {
            // AIPredictionsScreen(navController = navController)
        }

        composable("settings") {
            // SettingsScreen(navController = navController)
        }

        composable("admin") {
            // AdminDashboardScreen(navController = navController)
        }
    }
}