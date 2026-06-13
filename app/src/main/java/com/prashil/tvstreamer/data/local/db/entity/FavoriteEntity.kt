package com.prashil.tvstreamer.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val mediaId: String,
    val title: String,
    val artworkUrl: String,
    val destinationUrl: String,
    val addedAtMillis: Long,
)
