package com.prashil.tvstreamer.data.repository

import com.prashil.tvstreamer.data.local.db.entity.ContinueWatchingEntity
import com.prashil.tvstreamer.data.model.MediaBookmark
import com.prashil.tvstreamer.data.local.db.dao.ContinueWatchingDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContinueWatchingRepository @Inject constructor(
    private val continueWatchingDao: ContinueWatchingDao,
) {
    fun observeEntries(): Flow<List<MediaBookmark>> = continueWatchingDao.observeAll().map { items ->
        items.map {
            MediaBookmark(
                id = it.mediaId,
                title = it.title,
                artworkUrl = it.artworkUrl,
                destinationUrl = it.destinationUrl,
                subtitle = if (it.durationMs > 0) {
                    "${((it.playbackPositionMs * 100) / it.durationMs).coerceIn(0, 100)}% watched"
                } else {
                    "In progress"
                },
                progressFraction = if (it.durationMs > 0) {
                    (it.playbackPositionMs.toFloat() / it.durationMs.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                },
            )
        }
    }

    suspend fun saveProgress(
        mediaId: String,
        title: String,
        destinationUrl: String,
        artworkUrl: String = "",
        playbackPositionMs: Long,
        durationMs: Long,
    ) {
        continueWatchingDao.upsert(
            ContinueWatchingEntity(
                mediaId = mediaId,
                title = title,
                artworkUrl = artworkUrl,
                destinationUrl = destinationUrl,
                playbackPositionMs = playbackPositionMs,
                durationMs = durationMs,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }
}
