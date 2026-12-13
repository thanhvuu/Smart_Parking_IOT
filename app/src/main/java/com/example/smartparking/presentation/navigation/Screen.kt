package com.example.smartparking.presentation.navigation

sealed class Screen(val route: String) {
    data object RoleSelection : Screen("role_selection")
    data object Guard : Screen("guard")
    data object Customer : Screen("customer")
}
