package com.prashil.tvstreamer.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.prashil.tvstreamer.data.local.db.entity.ContinueWatchingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContinueWatchingDao {
    @Query("SELECT * FROM continue_watching ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<ContinueWatchingEntity>>

    @Query("SELECT * FROM continue_watching WHERE mediaId = :mediaId LIMIT 1")
    suspend fun findById(mediaId: String): ContinueWatchingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ContinueWatchingEntity)

    @Query("DELETE FROM continue_watching WHERE mediaId = :mediaId")
    suspend fun delete(mediaId: String)
}
