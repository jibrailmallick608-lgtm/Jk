package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteWallpaperDao {
  @Query("SELECT * FROM favorite_wallpapers ORDER BY savedAt DESC")
  fun getAllFavorites(): Flow<List<FavoriteWallpaperEntity>>

  @Query("SELECT id FROM favorite_wallpapers")
  fun getFavoriteIds(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavorite(entity: FavoriteWallpaperEntity)

  @Query("DELETE FROM favorite_wallpapers WHERE id = :id")
  suspend fun deleteFavoriteById(id: String)

  @Query("SELECT EXISTS(SELECT 1 FROM favorite_wallpapers WHERE id = :id)")
  suspend fun isFavorite(id: String): Boolean
}
