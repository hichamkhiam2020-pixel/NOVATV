package com.example

import android.app.Application
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.HiTvDatabase
import com.example.data.local.HiTvPreferences
import com.example.data.network.NetworkMonitor
import com.example.data.network.SnrtIntegrationClient
import com.example.data.network.StreamHealthChecker
import com.example.data.repository.HiTvRepository

class HiTvContainer(application: Application) {
    val database: HiTvDatabase = HiTvDatabase.getInstance(application)
    val preferences: HiTvPreferences = HiTvPreferences(application)
    val snrtClient: SnrtIntegrationClient = SnrtIntegrationClient()
    val healthChecker: StreamHealthChecker = StreamHealthChecker()
    val networkMonitor: NetworkMonitor = NetworkMonitor(application)
    val repository: HiTvRepository = HiTvRepository(
        context = application.applicationContext,
        channelDao = database.channelDao(),
        favoriteDao = database.favoriteDao(),
        recentlyWatchedDao = database.recentlyWatchedDao(),
        movieDao = database.movieDao(),
        preferences = preferences,
        snrtClient = snrtClient,
        healthChecker = healthChecker,
    )
}

class HiTvApp : Application(), ImageLoaderFactory {
    lateinit var container: HiTvContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = HiTvContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .bitmapConfig(Bitmap.Config.RGB_565)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("hitv_logos"))
                    .maxSizeBytes(56L * 1024L * 1024L)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(120)
            .build()
    }
}
