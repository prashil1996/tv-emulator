package com.prashil.tvstreamer.domain.manager.impl

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebViewDatabase
import com.prashil.tvstreamer.domain.manager.BrowserDataManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class DefaultBrowserDataManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : BrowserDataManager {

    override suspend fun clearCookies() = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { continuation ->
            CookieManager.getInstance().removeAllCookies {
                CookieManager.getInstance().flush()
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun clearWebStorage() = withContext(Dispatchers.IO) {
        WebStorage.getInstance().deleteAllData()
        WebViewDatabase.getInstance(context).clearFormData()
        WebViewDatabase.getInstance(context).clearHttpAuthUsernamePassword()
    }

    override suspend fun resetAll() {
        clearCookies()
        clearWebStorage()
    }
}
