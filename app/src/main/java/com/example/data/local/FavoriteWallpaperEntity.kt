package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Wallpaper

@Entity(tableName = "favorite_wallpapers")
data class FavoriteWallpaperEntity(
  @PrimaryKey val id: String,
  val title: String,
  val thumbnailUrl: String,
  val fullUrl: String,
  val resolution: String,
  val width: Int,
  val height: Int,
  val categoryLabel: String,
  val source: String,
  val accentColorHex: String,
  val views: Int,
  val favoritesCount: Int,
  val fileSizeBytes: Long,
  val localDrawableRes: Int? = null,
  val savedAt: Long = System.currentTimeMillis(),
) {
  fun toDomain(): Wallpaper =
    Wallpaper(
      id = id,
      title = title,
      thumbnailUrl = thumbnailUrl,
      fullUrl = fullUrl,
      resolution = resolution,
      width = width,
      height = height,
      categoryLabel = categoryLabel,
      source = source,
      accentColorHex = accentColorHex,
      views = views,
      favoritesCount = favoritesCount,
      fileSizeBytes = fileSizeBytes,
      localDrawableRes = localDrawableRes,
    )

  companion object {
    fun fromDomain(wallpaper: Wallpaper): FavoriteWallpaperEntity =
      FavoriteWallpaperEntity(
        id = wallpaper.id,
        title = wallpaper.title,
        thumbnailUrl = wallpaper.thumbnailUrl,
        fullUrl = wallpaper.fullUrl,
        resolution = wallpaper.resolution,
        width = wallpaper.width,
        height = wallpaper.height,
        categoryLabel = wallpaper.categoryLabel,
        source = wallpaper.source,
        accentColorHex = wallpaper.accentColorHex,
        views = wallpaper.views,
        favoritesCount = wallpaper.favoritesCount,
        fileSizeBytes = wallpaper.fileSizeBytes,
        localDrawableRes = wallpaper.localDrawableRes,
      )
  }
}
