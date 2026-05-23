package com.example.tableapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tableapplication.ui.screens.AdminScreen
import com.example.tableapplication.ui.screens.MainScreen
import com.example.tableapplication.ui.screens.SettingsScreen
import com.example.tableapplication.ui.viewmodel.AdminViewModel
import com.example.tableapplication.ui.viewmodel.ScheduleViewModel
import com.example.tableapplication.ui.viewmodel.SettingsViewModel

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Route.Main.route
    ) {
        composable(Route.Main.route) {
            val vm: ScheduleViewModel = hiltViewModel()
            MainScreen(
                viewModel = vm,
                onOpenSettings = { navController.navigate(Route.Settings.route) },
                onOpenAdmin = { navController.navigate(Route.Admin.route) }
            )
        }

        composable(Route.Settings.route) {
            val vm: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Route.Admin.route) {
            val vm: AdminViewModel = hiltViewModel()
            AdminScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

sealed class Route(val route: String) {
    data object Main : Route("main")
    data object Settings : Route("settings")
    data object Admin : Route("admin")
}
