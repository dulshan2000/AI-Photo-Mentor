package com.aiphoto.mentor.domain.model

/**
 * Represents daily photography statistics for progress tracking.
 */
data class DailyStats(
    val date: String, // YYYY-MM-DD
    val critiqueCount: Int,
    val averageScore: Double,
    val bestScore: Int,
    val compositionAvg: Double,
    val lightingAvg: Double,
    val technicalAvg: Double
)

/**
 * Overall user statistics across all time.
 */
data class OverallStats(
    val totalCritiques: Int,
    val activeDays: Int,
    val overallAverageScore: Double,
    val bestScore: Int,
    val currentStreak: Int,
    val longestStreak: Int
)

/**
 * Category trend data for charting.
 */
data class CategoryTrends(
    val composition: List<Double>,
    val lighting: List<Double>,
    val technical: List<Double>
)
