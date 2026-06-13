package com.prashil.tvstreamer.data.local.datastore

import com.prashil.tvstreamer.data.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsManager {
    val settings: Flow<AppSettings>
    suspend fun update(transform: (AppSettings) -> AppSettings)
    suspend fun reset()
}
