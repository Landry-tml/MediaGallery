package com.example.mediagallery.data.model

/**
 * Représente un élément média (image ou vidéo).
 */
data class MediaItem(
    val id: Long,
    val uri: String,
    val name: String,
    val mimeType: String,
    val size: Long,
    val dateAdded: Long,
    val dateModified: Long,
    val bucketId: Long,
    val bucketName: String,
    val width: Int,
    val height: Int,
    val duration: Long = 0L, // En millisecondes, 0 pour les images
    var isFavorite: Boolean = false
) {
    val isVideo: Boolean get() = mimeType.startsWith("video/")
    val isImage: Boolean get() = mimeType.startsWith("image/")
}
