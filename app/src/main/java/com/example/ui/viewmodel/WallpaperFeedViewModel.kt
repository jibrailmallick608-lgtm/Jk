package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.WallpaperRepository
import com.example.model.AnimeCategory
import com.example.model.HomeFeedTab
import com.example.model.Wallpaper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GridUiState {
  data object Loading : GridUiState
  data class Success(
    val items: List<Wallpaper>,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
  ) : GridUiState
  data class Error(val message: String) : GridUiState
}

data class HomeFeedState(
  val selectedTab: HomeFeedTab = HomeFeedTab.TODAYS_NEW,
  val searchQuery: String = "",
  val gridState: GridUiState = GridUiState.Loading,
  val currentPage: Int = 1,
  val currentSeed: String? = null,
)

data class CategoryDetailState(
  val category: AnimeCategory = AnimeCategory.ANIME_BOY,
  val gridState: GridUiState = GridUiState.Loading,
  val currentPage: Int = 1,
  val currentSeed: String? = null,
)

class WallpaperFeedViewModel(
  private val repository: WallpaperRepository,
) : ViewModel() {

  private val _homeState = MutableStateFlow(HomeFeedState())
  val homeState: StateFlow<HomeFeedState> = _homeState.asStateFlow()

  private val _categoryDetailState = MutableStateFlow(CategoryDetailState())
  val categoryDetailState: StateFlow<CategoryDetailState> = _categoryDetailState.asStateFlow()

  private val _categoryPreviewUrls = MutableStateFlow<Map<String, String>>(emptyMap())
  val categoryPreviewUrls: StateFlow<Map<String, String>> = _categoryPreviewUrls.asStateFlow()

  val favorites: StateFlow<List<Wallpaper>> = repository.favoritesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  val favoriteIds: StateFlow<Set<String>> = repository.favoriteIdsFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptySet(),
  )

  private var homeLoadJob: Job? = null
  private var searchDebounceJob: Job? = null
  private var categoryLoadJob: Job? = null

  init {
    loadHomeFeed(forceRandomRefresh = false)
    loadCategoryPreviews()
  }

  fun selectHomeTab(tab: HomeFeedTab) {
    if (_homeState.value.selectedTab == tab && _homeState.value.gridState is GridUiState.Success) {
      return
    }
    _homeState.update {
      it.copy(
        selectedTab = tab,
        currentPage = 1,
        currentSeed = null,
        gridState = GridUiState.Loading,
      )
    }
    loadHomeFeed(forceRandomRefresh = false)
  }

  fun onSearchQueryChanged(query: String) {
    _homeState.update { it.copy(searchQuery = query) }
    searchDebounceJob?.cancel()
    searchDebounceJob = viewModelScope.launch {
      delay(450)
      _homeState.update {
        it.copy(
          currentPage = 1,
          currentSeed = null,
          gridState = GridUiState.Loading,
        )
      }
      loadHomeFeed(forceRandomRefresh = false)
    }
  }

  fun submitSearch() {
    searchDebounceJob?.cancel()
    _homeState.update {
      it.copy(
        currentPage = 1,
        currentSeed = null,
        gridState = GridUiState.Loading,
      )
    }
    loadHomeFeed(forceRandomRefresh = false)
  }

  fun clearSearch() {
    if (_homeState.value.searchQuery.isEmpty()) return
    searchDebounceJob?.cancel()
    _homeState.update {
      it.copy(
        searchQuery = "",
        currentPage = 1,
        currentSeed = null,
        gridState = GridUiState.Loading,
      )
    }
    loadHomeFeed(forceRandomRefresh = false)
  }

  fun refreshHomeFeed() {
    val existing = (_homeState.value.gridState as? GridUiState.Success)?.items.orEmpty()
    val excludeUrls = existing.flatMap { listOf(it.fullUrl, it.thumbnailUrl) }.toSet()
    val newSeed = WallpaperRepository.generateSeed()
    if (existing.isNotEmpty()) {
      _homeState.update {
        it.copy(
          currentPage = 1,
          currentSeed = newSeed,
          gridState = GridUiState.Success(items = existing, isRefreshing = true, hasMore = true),
        )
      }
    } else {
      _homeState.update {
        it.copy(currentPage = 1, currentSeed = newSeed, gridState = GridUiState.Loading)
      }
    }
    loadHomeFeed(forceRandomRefresh = true, excludeUrls = excludeUrls)
  }

  fun loadMoreHomeWallpapers() {
    val current = _homeState.value.gridState as? GridUiState.Success ?: return
    if (current.isLoadingMore || current.isRefreshing || !current.hasMore) return

    val nextPage = _homeState.value.currentPage + 1
    val excludeUrls = current.items.flatMap { listOf(it.fullUrl, it.thumbnailUrl) }.toSet()
    _homeState.update {
      it.copy(gridState = current.copy(isLoadingMore = true))
    }

    viewModelScope.launch {
      val state = _homeState.value
      val result = repository.fetchHomeFeed(
        tab = state.selectedTab,
        searchQuery = state.searchQuery,
        page = nextPage,
        forceRandomRefresh = state.currentSeed != null,
        seed = state.currentSeed,
        excludeUrls = excludeUrls,
      )
      result.fold(
        onSuccess = { fetched ->
          val merged = (current.items + fetched.items).distinctBy { it.fullUrl }
          _homeState.update {
            it.copy(
              currentPage = nextPage,
              currentSeed = fetched.nextSeed ?: it.currentSeed,
              gridState = GridUiState.Success(
                items = merged,
                isLoadingMore = false,
                hasMore = fetched.hasMore && fetched.items.isNotEmpty(),
              ),
            )
          }
        },
        onFailure = {
          _homeState.update {
            it.copy(gridState = current.copy(isLoadingMore = false, hasMore = false))
          }
        },
      )
    }
  }

  private fun loadHomeFeed(
    forceRandomRefresh: Boolean,
    excludeUrls: Set<String> = emptySet(),
  ) {
    homeLoadJob?.cancel()
    homeLoadJob = viewModelScope.launch {
      val state = _homeState.value
      val result = repository.fetchHomeFeed(
        tab = state.selectedTab,
        searchQuery = state.searchQuery,
        page = 1,
        forceRandomRefresh = forceRandomRefresh,
        seed = state.currentSeed,
        excludeUrls = excludeUrls,
      )
      result.fold(
        onSuccess = { fetched ->
          val finalItems = if (fetched.items.isNotEmpty()) {
            fetched.items
          } else {
            // If strict exclusion filtered all items, fetch page 1 fresh without exclusion
            repository.fetchHomeFeed(
              tab = state.selectedTab,
              searchQuery = state.searchQuery,
              page = 1,
              forceRandomRefresh = true,
              seed = WallpaperRepository.generateSeed(),
              excludeUrls = emptySet(),
            ).getOrNull()?.items.orEmpty()
          }
          _homeState.update {
            it.copy(
              currentPage = 1,
              currentSeed = fetched.nextSeed ?: it.currentSeed,
              gridState = if (finalItems.isNotEmpty()) {
                GridUiState.Success(items = finalItems, isRefreshing = false, hasMore = fetched.hasMore)
              } else {
                GridUiState.Error("No wallpapers matched your search. Try another keyword.")
              },
            )
          }
        },
        onFailure = { error ->
          val existing = (_homeState.value.gridState as? GridUiState.Success)?.items
          _homeState.update {
            it.copy(
              gridState = if (!existing.isNullOrEmpty()) {
                GridUiState.Success(items = existing, isRefreshing = false)
              } else {
                GridUiState.Error(error.message ?: "Unable to connect. Tap to retry.")
              }
            )
          }
        },
      )
    }
  }

  fun openCategory(category: AnimeCategory) {
    val current = _categoryDetailState.value
    if (current.category == category && current.gridState is GridUiState.Success) return
    _categoryDetailState.value = CategoryDetailState(
      category = category,
      gridState = GridUiState.Loading,
      currentPage = 1,
      currentSeed = null,
    )
    loadCategoryFeed(forceRandomRefresh = false)
  }

  fun refreshCategory() {
    val existing = (_categoryDetailState.value.gridState as? GridUiState.Success)?.items.orEmpty()
    val excludeUrls = existing.flatMap { listOf(it.fullUrl, it.thumbnailUrl) }.toSet()
    val newSeed = WallpaperRepository.generateSeed()
    if (existing.isNotEmpty()) {
      _categoryDetailState.update {
        it.copy(
          currentPage = 1,
          currentSeed = newSeed,
          gridState = GridUiState.Success(items = existing, isRefreshing = true, hasMore = true),
        )
      }
    } else {
      _categoryDetailState.update {
        it.copy(currentPage = 1, currentSeed = newSeed, gridState = GridUiState.Loading)
      }
    }
    loadCategoryFeed(forceRandomRefresh = true, excludeUrls = excludeUrls)
  }

  fun loadMoreCategoryWallpapers() {
    val current = _categoryDetailState.value.gridState as? GridUiState.Success ?: return
    if (current.isLoadingMore || current.isRefreshing || !current.hasMore) return

    val nextPage = _categoryDetailState.value.currentPage + 1
    val excludeUrls = current.items.flatMap { listOf(it.fullUrl, it.thumbnailUrl) }.toSet()
    _categoryDetailState.update { it.copy(gridState = current.copy(isLoadingMore = true)) }

    viewModelScope.launch {
      val state = _categoryDetailState.value
      val result = repository.fetchCategoryWallpapers(
        category = state.category,
        page = nextPage,
        forceRandomRefresh = state.currentSeed != null,
        seed = state.currentSeed,
        excludeUrls = excludeUrls,
      )
      result.fold(
        onSuccess = { fetched ->
          val merged = (current.items + fetched.items).distinctBy { it.fullUrl }
          _categoryDetailState.update {
            it.copy(
              currentPage = nextPage,
              currentSeed = fetched.nextSeed ?: it.currentSeed,
              gridState = GridUiState.Success(
                items = merged,
                isLoadingMore = false,
                hasMore = fetched.hasMore && fetched.items.isNotEmpty(),
              ),
            )
          }
        },
        onFailure = {
          _categoryDetailState.update {
            it.copy(gridState = current.copy(isLoadingMore = false, hasMore = false))
          }
        },
      )
    }
  }

  private fun loadCategoryFeed(
    forceRandomRefresh: Boolean,
    excludeUrls: Set<String> = emptySet(),
  ) {
    categoryLoadJob?.cancel()
    categoryLoadJob = viewModelScope.launch {
      val state = _categoryDetailState.value
      val result = repository.fetchCategoryWallpapers(
        category = state.category,
        page = 1,
        forceRandomRefresh = forceRandomRefresh,
        seed = state.currentSeed,
        excludeUrls = excludeUrls,
      )
      result.fold(
        onSuccess = { fetched ->
          _categoryDetailState.update {
            it.copy(
              currentPage = 1,
              currentSeed = fetched.nextSeed ?: it.currentSeed,
              gridState = if (fetched.items.isNotEmpty()) {
                GridUiState.Success(items = fetched.items, isRefreshing = false, hasMore = fetched.hasMore)
              } else {
                GridUiState.Error("No wallpapers found in ${state.category.title}.")
              },
            )
          }
        },
        onFailure = { error ->
          val existing = (_categoryDetailState.value.gridState as? GridUiState.Success)?.items
          _categoryDetailState.update {
            it.copy(
              gridState = if (!existing.isNullOrEmpty()) {
                GridUiState.Success(items = existing, isRefreshing = false)
              } else {
                GridUiState.Error(error.message ?: "Failed to load ${state.category.title}")
              }
            )
          }
        },
      )
    }
  }

  private fun loadCategoryPreviews() {
    viewModelScope.launch {
      val previews = repository.fetchCategoryPreviewUrls()
      if (previews.isNotEmpty()) {
        _categoryPreviewUrls.value = previews
      }
    }
  }

  fun toggleFavorite(wallpaper: Wallpaper) {
    viewModelScope.launch {
      repository.toggleFavorite(wallpaper)
    }
  }

  fun getWallpaperById(id: String): Wallpaper? = repository.getWallpaperById(id)

  class Factory(private val repository: WallpaperRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      WallpaperFeedViewModel(repository) as T
  }
}
