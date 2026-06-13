package com.prashil.tvstreamer.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.prashil.tvstreamer.data.local.db.dao.ContinueWatchingDao
import com.prashil.tvstreamer.data.local.db.dao.FavoriteDao
import com.prashil.tvstreamer.data.local.db.entity.ContinueWatchingEntity
import com.prashil.tvstreamer.data.local.db.entity.FavoriteEntity

@Database(
    entities = [FavoriteEntity::class, ContinueWatchingEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun continueWatchingDao(): ContinueWatchingDao
}
