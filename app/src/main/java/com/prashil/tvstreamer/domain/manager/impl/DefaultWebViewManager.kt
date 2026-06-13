package com.prashil.tvstreamer.domain.manager.impl

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.prashil.tvstreamer.data.repository.SettingsRepository
import com.prashil.tvstreamer.domain.manager.WebViewManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultWebViewManager @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : WebViewManager {

    @SuppressLint("SetJavaScriptEnabled")
    override fun configure(webView: WebView) {
        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = false
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            databaseEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            builtInZoomControls = false
            displayZoomControls = false
            userAgentString = settingsRepository.snapshot().uiPreferences.preferredUserAgent
                .takeIf { it.isNotBlank() } ?: userAgentString
        }
        if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
            WebSettingsCompat.setSafeBrowsingEnabled(webView.settings, true)
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false
    }

    override fun canNavigateTo(url: String): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val allowedDomain = settingsRepository.snapshot().websiteConfig.allowedDomain
        return uri.scheme == "https" && (
            uri.host == allowedDomain || uri.host?.endsWith(".$allowedDomain") == true
        )
    }

    override fun normalizeTargetUrl(url: String?): String? {
        val candidate = url?.trim().orEmpty()
        if (candidate.isBlank()) return settingsRepository.snapshot().websiteConfig.homeUrl
        val normalized = if (candidate.startsWith("http://") || candidate.startsWith("https://")) {
            candidate
        } else {
            "https://$candidate"
        }
        return normalized.takeIf(::canNavigateTo)
    }
}
