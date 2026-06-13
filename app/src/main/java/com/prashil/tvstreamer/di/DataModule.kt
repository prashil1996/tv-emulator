package com.prashil.tvstreamer.di

import android.content.Context
import androidx.room.Room
import com.prashil.tvstreamer.data.local.datastore.DataStoreSettingsManager
import com.prashil.tvstreamer.data.local.datastore.SettingsManager
import com.prashil.tvstreamer.data.local.db.AppDatabase
import com.prashil.tvstreamer.data.local.db.dao.ContinueWatchingDao
import com.prashil.tvstreamer.data.local.db.dao.FavoriteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideSettingsManager(
        @ApplicationContext context: Context,
    ): SettingsManager = DataStoreSettingsManager(context)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "tv_streamer.db",
    ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideContinueWatchingDao(database: AppDatabase): ContinueWatchingDao = database.continueWatchingDao()
}
