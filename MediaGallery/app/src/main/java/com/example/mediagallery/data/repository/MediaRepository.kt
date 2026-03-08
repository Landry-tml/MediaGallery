package com.example.mediagallery.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.example.mediagallery.data.db.AppDatabase
import com.example.mediagallery.data.db.FavoriteEntity
import com.example.mediagallery.data.model.Album
import com.example.mediagallery.data.model.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository central qui combine MediaStore et Room.
 */
class MediaRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val favoriteDao = db.favoriteDao()

    // ─── Favoris ─────────────────────────────────────────────────────────────

    fun getFavoriteIds(): Flow<List<Long>> = favoriteDao.getAllFavoriteIds()

    fun getFavorites(): Flow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()

    suspend fun isFavorite(mediaId: Long): Boolean =
        favoriteDao.isFavorite(mediaId) > 0

    suspend fun toggleFavorite(item: MediaItem) {
        if (isFavorite(item.id)) {
            favoriteDao.removeFavorite(item.id)
        } else {
            favoriteDao.addFavorite(
                FavoriteEntity(
                    mediaId = item.id,
                    uri = item.uri,
                    name = item.name,
                    mimeType = item.mimeType
                )
            )
        }
    }

    // ─── MediaStore : tous les médias ─────────────────────────────────────────

    suspend fun loadAllMedia(sortOrder: String = DEFAULT_SORT): List<MediaItem> =
        withContext(Dispatchers.IO) {
            val items = mutableListOf<MediaItem>()
            items += queryImages(sortOrder)
            items += queryVideos(sortOrder)
            items.sortedByDescending { it.dateAdded }
        }

    suspend fun loadImagesOnly(sortOrder: String = DEFAULT_SORT): List<MediaItem> =
        withContext(Dispatchers.IO) { queryImages(sortOrder) }

    suspend fun loadVideosOnly(sortOrder: String = DEFAULT_SORT): List<MediaItem> =
        withContext(Dispatchers.IO) { queryVideos(sortOrder) }

    suspend fun loadAlbums(): List<Album> = withContext(Dispatchers.IO) {
        val albumMap = mutableMapOf<Long, Album>()
        val allMedia = loadAllMedia()
        allMedia.forEach { item ->
            val existing = albumMap[item.bucketId]
            if (existing == null) {
                albumMap[item.bucketId] = Album(
                    id = item.bucketId,
                    name = item.bucketName,
                    coverUri = item.uri,
                    mediaCount = 1,
                    bucketId = item.bucketId
                )
            } else {
                albumMap[item.bucketId] = existing.copy(mediaCount = existing.mediaCount + 1)
            }
        }
        albumMap.values.sortedByDescending { it.mediaCount }
    }

    suspend fun loadMediaForAlbum(bucketId: Long): List<MediaItem> =
        withContext(Dispatchers.IO) {
            loadAllMedia().filter { it.bucketId == bucketId }
        }

    // ─── Requêtes MediaStore privées ──────────────────────────────────────────

    private fun queryImages(sortOrder: String): List<MediaItem> {
        val items = mutableListOf<MediaItem>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT
        )
        context.contentResolver.query(collection, projection, null, null, sortOrder)
            ?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
                val bucketIdCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
                val bucketNameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id).toString()
                    items.add(
                        MediaItem(
                            id = id,
                            uri = uri,
                            name = cursor.getString(nameCol) ?: "image",
                            mimeType = cursor.getString(mimeCol) ?: "image/jpeg",
                            size = cursor.getLong(sizeCol),
                            dateAdded = cursor.getLong(dateAddedCol),
                            dateModified = cursor.getLong(dateModCol),
                            bucketId = cursor.getLong(bucketIdCol),
                            bucketName = cursor.getString(bucketNameCol) ?: "Photos",
                            width = cursor.getInt(widthCol),
                            height = cursor.getInt(heightCol),
                            duration = 0L
                        )
                    )
                }
            }
        return items
    }

    private fun queryVideos(sortOrder: String): List<MediaItem> {
        val items = mutableListOf<MediaItem>()
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DATE_MODIFIED,
            MediaStore.Video.Media.BUCKET_ID,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.DURATION
        )
        context.contentResolver.query(collection, projection, null, null, sortOrder)
            ?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
                val bucketIdCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID)
                val bucketNameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id).toString()
                    items.add(
                        MediaItem(
                            id = id,
                            uri = uri,
                            name = cursor.getString(nameCol) ?: "video",
                            mimeType = cursor.getString(mimeCol) ?: "video/mp4",
                            size = cursor.getLong(sizeCol),
                            dateAdded = cursor.getLong(dateAddedCol),
                            dateModified = cursor.getLong(dateModCol),
                            bucketId = cursor.getLong(bucketIdCol),
                            bucketName = cursor.getString(bucketNameCol) ?: "Videos",
                            width = cursor.getInt(widthCol),
                            height = cursor.getInt(heightCol),
                            duration = cursor.getLong(durationCol)
                        )
                    )
                }
            }
        return items
    }

    companion object {
        const val DEFAULT_SORT = "${MediaStore.MediaColumns.DATE_ADDED} DESC"
    }
}
