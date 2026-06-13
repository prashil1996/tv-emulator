package com.prashil.tvstreamer.ui.navigation

sealed class AppDestination(val route: String) {
    data object Home : AppDestination("home")
    data object Browser : AppDestination("browser?url={url}")
    data object Settings : AppDestination("settings")

    companion object {
        fun browserRoute(url: String?): String = "browser?url=${android.net.Uri.encode(url ?: "")}"
    }
}
