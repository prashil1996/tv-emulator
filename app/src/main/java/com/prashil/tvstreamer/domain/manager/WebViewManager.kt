package com.prashil.tvstreamer.domain.manager

import android.webkit.WebView

interface WebViewManager {
    fun configure(webView: WebView)
    fun canNavigateTo(url: String): Boolean
    fun normalizeTargetUrl(url: String?): String?
}
