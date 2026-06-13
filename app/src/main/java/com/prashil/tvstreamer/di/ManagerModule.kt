package com.prashil.tvstreamer.di

import com.prashil.tvstreamer.domain.manager.BrowserDataManager
import com.prashil.tvstreamer.domain.manager.AdBlockManager
import com.prashil.tvstreamer.domain.manager.WebViewManager
import com.prashil.tvstreamer.domain.manager.impl.DefaultAdBlockManager
import com.prashil.tvstreamer.domain.manager.impl.DefaultBrowserDataManager
import com.prashil.tvstreamer.domain.manager.impl.DefaultWebViewManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ManagerModule {
    @Binds
    @Singleton
    abstract fun bindWebViewManager(impl: DefaultWebViewManager): WebViewManager

    @Binds
    @Singleton
    abstract fun bindAdBlockManager(impl: DefaultAdBlockManager): AdBlockManager

    @Binds
    @Singleton
    abstract fun bindBrowserDataManager(impl: DefaultBrowserDataManager): BrowserDataManager
}
