package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class NekosBestResponse(
  val results: List<NekosBestItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class NekosBestItemDto(
  @Json(name = "artist_name") val artistName: String? = null,
  val url: String = "",
  val dimensions: NekosBestDimensionsDto? = null,
)

@JsonClass(generateAdapter = true)
data class NekosBestDimensionsDto(
  val width: Int = 1080,
  val height: Int = 1500,
)

interface NekosBestApi {
  @GET("api/v2/{endpoint}")
  suspend fun getImages(
    @Path("endpoint") endpoint: String,
    @Query("amount") amount: Int = 20,
  ): NekosBestResponse
}

@JsonClass(generateAdapter = true)
data class WaifuImResponse(
  val images: List<WaifuImItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WaifuImItemDto(
  @Json(name = "image_id") val imageId: Long = 0L,
  @Json(name = "dominant_color") val dominantColor: String? = null,
  val width: Int = 1080,
  val height: Int = 1920,
  val url: String = "",
  val favourites: Int = 0,
  val tags: List<WaifuImTagDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WaifuImTagDto(
  val name: String = "",
)

interface WaifuImApi {
  @GET("search")
  suspend fun searchImages(
    @Query("included_tags") includedTags: String = "waifu",
    @Query("many") many: Boolean = true,
    @Query("is_nsfw") isNsfw: Boolean = false,
  ): WaifuImResponse
}
