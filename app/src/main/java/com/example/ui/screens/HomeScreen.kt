package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HomeFeedTab
import com.example.model.Wallpaper
import com.example.ui.components.EmptyOrErrorState
import com.example.ui.components.WallpaperGrid
import com.example.ui.components.WallpaperGridSkeleton
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GridUiState
import com.example.ui.viewmodel.HomeFeedState

@Composable
fun HomeScreen(
  state: HomeFeedState,
  favoriteIds: Set<String>,
  onTabSelected: (HomeFeedTab) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onClearSearch: () -> Unit,
  onRefresh: () -> Unit,
  onLoadMore: () -> Unit,
  onWallpaperClick: (Wallpaper) -> Unit,
  onFavoriteToggle: (Wallpaper) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg),
  ) {
    // Top Brand Header + Refresh CTA
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 18.dp, end = 10.dp, top = 12.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(listOf(ElectricViolet, NeonRose))
              ),
          )
          Text(
            text = "KuroWall",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = ElectricViolet.copy(alpha = 0.16f),
            border = BorderStroke(0.8.dp, ElectricViolet.copy(alpha = 0.5f)),
          ) {
            Text(
              text = "4K",
              style = MaterialTheme.typography.labelSmall,
              color = CyanGlow,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Text(
          text = "Ultra-sharp anime worlds, refreshed on demand",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }

      IconButton(
        onClick = onRefresh,
        modifier = Modifier.testTag("home_refresh_button"),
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

    // Search Bar
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      shape = RoundedCornerShape(26.dp),
      color = ObsidianSurfaceElevated,
      border = BorderStroke(1.dp, ObsidianBorder),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = ElectricViolet,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
          modifier = Modifier.weight(1f),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (state.searchQuery.isEmpty()) {
            Text(
              text = stringResource(R.string.search_hint),
              style = MaterialTheme.typography.bodyLarge,
              color = TextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
            cursorBrush = SolidColor(ElectricViolet),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
              onSearch = {
                focusManager.clearFocus()
                onSearchSubmit()
              }
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("home_search_input"),
          )
        }

        if (state.searchQuery.isNotEmpty()) {
          IconButton(
            onClick = {
              focusManager.clearFocus()
              onClearSearch()
            },
            modifier = Modifier.testTag("home_search_clear"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Clear search",
              tint = TextSecondary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Feed Categories: Today's New, Featured, Popular, Trending
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      items(HomeFeedTab.entries, key = { it.id }) { tab ->
        val selected = state.selectedTab == tab
        HomeFeedChip(
          tab = tab,
          selected = selected,
          onClick = { onTabSelected(tab) },
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Main Two-Column Grid Area
    when (val grid = state.gridState) {
      is GridUiState.Loading -> {
        WallpaperGridSkeleton(modifier = Modifier.weight(1f))
      }
      is GridUiState.Error -> {
        EmptyOrErrorState(
          title = "Feed Unavailable",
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

@Composable
private fun HomeFeedChip(
  tab: HomeFeedTab,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val containerColor by animateColorAsState(
    targetValue = if (selected) ElectricViolet.copy(alpha = 0.22f) else ObsidianSurface,
    animationSpec = tween(220),
    label = "chip_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) ElectricViolet else ObsidianBorder,
    animationSpec = tween(220),
    label = "chip_border",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) TextPrimary else TextSecondary,
    animationSpec = tween(220),
    label = "chip_text",
  )

  Surface(
    modifier = Modifier
      .height(48.dp)
      .clip(RoundedCornerShape(999.dp))
      .clickable(onClick = onClick)
      .testTag("home_tab_${tab.id}"),
    shape = RoundedCornerShape(999.dp),
    color = Color.Transparent,
  ) {
    Box(
      modifier = Modifier.padding(vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = tab.icon(),
            contentDescription = null,
            tint = if (selected) CyanGlow else TextSecondary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
          )
        }
      }
    }
  }
}

private fun HomeFeedTab.icon(): ImageVector =
  when (this) {
    HomeFeedTab.TODAYS_NEW -> Icons.Rounded.AutoAwesome
    HomeFeedTab.FEATURED -> Icons.Rounded.Star
    HomeFeedTab.POPULAR -> Icons.Rounded.LocalFireDepartment
    HomeFeedTab.TRENDING -> Icons.Rounded.TrendingUp
  }
