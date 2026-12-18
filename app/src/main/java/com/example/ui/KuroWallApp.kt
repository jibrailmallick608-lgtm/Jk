package com.example.ui

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.KuroWallApplication
import com.example.R
import com.example.model.AnimeCategory
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.FavoriteScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WallpaperDetailScreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.WallpaperDetailViewModel
import com.example.ui.viewmodel.WallpaperFeedViewModel

object KuroWallRoutes {
  const val ROUTE_WALLPAPER = "wallpaper"
  const val ROUTE_CATEGORY = "category"
  const val ROUTE_FAVORITE = "favorite"
  const val ROUTE_CATEGORY_DETAIL = "category_detail/{categoryId}"
  const val ROUTE_WALLPAPER_DETAIL = "wallpaper_detail/{wallpaperId}"

  fun categoryDetail(categoryId: String) = "category_detail/$categoryId"
  fun wallpaperDetail(wallpaperId: String) = "wallpaper_detail/${Uri.encode(wallpaperId)}"
}

private data class TopDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val topDestinations = listOf(
  TopDestination(
    route = KuroWallRoutes.ROUTE_WALLPAPER,
    labelRes = R.string.nav_wallpaper,
    selectedIcon = Icons.Filled.Wallpaper,
    unselectedIcon = Icons.Outlined.Wallpaper,
    testTag = "nav_wallpaper",
  ),
  TopDestination(
    route = KuroWallRoutes.ROUTE_CATEGORY,
    labelRes = R.string.nav_category,
    selectedIcon = Icons.Filled.GridView,
    unselectedIcon = Icons.Outlined.GridView,
    testTag = "nav_category",
  ),
  TopDestination(
    route = KuroWallRoutes.ROUTE_FAVORITE,
    labelRes = R.string.nav_favorite,
    selectedIcon = Icons.Filled.Favorite,
    unselectedIcon = Icons.Outlined.FavoriteBorder,
    testTag = "nav_favorite",
  ),
)

