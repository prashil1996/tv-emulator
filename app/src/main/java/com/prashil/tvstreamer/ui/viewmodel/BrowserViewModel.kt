package com.prashil.tvstreamer.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prashil.tvstreamer.data.model.BrowserShortcut
import com.prashil.tvstreamer.data.model.MediaBookmark
import com.prashil.tvstreamer.data.repository.ContinueWatchingRepository
import com.prashil.tvstreamer.data.repository.FavoritesRepository
import com.prashil.tvstreamer.data.repository.SettingsRepository
import com.prashil.tvstreamer.domain.manager.AdBlockManager
import com.prashil.tvstreamer.domain.manager.WebViewManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BrowserUiState(
    val pageTitle: String = "",
    val currentUrl: String = "",
    val pendingUrl: String? = null,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isLoading: Boolean = true,
    val isFavorite: Boolean = false,
    val blockedRequestCount: Long = 0,
)

private data class BrowserSessionState(
    val pageTitle: String = "",
    val currentUrl: String = "",
    val pendingUrl: String? = null,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isLoading: Boolean = true,
)

@HiltViewModel
class BrowserViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val settingsRepository: SettingsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val continueWatchingRepository: ContinueWatchingRepository,
    val webViewManager: WebViewManager,
    val adBlockManager: AdBlockManager,
) : ViewModel() {

    private val initialUrl = savedStateHandle.get<String?>("url")
    private val sessionState = MutableStateFlow(
        BrowserSessionState(
            currentUrl = initialUrl.orEmpty(),
            pendingUrl = initialUrl,
        ),
    )

    val uiState: StateFlow<BrowserUiState> = combine(
        settingsRepository.settings,
        favoritesRepository.observeFavorites(),
        sessionState,
    ) { settings, favorites, session ->
        val currentUrl = session.currentUrl.ifBlank { settings.websiteConfig.homeUrl }
        BrowserUiState(
            pageTitle = session.pageTitle,
            currentUrl = currentUrl,
            pendingUrl = session.pendingUrl ?: currentUrl,
            canGoBack = session.canGoBack,
            canGoForward = session.canGoForward,
            isLoading = session.isLoading,
            isFavorite = favorites.any { it.destinationUrl == currentUrl },
            blockedRequestCount = settings.adBlockSettings.blockedRequestCount,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BrowserUiState(currentUrl = initialUrl.orEmpty(), pendingUrl = initialUrl),
    )

    fun warmUpAdBlock() {
        viewModelScope.launch { adBlockManager.warmUp() }
    }

    fun onPageStarted(url: String) {
        sessionState.value = sessionState.value.copy(currentUrl = url, isLoading = true)
    }

    fun onPageFinished(
        title: String,
        url: String,
        canGoBack: Boolean,
        canGoForward: Boolean,
    ) {
        sessionState.value = sessionState.value.copy(
            pageTitle = title,
            currentUrl = url,
            canGoBack = canGoBack,
            canGoForward = canGoForward,
            isLoading = false,
        )
    }

    fun onPendingNavigationConsumed() {
        sessionState.value = sessionState.value.copy(pendingUrl = null)
    }

    fun resolveShortcut(shortcut: BrowserShortcut): String? {
        val config = settingsRepository.snapshot().websiteConfig
        return when (shortcut) {
            BrowserShortcut.HOME -> config.homeUrl
            BrowserShortcut.SEARCH -> config.searchUrl
            BrowserShortcut.MOVIES -> config.moviesUrl
            BrowserShortcut.TV_SHOWS -> config.tvShowsUrl
        }.takeIf { webViewManager.canNavigateTo(it) }
    }

    fun onBlockedRequest() {
        viewModelScope.launch { settingsRepository.incrementBlockedRequests() }
    }

    fun onPlaybackProgress(
        title: String,
        url: String,
        positionSeconds: Double,
        durationSeconds: Double,
    ) {
        if (url.isBlank() || durationSeconds <= 0.0) return
        viewModelScope.launch {
            continueWatchingRepository.saveProgress(
                mediaId = mediaIdFor(url),
                title = title.ifBlank { "Video" },
                destinationUrl = url,
                playbackPositionMs = (positionSeconds * 1000).toLong(),
                durationMs = (durationSeconds * 1000).toLong(),
            )
        }
    }

    fun toggleFavorite() {
        val current = uiState.value
        if (current.currentUrl.isBlank()) return
        viewModelScope.launch {
            favoritesRepository.toggle(
                MediaBookmark(
                    id = mediaIdFor(current.currentUrl),
                    title = current.pageTitle.ifBlank { current.currentUrl },
                    destinationUrl = current.currentUrl,
                    subtitle = "Saved from browser",
                ),
            )
        }
    }

    private fun mediaIdFor(url: String): String = url.lowercase()
}
