package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Wallpaper
import com.example.ui.components.EmptyOrErrorState
import com.example.ui.components.WallpaperGrid
import com.example.ui.components.WallpaperGridSkeleton
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CategoryDetailState
import com.example.ui.viewmodel.GridUiState

@Composable
fun CategoryDetailScreen(
  state: CategoryDetailState,
  favoriteIds: Set<String>,
  onBackClick: () -> Unit,
  onRefresh: () -> Unit,
  onLoadMore: () -> Unit,
  onWallpaperClick: (Wallpaper) -> Unit,
  onFavoriteToggle: (Wallpaper) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg)
      .windowInsetsPadding(WindowInsets.statusBars),
  ) {
    // Top Navigation Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        IconButton(
          onClick = onBackClick,
          modifier = Modifier.testTag("category_detail_back"),
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(ObsidianSurfaceElevated)
              .border(1.dp, ObsidianBorder, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
              tint = TextPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color(state.category.accentHex)),
            )
            Text(
              text = state.category.title,
              style = MaterialTheme.typography.headlineSmall,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = state.category.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      IconButton(
        onClick = onRefresh,
        modifier = Modifier.testTag("category_detail_refresh"),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(ObsidianSurfaceElevated)
            .border(1.dp, ObsidianBorder, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.refresh_action),
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    when (val grid = state.gridState) {
      is GridUiState.Loading -> {
        WallpaperGridSkeleton(modifier = Modifier.weight(1f))
      }
      is GridUiState.Error -> {
        EmptyOrErrorState(
          title = "Could Not Load ${state.category.title}",
          message = grid.message,
          actionLabel = "Retry",
          onAction = onRefresh,
          isError = true,
          modifier = Modifier.weight(1f),
        )
      }
      is GridUiState.Success -> {
        WallpaperGrid(
          wallpapers = grid.items,
          favoriteIds = favoriteIds,
          isRefreshing = grid.isRefreshing,
          isLoadingMore = grid.isLoadingMore,
          onRefresh = onRefresh,
          onLoadMore = onLoadMore,
          onWallpaperClick = onWallpaperClick,
          onFavoriteClick = onFavoriteToggle,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}
