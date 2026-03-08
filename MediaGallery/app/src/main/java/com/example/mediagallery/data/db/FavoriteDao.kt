package com.example.mediagallery.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO pour les opérations sur les favoris.
 */
@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT mediaId FROM favorites")
    fun getAllFavoriteIds(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM favorites WHERE mediaId = :mediaId")
    suspend fun isFavorite(mediaId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE mediaId = :mediaId")
    suspend fun removeFavorite(mediaId: Long)

    @Query("DELETE FROM favorites")
    suspend fun clearAll()
}
