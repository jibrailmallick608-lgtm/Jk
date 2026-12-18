package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class WallhavenSearchResponse(
  val data: List<WallhavenItemDto> = emptyList(),
  val meta: WallhavenMetaDto? = null,
)

@JsonClass(generateAdapter = true)
data class WallhavenItemDto(
  val id: String,
  val url: String = "",
  val views: Int = 0,
  val favorites: Int = 0,
  val purity: String = "sfw",
  val category: String = "anime",
  @Json(name = "dimension_x") val dimensionX: Int = 1080,
  @Json(name = "dimension_y") val dimensionY: Int = 1920,
  val resolution: String = "1080x1920",
  @Json(name = "file_size") val fileSize: Long = 0L,
  val colors: List<String> = emptyList(),
  val path: String = "",
  val thumbs: WallhavenThumbsDto? = null,
)

@JsonClass(generateAdapter = true)
data class WallhavenThumbsDto(
  val large: String = "",
  val original: String = "",
  val small: String = "",
)

@JsonClass(generateAdapter = true)
data class WallhavenMetaDto(
  @Json(name = "current_page") val currentPage: Int = 1,
  @Json(name = "last_page") val lastPage: Int = 1,
  val seed: String? = null,
)

interface WallhavenApi {
  @GET("api/v1/search")
  suspend fun searchWallpapers(
    @Query("q") query: String? = null,
    @Query("categories") categories: String = "010",
    @Query("purity") purity: String = "100",
    @Query("sorting") sorting: String = "date_added",
    @Query("order") order: String = "desc",
    @Query("topRange") topRange: String? = null,
    @Query("atleast") atleast: String? = null,
    @Query("seed") seed: String? = null,
    @Query("page") page: Int = 1,
  ): WallhavenSearchResponse
}
