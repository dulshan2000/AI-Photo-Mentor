# AI Photo Mentor - Android Application

## Abstract

AI Photo Mentor is an intelligent mobile photography assistant that combines on-device camera capabilities with cloud-based Vision-Language Model (VLM) inference to provide real-time, professional-grade photography critiques. Built with modern Android architecture patterns, the application enables users to capture photos, receive AI-powered analysis across composition, lighting, and technical dimensions, track their progress over time, and access structured learning modules to improve their photography skills.

## 1. System Architecture

### 1.1 Overview

The application follows a **Clean Architecture** approach with a modular, layered design that separates concerns into distinct domains:

```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                     │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐  │
│  │   Camera    │ │  Critique   │ │    Learn/Progress   │  │
│  │   Screen    │ │   Screen    │ │      Screens        │  │
│  └─────────────┘ └─────────────┘ └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                      Domain Layer                          │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐  │
│  │   Models    │ │ Repositories│ │      Use Cases      │  │
│  │ (Critique,  │ │(Interface)  │ │                     │  │
│  │  Lesson)    │ │             │ │                     │  │
│  └─────────────┘ └─────────────┘ └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                       Data Layer                           │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐  │
│  │    Local    │ │    Remote   │ │     Repository      │  │
│  │   (Room,    │ │  (Retrofit, │ │   Implementations   │  │
│  │ DataStore)  │ │   ngrok)    │ │                     │  │
│  └─────────────┘ └─────────────┘ └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### 1.2 Technology Stack

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| **Language** | Kotlin | 2.0.21 | Primary development language |
| **UI Framework** | Jetpack Compose | 2024.09.00 BOM | Declarative UI toolkit |
| **Architecture** | MVVM + MVI | - | State management pattern |
| **Dependency Injection** | Hilt | 2.48.1 | Dependency injection framework |
| **Camera** | CameraX | 1.3.4 | Camera capabilities |
| **Networking** | Retrofit + OkHttp | 2.11.0 / 4.12.0 | HTTP client for API communication |
| **JSON Parsing** | Moshi | 1.15.1 | JSON serialization/deserialization |
| **Local Database** | Room | 2.6.1 | SQLite abstraction for critique storage |
| **Preferences** | DataStore | 1.1.4 | Type-safe preference storage |
| **Image Loading** | Coil | 2.6.0 | Async image loading and caching |
| **Navigation** | Compose Navigation | 2.8.9 | In-app navigation |
| **Async Operations** | Kotlin Coroutines + Flow | - | Asynchronous programming |
| **Build System** | Gradle with KSP | 8.12.1 | Build automation |

### 1.3 Project Structure

```
app/src/main/java/com/aiphoto/mentor/
├── MainActivity.kt                    # Entry point, navigation host
├── PhotoMentorApplication.kt          # Application class with Hilt
├── data/
│   ├── local/                         # Local data sources
│   │   ├── AppDatabase.kt            # Room database definition
│   │   ├── SettingsDataStore.kt      # User preferences
│   │   ├── converter/Converters.kt   # Type converters for Room
│   │   ├── dao/                        # Data Access Objects
│   │   │   ├── CritiqueDao.kt
│   │   │   └── StatsDao.kt
│   │   └── entity/                     # Database entities
│   │       ├── PhotoCritiqueEntity.kt
│   │       └── DailyStatsEntity.kt
│   ├── mapper/
│   │   └── CritiqueMapper.kt          # DTO-Domain mapping
│   ├── remote/                         # Network layer
│   │   ├── CritiqueApiService.kt     # Retrofit API interface
│   │   └── dto/CritiqueResponse.kt   # Data transfer objects
│   └── repository/                     # Repository implementations
│       └── LearnRepository.kt
├── di/                                 # Dependency injection modules
│   ├── DataModule.kt
│   ├── DatabaseModule.kt
│   └── NetworkModule.kt
├── domain/                             # Business logic layer
│   ├── model/                          # Domain models
│   │   ├── PhotoCritique.kt
│   │   ├── Lesson.kt
│   │   └── ProgressStats.kt
│   ├── repository/                     # Repository interfaces
│   │   ├── CritiqueRepository.kt
│   │   ├── GalleryRepository.kt
│   │   └── ProgressRepository.kt
│   └── util/
│       └── ImageProcessor.kt         # Image manipulation utilities
└── presentation/                       # UI layer
    ├── camera/                         # Camera feature
    │   ├── CameraScreen.kt
    │   ├── CameraViewModel.kt
    │   ├── CameraScreenState.kt
    │   └── components/
    │       ├── CameraPreview.kt
    │       └── HorizonLevelIndicator.kt
    ├── critique/                       # Photo critique feature
    │   ├── CritiqueScreen.kt
    │   ├── CritiqueViewModel.kt
    │   └── components/
    │       ├── ExpandableCritiqueCard.kt
    │       ├── ImprovementChecklist.kt
    │       └── ScoreRing.kt
    ├── gallery/                        # History gallery
    ├── learn/                          # Learning modules
    ├── progress/                       # Progress tracking
    ├── settings/                       # App settings
    └── navigation/                     # Navigation definitions
