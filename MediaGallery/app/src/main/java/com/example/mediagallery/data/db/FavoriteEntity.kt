package com.example.mediagallery.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room pour stocker les médias favoris.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val mediaId: Long,
    val uri: String,
    val name: String,
    val mimeType: String,
    val addedAt: Long = System.currentTimeMillis()
)
