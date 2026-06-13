package com.prashil.tvstreamer.ui.screens.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prashil.tvstreamer.data.model.BrowserShortcut
import com.prashil.tvstreamer.ui.viewmodel.BrowserUiState
import com.prashil.tvstreamer.ui.viewmodel.BrowserViewModel

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val latestState by rememberUpdatedState(state)
    var webView by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(Unit) {
        viewModel.warmUpAdBlock()
    }

    DisposableEffect(Unit) {
        onDispose {
            CookieManager.getInstance().flush()
            webView?.destroy()
        }
    }

    BackHandler(enabled = state.canGoBack) {
        webView?.goBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.MediaPlayPause -> {
                        webView?.evaluateJavascript(togglePlaybackScript(), null)
                        true
                    }
                    Key.MediaFastForward -> {
                        webView?.evaluateJavascript(seekPlaybackScript(30), null)
                        true
                    }
                    Key.MediaRewind -> {
                        webView?.evaluateJavascript(seekPlaybackScript(-15), null)
                        true
                    }
                    else -> false
                }
            },
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    keepScreenOn = true
                    addJavascriptInterface(PlaybackBridge(viewModel::onPlaybackProgress), "TvStreamerBridge")
                    viewModel.webViewManager.configure(this)
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            viewModel.onPageStarted(url.orEmpty())
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            CookieManager.getInstance().flush()
                            view.evaluateJavascript(viewModel.adBlockManager.buildPageCleanupScript(), null)
                            view.evaluateJavascript(videoHookScript(), null)
                            viewModel.onPageFinished(
                                title = view.title.orEmpty(),
                                url = url,
                                canGoBack = view.canGoBack(),
                                canGoForward = view.canGoForward(),
                            )
                        }

                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            return !viewModel.webViewManager.canNavigateTo(request.url.toString())
                        }

                        override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest): android.webkit.WebResourceResponse? {
                            if (viewModel.adBlockManager.shouldBlock(request)) {
                                viewModel.onBlockedRequest()
                                return viewModel.adBlockManager.createBlockedResponse()
                            }
                            return super.shouldInterceptRequest(view, request)
                        }
                    }
                    viewModel.webViewManager.normalizeTargetUrl(latestState.currentUrl)?.let(::loadUrl)
                    webView = this
                }
            },
            update = { current ->
                val pending = viewModel.webViewManager.normalizeTargetUrl(latestState.pendingUrl)
                if (!pending.isNullOrBlank() && pending != current.url) {
                    current.loadUrl(pending)
                    viewModel.onPendingNavigationConsumed()
                }
            },
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BrowserControls(
                state = state,
                onShortcut = { shortcut -> viewModel.resolveShortcut(shortcut)?.let { webView?.loadUrl(it) } },
                onBack = { if (webView?.canGoBack() == true) webView?.goBack() },
                onForward = { if (webView?.canGoForward() == true) webView?.goForward() },
                onReload = { webView?.reload() },
                onFavorite = viewModel::toggleFavorite,
                onSettings = onOpenSettings,
            )

            if (state.isLoading) {
                Surface(color = Color(0xCC101A27), tonalElevation = 0.dp) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator()
                        Text("Loading ${state.currentUrl}", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserControls(
    state: BrowserUiState,
    onShortcut: (BrowserShortcut) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onFavorite: () -> Unit,
    onSettings: () -> Unit,
) {
    Surface(color = Color(0xCC101A27)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(state.pageTitle.ifBlank { "TV Browser" }, style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(state.currentUrl, style = MaterialTheme.typography.bodySmall, color = Color(0xFFC5D1DE))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(BrowserShortcut.entries) { shortcut ->
                    AssistChip(onClick = { onShortcut(shortcut) }, label = { Text(shortcut.label) })
                }
                item { AssistChip(onClick = onBack, enabled = state.canGoBack, label = { Text("Back") }) }
                item { AssistChip(onClick = onForward, enabled = state.canGoForward, label = { Text("Forward") }) }
                item { AssistChip(onClick = onReload, label = { Text("Reload") }) }
                item { AssistChip(onClick = onFavorite, label = { Text(if (state.isFavorite) "Unfavorite" else "Favorite") }) }
                item { AssistChip(onClick = onSettings, label = { Text("Settings") }) }
            }
            Text("Blocked requests: ${state.blockedRequestCount}", color = Color(0xFFE8B04B))
        }
    }
}

private class PlaybackBridge(
    private val onPlaybackProgress: (String, String, Double, Double) -> Unit,
) {
    @JavascriptInterface
    fun onPlaybackProgress(title: String, url: String, positionSeconds: Double, durationSeconds: Double) {
        onPlaybackProgress(title, url, positionSeconds, durationSeconds)
    }
}

private fun videoHookScript(): String = """
    (function() {
      const bind = function(video) {
        if (!video || video.dataset.tvStreamerBound === '1') return;
        video.dataset.tvStreamerBound = '1';
        const emit = function() {
          if (!window.TvStreamerBridge) return;
          window.TvStreamerBridge.onPlaybackProgress(
            document.title || '',
            window.location.href,
            Number(video.currentTime || 0),
            Number(video.duration || 0)
          );
        };
        ['timeupdate','pause','ended','loadedmetadata'].forEach(function(name) {
          video.addEventListener(name, emit);
        });
      };
      document.querySelectorAll('video').forEach(bind);
    })();
""".trimIndent()

private fun togglePlaybackScript(): String = """
    (function() {
      const video = document.querySelector('video');
      if (!video) return;
      if (video.paused) { video.play(); } else { video.pause(); }
    })();
""".trimIndent()

private fun seekPlaybackScript(deltaSeconds: Int): String = """
    (function() {
      const video = document.querySelector('video');
      if (!video) return;
      video.currentTime = Math.max(0, (video.currentTime || 0) + ($deltaSeconds));
    })();
""".trimIndent()
