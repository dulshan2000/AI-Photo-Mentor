package com.aiphoto.mentor.data.remote

import com.aiphoto.mentor.data.remote.dto.CritiqueResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Url

interface CritiqueApiService {

    @Multipart
    @POST
    suspend fun uploadImage(
        @Url fullUrl: String,
        @Part image: MultipartBody.Part
    ): Response<CritiqueResponse>
}
