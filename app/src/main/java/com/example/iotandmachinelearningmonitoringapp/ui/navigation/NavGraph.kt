package com.example.iotandmachinelearningmonitoringapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.iotandmachinelearningmonitoringapp.ui.DashboardScreen
import com.example.iotandmachinelearningmonitoringapp.ui.screens.chatbot.ChatbotScreen
import com.example.iotandmachinelearningmonitoringapp.ui.screens.login.LoginScreen
import com.example.iotandmachinelearningmonitoringapp.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController)
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController)
        }
        composable(Screen.Chatbot.route) {
            ChatbotScreen(navController)
        }
    }
}
