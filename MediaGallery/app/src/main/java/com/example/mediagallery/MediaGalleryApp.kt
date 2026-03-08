package com.example.mediagallery

import android.app.Application
import com.example.mediagallery.data.repository.MediaRepository

/**
 * Application class pour initialiser le repository partagé.
 */
class MediaGalleryApp : Application() {

    lateinit var repository: MediaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = MediaRepository(this)
    }
}
