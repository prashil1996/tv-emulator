package com.prashil.tvstreamer.data.local.adblock

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterListCache @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val cacheDir = File(context.filesDir, "adblock").apply { mkdirs() }
    private val cacheFile = File(cacheDir, "easylist-cache.txt")

    fun read(): String = if (cacheFile.exists()) cacheFile.readText() else ""

    fun write(contents: String) {
        cacheFile.writeText(contents)
    }
}