```

## 2. Core Features

### 2.1 Camera Capture System

The camera module provides a professional-grade capture experience with the following capabilities:

**Technical Implementation:**
- **CameraX API**: Utilizes `CameraX` with `CameraSelector` for rear camera capture
- **Preview Surface**: Real-time camera feed using `PreviewView` with `SurfaceView` implementation
- **Grid Overlay**: Configurable rule-of-thirds grid overlay for composition assistance
- **Capture Pipeline**: `ImageCapture` use case with JPEG quality optimization
- **Image Import**: Photo picker integration (`ActivityResultContracts.PickVisualMedia`) for gallery imports

**User Experience Features:**
- Glassmorphism UI design with translucent controls
- Haptic feedback on capture
- Grid toggle for composition guidance
- Flash mode cycling (Off → On → Auto → Off)

### 2.2 AI Photo Critique Engine

The critique system processes captured images through a cloud-based VLM pipeline:

**Workflow:**
```
1. User captures/selects image
2. Image preprocessing (resizing to 1024px max dimension)
3. Multipart HTTP POST to ngrok endpoint
4. Server-side VLM inference (Qwen2-VL-2B)
5. JSON response parsing and domain mapping
6. Local persistence to Room database
7. Progress statistics update
```

**Critique Dimensions:**
- **Composition** (1-10 score): Framing, subject placement, use of leading lines, rule of thirds
- **Lighting** (1-10 score): Exposure balance, contrast, golden hour utilization, shadow detail
- **Technical** (1-10 score): Sharpness, noise, ISO settings, aperture choice, focus accuracy
- **Overall Score** (1-10): Aggregate assessment
- **Improvement Steps**: Actionable recommendations for enhancement

### 2.3 Learning Management System

The app includes 8 curated photography lessons covering fundamental concepts:

| Lesson ID | Title | Category | Difficulty | Duration |
|-----------|-------|----------|------------|----------|
| rule_of_thirds | Rule of Thirds | Composition | Beginner | 5 min |
| leading_lines | Leading Lines | Composition | Beginner | 6 min |
| golden_hour | Golden Hour Lighting | Lighting | Beginner | 7 min |
| exposure_basics | Exposure Triangle | Technical | Intermediate | 10 min |
| framing | Framing Your Subject | Composition | Intermediate | 6 min |
| symmetry | Symmetry and Patterns | Composition | Beginner | 5 min |
| portrait_lighting | Portrait Lighting Basics | Lighting | Intermediate | 8 min |
| minimalism | Minimalist Composition | Creative | Intermediate | 6 min |

**Content Types:**
- Text explanations
- Pro tips
- Bullet point summaries
- Practice exercises with critique focus areas

### 2.4 Progress Tracking System

Comprehensive analytics for user improvement:

**Daily Statistics:**
- Number of critiques received
- Average score across dimensions
- Best score achieved
- Per-category averages (composition, lighting, technical)

**Overall Statistics:**
- Total critiques submitted
- Active days count
- Overall average score
- Best score achieved
- Current streak (consecutive days with critiques)
- Longest streak record

**Category Trends:**
- Time-series data for chart visualization
- Individual tracking per critique dimension

## 3. Data Models

### 3.1 Domain Models

**PhotoCritique** (`domain/model/PhotoCritique.kt`):
```kotlin
data class PhotoCritique(
    val id: Long = 0,
    val overallScore: Int,              // 1-10 scale
    val composition: CategoryCritique,   // Composition analysis
    val lighting: CategoryCritique,      // Lighting analysis
    val technical: CategoryCritique,     // Technical analysis
    val improvementSteps: List<String>,  // Actionable advice
    val localImageUri: String           // Local file path
)

