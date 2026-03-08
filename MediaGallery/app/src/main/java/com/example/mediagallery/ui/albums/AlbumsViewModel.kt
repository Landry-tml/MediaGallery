package com.example.mediagallery.ui.albums

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mediagallery.MediaGalleryApp
import com.example.mediagallery.data.model.Album
import com.example.mediagallery.data.model.MediaItem
import kotlinx.coroutines.launch

class AlbumsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MediaGalleryApp).repository

    private val _albums = MutableLiveData<List<Album>>()
    val albums: LiveData<List<Album>> = _albums

    private val _albumMedia = MutableLiveData<List<MediaItem>>()
    val albumMedia: LiveData<List<MediaItem>> = _albumMedia

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadAlbums()
    }

    fun loadAlbums() {
        viewModelScope.launch {
            _isLoading.value = true
            _albums.value = repo.loadAlbums()
            _isLoading.value = false
        }
    }

    fun loadAlbumMedia(bucketId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _albumMedia.value = repo.loadMediaForAlbum(bucketId)
            _isLoading.value = false
        }
    }
}
