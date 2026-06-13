package com.prashil.tvstreamer.data.repository

import com.prashil.tvstreamer.data.local.db.entity.FavoriteEntity
import com.prashil.tvstreamer.data.model.MediaBookmark
import com.prashil.tvstreamer.data.local.db.dao.FavoriteDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepository @Inject constructor(
    private val favoriteDao: FavoriteDao,
) {
    fun observeFavorites(): Flow<List<MediaBookmark>> = favoriteDao.observeAll().map { items ->
        items.map { it.toBookmark() }
    }

    suspend fun toggle(item: MediaBookmark): Boolean {
        val existing = favoriteDao.findById(item.id)
        return if (existing == null) {
            favoriteDao.upsert(
                FavoriteEntity(
                    mediaId = item.id,
                    title = item.title,
                    artworkUrl = item.artworkUrl,
                    destinationUrl = item.destinationUrl,
                    addedAtMillis = System.currentTimeMillis(),
                ),
            )
            true
        } else {
            favoriteDao.delete(item.id)
            false
        }
    }

    suspend fun isFavorite(mediaId: String): Boolean = favoriteDao.findById(mediaId) != null

    private fun FavoriteEntity.toBookmark(): MediaBookmark = MediaBookmark(
        id = mediaId,
        title = title,
        artworkUrl = artworkUrl,
        destinationUrl = destinationUrl,
        subtitle = "Favorite",
    )
}
