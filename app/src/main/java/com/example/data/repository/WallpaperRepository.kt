package com.example.data.repository

import com.example.data.local.FavoriteWallpaperDao
import com.example.data.local.FavoriteWallpaperEntity
import com.example.data.remote.NekosBestApi
import com.example.data.remote.WaifuImApi
import com.example.data.remote.WallhavenApi
import com.example.data.remote.WallhavenItemDto
import com.example.model.AnimeCategory
import com.example.model.HomeFeedTab
import com.example.model.Wallpaper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

data class WallpaperFetchResult(
  val items: List<Wallpaper>,
  val nextSeed: String?,
  val hasMore: Boolean,
)

class WallpaperRepository(
  private val wallhavenApi: WallhavenApi,
  private val nekosBestApi: NekosBestApi,
  private val waifuImApi: WaifuImApi,
  private val favoriteDao: FavoriteWallpaperDao,
) {
  private val catalogById = ConcurrentHashMap<String, Wallpaper>()

  val favoritesFlow: Flow<List<Wallpaper>> =
    favoriteDao.getAllFavorites().map { list ->
      list.map { entity ->
        val domain = entity.toDomain()
        catalogById[domain.id] = domain
        domain
      }
    }

  val favoriteIdsFlow: Flow<Set<String>> =
    favoriteDao.getFavoriteIds().map { it.toSet() }

  fun getWallpaperById(id: String): Wallpaper? = catalogById[id]

  suspend fun toggleFavorite(wallpaper: Wallpaper): Boolean {
    val currentlyFav = favoriteDao.isFavorite(wallpaper.id)
    if (currentlyFav) {
      favoriteDao.deleteFavoriteById(wallpaper.id)
      return false
    } else {
      favoriteDao.insertFavorite(FavoriteWallpaperEntity.fromDomain(wallpaper))
      return true
    }
  }

  suspend fun fetchHomeFeed(
    tab: HomeFeedTab,
    searchQuery: String,
    page: Int,
    forceRandomRefresh: Boolean,
    seed: String?,
    excludeUrls: Set<String> = emptySet(),
  ): Result<WallpaperFetchResult> {
    val trimmedQuery = searchQuery.trim()
    val effectiveSorting = if (forceRandomRefresh) "random" else tab.sorting
    val effectiveTopRange = if (forceRandomRefresh) null else tab.topRange
    val effectiveSeed = if (forceRandomRefresh) (seed ?: generateSeed()) else seed
    val categories = if (trimmedQuery.isNotEmpty()) "110" else "010"

    return fetchFromSources(
      query = trimmedQuery.ifEmpty { null },
      categories = categories,
      sorting = effectiveSorting,
      topRange = effectiveTopRange,
      atleast = null,
      seed = effectiveSeed,
      page = page,
      categoryLabel = if (trimmedQuery.isNotEmpty()) trimmedQuery else tab.label,
      fallbackEndpoint = if (tab == HomeFeedTab.TRENDING) "kitsune" else "waifu",
      excludeUrls = excludeUrls,
    )
  }

  suspend fun fetchCategoryWallpapers(
    category: AnimeCategory,
    page: Int,
    forceRandomRefresh: Boolean,
    seed: String?,
    excludeUrls: Set<String> = emptySet(),
  ): Result<WallpaperFetchResult> {
    val sorting = if (forceRandomRefresh) "random" else "toplist"
    val topRange = if (forceRandomRefresh) null else "6M"
    val effectiveSeed = if (forceRandomRefresh) (seed ?: generateSeed()) else seed

    return fetchFromSources(
      query = category.wallhavenQuery,
      categories = category.wallhavenCategories,
      sorting = sorting,
      topRange = topRange,
      atleast = category.atleastResolution,
      seed = effectiveSeed,
      page = page,
      categoryLabel = category.title,
      fallbackEndpoint = category.fallbackEndpoint ?: "neko",
      excludeUrls = excludeUrls,
    )
  }

  suspend fun fetchCategoryPreviewUrls(): Map<String, String> {
    val previews = mutableMapOf<String, String>()
    val usedUrls = mutableSetOf<String>()

    AnimeCategory.entries.forEach { category ->
      if (category.coverDrawableRes != null) return@forEach
      runCatching {
        val response = wallhavenApi.searchWallpapers(
          query = category.wallhavenQuery,
          categories = category.wallhavenCategories,
          purity = "100",
          sorting = "toplist",
          topRange = "6M",
          atleast = category.atleastResolution,
          page = 1,
        )
        val firstUnique = response.data
          .mapNotNull { it.thumbs?.large?.takeIf { url -> url.isNotBlank() && usedUrls.add(url) } }
          .firstOrNull()
        if (firstUnique != null) {
          previews[category.id] = firstUnique
        }
      }
    }
    return previews
  }

  private suspend fun fetchFromSources(
    query: String?,
    categories: String,
    sorting: String,
    topRange: String?,
    atleast: String?,
    seed: String?,
    page: Int,
    categoryLabel: String,
    fallbackEndpoint: String,
    excludeUrls: Set<String>,
  ): Result<WallpaperFetchResult> {
    val wallhavenResult = runCatching {
      val response = wallhavenApi.searchWallpapers(
        query = query,
        categories = categories,
        purity = "100",
        sorting = sorting,
        order = "desc",
        topRange = topRange,
        atleast = atleast,
        seed = seed,
        page = page,
      )
      val mapped = response.data.mapNotNull { dto ->
        dto.toWallpaper(categoryLabel)
      }
      val unique = deduplicate(mapped, excludeUrls)
      WallpaperFetchResult(
        items = unique,
        nextSeed = response.meta?.seed ?: seed,
        hasMore = (response.meta?.currentPage ?: page) < (response.meta?.lastPage ?: page),
      )
    }

    val primary = wallhavenResult.getOrNull()
    if (primary != null && primary.items.isNotEmpty()) {
      primary.items.forEach { catalogById[it.id] = it }
      return Result.success(primary)
    }

    // Retry broader Wallhaven query without topRange or atleast if specific search was empty
    if (primary != null && primary.items.isEmpty() && (topRange != null || atleast != null)) {
      val broadResult = runCatching {
        val response = wallhavenApi.searchWallpapers(
          query = query,
          categories = categories,
          purity = "100",
          sorting = "relevance",
          page = page,
        )
        val unique = deduplicate(
          response.data.mapNotNull { it.toWallpaper(categoryLabel) },
          excludeUrls,
        )
        WallpaperFetchResult(
          items = unique,
          nextSeed = response.meta?.seed,
          hasMore = (response.meta?.currentPage ?: page) < (response.meta?.lastPage ?: page),
        )
      }.getOrNull()

      if (broadResult != null && broadResult.items.isNotEmpty()) {
        broadResult.items.forEach { catalogById[it.id] = it }
        return Result.success(broadResult)
      }
    }

    // Secondary resilient fallback: Waifu.im + Nekos.best for strictly unique SFW anime images
    val fallbackItems = mutableListOf<Wallpaper>()

    runCatching {
      val nekos = nekosBestApi.getImages(endpoint = fallbackEndpoint, amount = 20)
      nekos.results.forEachIndexed { index, dto ->
        if (dto.url.isNotBlank()) {
          val w = dto.dimensions?.width ?: 1080
          val h = dto.dimensions?.height ?: 1600
          val id = "nb_${dto.url.hashCode()}_$index"
          fallbackItems.add(
            Wallpaper(
              id = id,
              title = dto.artistName?.takeIf { it.isNotBlank() }?.let { "$categoryLabel · $it" }
                ?: "$categoryLabel Art",
              thumbnailUrl = dto.url,
              fullUrl = dto.url,
              resolution = "${w}x${h}",
              width = w,
              height = h,
              categoryLabel = categoryLabel,
              source = "Nekos.best",
            )
          )
        }
      }
    }

    if (fallbackItems.size < 10) {
      runCatching {
        val tag = if (fallbackEndpoint == "husbando") "maid" else "waifu"
        val waifuRes = waifuImApi.searchImages(includedTags = tag, many = true, isNsfw = false)
        waifuRes.images.forEach { dto ->
          if (dto.url.isNotBlank()) {
            val tagLabel = dto.tags.firstOrNull()?.name?.replaceFirstChar { it.uppercase() } ?: categoryLabel
            fallbackItems.add(
              Wallpaper(
                id = "wi_${dto.imageId}",
                title = "$tagLabel Artwork",
                thumbnailUrl = dto.url,
                fullUrl = dto.url,
                resolution = "${dto.width}x${dto.height}",
                width = dto.width,
                height = dto.height,
                categoryLabel = categoryLabel,
                source = "Waifu.im",
                accentColorHex = dto.dominantColor ?: "#8B5CF6",
                favoritesCount = dto.favourites,
              )
            )
          }
        }
      }
    }

    val dedupedFallback = deduplicate(fallbackItems, excludeUrls)
    if (dedupedFallback.isNotEmpty()) {
      dedupedFallback.forEach { catalogById[it.id] = it }
      return Result.success(
        WallpaperFetchResult(
          items = dedupedFallback,
          nextSeed = generateSeed(),
          hasMore = true,
        )
      )
    }

    return Result.failure(
      wallhavenResult.exceptionOrNull()
        ?: IllegalStateException("Unable to load wallpapers right now. Check your connection and try again.")
    )
  }

  private fun deduplicate(
    candidates: List<Wallpaper>,
    excludeUrls: Set<String>,
  ): List<Wallpaper> {
    val seenUrls = excludeUrls.toMutableSet()
    val seenIds = mutableSetOf<String>()
    return candidates.filter { item ->
      item.fullUrl.isNotBlank() &&
        item.thumbnailUrl.isNotBlank() &&
        seenIds.add(item.id) &&
        seenUrls.add(item.fullUrl) &&
        seenUrls.add(item.thumbnailUrl)
    }
  }

  private fun WallhavenItemDto.toWallpaper(categoryLabel: String): Wallpaper? {
    val full = path.takeIf { it.isNotBlank() } ?: return null
    val thumb = thumbs?.large?.takeIf { it.isNotBlank() }
      ?: thumbs?.original?.takeIf { it.isNotBlank() }
      ?: full
    return Wallpaper(
      id = "wh_$id",
      title = "$categoryLabel #${id.uppercase()}",
      thumbnailUrl = thumb,
      fullUrl = full,
      resolution = resolution.ifBlank { "${dimensionX}x${dimensionY}" },
      width = dimensionX,
      height = dimensionY,
      categoryLabel = categoryLabel,
      source = "Wallhaven",
      accentColorHex = colors.firstOrNull() ?: "#8B5CF6",
      views = views,
      favoritesCount = favorites,
      fileSizeBytes = fileSize,
    )
  }

  companion object {
    fun generateSeed(): String {
      val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
      return (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }
  }
}
