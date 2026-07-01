package com.example.voice_expence_tracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.voice_expence_tracker.ui.screens.*

@Composable

fun BottomNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route,
        modifier = modifier
    ) {
        composable(BottomNavItem.Home.route) { HomeScreen(navController) }
        composable(BottomNavItem.Overview.route) { OverviewScreen() }
        composable(BottomNavItem.Settings.route) { SettingsScreen() }
        composable(BottomNavItem.Profile.route) { ProfileScreen() }

        // Your AddExpense screen
        composable("add_expense") {
            AddManually(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
