package com.example.voice_expence_tracker.ui.navigation

import androidx.compose.runtime.Composable
import com.example.voice_expence_tracker.ui.screens.HomeScreen
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.voice_expence_tracker.ui.screens.AddManually
import com.example.voice_expence_tracker.ui.screens.OverviewScreen
import com.example.voice_expence_tracker.ui.screens.ProfileScreen
import com.example.voice_expence_tracker.ui.screens.SettingsScreen


@Composable
fun BottomNavGraph(navController: NavHostController){
    NavHost(navController,startDestination = BottomNavItem.Home.route){
        composable(BottomNavItem.Home.route){ HomeScreen(navController) }
        composable(BottomNavItem.Overview.route){ OverviewScreen() }
        composable(BottomNavItem.Settings.route) { SettingsScreen() }
        composable(BottomNavItem.Profile.route) { ProfileScreen() }

        composable("add_expense"){
            AddManually (onBack = {navController.popBackStack()})
        }
    }
}