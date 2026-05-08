package com.aiphoto.mentor.data.repository

import android.content.Context
import com.aiphoto.mentor.data.local.SettingsDataStore
import com.aiphoto.mentor.domain.model.DifficultyLevel
import com.aiphoto.mentor.domain.model.Lesson
import com.aiphoto.mentor.domain.model.LessonCategory
import com.aiphoto.mentor.domain.model.LessonContent
import com.aiphoto.mentor.domain.model.PracticeExercise
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing learning modules and lessons.
 * Content is bundled in the app for offline access.
 */
@Singleton
class LearnRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {

    private val lessons = listOf(
        Lesson(
            id = "rule_of_thirds",
            title = "Rule of Thirds",
            category = LessonCategory.COMPOSITION,
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 5,
            description = "Learn the fundamental composition technique used by professional photographers.",
            content = listOf(
                LessonContent.Text(
                    "The Rule of Thirds is one of the most fundamental composition techniques in photography. " +
                    "Instead of placing your subject in the center of the frame, imagine dividing your image " +
                    "into a 3x3 grid using two horizontal and two vertical lines."
                ),
                LessonContent.Tip(
                    "Place key elements along these grid lines or at their intersection points for more dynamic and engaging photos."
                ),
                LessonContent.Text(
                    "This technique creates a sense of balance and guides the viewer's eye through the image naturally."
                ),
                LessonContent.BulletPoint("Align horizons with the top or bottom third line"),
                LessonContent.BulletPoint("Place subjects at intersection points for maximum impact"),
                LessonContent.BulletPoint("Use negative space effectively in the remaining two-thirds")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Rule of Thirds",
                description = "Take 3 photos using the rule of thirds. Place your subject off-center and use the grid overlay to help compose your shots.",
                critiqueFocus = listOf("composition")
            )
        ),
        Lesson(
            id = "leading_lines",
            title = "Leading Lines",
            category = LessonCategory.COMPOSITION,
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 6,
            description = "Use natural lines to guide the viewer's eye through your photographs.",
            content = listOf(
                LessonContent.Text(
                    "Leading lines are natural lines in a scene that guide the viewer's eye toward a specific point of interest. " +
                    "These can be roads, fences, shorelines, architectural elements, or even shadows."
                ),
                LessonContent.Tip(
                    "Position yourself so lines converge toward your main subject, creating depth and drawing attention."
                ),
                LessonContent.Text(
                    "Strong leading lines create a visual journey for the viewer, making your photos more engaging and dynamic."
                ),
                LessonContent.BulletPoint("Roads and pathways draw attention to distant subjects"),
                LessonContent.BulletPoint("Architectural lines can frame subjects beautifully"),
                LessonContent.BulletPoint("Natural lines like rivers and shorelines create flow")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Leading Lines",
                description = "Find and photograph 3 different scenes with natural leading lines. Experiment with different angles to maximize the effect.",
                critiqueFocus = listOf("composition")
            )
        ),
        Lesson(
            id = "golden_hour",
            title = "Golden Hour Lighting",
            category = LessonCategory.LIGHTING,
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 7,
            description = "Master the magical light that transforms ordinary scenes into extraordinary photographs.",
            content = listOf(
                LessonContent.Text(
                    "Golden hour refers to the period shortly after sunrise or before sunset when the light is " +
                    "redder and softer than when the sun is higher in the sky. This creates warm, flattering illumination."
                ),
                LessonContent.Tip(
                    "Golden hour is the best time for portraits, landscapes, and any scene where you want warm, dimensional light."
                ),
                LessonContent.Text(
                    "The low angle of the sun creates long shadows and adds depth and texture to your images. " +
                    "The warm color temperature enhances skin tones and creates a dreamy atmosphere."
                ),
                LessonContent.BulletPoint("Arrive 30 minutes before sunset for the best light"),
                LessonContent.BulletPoint("Use backlighting for a beautiful halo effect"),
                LessonContent.BulletPoint("Side lighting emphasizes texture and dimension")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Golden Hour",
                description = "Take 3 photos during golden hour. Experiment with backlighting, side lighting, and front lighting to see the different effects.",
                critiqueFocus = listOf("lighting", "composition")
            )
        ),
        Lesson(
            id = "exposure_basics",
            title = "Exposure Triangle",
            category = LessonCategory.TECHNICAL,
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 10,
            description = "Understand the relationship between ISO, shutter speed, and aperture.",
            content = listOf(
                LessonContent.Text(
                    "The exposure triangle consists of three fundamental elements that control how light " +
                    "reaches your camera sensor: ISO, Shutter Speed, and Aperture."
                ),
                LessonContent.Text(
                    "ISO controls your sensor's sensitivity to light. Higher ISO means more sensitivity " +
                    "but can introduce noise. Lower ISO produces cleaner images but requires more light."
                ),
                LessonContent.Text(
                    "Shutter Speed determines how long the sensor is exposed to light. Faster speeds freeze " +
                    "motion, while slower speeds create motion blur and allow more light in."
                ),
                LessonContent.Text(
                    "Aperture (f-stop) controls the size of the lens opening. Lower f-numbers (f/1.8, f/2.8) " +
                    "let in more light and create shallow depth of field. Higher f-numbers keep more in focus."
                ),
                LessonContent.Tip(
                    "Changing one setting requires adjusting another to maintain proper exposure. Practice finding the right balance!"
                )
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Exposure Control",
                description = "Take the same scene with 3 different exposure settings. Notice how changing one element affects your image.",
                critiqueFocus = listOf("technical")
            )
        ),
        Lesson(
            id = "framing",
            title = "Framing Your Subject",
            category = LessonCategory.COMPOSITION,
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 6,
            description = "Use natural frames to draw attention to your subject and add depth.",
            content = listOf(
                LessonContent.Text(
                    "Framing is a composition technique where you use elements within the scene to create " +
                    "a 'frame' around your subject. This adds depth and draws the viewer's eye to the main focal point."
                ),
                LessonContent.Text(
                    "Natural frames can be doorways, windows, tree branches, arches, or even people. " +
                    "The frame creates context and layers within your image."
                ),
                LessonContent.Tip(
                    "Don't let the frame overpower your subject. It should enhance, not distract from, the main point of interest."
                ),
                LessonContent.BulletPoint("Doorways and windows create strong geometric frames"),
                LessonContent.BulletPoint("Overhanging branches add organic, natural frames"),
                LessonContent.BulletPoint("Shooting through objects creates interesting foreground elements")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Natural Framing",
                description = "Find 3 different natural frames and photograph your subject through them. Experiment with depth of field.",
                critiqueFocus = listOf("composition", "technical")
            )
        ),
        Lesson(
            id = "symmetry",
            title = "Symmetry and Patterns",
            category = LessonCategory.COMPOSITION,
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 5,
            description = "Create visually striking images using symmetry and repeating patterns.",
            content = listOf(
                LessonContent.Text(
                    "Symmetry creates a sense of harmony and balance in your photographs. When both halves " +
                    "of an image mirror each other, it creates a powerful visual impact."
                ),
                LessonContent.Text(
                    "Look for symmetrical subjects in architecture, reflections in water, or naturally occurring " +
                    "patterns in nature. Breaking symmetry with a single contrasting element can also be effective."
                ),
                LessonContent.Tip(
                    "Use your camera's grid overlay to ensure perfect alignment when shooting symmetrical subjects."
                ),
                LessonContent.BulletPoint("Reflections in still water create perfect symmetry"),
                LessonContent.BulletPoint("Architecture often features strong symmetrical lines"),
                LessonContent.BulletPoint("Breaking symmetry creates visual tension and interest")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Symmetry",
                description = "Find and photograph 3 symmetrical scenes. Try both perfect symmetry and intentional asymmetry.",
                critiqueFocus = listOf("composition")
            )
        ),
        Lesson(
            id = "portrait_lighting",
            title = "Portrait Lighting Basics",
            category = LessonCategory.LIGHTING,
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 8,
            description = "Learn essential lighting patterns for flattering portraits.",
            content = listOf(
                LessonContent.Text(
                    "Portrait lighting dramatically affects how your subject appears. The position and quality " +
                    "of light can emphasize features, create mood, or hide imperfections."
                ),
                LessonContent.Text(
                    "Front lighting illuminates the face evenly but can appear flat. Side lighting creates " +
                    "depth and dimension through shadows. Backlighting creates a rim light effect."
                ),
                LessonContent.Text(
                    "Soft light (cloudy days, diffused window light) is generally most flattering for portraits, " +
                    "as it minimizes harsh shadows and reduces skin texture."
                ),
                LessonContent.Tip(
                    "The 'golden hour' before sunset provides the most flattering natural light for portraits."
                ),
                LessonContent.BulletPoint("Eye-level lighting creates the most natural look"),
                LessonContent.BulletPoint("Shoot from shadow side for more dramatic portraits"),
                LessonContent.BulletPoint("Use reflectors or fill flash to soften shadows")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Portrait Lighting",
                description = "Take portraits using front, side, and backlighting. Compare how each affects the mood and dimension.",
                critiqueFocus = listOf("lighting", "composition")
            )
        ),
        Lesson(
            id = "minimalism",
            title = "Minimalist Composition",
            category = LessonCategory.CREATIVE,
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 6,
            description = "Less is more. Create powerful images by removing distractions.",
            content = listOf(
                LessonContent.Text(
                    "Minimalist photography focuses on simplicity, using minimal elements to create maximum impact. " +
                    "This approach can produce powerful, contemplative images that stand out."
                ),
                LessonContent.Text(
                    "Look for negative space, simple color palettes, and isolated subjects. " +
                    "The empty space becomes an active element in your composition."
                ),
                LessonContent.Tip(
                    "When composing a minimalist shot, ask yourself: 'What can I remove without losing the essence of the image?"
                ),
                LessonContent.BulletPoint("Use negative space to emphasize your subject"),
                LessonContent.BulletPoint("Simplify color palettes to 2-3 dominant colors"),
                LessonContent.BulletPoint("Isolate subjects against clean backgrounds")
            ),
            practiceExercise = PracticeExercise(
                title = "Practice: Minimalism",
                description = "Create 3 minimalist photographs. Focus on negative space, simple subjects, and clean compositions.",
                critiqueFocus = listOf("composition", "creative")
            )
        )
    )

    /**
     * Get all available lessons.
     */
    fun getAllLessons(): Flow<List<Lesson>> = flow {
        emit(lessons)
    }

    /**
     * Get lessons filtered by category.
     */
    fun getLessonsByCategory(category: LessonCategory): Flow<List<Lesson>> = flow {
        emit(lessons.filter { it.category == category })
    }

    /**
     * Get a specific lesson by ID.
     */
    suspend fun getLessonById(id: String): Lesson? {
        return lessons.find { it.id == id }
    }

    /**
     * Get completed lesson IDs.
     */
    fun getCompletedLessons(): Flow<Set<String>> {
        return settingsDataStore.completedLessons.map { it.toSet() }
    }

    /**
     * Mark a lesson as completed.
     */
    suspend fun markLessonComplete(lessonId: String) {
        val current = settingsDataStore.completedLessons.first().toMutableSet()
        current.add(lessonId)
        settingsDataStore.setCompletedLessons(current.toList())
    }

    /**
     * Get lesson progress percentage.
     */
    fun getLessonProgress(): Flow<Float> = flow {
        val completed = getCompletedLessons().first().size
        val total = lessons.size
        emit(if (total > 0) completed.toFloat() / total else 0f)
    }
}
