package com.prashil.tvstreamer.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.prashil.tvstreamer.data.model.AdBlockSettings
import com.prashil.tvstreamer.data.model.AppSettings
import com.prashil.tvstreamer.data.model.UiPreferences
import com.prashil.tvstreamer.data.model.WebsiteConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreSettingsManager @Inject constructor(
    context: Context,
) : SettingsManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        corruptionHandler = null,
        migrations = emptyList(),
        scope = scope,
        produceFile = { context.preferencesDataStoreFile(DATASTORE_NAME) },
    )

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            AppSettings(
                websiteConfig = WebsiteConfig(
                    homeUrl = preferences[Keys.HOME_URL].orEmpty(),
                    searchUrl = preferences[Keys.SEARCH_URL].orEmpty(),
                    moviesUrl = preferences[Keys.MOVIES_URL].orEmpty(),
                    tvShowsUrl = preferences[Keys.TV_SHOWS_URL].orEmpty(),
                    allowedDomain = preferences[Keys.ALLOWED_DOMAIN],
                ),
                adBlockSettings = AdBlockSettings(
                    enabled = preferences[Keys.ADBLOCK_ENABLED] ?: true,
                    whitelistDomains = preferences[Keys.WHITELIST_DOMAINS]?.split(",")
                        ?.filter { it.isNotBlank() }
                        ?.toSet()
                        .orEmpty(),
                    customRules = preferences[Keys.CUSTOM_RULES]?.split("\n")
                        ?.filter { it.isNotBlank() }
                        ?.toSet()
                        .orEmpty(),
                    filterListUrls = preferences[Keys.FILTER_LIST_URLS]?.split("\n")
                        ?.filter { it.isNotBlank() }
                        ?.toSet()
                        ?.ifEmpty { setOf(DEFAULT_FILTER_LIST) }
                        ?: setOf(DEFAULT_FILTER_LIST),
                    blockedRequestCount = preferences[Keys.BLOCKED_REQUEST_COUNT] ?: 0,
                    lastFilterUpdateEpochMillis = preferences[Keys.LAST_FILTER_UPDATE] ?: 0,
                ),
                uiPreferences = UiPreferences(
                    preferredUserAgent = preferences[Keys.USER_AGENT].orEmpty(),
                    showDebugOverlay = preferences[Keys.DEBUG_OVERLAY] ?: false,
                ),
            )
        }

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { preferences ->
            val updated = transform(preferences.toAppSettings())
            preferences[Keys.HOME_URL] = updated.websiteConfig.homeUrl
            preferences[Keys.SEARCH_URL] = updated.websiteConfig.searchUrl
            preferences[Keys.MOVIES_URL] = updated.websiteConfig.moviesUrl
            preferences[Keys.TV_SHOWS_URL] = updated.websiteConfig.tvShowsUrl
            updated.websiteConfig.allowedDomain?.let { preferences[Keys.ALLOWED_DOMAIN] = it }
            preferences[Keys.ADBLOCK_ENABLED] = updated.adBlockSettings.enabled
            preferences[Keys.WHITELIST_DOMAINS] = updated.adBlockSettings.whitelistDomains.joinToString(",")
            preferences[Keys.CUSTOM_RULES] = updated.adBlockSettings.customRules.joinToString("\n")
            preferences[Keys.FILTER_LIST_URLS] = updated.adBlockSettings.filterListUrls.joinToString("\n")
            preferences[Keys.BLOCKED_REQUEST_COUNT] = updated.adBlockSettings.blockedRequestCount
            preferences[Keys.LAST_FILTER_UPDATE] = updated.adBlockSettings.lastFilterUpdateEpochMillis
            preferences[Keys.USER_AGENT] = updated.uiPreferences.preferredUserAgent
            preferences[Keys.DEBUG_OVERLAY] = updated.uiPreferences.showDebugOverlay
        }
    }

    override suspend fun reset() {
        dataStore.edit { it.clear() }
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        websiteConfig = WebsiteConfig(
            homeUrl = this[Keys.HOME_URL].orEmpty(),
            searchUrl = this[Keys.SEARCH_URL].orEmpty(),
            moviesUrl = this[Keys.MOVIES_URL].orEmpty(),
            tvShowsUrl = this[Keys.TV_SHOWS_URL].orEmpty(),
            allowedDomain = this[Keys.ALLOWED_DOMAIN],
        ),
        adBlockSettings = AdBlockSettings(
            enabled = this[Keys.ADBLOCK_ENABLED] ?: true,
            whitelistDomains = this[Keys.WHITELIST_DOMAINS]?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                .orEmpty(),
            customRules = this[Keys.CUSTOM_RULES]?.split("\n")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                .orEmpty(),
            filterListUrls = this[Keys.FILTER_LIST_URLS]?.split("\n")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?.ifEmpty { setOf(DEFAULT_FILTER_LIST) }
                ?: setOf(DEFAULT_FILTER_LIST),
            blockedRequestCount = this[Keys.BLOCKED_REQUEST_COUNT] ?: 0,
            lastFilterUpdateEpochMillis = this[Keys.LAST_FILTER_UPDATE] ?: 0,
        ),
        uiPreferences = UiPreferences(
            preferredUserAgent = this[Keys.USER_AGENT].orEmpty(),
            showDebugOverlay = this[Keys.DEBUG_OVERLAY] ?: false,
        ),
    )

    companion object {
        private const val DATASTORE_NAME = "tv_streamer_settings.preferences_pb"
        private const val DEFAULT_FILTER_LIST = "https://easylist.to/easylist/easylist.txt"
    }
}
