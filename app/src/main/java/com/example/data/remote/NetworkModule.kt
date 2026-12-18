package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(25, TimeUnit.SECONDS)
    .addInterceptor { chain ->
      val request = chain.request().newBuilder()
        .header("User-Agent", "KuroWall-Android/1.0")
        .header("Accept", "application/json")
        .build()
      chain.proceed(request)
    }
    .addInterceptor(
      HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
      }
    )
    .build()

  val wallhavenApi: WallhavenApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://wallhaven.cc/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(WallhavenApi::class.java)
  }

  val nekosBestApi: NekosBestApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://nekos.best/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(NekosBestApi::class.java)
  }

  val waifuImApi: WaifuImApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://api.waifu.im/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(WaifuImApi::class.java)
  }
}
