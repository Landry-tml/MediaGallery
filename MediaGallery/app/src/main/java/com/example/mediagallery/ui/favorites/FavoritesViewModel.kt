package com.example.mediagallery.ui.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mediagallery.MediaGalleryApp
import com.example.mediagallery.data.model.MediaItem
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MediaGalleryApp).repository

    private val _favorites = MutableLiveData<List<MediaItem>>()
    val favorites: LiveData<List<MediaItem>> = _favorites

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repo.getFavorites().collectLatest { entities ->
                _isLoading.value = true
                val items = entities.map { entity ->
                    MediaItem(
                        id = entity.mediaId,
                        uri = entity.uri,
                        name = entity.name,
                        mimeType = entity.mimeType,
                        size = 0,
                        dateAdded = entity.addedAt / 1000,
                        dateModified = entity.addedAt / 1000,
                        bucketId = 0,
                        bucketName = "Favoris",
                        width = 0,
                        height = 0,
                        isFavorite = true
                    )
                }
                _favorites.value = items
                _isLoading.value = false
            }
        }
    }

    fun removeFromFavorites(item: MediaItem) {
        viewModelScope.launch {
            repo.toggleFavorite(item.copy(isFavorite = true))
        }
    }
}
