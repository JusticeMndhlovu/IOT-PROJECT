package com.example.iotandmachinelearningmonitoringapp.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Chatbot : Screen("chatbot")
}