package com.prashil.tvstreamer.data.model

data class AppSettings(
    val websiteConfig: WebsiteConfig = WebsiteConfig(),
    val adBlockSettings: AdBlockSettings = AdBlockSettings(),
    val uiPreferences: UiPreferences = UiPreferences(),
)
