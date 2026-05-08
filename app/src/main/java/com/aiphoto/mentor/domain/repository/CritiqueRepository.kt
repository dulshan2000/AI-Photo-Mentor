package com.aiphoto.mentor.domain.repository

import com.aiphoto.mentor.data.local.SettingsDataStore
import com.aiphoto.mentor.data.remote.CritiqueApiService
import com.aiphoto.mentor.data.remote.dto.CritiqueResponse
import com.aiphoto.mentor.domain.model.CategoryCritique
import com.aiphoto.mentor.domain.model.PhotoCritique
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

sealed class CritiqueResult {
    data class Success(val critique: PhotoCritique) : CritiqueResult()
    data class Error(val message: String) : CritiqueResult()
}

@Singleton
class CritiqueRepository @Inject constructor(
    private val apiService: CritiqueApiService,
    private val settingsDataStore: SettingsDataStore
) {

    fun submitPhotoForCritique(imagePath: String): Flow<CritiqueResult> = flow {
        try {
            val baseUrl = settingsDataStore.ngrokUrl.first()
            
            if (baseUrl.isBlank()) {
                emit(CritiqueResult.Error("ngrok URL not configured. Please set it in Settings."))
                return@flow
            }

            val fullUrl = "$baseUrl/critique"
            
            val imageFile = File(imagePath)
            if (!imageFile.exists()) {
                emit(CritiqueResult.Error("Image file not found"))
                return@flow
            }

            // Debug: Log file details to verify unique images are sent
            android.util.Log.d("CritiqueRepository", "Sending image: ${imageFile.name}, size: ${imageFile.length()} bytes, path: $imagePath")

            // Create multipart request
            val mediaType = "image/jpeg".toMediaTypeOrNull()
                ?: throw IllegalStateException("Failed to create media type")
            val requestBody = imageFile.asRequestBody(mediaType)

            val multipartBody = MultipartBody.Part.createFormData(
                "file",
                imageFile.name,
                requestBody
            )

            val response: Response<CritiqueResponse> = apiService.uploadImage(fullUrl, multipartBody)

            if (response.isSuccessful) {
                val dto = response.body()
                if (dto != null) {
                    val critique = mapDtoToDomain(dto, imagePath)
                    emit(CritiqueResult.Success(critique))
                } else {
                    emit(CritiqueResult.Error("Empty response from server"))
                }
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                emit(CritiqueResult.Error("Server error: ${response.code()} - $errorBody"))
            }

        } catch (e: Exception) {
            emit(CritiqueResult.Error("Network error: ${e.message ?: "Unknown error"}"))
        }
    }.flowOn(Dispatchers.IO)

    private fun mapDtoToDomain(dto: CritiqueResponse, localImageUri: String): PhotoCritique {
        return PhotoCritique(
            overallScore = dto.overallScore ?: 0,
            composition = dto.composition?.let { 
                CategoryCritique(
                    score = it.score ?: 0,
                    critique = it.critique ?: ""
                )
            } ?: CategoryCritique.EMPTY,
            lighting = dto.lighting?.let {
                CategoryCritique(
                    score = it.score ?: 0,
                    critique = it.critique ?: ""
                )
            } ?: CategoryCritique.EMPTY,
            technical = dto.technical?.let {
                CategoryCritique(
                    score = it.score ?: 0,
                    critique = it.critique ?: ""
                )
            } ?: CategoryCritique.EMPTY,
            improvementSteps = dto.improvementSteps?.takeIf { it.isNotEmpty() } 
                ?: listOf("No specific improvements suggested."),
            localImageUri = localImageUri
        )
    }

    suspend fun getNgrokUrl(): String {
        return settingsDataStore.ngrokUrl.first()
    }

    suspend fun setNgrokUrl(url: String) {
        settingsDataStore.setNgrokUrl(url)
    }
}
