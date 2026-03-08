package com.example.mediagallery.data.model

/**
 * Représente un album (dossier) de médias.
 */
data class Album(
    val id: Long,
    val name: String,
    val coverUri: String,
    val mediaCount: Int,
    val bucketId: Long
)
