package com.aiphoto.mentor.domain.repository

import com.aiphoto.mentor.data.local.dao.StatsDao
import com.aiphoto.mentor.data.local.entity.DailyStatsEntity
import com.aiphoto.mentor.domain.model.DailyStats
import com.aiphoto.mentor.domain.model.OverallStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing photography progress statistics.
 */
@Singleton
class ProgressRepository @Inject constructor(
    private val statsDao: StatsDao
) {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    /**
     * Get daily stats for the last N days.
     */
    fun getScoreHistory(days: Int): Flow<List<DailyStats>> {
        val startDate = LocalDate.now().minusDays(days.toLong() - 1).format(dateFormatter)
        return statsDao.getStatsFromDate(startDate).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Get all daily stats.
     */
    fun getAllStats(): Flow<List<DailyStats>> {
        return statsDao.getAllStats().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Get overall statistics.
     */
    fun getOverallStats(): Flow<OverallStats> {
        return combine(
            statsDao.getTotalCritiquesCount(),
            statsDao.getActiveDaysCount(),
            statsDao.getOverallAverageScore(),
            statsDao.getBestScore(),
            statsDao.getAllStats()
        ) { totalCritiques, activeDays, avgScore, bestScore, allStats ->
            val sortedDates = allStats
                .filter { it.critiqueCount > 0 }
                .map { LocalDate.parse(it.date, dateFormatter) }
                .sorted()

            val currentStreak = calculateCurrentStreak(sortedDates)
            val longestStreak = calculateLongestStreak(sortedDates)

            OverallStats(
                totalCritiques = totalCritiques,
                activeDays = activeDays,
                overallAverageScore = avgScore ?: 0.0,
                bestScore = bestScore ?: 0,
                currentStreak = currentStreak,
                longestStreak = longestStreak
            )
        }
    }

    /**
     * Record a new critique in the daily stats.
     */
    suspend fun recordCritique(
        overallScore: Int,
        compositionScore: Int,
        lightingScore: Int,
        technicalScore: Int
    ) {
        val today = LocalDate.now().format(dateFormatter)
        val existingStats = statsDao.getStatsForDate(today)

        val newStats = if (existingStats != null) {
            val newCount = existingStats.critiqueCount + 1
            val newAvg = ((existingStats.averageScore * existingStats.critiqueCount) + overallScore) / newCount
            val newCompAvg = ((existingStats.compositionAvg * existingStats.critiqueCount) + compositionScore) / newCount
            val newLightingAvg = ((existingStats.lightingAvg * existingStats.critiqueCount) + lightingScore) / newCount
            val newTechAvg = ((existingStats.technicalAvg * existingStats.critiqueCount) + technicalScore) / newCount

            existingStats.copy(
                critiqueCount = newCount,
                averageScore = newAvg,
                bestScore = maxOf(existingStats.bestScore, overallScore),
                compositionAvg = newCompAvg,
                lightingAvg = newLightingAvg,
                technicalAvg = newTechAvg
            )
        } else {
            DailyStatsEntity(
                date = today,
                critiqueCount = 1,
                averageScore = overallScore.toDouble(),
                bestScore = overallScore,
                compositionAvg = compositionScore.toDouble(),
                lightingAvg = lightingScore.toDouble(),
                technicalAvg = technicalScore.toDouble()
            )
        }

        statsDao.insertOrUpdateStats(newStats)
    }

    private fun calculateCurrentStreak(dates: List<LocalDate>): Int {
        if (dates.isEmpty()) return 0

        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        // Check if user has activity today or yesterday
        val mostRecentDate = dates.last()
        if (mostRecentDate != today && mostRecentDate != yesterday) {
            return 0
        }

        var streak = 1
        var checkDate = mostRecentDate

        for (i in dates.size - 2 downTo 0) {
            val prevDate = dates[i]
            if (ChronoUnit.DAYS.between(prevDate, checkDate) == 1L) {
                streak++
                checkDate = prevDate
            } else {
                break
            }
        }

        return streak
    }

    private fun calculateLongestStreak(dates: List<LocalDate>): Int {
        if (dates.isEmpty()) return 0

        var maxStreak = 1
        var currentStreak = 1

        for (i in 1 until dates.size) {
            val prevDate = dates[i - 1]
            val currDate = dates[i]

            if (ChronoUnit.DAYS.between(prevDate, currDate) == 1L) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak)
            } else {
                currentStreak = 1
            }
        }

        return maxStreak
    }

    private fun DailyStatsEntity.toDomain(): DailyStats {
        return DailyStats(
            date = date,
            critiqueCount = critiqueCount,
            averageScore = averageScore,
            bestScore = bestScore,
            compositionAvg = compositionAvg,
            lightingAvg = lightingAvg,
            technicalAvg = technicalAvg
        )
    }
}
