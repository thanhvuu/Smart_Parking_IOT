package com.example.smartparking.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartparking.presentation.customer.CustomerScreen
import com.example.smartparking.presentation.guard.GuardScreen
import com.example.smartparking.presentation.role_selection.RoleSelectionScreen

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.RoleSelection.route
    ) {
        composable(route = Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onSelectGuard = {
                    navController.navigate(Screen.Guard.route)
                },
                onSelectCustomer = {
                    navController.navigate(Screen.Customer.route)
                }
            )
        }

        composable(route = Screen.Guard.route) {
            GuardScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Customer.route) {
            CustomerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
