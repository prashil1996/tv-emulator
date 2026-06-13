package com.prashil.tvstreamer.domain.manager

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse

interface AdBlockManager {
    suspend fun warmUp()
    suspend fun refreshFilters(): Result<Int>
    fun shouldBlock(request: WebResourceRequest): Boolean
    fun createBlockedResponse(): WebResourceResponse
    fun buildPageCleanupScript(): String
}
