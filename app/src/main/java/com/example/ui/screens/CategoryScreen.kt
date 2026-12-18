package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.model.AnimeCategory
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CategoryScreen(
  previewUrls: Map<String, String>,
  onCategoryClick: (AnimeCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
      Text(
        text = "Categories",
        style = MaterialTheme.typography.headlineMedium,
        color = TextPrimary,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "Explore curated anime realms & ultra-crisp 4K collections",
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )
    }

    BoxWithConstraints(modifier = Modifier.weight(1f)) {
      val columns = if (maxWidth >= 600.dp) 3 else 2
      LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .fillMaxSize()
          .testTag("category_grid"),
      ) {
        items(AnimeCategory.entries, key = { it.id }) { category ->
          val previewUrl = previewUrls[category.id]
          CategoryCard(
            category = category,
            previewUrl = previewUrl,
            onClick = { onCategoryClick(category) },
          )
        }
      }
    }
  }
}

@Composable
private fun CategoryCard(
  category: AnimeCategory,
  previewUrl: String?,
  onClick: () -> Unit,
) {
  val context = LocalContext.current
  val accentColor = remember(category.accentHex) { Color(category.accentHex) }
  val imageSource: Any? = category.coverDrawableRes ?: previewUrl

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(0.86f)
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("category_card_${category.id}"),
    shape = RoundedCornerShape(20.dp),
    color = ObsidianSurfaceElevated,
    border = BorderStroke(1.dp, ObsidianBorder),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      // Unique atmospheric gradient base per category
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.linearGradient(
              colors = listOf(
                accentColor.copy(alpha = 0.34f),
                ObsidianSurfaceElevated,
                ObsidianBg,
              )
            )
          ),
      )

      if (imageSource != null) {
        SubcomposeAsyncImage(
          model = remember(imageSource) {
            ImageRequest.Builder(context)
              .data(imageSource)
              .crossfade(true)
              .build()
          },
          contentDescription = "${category.title} category artwork",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Cinematic dark gradient scrim for crisp contrast
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                ObsidianBg.copy(alpha = 0.12f),
                ObsidianBg.copy(alpha = 0.55f),
                ObsidianBg.copy(alpha = 0.94f),
              )
            )
          ),
      )

      // Top accent indicator
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(12.dp)
          .size(width = 28.dp, height = 4.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(accentColor),
      )

      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(14.dp),
      ) {
        Text(
          text = category.title,
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = category.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Box(
            modifier = Modifier
              .padding(start = 8.dp)
              .size(28.dp)
              .clip(CircleShape)
              .background(accentColor.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}
