package com.prashil.tvstreamer.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prashil.tvstreamer.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09111A))
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        }
        item {
            SettingsCard("Website") {
                SettingsField("Home URL", state.homeUrl, viewModel::onHomeUrlChanged)
                SettingsField("Search URL", state.searchUrl, viewModel::onSearchUrlChanged)
                SettingsField("Movies URL", state.moviesUrl, viewModel::onMoviesUrlChanged)
                SettingsField("TV Shows URL", state.tvShowsUrl, viewModel::onTvShowsUrlChanged)
                SettingsField("Allowed Domain", state.allowedDomain, viewModel::onAllowedDomainChanged)
            }
        }
        item {
            SettingsCard("Ad Blocker") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Enabled", color = Color.White)
                    Switch(checked = state.adBlockEnabled, onCheckedChange = viewModel::onAdBlockEnabledChanged)
                }
                SettingsField("Whitelist domains", state.whitelistDomains, viewModel::onWhitelistDomainsChanged)
                SettingsField("Custom rules", state.customRules, viewModel::onCustomRulesChanged, minLines = 4)
                SettingsField("Filter list URLs", state.filterListUrls, viewModel::onFilterListUrlsChanged, minLines = 3)
                Text("Blocked requests: ${state.blockedRequestCount}", color = Color(0xFFE8B04B))
                Text("Last filter update: ${state.lastFilterUpdateText}", color = Color(0xFFC5D1DE))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AssistChip(onClick = viewModel::refreshFilterLists, label = { Text("Update filters") })
                    AssistChip(onClick = viewModel::save, label = { Text("Save settings") })
                }
            }
        }
        item {
            SettingsCard("Browser") {
                SettingsField("User agent", state.userAgent, viewModel::onUserAgentChanged)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AssistChip(onClick = viewModel::clearCookies, label = { Text("Clear cookies") })
                    AssistChip(onClick = viewModel::clearBrowserData, label = { Text("Reset WebView data") })
                    AssistChip(onClick = onBack, label = { Text("Back") })
                }
                if (state.statusMessage.isNotBlank()) {
                    Text(state.statusMessage, color = Color(0xFFE8B04B))
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF13202D), RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        content()
    }
}

@Composable
private fun SettingsField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = minLines,
    )
}
