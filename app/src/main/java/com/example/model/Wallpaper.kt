package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

data class Wallpaper(
  val id: String,
  val title: String,
  val thumbnailUrl: String,
  val fullUrl: String,
  val resolution: String,
  val width: Int,
  val height: Int,
  val categoryLabel: String,
  val source: String,
  val accentColorHex: String = "#8B5CF6",
  val views: Int = 0,
  val favoritesCount: Int = 0,
  val fileSizeBytes: Long = 0L,
  @DrawableRes val localDrawableRes: Int? = null,
) {
  val isFourK: Boolean
    get() = width >= 3840 || height >= 2160

  val qualityBadge: String
    get() =
      when {
        width >= 3840 || height >= 3840 -> "4K"
        width >= 2560 || height >= 2560 -> "2K"
        else -> "HD"
      }

  val aspectRatio: Float
    get() =
      if (width > 0 && height > 0) {
        (width.toFloat() / height.toFloat()).coerceIn(0.55f, 1.4f)
      } else {
        0.68f
      }
}

enum class HomeFeedTab(
  val id: String,
  val label: String,
  val sorting: String,
  val topRange: String? = null,
) {
  TODAYS_NEW("todays_new", "Today's New", "date_added"),
  FEATURED("featured", "Featured", "toplist", "1M"),
  POPULAR("popular", "Popular", "views"),
  TRENDING("trending", "Trending", "favorites"),
}

enum class AnimeCategory(
  val id: String,
  val title: String,
  val subtitle: String,
  val wallhavenQuery: String,
  val wallhavenCategories: String,
  val atleastResolution: String? = null,
  val fallbackEndpoint: String? = null,
  val accentHex: Long,
  @DrawableRes val coverDrawableRes: Int? = null,
) {
  ANIME_BOY(
    id = "anime_boy",
    title = "Anime Boy",
    subtitle = "Shadow warriors & cool protagonists",
    wallhavenQuery = "anime boy",
    wallhavenCategories = "010",
    fallbackEndpoint = "husbando",
    accentHex = 0xFF38BDF8,
    coverDrawableRes = R.drawable.hero_cool_warrior_1797573941184,
  ),
  ANIME_GIRL(
    id = "anime_girl",
    title = "Anime Girl",
    subtitle = "Vibrant heroines & ethereal art",
    wallhavenQuery = "anime girl",
    wallhavenCategories = "010",
    fallbackEndpoint = "waifu",
    accentHex = 0xFFF43F5E,
  ),
  SPIDER_MAN_ANIME(
    id = "spider_man_anime",
    title = "Spider-Man Anime",
    subtitle = "Web-slinging spider-verse art",
    wallhavenQuery = "spider-man",
    wallhavenCategories = "110",
    accentHex = 0xFFEF4444,
  ),
  NARUTO(
    id = "naruto",
    title = "Naruto",
    subtitle = "Shinobi legends & chakra glow",
    wallhavenQuery = "naruto",
    wallhavenCategories = "010",
    accentHex = 0xFFF97316,
  ),
  DARK_ANIME(
    id = "dark_anime",
    title = "Dark Anime",
    subtitle = "Noir blades & crimson nights",
    wallhavenQuery = "dark anime",
    wallhavenCategories = "010",
    accentHex = 0xFF8B5CF6,
    coverDrawableRes = R.drawable.hero_dark_samurai_1797573939677,
  ),
  COOL_ANIME(
    id = "cool_anime",
    title = "Cool Anime",
    subtitle = "Neon aesthetic & cinematic skies",
    wallhavenQuery = "cool anime",
    wallhavenCategories = "010",
    fallbackEndpoint = "kitsune",
    accentHex = 0xFFA855F7,
    coverDrawableRes = R.drawable.hero_anime_city_1797573940749,
  ),
  GAMING_WALLPAPERS(
    id = "gaming_wallpapers",
    title = "Gaming Wallpapers",
    subtitle = "Cybernetic rigs & battle arenas",
    wallhavenQuery = "gaming",
    wallhavenCategories = "110",
    accentHex = 0xFF22D3EE,
    coverDrawableRes = R.drawable.hero_gaming_mecha_1797573941519,
  ),
  FOUR_K_WALLPAPERS(
    id = "4k_wallpapers",
    title = "4K Wallpapers",
    subtitle = "Ultra-crisp 3840x2160+ artwork",
    wallhavenQuery = "anime",
    wallhavenCategories = "010",
    atleastResolution = "3840x2160",
    accentHex = 0xFF10B981,
  );

  companion object {
    fun fromId(id: String): AnimeCategory =
      entries.firstOrNull { it.id == id } ?: COOL_ANIME
  }
}

enum class WallpaperTarget(val label: String) {
  HOME("Home Screen"),
  LOCK("Lock Screen"),
  BOTH("Home & Lock Screen"),
}
