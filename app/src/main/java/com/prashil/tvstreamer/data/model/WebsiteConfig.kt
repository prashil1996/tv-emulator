package com.prashil.tvstreamer.data.model

data class WebsiteConfig(
    val homeUrl: String = "https://cinehd.app/home",
    val searchUrl: String = "https://cinehd.app/search",
    val moviesUrl: String = "https://cinehd.app/movies",
    val tvShowsUrl: String = "https://cinehd.app/tv",
    val allowedDomain: String = "cinehd.app",
)
