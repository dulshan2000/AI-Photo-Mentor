package com.aiphoto.mentor.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aiphoto.mentor.data.local.AppDatabase
import com.aiphoto.mentor.data.local.dao.CritiqueDao
import com.aiphoto.mentor.data.local.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create daily_stats table
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS daily_stats (
                    date TEXT PRIMARY KEY NOT NULL,
                    critique_count INTEGER NOT NULL DEFAULT 0,
                    average_score REAL NOT NULL DEFAULT 0.0,
                    best_score INTEGER NOT NULL DEFAULT 0,
                    composition_avg REAL NOT NULL DEFAULT 0.0,
                    lighting_avg REAL NOT NULL DEFAULT 0.0,
                    technical_avg REAL NOT NULL DEFAULT 0.0,
                    created_at INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideCritiqueDao(database: AppDatabase): CritiqueDao {
        return database.critiqueDao()
    }

    @Provides
    fun provideStatsDao(database: AppDatabase): StatsDao {
        return database.statsDao()
    }
}
