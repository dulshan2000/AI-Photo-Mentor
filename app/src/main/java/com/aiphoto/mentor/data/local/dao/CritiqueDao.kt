package com.aiphoto.mentor.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aiphoto.mentor.data.local.entity.PhotoCritiqueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CritiqueDao {

    @Query("SELECT * FROM photo_critiques ORDER BY created_at DESC")
    fun getAllCritiques(): Flow<List<PhotoCritiqueEntity>>

    @Query("SELECT * FROM photo_critiques WHERE id = :id")
    suspend fun getCritiqueById(id: Long): PhotoCritiqueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCritique(critique: PhotoCritiqueEntity): Long

    @Delete
    suspend fun deleteCritique(critique: PhotoCritiqueEntity)

    @Query("DELETE FROM photo_critiques WHERE id = :id")
    suspend fun deleteCritiqueById(id: Long): Int

    @Query("SELECT COUNT(*) FROM photo_critiques")
    suspend fun getCritiqueCount(): Int

    @Query("DELETE FROM photo_critiques")
    suspend fun deleteAllCritiques()
}
