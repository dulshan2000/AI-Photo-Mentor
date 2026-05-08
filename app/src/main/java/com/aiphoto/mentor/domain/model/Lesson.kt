package com.aiphoto.mentor.domain.model

/**
 * Represents a photography learning module/lesson.
 */
data class Lesson(
    val id: String,
    val title: String,
    val category: LessonCategory,
    val difficulty: DifficultyLevel,
    val durationMinutes: Int,
    val description: String,
    val content: List<LessonContent>,
    val practiceExercise: PracticeExercise? = null
)

/**
 * Categories of photography lessons.
 */
enum class LessonCategory {
    FUNDAMENTALS,
    COMPOSITION,
    LIGHTING,
    TECHNICAL,
    CREATIVE
}

/**
 * Difficulty levels for lessons.
 */
enum class DifficultyLevel {
    BEGINNER,
    INTERMEDIATE,
    ADVANCED
}

/**
 * Content block within a lesson.
 */
sealed class LessonContent {
    data class Text(val text: String) : LessonContent()
    data class Image(val resourceName: String, val caption: String? = null) : LessonContent()
    data class Tip(val text: String) : LessonContent()
    data class BulletPoint(val text: String) : LessonContent()
}

/**
 * Practice exercise associated with a lesson.
 */
data class PracticeExercise(
    val title: String,
    val description: String,
    val critiqueFocus: List<String> = emptyList()
)
