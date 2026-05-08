package com.aiphoto.mentor.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity to store daily photography statistics for progress tracking.
 * Each entry represents aggregated stats for a single day.
 */
@Entity(tableName = "daily_stats")
data class DailyStatsEntity(
    @PrimaryKey
    @ColumnInfo(name = "date")
    val date: String, // Format: YYYY-MM-DD

    @ColumnInfo(name = "critique_count")
    val critiqueCount: Int = 0,

    @ColumnInfo(name = "average_score")
    val averageScore: Double = 0.0,

    @ColumnInfo(name = "best_score")
    val bestScore: Int = 0,

    @ColumnInfo(name = "composition_avg")
    val compositionAvg: Double = 0.0,

    @ColumnInfo(name = "lighting_avg")
    val lightingAvg: Double = 0.0,

    @ColumnInfo(name = "technical_avg")
    val technicalAvg: Double = 0.0,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
