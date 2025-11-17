package com.example.voice_expence_tracker.ui.navigation


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route:String,
    val label: String,
    val icon : ImageVector
){
    object Home : BottomNavItem("home","Home", Icons.Filled.Home)
    object Overview : BottomNavItem("overview","Overview",Icons.Filled.Assessment)
    object Settings : BottomNavItem("settings","Settings",Icons.Filled.Settings)
    object Profile : BottomNavItem("profile","Profile",Icons.Filled.Person)
}