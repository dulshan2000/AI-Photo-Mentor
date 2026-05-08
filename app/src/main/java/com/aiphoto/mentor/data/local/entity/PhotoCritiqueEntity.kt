package com.aiphoto.mentor.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "photo_critiques")
data class PhotoCritiqueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "overall_score")
    val overallScore: Int,

    @ColumnInfo(name = "composition_score")
    val compositionScore: Int,

    @ColumnInfo(name = "composition_critique")
    val compositionCritique: String,

    @ColumnInfo(name = "lighting_score")
    val lightingScore: Int,

    @ColumnInfo(name = "lighting_critique")
    val lightingCritique: String,

    @ColumnInfo(name = "technical_score")
    val technicalScore: Int,

    @ColumnInfo(name = "technical_critique")
    val technicalCritique: String,

    @ColumnInfo(name = "improvement_steps")
    val improvementSteps: List<String>,

    @ColumnInfo(name = "local_image_uri")
    val localImageUri: String,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
