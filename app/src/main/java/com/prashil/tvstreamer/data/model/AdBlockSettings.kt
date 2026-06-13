package com.prashil.tvstreamer.data.model

data class AdBlockSettings(
    val enabled: Boolean = true,
    val whitelistDomains: Set<String> = emptySet(),
    val customRules: Set<String> = emptySet(),
    val filterListUrls: Set<String> = setOf("https://easylist.to/easylist/easylist.txt"),
    val blockedRequestCount: Long = 0,
    val lastFilterUpdateEpochMillis: Long = 0,
)
