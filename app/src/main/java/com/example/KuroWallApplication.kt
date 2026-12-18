package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.KuroWallDatabase
import com.example.data.remote.NetworkModule
import com.example.data.repository.WallpaperRepository

class KuroWallApplication : Application(), ImageLoaderFactory {

  val database: KuroWallDatabase by lazy { KuroWallDatabase.getInstance(this) }

  val repository: WallpaperRepository by lazy {
    WallpaperRepository(
      wallhavenApi = NetworkModule.wallhavenApi,
      nekosBestApi = NetworkModule.nekosBestApi,
      waifuImApi = NetworkModule.waifuImApi,
      favoriteDao = database.favoriteWallpaperDao(),
    )
  }

  override fun newImageLoader(): ImageLoader =
    ImageLoader.Builder(this)
      .okHttpClient(NetworkModule.okHttpClient)
      .memoryCache {
        MemoryCache.Builder(this)
          .maxSizePercent(0.25)
          .build()
      }
      .diskCache {
        DiskCache.Builder()
          .directory(cacheDir.resolve("image_cache"))
          .maxSizePercent(0.05)
          .build()
      }
      .crossfade(true)
      .build()
}
