package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Wallpaper
import com.example.ui.components.EmptyOrErrorState
import com.example.ui.components.WallpaperGrid
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FavoriteScreen(
  favorites: List<Wallpaper>,
  favoriteIds: Set<String>,
  onWallpaperClick: (Wallpaper) -> Unit,
  onFavoriteToggle: (Wallpaper) -> Unit,
  onExploreClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = "Favorites",
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Your personal dark-mode anime collection",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = NeonRose.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = NeonRose,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "${favorites.size}",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
      }
    }

    if (favorites.isEmpty()) {
      EmptyOrErrorState(
        title = "No Saved Wallpapers Yet",
        message = "Tap the heart icon on any anime artwork to save it here for instant access.",
        actionLabel = "Explore Wallpapers",
        onAction = onExploreClick,
        modifier = Modifier
          .weight(1f)
          .testTag("favorites_empty_state"),
      )
    } else {
      WallpaperGrid(
        wallpapers = favorites,
        favoriteIds = favoriteIds,
        isRefreshing = false,
        isLoadingMore = false,
        onRefresh = {},
        onLoadMore = {},
        onWallpaperClick = onWallpaperClick,
        onFavoriteClick = onFavoriteToggle,
        modifier = Modifier
          .weight(1f)
          .testTag("favorites_grid"),
      )
    }
  }
}