@Composable
fun KuroWallApp() {
  val context = LocalContext.current
  val app = context.applicationContext as KuroWallApplication
  val feedViewModel: WallpaperFeedViewModel = viewModel(
    factory = WallpaperFeedViewModel.Factory(app.repository)
  )

  val homeState by feedViewModel.homeState.collectAsStateWithLifecycle()
  val categoryDetailState by feedViewModel.categoryDetailState.collectAsStateWithLifecycle()
  val categoryPreviewUrls by feedViewModel.categoryPreviewUrls.collectAsStateWithLifecycle()
  val favorites by feedViewModel.favorites.collectAsStateWithLifecycle()
  val favoriteIds by feedViewModel.favoriteIds.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val isTopLevelRoute = topDestinations.any { dest ->
    currentDestination?.hierarchy?.any { it.route == dest.route } == true
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianBg),
  ) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail && isTopLevelRoute) {
        NavigationRail(
          containerColor = ObsidianSurface,
          contentColor = TextPrimary,
          modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
        ) {
          topDestinations.forEach { dest ->
            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
            val label = stringResource(dest.labelRes)
            NavigationRailItem(
              selected = selected,
              onClick = {
                navController.navigate(dest.route) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                  restoreState = true
                }
              },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = label,
                )
              },
              label = { Text(label, style = MaterialTheme.typography.labelMedium) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = TextPrimary,
                selectedTextColor = TextPrimary,
                indicatorColor = ElectricViolet.copy(alpha = 0.25f),
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
              ),
              modifier = Modifier.testTag(dest.testTag),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (!useNavRail && isTopLevelRoute) {
            NavigationBar(
              containerColor = ObsidianSurface,
              tonalElevation = 0.dp,
              windowInsets = WindowInsets.navigationBars,
            ) {
              topDestinations.forEach { dest ->
                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                val label = stringResource(dest.labelRes)
                NavigationBarItem(
                  selected = selected,
                  onClick = {
                    navController.navigate(dest.route) {
                      popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                      }
                      launchSingleTop = true
                      restoreState = true
                    }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = label,
                    )
                  },
                  label = {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TextPrimary,
                    selectedTextColor = TextPrimary,
                    indicatorColor = ElectricViolet.copy(alpha = 0.28f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                  ),
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = KuroWallRoutes.ROUTE_WALLPAPER,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          enterTransition = { fadeIn(animationSpec = tween(220)) },
          exitTransition = { fadeOut(animationSpec = tween(180)) },
          popEnterTransition = { fadeIn(animationSpec = tween(220)) },
          popExitTransition = { fadeOut(animationSpec = tween(180)) },
        ) {
          composable(KuroWallRoutes.ROUTE_WALLPAPER) {
            HomeScreen(
              state = homeState,
              favoriteIds = favoriteIds,
              onTabSelected = feedViewModel::selectHomeTab,
              onSearchQueryChange = feedViewModel::onSearchQueryChanged,
              onSearchSubmit = feedViewModel::submitSearch,
              onClearSearch = feedViewModel::clearSearch,
              onRefresh = feedViewModel::refreshHomeFeed,
              onLoadMore = feedViewModel::loadMoreHomeWallpapers,
              onWallpaperClick = { wallpaper ->
                navController.navigate(KuroWallRoutes.wallpaperDetail(wallpaper.id))
              },
              onFavoriteToggle = feedViewModel::toggleFavorite,
              modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
            )
          }

          composable(KuroWallRoutes.ROUTE_CATEGORY) {
            CategoryScreen(
              previewUrls = categoryPreviewUrls,
              onCategoryClick = { category ->
                feedViewModel.openCategory(category)
                navController.navigate(KuroWallRoutes.categoryDetail(category.id))
              },
              modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
            )
          }

          composable(KuroWallRoutes.ROUTE_FAVORITE) {
            FavoriteScreen(
              favorites = favorites,
              favoriteIds = favoriteIds,
              onWallpaperClick = { wallpaper ->
                navController.navigate(KuroWallRoutes.wallpaperDetail(wallpaper.id))
              },
              onFavoriteToggle = feedViewModel::toggleFavorite,
              onExploreClick = {
                navController.navigate(KuroWallRoutes.ROUTE_WALLPAPER) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                  restoreState = true
                }
              },
              modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
            )
          }

          composable(
            route = KuroWallRoutes.ROUTE_CATEGORY_DETAIL,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
            enterTransition = {
              slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(250),
              ) + fadeIn(tween(220))
            },
            popExitTransition = {
              slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(250),
              ) + fadeOut(tween(180))
            },
          ) { entry ->
            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
            LaunchedEffect(categoryId) {
              feedViewModel.openCategory(AnimeCategory.fromId(categoryId))
            }
            CategoryDetailScreen(
              state = categoryDetailState,
              favoriteIds = favoriteIds,
              onBackClick = { navController.popBackStack() },
              onRefresh = feedViewModel::refreshCategory,
              onLoadMore = feedViewModel::loadMoreCategoryWallpapers,
              onWallpaperClick = { wallpaper ->
                navController.navigate(KuroWallRoutes.wallpaperDetail(wallpaper.id))
              },
              onFavoriteToggle = feedViewModel::toggleFavorite,
            )
          }

          composable(
            route = KuroWallRoutes.ROUTE_WALLPAPER_DETAIL,
            arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType }),
            enterTransition = {
              slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(260),
              ) + fadeIn(tween(220))
            },
            popExitTransition = {
              slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(240),
              ) + fadeOut(tween(180))
            },
          ) { entry ->
            val wallpaperId = Uri.decode(entry.arguments?.getString("wallpaperId").orEmpty())
            val detailViewModel: WallpaperDetailViewModel = viewModel(
              factory = WallpaperDetailViewModel.Factory(app.repository)
            )
            LaunchedEffect(wallpaperId) {
              detailViewModel.loadWallpaper(wallpaperId)
            }
            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
            val isFav = favoriteIds.contains(wallpaperId)

            WallpaperDetailScreen(
              uiState = detailState,
              isFavorite = isFav,
              onBackClick = { navController.popBackStack() },
              onFavoriteToggle = detailViewModel::toggleFavorite,
              onDownloadClick = { detailViewModel.downloadWallpaper(context) },
              onSetWallpaper = { target -> detailViewModel.setWallpaper(context, target) },
              onShareClick = { detailViewModel.shareWallpaper(context) },
              onStatusConsumed = detailViewModel::consumeStatusMessage,
              onShareConsumed = detailViewModel::consumeShareIntent,
            )
          }
        }
      }
    }
  }
}
