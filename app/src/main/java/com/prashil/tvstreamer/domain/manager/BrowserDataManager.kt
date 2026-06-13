package com.prashil.tvstreamer.domain.manager

interface BrowserDataManager {
    suspend fun clearCookies()
    suspend fun clearWebStorage()
    suspend fun resetAll()
}
