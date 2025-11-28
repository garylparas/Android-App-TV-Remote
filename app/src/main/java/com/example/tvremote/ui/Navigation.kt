package com.example.tvremote.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tvremote.ui.remote.RemoteScreen
import com.example.tvremote.ui.setup.SetupScreen

sealed class Screen(val route: String) {
    data object Setup : Screen("setup")
    data object Remote : Screen("remote")
}

@Composable
fun TvRemoteNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Setup.route
    ) {
        composable(Screen.Setup.route) {
            SetupScreen(
                onDeviceSelected = {
                    navController.navigate(Screen.Remote.route) {
                        popUpTo(Screen.Setup.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Remote.route) {
            RemoteScreen(
                onSettingsClick = {
                    navController.navigate(Screen.Setup.route)
                }
            )
        }
    }
}
