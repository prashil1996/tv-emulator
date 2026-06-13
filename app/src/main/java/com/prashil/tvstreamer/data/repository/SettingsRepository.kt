package com.prashil.tvstreamer.data.repository

import com.prashil.tvstreamer.data.local.datastore.SettingsManager
import com.prashil.tvstreamer.data.model.AdBlockSettings
import com.prashil.tvstreamer.data.model.AppSettings
import com.prashil.tvstreamer.data.model.UiPreferences
import com.prashil.tvstreamer.data.model.WebsiteConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val settingsManager: SettingsManager,
) {
    val settings: Flow<AppSettings> = settingsManager.settings

    fun snapshot(): AppSettings = runBlocking { settings.first() }

    fun defaults(): Flow<AppSettings> = flowOf(AppSettings())

    suspend fun updateWebsiteConfig(config: WebsiteConfig) {
        settingsManager.update { it.copy(websiteConfig = config) }
    }

    suspend fun updateAdBlockSettings(transform: (AdBlockSettings) -> AdBlockSettings) {
        settingsManager.update { current ->
            current.copy(adBlockSettings = transform(current.adBlockSettings))
        }
    }

    suspend fun updateUiPreferences(transform: (UiPreferences) -> UiPreferences) {
        settingsManager.update { current ->
            current.copy(uiPreferences = transform(current.uiPreferences))
        }
    }

    suspend fun incrementBlockedRequests() {
        updateAdBlockSettings { settings ->
            settings.copy(blockedRequestCount = settings.blockedRequestCount + 1)
        }
    }

    suspend fun markFilterListsUpdated(timestampMillis: Long) {
        updateAdBlockSettings { settings ->
            settings.copy(lastFilterUpdateEpochMillis = timestampMillis)
        }
    }

    suspend fun clearBrowserPreferences() {
        settingsManager.reset()
    }
}
