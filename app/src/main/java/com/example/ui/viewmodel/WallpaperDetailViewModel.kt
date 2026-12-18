package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.WallpaperRepository
import com.example.model.Wallpaper
import com.example.model.WallpaperTarget
import com.example.util.WallpaperActionsHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
  val wallpaper: Wallpaper? = null,
  val isDownloading: Boolean = false,
  val isApplyingWallpaper: Boolean = false,
  val isPreparingShare: Boolean = false,
  val statusMessage: String? = null,
  val shareIntent: Intent? = null,
)

class WallpaperDetailViewModel(
  private val repository: WallpaperRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(DetailUiState())
  val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

  fun loadWallpaper(wallpaperId: String) {
    val item = repository.getWallpaperById(wallpaperId)
    _uiState.update { it.copy(wallpaper = item) }
  }

  fun toggleFavorite() {
    val wallpaper = _uiState.value.wallpaper ?: return
    viewModelScope.launch {
      val nowFavorite = repository.toggleFavorite(wallpaper)
      _uiState.update {
        it.copy(
          statusMessage = if (nowFavorite) "Added to Favorites" else "Removed from Favorites"
        )
      }
    }
  }

  fun downloadWallpaper(context: Context) {
    val wallpaper = _uiState.value.wallpaper ?: return
    if (_uiState.value.isDownloading) return
    _uiState.update { it.copy(isDownloading = true, statusMessage = null) }
    viewModelScope.launch {
      val result = WallpaperActionsHelper.downloadWallpaper(context, wallpaper)
      _uiState.update {
        it.copy(
          isDownloading = false,
          statusMessage = result.fold(
            onSuccess = { msg -> msg },
            onFailure = { err -> err.message ?: "Download failed" },
          ),
        )
      }
    }
  }

  fun setWallpaper(context: Context, target: WallpaperTarget) {
    val wallpaper = _uiState.value.wallpaper ?: return
    if (_uiState.value.isApplyingWallpaper) return
    _uiState.update { it.copy(isApplyingWallpaper = true, statusMessage = null) }
    viewModelScope.launch {
      val result = WallpaperActionsHelper.setAsWallpaper(context, wallpaper, target)
      _uiState.update {
        it.copy(
          isApplyingWallpaper = false,
          statusMessage = result.fold(
            onSuccess = { msg -> msg },
            onFailure = { err -> err.message ?: "Failed to apply wallpaper" },
          ),
        )
      }
    }
  }

  fun shareWallpaper(context: Context) {
    val wallpaper = _uiState.value.wallpaper ?: return
    if (_uiState.value.isPreparingShare) return
    _uiState.update { it.copy(isPreparingShare = true, statusMessage = null) }
    viewModelScope.launch {
      val result = WallpaperActionsHelper.prepareShareIntent(context, wallpaper)
      _uiState.update { state ->
        result.fold(
          onSuccess = { intent ->
            state.copy(isPreparingShare = false, shareIntent = intent)
          },
          onFailure = { err ->
            state.copy(
              isPreparingShare = false,
              statusMessage = err.message ?: "Failed to share wallpaper",
            )
          },
        )
      }
    }
  }

  fun consumeStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  fun consumeShareIntent() {
    _uiState.update { it.copy(shareIntent = null) }
  }

  class Factory(private val repository: WallpaperRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      WallpaperDetailViewModel(repository) as T
  }
}
