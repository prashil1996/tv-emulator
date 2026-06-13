package com.prashil.tvstreamer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prashil.tvstreamer.data.model.WebsiteConfig
import com.prashil.tvstreamer.data.repository.SettingsRepository
import com.prashil.tvstreamer.domain.manager.AdBlockManager
import com.prashil.tvstreamer.domain.manager.BrowserDataManager
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.DateFormat
import java.util.Date
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val homeUrl: String = "",
    val searchUrl: String = "",
    val moviesUrl: String = "",
    val tvShowsUrl: String = "",
    val allowedDomain: String = "",
    val adBlockEnabled: Boolean = true,
    val whitelistDomains: String = "",
    val customRules: String = "",
    val filterListUrls: String = "",
    val userAgent: String = "",
    val blockedRequestCount: Long = 0,
    val lastFilterUpdateText: String = "Never",
    val statusMessage: String = "",
)

private data class SettingsDraft(
    val homeUrl: String,
    val searchUrl: String,
    val moviesUrl: String,
    val tvShowsUrl: String,
    val allowedDomain: String,
    val adBlockEnabled: Boolean,
    val whitelistDomains: String,
    val customRules: String,
    val filterListUrls: String,
    val userAgent: String,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val browserDataManager: BrowserDataManager,
    private val adBlockManager: AdBlockManager,
) : ViewModel() {

    private val draft = MutableStateFlow<SettingsDraft?>(null)
    private val status = MutableStateFlow("")

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        draft,
        status,
    ) { settings, localDraft, statusMessage ->
        val effective = localDraft ?: SettingsDraft(
            homeUrl = settings.websiteConfig.homeUrl,
            searchUrl = settings.websiteConfig.searchUrl,
            moviesUrl = settings.websiteConfig.moviesUrl,
            tvShowsUrl = settings.websiteConfig.tvShowsUrl,
            allowedDomain = settings.websiteConfig.allowedDomain,
            adBlockEnabled = settings.adBlockSettings.enabled,
            whitelistDomains = settings.adBlockSettings.whitelistDomains.joinToString(","),
            customRules = settings.adBlockSettings.customRules.joinToString("\n"),
            filterListUrls = settings.adBlockSettings.filterListUrls.joinToString("\n"),
            userAgent = settings.uiPreferences.preferredUserAgent,
        )

        SettingsUiState(
            homeUrl = effective.homeUrl,
            searchUrl = effective.searchUrl,
            moviesUrl = effective.moviesUrl,
            tvShowsUrl = effective.tvShowsUrl,
            allowedDomain = effective.allowedDomain,
            adBlockEnabled = effective.adBlockEnabled,
            whitelistDomains = effective.whitelistDomains,
            customRules = effective.customRules,
            filterListUrls = effective.filterListUrls,
            userAgent = effective.userAgent,
            blockedRequestCount = settings.adBlockSettings.blockedRequestCount,
            lastFilterUpdateText = settings.adBlockSettings.lastFilterUpdateEpochMillis
                .takeIf { it > 0 }
                ?.let { DateFormat.getDateTimeInstance().format(Date(it)) }
                ?: "Never",
            statusMessage = statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onHomeUrlChanged(value: String) = updateDraft { copy(homeUrl = value) }
    fun onSearchUrlChanged(value: String) = updateDraft { copy(searchUrl = value) }
    fun onMoviesUrlChanged(value: String) = updateDraft { copy(moviesUrl = value) }
    fun onTvShowsUrlChanged(value: String) = updateDraft { copy(tvShowsUrl = value) }
    fun onAllowedDomainChanged(value: String) = updateDraft { copy(allowedDomain = value) }
    fun onAdBlockEnabledChanged(value: Boolean) = updateDraft { copy(adBlockEnabled = value) }
    fun onWhitelistDomainsChanged(value: String) = updateDraft { copy(whitelistDomains = value) }
    fun onCustomRulesChanged(value: String) = updateDraft { copy(customRules = value) }
    fun onFilterListUrlsChanged(value: String) = updateDraft { copy(filterListUrls = value) }
    fun onUserAgentChanged(value: String) = updateDraft { copy(userAgent = value) }

    fun save() {
        viewModelScope.launch {
            val current = uiState.value
            settingsRepository.updateWebsiteConfig(
                WebsiteConfig(
                    homeUrl = current.homeUrl.trim(),
                    searchUrl = current.searchUrl.trim(),
                    moviesUrl = current.moviesUrl.trim(),
                    tvShowsUrl = current.tvShowsUrl.trim(),
                    allowedDomain = current.allowedDomain.trim(),
                ),
            )
            settingsRepository.updateAdBlockSettings {
                it.copy(
                    enabled = current.adBlockEnabled,
                    whitelistDomains = current.whitelistDomains.split(",").map(String::trim).filter(String::isNotBlank).toSet(),
                    customRules = current.customRules.lines().map(String::trim).filter(String::isNotBlank).toSet(),
                    filterListUrls = current.filterListUrls.lines().map(String::trim).filter(String::isNotBlank).toSet(),
                )
            }
            settingsRepository.updateUiPreferences { prefs ->
                prefs.copy(preferredUserAgent = current.userAgent.trim())
            }
            draft.value = null
            status.value = "Settings saved"
        }
    }

    fun refreshFilterLists() {
        viewModelScope.launch {
            val current = uiState.value
            settingsRepository.updateWebsiteConfig(
                WebsiteConfig(
                    homeUrl = current.homeUrl.trim(),
                    searchUrl = current.searchUrl.trim(),
                    moviesUrl = current.moviesUrl.trim(),
                    tvShowsUrl = current.tvShowsUrl.trim(),
                    allowedDomain = current.allowedDomain.trim(),
                ),
            )
            settingsRepository.updateAdBlockSettings {
                it.copy(
                    enabled = current.adBlockEnabled,
                    whitelistDomains = current.whitelistDomains.split(",").map(String::trim).filter(String::isNotBlank).toSet(),
                    customRules = current.customRules.lines().map(String::trim).filter(String::isNotBlank).toSet(),
                    filterListUrls = current.filterListUrls.lines().map(String::trim).filter(String::isNotBlank).toSet(),
                )
            }
            settingsRepository.updateUiPreferences { prefs ->
                prefs.copy(preferredUserAgent = current.userAgent.trim())
            }
            draft.value = null
            val result = adBlockManager.refreshFilters()
            status.value = result.fold(
                onSuccess = { count -> "Filter lists updated: $count active rules" },
                onFailure = { error -> "Filter update failed: ${error.message}" },
            )
        }
    }

    fun clearCookies() {
        viewModelScope.launch {
            browserDataManager.clearCookies()
            status.value = "Cookies cleared"
        }
    }

    fun clearBrowserData() {
        viewModelScope.launch {
            browserDataManager.resetAll()
            status.value = "WebView data reset"
        }
    }

    private fun updateDraft(transform: SettingsDraft.() -> SettingsDraft) {
        val current = uiState.value
        draft.update { existing ->
            val base = existing ?: SettingsDraft(
                homeUrl = current.homeUrl,
                searchUrl = current.searchUrl,
                moviesUrl = current.moviesUrl,
                tvShowsUrl = current.tvShowsUrl,
                allowedDomain = current.allowedDomain,
                adBlockEnabled = current.adBlockEnabled,
                whitelistDomains = current.whitelistDomains,
                customRules = current.customRules,
                filterListUrls = current.filterListUrls,
                userAgent = current.userAgent,
            )
            transform(base)
        }
        status.value = ""
    }
}