data class CategoryCritique(
    val score: Int,      // 1-10 scale
    val critique: String // Detailed feedback
)
```

**Lesson** (`domain/model/Lesson.kt`):
```kotlin
data class Lesson(
    val id: String,
    val title: String,
    val category: LessonCategory,      // FUNDAMENTALS, COMPOSITION, LIGHTING, TECHNICAL, CREATIVE
    val difficulty: DifficultyLevel,   // BEGINNER, INTERMEDIATE, ADVANCED
    val durationMinutes: Int,
    val description: String,
    val content: List<LessonContent>,  // Text, Image, Tip, BulletPoint
    val practiceExercise: PracticeExercise?
)
```

### 3.2 Network Communication

**API Interface** (`data/remote/CritiqueApiService.kt`):
```kotlin
@Multipart
@POST
suspend fun uploadImage(
    @Url fullUrl: String,              // Dynamic ngrok endpoint
    @Part image: MultipartBody.Part    // JPEG image file
): Response<CritiqueResponse>
```

**Request Format:**
- Method: `POST`
- Content-Type: `multipart/form-data`
- Endpoint: `{ngrok_url}/critique`
- Body: `file` (JPEG image, max 1024px)

**Response Format** (`CritiqueResponse`):
```json
{
  "overall_score": 7,
  "composition": {
    "score": 8,
    "critique": "Strong use of leading lines..."
  },
  "lighting": {
    "score": 7,
    "critique": "Warm tones complement the subject..."
  },
  "technical": {
    "score": 6,
    "critique": "Slight softness in focus..."
  },
  "improvement_steps": [
    "Consider a faster shutter speed",
    "Adjust white balance for accuracy"
  ]
}
```

## 4. Local Data Persistence

### 4.1 Room Database Schema

**Entities:**

`PhotoCritiqueEntity`:
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER (PK) | Auto-generated primary key |
| timestamp | INTEGER | Unix timestamp |
| overallScore | INTEGER | 1-10 rating |
| compositionScore | INTEGER | 1-10 rating |
| compositionCritique | TEXT | Detailed feedback |
| lightingScore | INTEGER | 1-10 rating |
| lightingCritique | TEXT | Detailed feedback |
| technicalScore | INTEGER | 1-10 rating |
| technicalCritique | TEXT | Detailed feedback |
| improvementSteps | TEXT (JSON) | Array of suggestions |
| localImageUri | TEXT | File path to stored image |

`DailyStatsEntity`:
| Column | Type | Description |
|--------|------|-------------|
| date | TEXT (PK) | YYYY-MM-DD format |
| critiqueCount | INTEGER | Photos critiqued today |
| averageScore | REAL | Mean overall score |
| bestScore | INTEGER | Highest score achieved |
| compositionAvg | REAL | Mean composition score |
| lightingAvg | REAL | Mean lighting score |
| technicalAvg | REAL | Mean technical score |

### 4.2 DataStore Preferences

**Stored Preferences:**
- `ngrok_url`: Backend endpoint URL (string)
- `grid_enabled`: Camera grid overlay toggle (boolean, default: true)
- `completed_lessons`: Set of completed lesson IDs (string set)

## 5. Configuration & Deployment

### 5.1 API Endpoint Configuration

The application requires manual configuration of the AI backend endpoint:

1. Navigate to **Settings** (gear icon in camera screen)
2. Enter ngrok URL: `https://xxxx.ngrok.io`
3. Tap **Save Settings**
4. Configuration persists via DataStore

### 5.2 Build Configuration

**Minimum Requirements:**
- Android SDK: API 26 (Android 8.0) minimum
- Target SDK: API 36 (Android 16)
- Compile SDK: API 36
- Java/Kotlin: Java 11 / Kotlin 2.0.21

**Permissions Required:**
```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
```

