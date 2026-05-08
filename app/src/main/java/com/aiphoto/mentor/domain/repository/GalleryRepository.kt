package com.aiphoto.mentor.domain.repository

import com.aiphoto.mentor.data.local.dao.CritiqueDao
import com.aiphoto.mentor.data.local.entity.PhotoCritiqueEntity
import com.aiphoto.mentor.data.mapper.CritiqueMapper
import com.aiphoto.mentor.domain.model.PhotoCritique
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GalleryRepository @Inject constructor(
    private val critiqueDao: CritiqueDao
) {

    fun getAllCritiques(): Flow<List<PhotoCritique>> {
        return critiqueDao.getAllCritiques()
            .map { entities ->
                CritiqueMapper.toDomainList(entities)
            }
    }

    suspend fun saveCritique(critique: PhotoCritique): Long = withContext(Dispatchers.IO) {
        val entity = CritiqueMapper.toEntity(critique)
        critiqueDao.insertCritique(entity)
    }

    suspend fun deleteCritiqueById(id: Long): Boolean = withContext(Dispatchers.IO) {
        critiqueDao.deleteCritiqueById(id) > 0
    }

    suspend fun getCritiqueCount(): Int = withContext(Dispatchers.IO) {
        critiqueDao.getCritiqueCount()
    }

    suspend fun clearAllCritiques() = withContext(Dispatchers.IO) {
        critiqueDao.deleteAllCritiques()
    }
}
