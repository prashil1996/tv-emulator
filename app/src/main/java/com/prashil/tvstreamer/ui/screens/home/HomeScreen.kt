package com.prashil.tvstreamer.ui.screens.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prashil.tvstreamer.data.model.MediaBookmark
import com.prashil.tvstreamer.ui.viewmodel.HomeSectionUiState
import com.prashil.tvstreamer.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onOpenBrowser: (String?) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF09111A), Color(0xFF152231), Color(0xFF09111A)),
                ),
            ),
        contentPadding = PaddingValues(32.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF1B334B), Color(0xFF0E1824), Color(0xFF111D2B)),
                            ),
                        )
                        .padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("TV Streamer", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Netflix-style Android TV browsing powered by a secure WebView, persistent sessions, and ad blocking enabled by default.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFD3DDEA),
                    )
                    Text(
                        "Allowed domain: ${state.allowedDomain}",
                        color = Color(0xFFE8B04B),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        items(state.sections) { section ->
            SectionRow(
                section = section,
                onOpen = { item ->
                    if (item.destinationUrl == HomeViewModel.SETTINGS_DESTINATION) onOpenSettings() else onOpenBrowser(item.destinationUrl)
                },
            )
        }
    }
}

@Composable
private fun SectionRow(
    section: HomeSectionUiState,
    onOpen: (MediaBookmark) -> Unit,
) {
    if (section.items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(section.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            items(section.items, key = { it.id + it.destinationUrl }) { item ->
                var focused by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(if (focused) 1.05f else 1f, label = "cardScale")

                Box(
                    modifier = Modifier
                        .width(220.dp)
                        .height(146.dp)
                        .scale(scale)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF213448), Color(0xFF13202D))),
                        )
                        .border(
                            width = if (focused) 2.dp else 1.dp,
                            color = if (focused) Color(0xFFE8B04B) else Color(0xFF355068),
                            shape = RoundedCornerShape(22.dp),
                        )
                        .onFocusChanged { focused = it.isFocused }
                        .clickable(onClick = { onOpen(item) })
                        .focusable()
                        .padding(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (item.subtitle.isNotBlank()) {
                            Text(item.subtitle, color = Color(0xFFC9D4E0), style = MaterialTheme.typography.bodySmall)
                        }
                        if (item.progressFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0xFF09111A)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(item.progressFraction)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFFE8B04B)),
                                )
                            }
                        }
                        Text("Open", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE8B04B))
                    }
                }
            }
        }
    }
}