### 5.3 Dependency Injection Setup

**Hilt Modules:**

`NetworkModule.kt`:
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl("https://placeholder.com/") // Dynamic URL set at runtime
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
}
```

`DatabaseModule.kt`:
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "photo_mentor_db")
            .build()
}
```

## 6. UI/UX Design System

### 6.1 Design Philosophy

The application employs a **dark-first glassmorphism design** aesthetic:
- **Background Primary**: Deep charcoal (#121212)
- **Background Secondary**: Elevated surfaces (#1E1E1E)
- **Accent Color**: Material You dynamic theming
- **Text Primary**: High contrast white
- **Text Secondary**: Muted gray for secondary information

### 6.2 Screen Architecture

| Screen | Route | Purpose |
|--------|-------|---------|
| Camera | `camera` | Primary capture interface |
| Critique | `critique/{imageUri}` | AI analysis results |
| Gallery | `gallery` | History of past critiques |
| Learn | `learn` | Educational modules list |
| Lesson Detail | `lesson/{lessonId}` | Individual lesson content |
| Progress | `progress` | Statistics and trends |
| Settings | `settings` | App configuration |

### 6.3 Custom Components

**ScoreRing** (`critique/components/ScoreRing.kt`):
- Animated circular progress indicator
- Color-coded scoring (red < 5, yellow 5-7, green > 7)
- Dynamic size adaptation

**ExpandableCritiqueCard** (`critique/components/ExpandableCritiqueCard.kt`):
- Collapsible critique details
- Category icon with Material symbols
- Animated expansion/collapse

**ScanningAnimation** (`components/ScanningAnimation.kt`):
- Visual feedback during AI processing
- Step indicators: Resizing → Uploading → Analyzing
- Lottie-style animated overlay

## 7. Error Handling & Edge Cases

### 7.1 Network Errors

**Scenarios Handled:**
- Invalid ngrok URL (validation before request)
- Server timeout (timeout: 30 seconds)
- HTTP error responses (4xx, 5xx)
- Malformed JSON responses
- Network connectivity loss

**User Feedback:**
- Toast/snackbar notifications
- Retry mechanism with exponential backoff
- Offline mode indication

### 7.2 Camera Errors

- Permission denial with educational rationale
- Camera hardware unavailable fallback
- Storage space exhaustion handling
- Image processing failures

## 8. Performance Considerations

### 8.1 Image Optimization

**Pre-upload Processing:**
- Resizing: Max 1024px on longest edge
- Format: JPEG with 85% quality
- Orientation correction via EXIF

**Memory Management:**
- Coil image loading with crossfade
- Room database with pagination for gallery
- Bitmap recycling in image processing

### 8.2 Network Efficiency

- Retrofit with OkHttp connection pooling
- Request timeout: 60 seconds ( accommodates VLM inference time)
- Gzip compression for responses

## 9. Testing Strategy

### 9.1 Unit Tests

**ViewModel Testing:**
- State flow verification
- Event handling validation
- Repository mocking with Mockito

### 9.2 Integration Tests

**Database Testing:**
- Room in-memory database
- DAO operation verification
- Migration testing

**UI Testing:**
- Compose UI tests with semantics
- Screenshot testing for UI regression
- End-to-end flows with Espresso

## 10. Future Enhancements

### 10.1 Roadmap

1. **On-device Inference**: Quantized model deployment with TensorFlow Lite
2. **Social Features**: Share critiques, community challenges
3. **Advanced Analytics**: Skill progression curves, comparative benchmarking
4. **Cloud Sync**: Cross-device critique history
5. **Batch Processing**: Multiple image upload and comparison
6. **Custom Critique Dimensions**: User-defined evaluation criteria

### 10.2 Accessibility

- TalkBack screen reader support
- Dynamic text sizing
- High contrast mode
- Voice command integration

## 11. References

- Android CameraX Documentation: https://developer.android.com/training/camerax
- Jetpack Compose Guidelines: https://developer.android.com/jetpack/compose
- Material Design 3: https://m3.material.io/
- Room Persistence Library: https://developer.android.com/training/data-storage/room

---

**Author**: Dulshan Bandara  
**Version**: 1.0  
**Last Updated**: April 2026
