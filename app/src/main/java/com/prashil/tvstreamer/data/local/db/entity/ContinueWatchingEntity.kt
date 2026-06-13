package com.prashil.tvstreamer.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "continue_watching")
data class ContinueWatchingEntity(
    @PrimaryKey val mediaId: String,
    val title: String,
    val artworkUrl: String,
    val destinationUrl: String,
    val playbackPositionMs: Long,
    val durationMs: Long,
    val updatedAtMillis: Long,
)
