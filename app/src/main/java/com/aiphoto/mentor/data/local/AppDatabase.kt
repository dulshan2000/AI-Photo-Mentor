package com.aiphoto.mentor.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.aiphoto.mentor.data.local.converter.Converters
import com.aiphoto.mentor.data.local.dao.CritiqueDao
import com.aiphoto.mentor.data.local.dao.StatsDao
import com.aiphoto.mentor.data.local.entity.DailyStatsEntity
import com.aiphoto.mentor.data.local.entity.PhotoCritiqueEntity

@Database(
    entities = [PhotoCritiqueEntity::class, DailyStatsEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun critiqueDao(): CritiqueDao
    abstract fun statsDao(): StatsDao

    companion object {
        const val DATABASE_NAME = "photo_mentor_db"
    }
}
