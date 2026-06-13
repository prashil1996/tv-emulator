package com.prashil.tvstreamer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.prashil.tvstreamer.ui.screens.browser.BrowserScreen
import com.prashil.tvstreamer.ui.screens.home.HomeScreen
import com.prashil.tvstreamer.ui.screens.settings.SettingsScreen
import com.prashil.tvstreamer.ui.viewmodel.BrowserViewModel
import com.prashil.tvstreamer.ui.viewmodel.HomeViewModel
import com.prashil.tvstreamer.ui.viewmodel.SettingsViewModel

@Composable
fun TvNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Home.route,
    ) {
        composable(AppDestination.Home.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                onOpenSettings = { navController.navigate(AppDestination.Settings.route) },
                onOpenBrowser = { navController.navigate(AppDestination.browserRoute(it)) },
            )
        }
        composable(
            route = AppDestination.Browser.route,
            arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) {
            val viewModel: BrowserViewModel = hiltViewModel()
            BrowserScreen(
                viewModel = viewModel,
                onOpenSettings = { navController.navigate(AppDestination.Settings.route) },
            )
        }
        composable(AppDestination.Settings.route) {
            val viewModel: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
