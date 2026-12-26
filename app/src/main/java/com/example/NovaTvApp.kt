package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.NovaTvDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.ChannelRepository

class NovaAppContainer(context: Application) {
    val database: NovaTvDatabase = NovaTvDatabase.getInstance(context)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(context)
    val channelRepository: ChannelRepository = ChannelRepository(
        channelDao = database.channelDao(),
        favoriteDao = database.favoriteChannelDao(),
        prefsRepo = preferencesRepository,
    )
}

class NovaTvApp : Application(), ImageLoaderFactory {
    lateinit var container: NovaAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = NovaAppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("novatv_logos"))
                    .maxSizeBytes(80L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
