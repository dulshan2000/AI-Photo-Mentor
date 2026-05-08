package com.aiphoto.mentor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aiphoto.mentor.data.local.entity.DailyStatsEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing and managing daily photography statistics.
 */
@Dao
interface StatsDao {

    @Query("SELECT * FROM daily_stats ORDER BY date DESC")
    fun getAllStats(): Flow<List<DailyStatsEntity>>

    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT :limit")
    fun getRecentStats(limit: Int): Flow<List<DailyStatsEntity>>

    @Query("SELECT * FROM daily_stats WHERE date = :date")
    suspend fun getStatsForDate(date: String): DailyStatsEntity?

    @Query("SELECT * FROM daily_stats WHERE date >= :startDate ORDER BY date ASC")
    fun getStatsFromDate(startDate: String): Flow<List<DailyStatsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStats(stats: DailyStatsEntity)

    @Query("SELECT COUNT(*) FROM daily_stats WHERE critique_count > 0")
    fun getActiveDaysCount(): Flow<Int>

    @Query("SELECT SUM(critique_count) FROM daily_stats")
    fun getTotalCritiquesCount(): Flow<Int>

    @Query("SELECT AVG(average_score) FROM daily_stats WHERE critique_count > 0")
    fun getOverallAverageScore(): Flow<Double?>

    @Query("SELECT MAX(best_score) FROM daily_stats")
    fun getBestScore(): Flow<Int?>

    @Query("DELETE FROM daily_stats")
    suspend fun deleteAllStats()
}
