package com.prashil.tvstreamer.data.model

data class MediaBookmark(
    val id: String,
    val title: String,
    val artworkUrl: String = "",
    val destinationUrl: String,
    val subtitle: String = "",
    val progressFraction: Float = 0f,
)
