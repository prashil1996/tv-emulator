package com.prashil.tvstreamer.domain.manager.impl

import android.net.Uri
import android.util.Log
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import com.prashil.tvstreamer.BuildConfig
import com.prashil.tvstreamer.data.local.adblock.FilterListCache
import com.prashil.tvstreamer.data.repository.SettingsRepository
import com.prashil.tvstreamer.domain.manager.AdBlockManager
import java.io.ByteArrayInputStream
import java.net.URL
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultAdBlockManager @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val filterListCache: FilterListCache,
) : AdBlockManager {

    private val blockedDomains = AtomicReference<Set<String>>(DEFAULT_RULES)
    private val blockedHints = listOf(
        "doubleclick",
        "googlesyndication",
        "adservice",
        "banner",
        "popup",
        "sponsor",
        "analytics",
        "tracking",
        "beacon",
    )

    override suspend fun warmUp() {
        val cached = filterListCache.read()
        if (cached.isNotBlank()) {
            blockedDomains.set(DEFAULT_RULES + parseFilterRules(cached))
        }
    }

    override suspend fun refreshFilters(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val urls = settingsRepository.snapshot().adBlockSettings.filterListUrls
            val downloaded = urls.joinToString("\n") { fetch(it) }
            val parsed = DEFAULT_RULES + parseFilterRules(downloaded) + settingsRepository.snapshot().adBlockSettings.customRules
            filterListCache.write(downloaded)
            blockedDomains.set(parsed)
            settingsRepository.markFilterListsUpdated(System.currentTimeMillis())
            parsed.size
        }
    }

    override fun shouldBlock(request: WebResourceRequest): Boolean {
        val settings = settingsRepository.snapshot().adBlockSettings
        if (!settings.enabled) return false
        val host = request.url.host.orEmpty()
        if (settings.whitelistDomains.any { host == it || host.endsWith(".$it") }) return false
        val requestUrl = request.url.toString()
        val matchesHint = blockedHints.any { hint ->
            host.contains(hint, ignoreCase = true) || requestUrl.contains(hint, ignoreCase = true)
        }
        val matchesRule = blockedDomains.get().any { rule ->
            host == rule || host.endsWith(".$rule") || requestUrl.contains(rule, ignoreCase = true)
        }
        val result = matchesHint || matchesRule
        if (result && BuildConfig.ENABLE_ADBLOCK_DEBUG_LOGS) {
            Log.d("AdBlock", "Blocked: $requestUrl")
        }
        return result
    }

    override fun createBlockedResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            ByteArrayInputStream(ByteArray(0)),
        )
    }

    override fun buildPageCleanupScript(): String = """
        (function() {
          const selectors = [
            '[id*="ad"]',
            '[class*="ad"]',
            '[id*="banner"]',
            '[class*="banner"]',
            '[id*="popup"]',
            '[class*="popup"]',
            '[id*="sponsored"]',
            '[class*="sponsored"]',
            'iframe[src*="ads"]',
            'video[autoplay][muted]'
          ];
          selectors.forEach(function(selector) {
            document.querySelectorAll(selector).forEach(function(node) {
              node.remove();
            });
          });
          const style = document.createElement('style');
          style.innerHTML = selectors.join(',') + '{display:none !important;visibility:hidden !important;}';
          document.head.appendChild(style);
        })();
    """.trimIndent()

    private fun parseFilterRules(contents: String): Set<String> {
        return contents.lineSequence()
            .mapNotNull { raw ->
                val line = raw.trim()
                when {
                    line.isBlank() -> null
                    line.startsWith("!") -> null
                    line.startsWith("@@") -> null
                    line.startsWith("||") -> line.removePrefix("||").substringBefore("^").substringBefore("/").takeIf(::looksLikeDomain)
                    line.startsWith("0.0.0.0 ") || line.startsWith("127.0.0.1 ") -> {
                        line.split(Regex("\\s+")).getOrNull(1)?.takeIf(::looksLikeDomain)
                    }
                    line.startsWith("|http") -> Uri.parse(line.removePrefix("|")).host?.takeIf(::looksLikeDomain)
                    else -> null
                }
            }
            .toSet()
    }

    private fun looksLikeDomain(value: String): Boolean = value.contains(".") && !value.contains("*")

    private fun fetch(url: String): String {
        val connection = URL(url).openConnection() as HttpsURLConnection
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private val DEFAULT_RULES = setOf(
            "doubleclick.net",
            "googlesyndication.com",
            "google-analytics.com",
            "googletagmanager.com",
            "adsystem.com",
            "taboola.com",
            "outbrain.com",
            "scorecardresearch.com",
        )
    }
}
