package com.aiphoto.mentor.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CritiqueResponse(
    @Json(name = "overall_score")
    val overallScore: Int? = null,

    @Json(name = "composition")
    val composition: CategoryCritiqueDto? = null,

    @Json(name = "lighting")
    val lighting: CategoryCritiqueDto? = null,

    @Json(name = "technical")
    val technical: CategoryCritiqueDto? = null,

    @Json(name = "improvement_steps")
    val improvementSteps: List<String>? = null,

    @Json(name = "original_image_path")
    val originalImagePath: String? = null
)

@JsonClass(generateAdapter = true)
data class CategoryCritiqueDto(
    @Json(name = "score")
    val score: Int? = null,

    @Json(name = "critique")
    val critique: String? = null
)
