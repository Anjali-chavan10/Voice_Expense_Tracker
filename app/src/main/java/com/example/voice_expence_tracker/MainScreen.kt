package com.example.voice_expence_tracker


import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.voice_expence_tracker.ui.components.BottomNAvigationBar
import com.example.voice_expence_tracker.ui.navigation.BottomNavGraph

@Composable
fun MainScreen(){
    val navController=rememberNavController()

    Scaffold (
        bottomBar = { BottomNAvigationBar(navController) }
    ){  innerPadding ->
        BottomNavGraph(navController=navController)

    }
}