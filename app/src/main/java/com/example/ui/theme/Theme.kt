package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KuroWallDarkColorScheme = darkColorScheme(
  primary = ElectricViolet,
  onPrimary = TextPrimary,
  primaryContainer = DeepVioletContainer,
  onPrimaryContainer = SoftLavender,
  secondary = NeonRose,
  onSecondary = TextPrimary,
  secondaryContainer = DeepRoseContainer,
  onSecondaryContainer = TextPrimary,
  tertiary = CyanGlow,
  onTertiary = ObsidianBg,
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = ObsidianSurface,
  onSurface = TextPrimary,
  surfaceVariant = ObsidianSurfaceElevated,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLow = ObsidianSurface,
  surfaceContainer = ObsidianSurfaceElevated,
  surfaceContainerHigh = ObsidianSurfaceHigh,
  outline = ObsidianBorder,
  outlineVariant = ObsidianBorder,
)

private val KuroWallShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KuroWallTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = KuroWallDarkColorScheme,
    typography = KuroWallTypography,
    shapes = KuroWallShapes,
    content = content,
  )
}
