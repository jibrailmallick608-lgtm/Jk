package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.WallpaperTarget
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.DetailUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperDetailScreen(
  uiState: DetailUiState,
  isFavorite: Boolean,
  onBackClick: () -> Unit,
  onFavoriteToggle: () -> Unit,
  onDownloadClick: () -> Unit,
  onSetWallpaper: (WallpaperTarget) -> Unit,
  onShareClick: () -> Unit,
  onStatusConsumed: () -> Unit,
  onShareConsumed: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val wallpaper = uiState.wallpaper
  val snackbarHostState = remember { SnackbarHostState() }
  var showControls by remember { mutableStateOf(true) }
  var showSetSheet by remember { mutableStateOf(false) }

  var scale by remember { mutableFloatStateOf(1f) }
  var offset by remember { mutableStateOf(Offset.Zero) }

  val storagePermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      onDownloadClick()
    }
  }

  LaunchedEffect(uiState.statusMessage) {
    val message = uiState.statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(message)
    onStatusConsumed()
  }

  LaunchedEffect(uiState.shareIntent) {
    val intent = uiState.shareIntent ?: return@LaunchedEffect
    context.startActivity(Intent.createChooser(intent, "Share Wallpaper"))
    onShareConsumed()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianBg),
  ) {
    if (wallpaper == null) {
      CircularProgressIndicator(
        color = ElectricViolet,
        modifier = Modifier.align(Alignment.Center),
      )
    } else {
      // Interactive full-screen image canvas (pinch-to-zoom + double tap + tap to toggle UI)
      Box(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(Unit) {
            detectTransformGestures { _, pan, zoom, _ ->
              val nextScale = (scale * zoom).coerceIn(1f, 3.2f)
              scale = nextScale
              offset = if (nextScale > 1f) {
                Offset(
                  x = (offset.x + pan.x).coerceIn(-450f, 450f),
                  y = (offset.y + pan.y).coerceIn(-750f, 750f),
                )
              } else {
                Offset.Zero
              }
            }
          }
          .pointerInput(Unit) {
            detectTapGestures(
              onTap = { showControls = !showControls },
              onDoubleTap = {
                if (scale > 1.1f) {
                  scale = 1f
                  offset = Offset.Zero
                } else {
                  scale = 2f
                }
              },
            )
          },
      ) {
        val layerModifier = Modifier
          .fillMaxSize()
          .graphicsLayer(
            scaleX = scale,
            scaleY = scale,
            translationX = offset.x,
            translationY = offset.y,
          )

        // Instant preview layer from cached thumbnail
        AsyncImage(
          model = remember(wallpaper.thumbnailUrl, wallpaper.localDrawableRes) {
            ImageRequest.Builder(context)
              .data(wallpaper.localDrawableRes ?: wallpaper.thumbnailUrl)
              .build()
          },
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = layerModifier,
        )

        // Crisp full-resolution 4K/HD layer on top
        SubcomposeAsyncImage(
          model = remember(wallpaper.fullUrl, wallpaper.localDrawableRes) {
            ImageRequest.Builder(context)
              .data(wallpaper.localDrawableRes ?: wallpaper.fullUrl)
              .crossfade(true)
              .build()
          },
          contentDescription = "${wallpaper.title} full screen wallpaper",
          contentScale = ContentScale.Crop,
          modifier = layerModifier,
          loading = {
            Box(modifier = Modifier.fillMaxSize()) {
              Surface(
                modifier = Modifier
                  .align(Alignment.Center)
                  .padding(16.dp),
                shape = RoundedCornerShape(999.dp),
                color = ObsidianBg.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, ObsidianBorder),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = CyanGlow,
                  )
                  Text(
                    text = "Loading ${wallpaper.qualityBadge}…",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                  )
                }
              }
            }
          },
        )
      }

      // Top Scrim + Floating Header Controls
      AnimatedVisibility(
        visible = showControls,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = Modifier.align(Alignment.TopCenter),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(ObsidianBg.copy(alpha = 0.85f), Color.Transparent)
              )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = onBackClick,
              modifier = Modifier.testTag("detail_back_button"),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(ObsidianBg.copy(alpha = 0.72f))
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

            Surface(
              shape = RoundedCornerShape(999.dp),
              color = ObsidianBg.copy(alpha = 0.72f),
              border = BorderStroke(1.dp, ObsidianBorder),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = wallpaper.qualityBadge,
                  style = MaterialTheme.typography.labelSmall,
                  color = CyanGlow,
                )
                Text(
                  text = "•",
                  color = TextSecondary,
                )
                Text(
                  text = wallpaper.resolution,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                )
              }
            }

            IconButton(
              onClick = onShareClick,
              enabled = !uiState.isPreparingShare,
              modifier = Modifier.testTag("detail_share_top_button"),
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(ObsidianBg.copy(alpha = 0.72f))
                  .border(1.dp, ObsidianBorder, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                if (uiState.isPreparingShare) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.share_action),
                    tint = TextPrimary,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Bottom Scrim + Action Dock
      AnimatedVisibility(
        visible = showControls,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = Modifier.align(Alignment.BottomCenter),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f))
              )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
          SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.padding(bottom = 8.dp),
          )

          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = ObsidianSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, ObsidianBorder),
            tonalElevation = 8.dp,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              // Favorite Button
              DetailCircleAction(
                icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.favorite_action),
                tint = if (isFavorite) NeonRose else TextPrimary,
                onClick = onFavoriteToggle,
                testTag = "detail_favorite_button",
              )

              // Download Button
              DetailCircleAction(
                icon = Icons.Rounded.Download,
                contentDescription = stringResource(R.string.download_action),
                isLoading = uiState.isDownloading,
                onClick = {
                  if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    ) != PackageManager.PERMISSION_GRANTED
                  ) {
                    storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                  } else {
                    onDownloadClick()
                  }
                },
                testTag = "detail_download_button",
              )

              // Share Button
              DetailCircleAction(
                icon = Icons.Rounded.Share,
                contentDescription = stringResource(R.string.share_action),
                isLoading = uiState.isPreparingShare,
                onClick = onShareClick,
                testTag = "detail_share_button",
              )

              // Primary Set Wallpaper CTA
              Button(
                onClick = { showSetSheet = true },
                enabled = !uiState.isApplyingWallpaper,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = ElectricViolet,
                  contentColor = TextPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("detail_set_wallpaper_button"),
              ) {
                if (uiState.isApplyingWallpaper) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Wallpaper,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (uiState.isApplyingWallpaper) "Applying…" else "Set Wallpaper",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showSetSheet) {
    ModalBottomSheet(
      onDismissRequest = { showSetSheet = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
      containerColor = ObsidianSurfaceElevated,
      contentColor = TextPrimary,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Apply Wallpaper To",
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
        )
        Text(
          text = "Choose where you want this anime artwork displayed",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))

        WallpaperTargetRow(
          icon = Icons.Rounded.Home,
          title = WallpaperTarget.HOME.label,
          subtitle = "Apply to your main app launcher background",
          onClick = {
            showSetSheet = false
            onSetWallpaper(WallpaperTarget.HOME)
          },
          testTag = "apply_home_option",
        )
        WallpaperTargetRow(
          icon = Icons.Rounded.Lock,
          title = WallpaperTarget.LOCK.label,
          subtitle = "Apply to your device lock screen",
          onClick = {
            showSetSheet = false
            onSetWallpaper(WallpaperTarget.LOCK)
          },
          testTag = "apply_lock_option",
        )
        WallpaperTargetRow(
          icon = Icons.Rounded.PhoneAndroid,
          title = WallpaperTarget.BOTH.label,
          subtitle = "Apply seamlessly across both screens",
          onClick = {
            showSetSheet = false
            onSetWallpaper(WallpaperTarget.BOTH)
          },
          testTag = "apply_both_option",
        )
      }
    }
  }
}

@Composable
private fun DetailCircleAction(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  testTag: String,
  tint: Color = TextPrimary,
  isLoading: Boolean = false,
) {
  IconButton(
    onClick = onClick,
    enabled = !isLoading,
    modifier = Modifier.testTag(testTag),
  ) {
    Box(
      modifier = Modifier
        .size(42.dp)
        .clip(CircleShape)
        .background(ObsidianSurfaceElevated)
        .border(1.dp, ObsidianBorder, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(18.dp),
          strokeWidth = 2.dp,
          color = ElectricViolet,
        )
      } else {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = tint,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun WallpaperTargetRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = ObsidianSurface,
    border = BorderStroke(1.dp, ObsidianBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(ElectricViolet.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = ElectricViolet,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }
    }
  }
}
