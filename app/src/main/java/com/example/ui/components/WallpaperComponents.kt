package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.model.Wallpaper
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperGrid(
  wallpapers: List<Wallpaper>,
  favoriteIds: Set<String>,
  isRefreshing: Boolean,
  isLoadingMore: Boolean,
  onRefresh: () -> Unit,
  onLoadMore: () -> Unit,
  onWallpaperClick: (Wallpaper) -> Unit,
  onFavoriteClick: (Wallpaper) -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
) {
  val gridState = rememberLazyStaggeredGridState()

  val shouldLoadMore by remember(wallpapers.size) {
    derivedStateOf {
      val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
      wallpapers.isNotEmpty() && lastVisible >= wallpapers.size - 4
    }
  }

  LaunchedEffect(shouldLoadMore) {
    if (shouldLoadMore) {
      onLoadMore()
    }
  }

  PullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = onRefresh,
    modifier = modifier.fillMaxSize(),
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val columns = if (maxWidth >= 600.dp) 3 else 2

      LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(columns),
        state = gridState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
        modifier = Modifier
          .fillMaxSize()
          .testTag("wallpaper_grid"),
      ) {
        items(
          items = wallpapers,
          key = { it.id },
        ) { wallpaper ->
          val isFav = favoriteIds.contains(wallpaper.id)
          WallpaperCard(
            wallpaper = wallpaper,
            isFavorite = isFav,
            onClick = { onWallpaperClick(wallpaper) },
            onFavoriteToggle = { onFavoriteClick(wallpaper) },
          )
        }

        if (isLoadingMore) {
          item(span = StaggeredGridItemSpan.FullLine) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
              contentAlignment = Alignment.Center,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = ElectricViolet,
                )
                Text(
                  text = "Loading more 4K anime art…",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextSecondary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun WallpaperCard(
  wallpaper: Wallpaper,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onFavoriteToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val heartScale by animateFloatAsState(
    targetValue = if (isFavorite) 1.15f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "heart_scale",
  )
  val heartTint by animateColorAsState(
    targetValue = if (isFavorite) NeonRose else TextPrimary,
    animationSpec = tween(200),
    label = "heart_tint",
  )

  val cardAspect = remember(wallpaper.id) {
    // Give staggered visual rhythm while respecting portrait/landscape proportions
    val raw = wallpaper.aspectRatio
    if (raw > 1.05f) 0.82f else raw.coerceIn(0.60f, 0.78f)
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("wallpaper_card_${wallpaper.id}"),
    shape = RoundedCornerShape(18.dp),
    color = ObsidianSurfaceElevated,
    border = BorderStroke(1.dp, ObsidianBorder),
    tonalElevation = 4.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(cardAspect),
    ) {
      SubcomposeAsyncImage(
        model = remember(wallpaper.thumbnailUrl, wallpaper.localDrawableRes) {
          ImageRequest.Builder(context)
            .data(wallpaper.localDrawableRes ?: wallpaper.thumbnailUrl)
            .crossfade(true)
            .build()
        },
        contentDescription = "${wallpaper.title} wallpaper",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        loading = {
          ShimmerBox(modifier = Modifier.fillMaxSize())
        },
        error = {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(ObsidianSurface),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.BrokenImage,
              contentDescription = "Failed to load wallpaper",
              tint = TextSecondary,
              modifier = Modifier.size(28.dp),
            )
          }
        },
      )

      // Subtle bottom scrim for crisp readability
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(68.dp)
          .align(Alignment.BottomCenter)
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.86f))
            )
          ),
      )

      // Quality Badge (4K / 2K / HD)
      Surface(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp),
        shape = RoundedCornerShape(999.dp),
        color = ObsidianBg.copy(alpha = 0.72f),
        border = BorderStroke(
          width = 0.8.dp,
          color = if (wallpaper.isFourK) CyanGlow.copy(alpha = 0.65f) else ObsidianBorder,
        ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(if (wallpaper.isFourK) CyanGlow else ElectricViolet),
          )
          Text(
            text = wallpaper.qualityBadge,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
          )
        }
      }

      // Favorite toggle button with 48.dp minimum touch target
      IconButton(
        onClick = onFavoriteToggle,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(2.dp)
          .testTag("favorite_toggle_${wallpaper.id}"),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(ObsidianBg.copy(alpha = 0.66f))
            .border(0.8.dp, ObsidianBorder.copy(alpha = 0.8f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
            tint = heartTint,
            modifier = Modifier
              .size(18.dp)
              .scale(heartScale),
          )
        }
      }

      // Bottom Resolution & Category Info
      Row(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = wallpaper.resolution,
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary.copy(alpha = 0.92f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = wallpaper.categoryLabel,
          style = MaterialTheme.typography.labelMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(start = 6.dp),
        )
      }
    }
  }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "shimmer")
  val shift by transition.animateFloat(
    initialValue = 0f,
    targetValue = 900f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "shimmer_offset",
  )

  val brush = Brush.linearGradient(
    colors = listOf(
      ObsidianSurface,
      ObsidianSurfaceHigh,
      ObsidianSurface,
    ),
    start = Offset(shift - 350f, shift - 350f),
    end = Offset(shift, shift),
  )

  Box(modifier = modifier.background(brush))
}

@Composable
fun WallpaperGridSkeleton(modifier: Modifier = Modifier) {
  val ratios = listOf(0.68f, 0.78f, 0.76f, 0.64f, 0.72f, 0.66f)
  LazyVerticalStaggeredGrid(
    columns = StaggeredGridCells.Fixed(2),
    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalItemSpacing = 12.dp,
    userScrollEnabled = false,
    modifier = modifier.fillMaxSize(),
  ) {
    items(ratios.size) { index ->
      ShimmerBox(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(ratios[index])
          .clip(RoundedCornerShape(18.dp))
          .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
      )
    }
  }
}

@Composable
fun EmptyOrErrorState(
  title: String,
  message: String,
  actionLabel: String,
  onAction: () -> Unit,
  modifier: Modifier = Modifier,
  isError: Boolean = false,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier
        .size(72.dp)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = listOf(
              ElectricViolet.copy(alpha = 0.25f),
              NeonRose.copy(alpha = 0.20f),
            )
          )
        )
        .border(1.dp, ObsidianBorder, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (isError) Icons.Rounded.Refresh else Icons.Rounded.AutoAwesome,
        contentDescription = null,
        tint = if (isError) NeonRose else ElectricViolet,
        modifier = Modifier.size(32.dp),
      )
    }
    Spacer(modifier = Modifier.height(18.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(22.dp))
    Button(
      onClick = onAction,
      shape = RoundedCornerShape(999.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = ElectricViolet,
        contentColor = TextPrimary,
      ),
      contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
      Text(
        text = actionLabel,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}
