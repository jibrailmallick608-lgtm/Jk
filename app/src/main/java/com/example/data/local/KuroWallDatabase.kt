package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [FavoriteWallpaperEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class KuroWallDatabase : RoomDatabase() {
  abstract fun favoriteWallpaperDao(): FavoriteWallpaperDao

  companion object {
    @Volatile
    private var instance: KuroWallDatabase? = null

    fun getInstance(context: Context): KuroWallDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          KuroWallDatabase::class.java,
          "kurowall_db",
        ).build().also { instance = it }
      }
  }
}
