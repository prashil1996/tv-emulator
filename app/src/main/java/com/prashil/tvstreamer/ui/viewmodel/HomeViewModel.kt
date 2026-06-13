package com.prashil.tvstreamer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prashil.tvstreamer.data.model.MediaBookmark
import com.prashil.tvstreamer.data.repository.ContinueWatchingRepository
import com.prashil.tvstreamer.data.repository.FavoritesRepository
import com.prashil.tvstreamer.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeSectionUiState(
    val title: String,
    val items: List<MediaBookmark>,
)

data class HomeUiState(
    val allowedDomain: String = "",
    val sections: List<HomeSectionUiState> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    favoritesRepository: FavoritesRepository,
    continueWatchingRepository: ContinueWatchingRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.settings,
        favoritesRepository.observeFavorites(),
        continueWatchingRepository.observeEntries(),
    ) { settings, favorites, continueWatching ->
        val shortcuts = listOf(
            MediaBookmark("shortcut-home", "Home", destinationUrl = settings.websiteConfig.homeUrl, subtitle = "Main feed"),
            MediaBookmark("shortcut-search", "Search", destinationUrl = settings.websiteConfig.searchUrl, subtitle = "Jump to search"),
            MediaBookmark("shortcut-movies", "Movies", destinationUrl = settings.websiteConfig.moviesUrl, subtitle = "Browse films"),
            MediaBookmark("shortcut-tv", "TV Shows", destinationUrl = settings.websiteConfig.tvShowsUrl, subtitle = "Browse series"),
            MediaBookmark("shortcut-settings", "Settings", destinationUrl = SETTINGS_DESTINATION, subtitle = "Configure app"),
        )
        HomeUiState(
            allowedDomain = settings.websiteConfig.allowedDomain,
            sections = listOf(
                HomeSectionUiState("Continue Watching", continueWatching),
                HomeSectionUiState("Favorites", favorites),
                HomeSectionUiState("Browse", shortcuts),
            ).filter { it.items.isNotEmpty() },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    companion object {
        const val SETTINGS_DESTINATION = "app://settings"
    }
}
