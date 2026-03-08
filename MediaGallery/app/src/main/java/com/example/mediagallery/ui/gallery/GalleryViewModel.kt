package com.example.mediagallery.ui.gallery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mediagallery.MediaGalleryApp
import com.example.mediagallery.data.model.MediaItem
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class MediaFilter { ALL, IMAGES, VIDEOS }
enum class SortOrder { DATE_DESC, DATE_ASC, NAME_ASC, SIZE_DESC }

class GalleryViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MediaGalleryApp).repository

    private val _mediaItems = MutableLiveData<List<MediaItem>>()
    val mediaItems: LiveData<List<MediaItem>> = _mediaItems

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _favoriteIds = MutableLiveData<Set<Long>>(emptySet())
    val favoriteIds: LiveData<Set<Long>> = _favoriteIds

    var currentFilter = MediaFilter.ALL
    var currentSort = SortOrder.DATE_DESC

    init {
        observeFavorites()
        loadMedia()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repo.getFavoriteIds().collectLatest { ids ->
                _favoriteIds.value = ids.toSet()
            }
        }
    }

    fun loadMedia() {
        viewModelScope.launch {
            _isLoading.value = true
            val raw = when (currentFilter) {
                MediaFilter.ALL -> repo.loadAllMedia()
                MediaFilter.IMAGES -> repo.loadImagesOnly()
                MediaFilter.VIDEOS -> repo.loadVideosOnly()
            }
            val sorted = when (currentSort) {
                SortOrder.DATE_DESC -> raw.sortedByDescending { it.dateAdded }
                SortOrder.DATE_ASC -> raw.sortedBy { it.dateAdded }
                SortOrder.NAME_ASC -> raw.sortedBy { it.name }
                SortOrder.SIZE_DESC -> raw.sortedByDescending { it.size }
            }
            val favIds = _favoriteIds.value ?: emptySet()
            _mediaItems.value = sorted.map { it.copy(isFavorite = it.id in favIds) }
            _isLoading.value = false
        }
    }

    fun setFilter(filter: MediaFilter) {
        currentFilter = filter
        loadMedia()
    }

    fun setSortOrder(sort: SortOrder) {
        currentSort = sort
        loadMedia()
    }

    fun toggleFavorite(item: MediaItem) {
        viewModelScope.launch {
            repo.toggleFavorite(item)
        }
    }
}
