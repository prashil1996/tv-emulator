package com.prashil.tvstreamer.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.prashil.tvstreamer.ui.navigation.TvNavHost

@Composable
fun TvStreamerApp() {
    val navController = rememberNavController()
    TvNavHost(navController = navController)
}
