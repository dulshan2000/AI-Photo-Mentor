package com.aiphoto.mentor.domain.model

data class PhotoCritique(
    val id: Long = 0,
    val overallScore: Int,
    val composition: CategoryCritique,
    val lighting: CategoryCritique,
    val technical: CategoryCritique,
    val improvementSteps: List<String>,
    val localImageUri: String
)

data class CategoryCritique(
    val score: Int,
    val critique: String
) {
    companion object {
        val EMPTY = CategoryCritique(
            score = 0,
            critique = ""
        )
    }
}
