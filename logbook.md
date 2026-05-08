# Research Project Logbook

| Field | Details |
|-------|---------|
| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |
| **Period** | August 2025 – April 2026 |

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 1

| | |
|---|---|
| **Date** | Week 1, August 2025 (04/08/2025 – 08/08/2025) |
| **Log No.** | 01 |

### Work Done This Period

Attended the initial project kick-off meeting with the supervisor and all group members. Reviewed the overall project scope and objectives for the AI Photography Mentor system. The core problem identified: expert photography critique is scarce and costly, limiting skill development for aspiring photographers. Conducted a preliminary literature survey on Vision-Language Models (VLMs), existing mobile photography assistant applications, and photography education research. Reviewed key related works including LLaVA, InternVL, and the Qwen2-VL family. Identified the individual component scope — **Composition Sandbox** — which focuses on the camera capture interface, the user-facing critique display, and integration with the cloud VLM inference pipeline. Set up the development environment including Android Studio, Kotlin 2.0.21 toolchain, and the shared Git repository. Reviewed Barrett's foundational text on photography critique to understand the educational domain.

### Problems Encountered

Initial scoping of the Composition Sandbox was ambiguous — unclear whether it included on-device inference or purely the UI/capture layer. Resolved through a group discussion that established the component boundaries: Composition Sandbox covers camera capture, critique display UI, and client-side VLM communication.

### Plan for Next Period

Finalise the project proposal document. Begin a survey of the Android CameraX API for image capture. Investigate the dataset landscape for photography critique to plan RPCD dataset curation.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 2

| | |
|---|---|
| **Date** | Week 3, August 2025 (18/08/2025 – 22/08/2025) |
| **Log No.** | 02 |

### Work Done This Period

Completed and submitted the project proposal document. Conducted an in-depth review of the CameraX API (`ImageCapture`, `Preview` use cases) for the Android client. Reviewed the RPCD (Reddit Photo Critique Dataset) source corpus paper by Nieto et al. (NeurIPS 2022) — identified it as the foundation for dataset curation. Planned the RPCD-Elite-3504 curation pipeline: extract posts from r/photocritique, filter by community engagement (min 3 comments, Reddit score ≥ 10), download and validate images, and use an LLM to extract structured critiques. Reviewed Qwen2-VL-2B-Instruct architecture: 2B parameters (1.5B language + 0.5B vision), ViT at 448×448, 256 visual tokens per image. Prepared a system architecture diagram with three subsystems: Mobile Client, Cloud Inference Service, Data Management. Shared the design with the supervisor for feedback.

### Problems Encountered

Uncertainty about which LLM to use for the structured annotation pipeline (extracting scores and critiques from raw Reddit comments). Evaluated options and selected Gemma 4 31B Instruct for its strong instruction-following capability and free API availability.

### Plan for Next Period

Set up the Android project skeleton with Clean Architecture layers. Configure Hilt, CameraX, Room, and Retrofit. Begin RPCD data extraction pipeline on Google Colab.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 3

| | |
|---|---|
| **Date** | Week 1, September 2025 (01/09/2025 – 05/09/2025) |
| **Log No.** | 03 |

### Work Done This Period

Created the Android project with Clean Architecture separation: `presentation`, `domain`, and `data` layers under `com.aiphoto.mentor`. Configured Gradle build with Kotlin 2.0.21, Jetpack Compose BOM 2024.09.00, Hilt 2.48.1, CameraX 1.3.4, Room 2.6.1, Retrofit 2.11.0 + OkHttp 4.12.0, Moshi 1.15.1, Coil 2.6.0, and DataStore 1.1.4. Implemented `PhotoMentorApplication.kt` with `@HiltAndroidApp`. Set up Hilt DI modules: `NetworkModule` (Retrofit with Moshi converter and placeholder base URL), `DatabaseModule` (Room in-memory-safe builder), and `DataModule`. Implemented the `CameraScreen` with CameraX `Preview` and `ImageCapture` use cases, `PreviewView` inside `AndroidView`, and camera permission handling with rationale dialog. Added a configurable rule-of-thirds grid overlay drawn on `Canvas` above the preview as a composition aid.

### Problems Encountered

CameraX lifecycle binding inside Compose caused an `IllegalStateException` when the composable recomposed before the camera was fully bound. Resolved by using `rememberCoroutineScope` and binding the camera provider inside `LaunchedEffect(Unit)` tied to the `LocalLifecycleOwner`.

### Plan for Next Period

Implement image capture pipeline: capture → resize → encode → multipart upload via Retrofit. Begin RPCD CSV extraction and filtering from the Reddit archives.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 4

| | |
|---|---|
| **Date** | Week 3, September 2025 (15/09/2025 – 19/09/2025) |
| **Log No.** | 04 |

### Work Done This Period

Implemented the full image capture pipeline: on shutter press, `ImageCapture.takePicture()` saves to a local JPEG file; `ImageProcessor` utility resizes the image to a maximum of 1024 px on the longest edge and encodes at 85% quality (reducing upload payload by approximately 60%); the processed file is wrapped as `MultipartBody.Part` and sent via Retrofit `@Multipart @POST` to the ngrok-hosted FastAPI endpoint. Implemented `CritiqueApiService` with a dynamic `@Url` parameter to support runtime-configured ngrok URLs. Implemented `CritiqueRepository` with a suspend function for the upload, returning a `Result<PhotoCritique>` domain object. Added haptic feedback on capture (`HapticFeedbackConstants.VIRTUAL_KEY`). Began RPCD data extraction on Colab: merged 34 raw CSV Reddit export files into a unified DataFrame (31,983 rows) and applied initial filters (min 3 comments, score ≥ 10).

### Problems Encountered

Retrofit threw `IllegalArgumentException` because the dynamic `@Url` value clashed with the placeholder base URL in `NetworkModule`. Fixed by setting a valid placeholder base URL (`https://placeholder.com/`) and ensuring the `@Url` parameter contains the full absolute URL at call time.

### Plan for Next Period

Implement the `CritiqueResponse` DTO and `CritiqueMapper`. Build the `CritiqueScreen` UI with score rings and expandable critique cards. Continue RPCD image download and validation.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 5

| | |
|---|---|
| **Date** | Week 1, October 2025 (06/10/2025 – 10/10/2025) |
| **Log No.** | 05 |

### Work Done This Period

Implemented `CritiqueResponse` DTO with Moshi `@Json` annotations for all five fields (`overall_score`, `composition`, `lighting`, `technical`, `improvement_steps`). Implemented `CritiqueMapper` for DTO-to-domain conversion. Built the `CritiqueScreen` with custom Compose components: `ScoreRing` (animated circular progress, colour-coded: red <5, yellow 5–7, green >7) and `ExpandableCritiqueCard` (animated expand/collapse per critique dimension with Material icons). Implemented `ScanningAnimation` with three-step progress indicator (Resizing → Uploading → Analysing) displayed during inference to mask the ~15 s cloud latency. Added `ImprovementChecklist` component rendering actionable improvement steps. Implemented `CritiqueViewModel` with `StateFlow` managing `CritiqueScreenState` (Loading, Success, Error). Continued RPCD image download: downloaded ~5,000 candidate images with validation (min 640×480, JPEG/PNG, 50 KB–10 MB, aspect ratio 1:3 to 3:1, perceptual hash deduplication).

### Problems Encountered

Approximately 15% of Reddit image URLs returned 404 or redirected to removed content. Added fallback logic to `preview.redd.it` links; irrecoverable entries were discarded, reducing the candidate pool.

### Plan for Next Period

Implement Room database persistence for critique history. Build the `GalleryScreen`. Run the Gemma 4 31B annotation pipeline on the validated RPCD image-comment pairs.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 6

| | |
|---|---|
| **Date** | Week 3, October 2025 (20/10/2025 – 24/10/2025) |
| **Log No.** | 06 |

### Work Done This Period

Defined Room database entities: `PhotoCritiqueEntity` (id, timestamp, overallScore, compositionScore, compositionCritique, lightingScore, lightingCritique, technicalScore, technicalCritique, improvementSteps JSON, localImageUri) and `DailyStatsEntity` (date PK, critiqueCount, averageScore, bestScore, compositionAvg, lightingAvg, technicalAvg). Implemented `CritiqueDao` and `StatsDao`. Created `AppDatabase` with a `TypeConverter` for `List<String>` (JSON serialisation for improvement steps). Built the `GalleryScreen` as a `LazyColumn` of critique history cards with Coil async image loading. Ran the Gemma 4 31B structured annotation pipeline on validated Reddit comment threads, extracting composition/lighting/technical scores (1–10), written critiques, overall score, and 3–5 improvement steps per image. Final annotated corpus: **3,504 valid samples** (after all filtering and download failures). Human validation of a 10% sample confirmed Cohen's κ = 0.72.

### Problems Encountered

Room `@TypeConverter` for `List<String>` required explicit Moshi initialisation inside the converter; simplified by using `Gson` within the converter class to avoid a secondary Moshi instance.

### Plan for Next Period

Upload RPCD-Elite-3504 to Kaggle. Format dataset for Qwen2-VL fine-tuning. Implement the `ProgressScreen`.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 7

| | |
|---|---|
| **Date** | Week 1, November 2025 (03/11/2025 – 07/11/2025) |
| **Log No.** | 07 |

### Work Done This Period

Uploaded the RPCD-Elite-3504 dataset to Kaggle (`dulshanbandara/rpcd-elite-5k-v4`). Dataset statistics: 3,504 total samples; training 3,153 (90%), validation 176 (5%), test 175 (5%); mean overall score 6.90 (σ = 1.23); score range 2–10 with 68% of samples between 6 and 8. Genre distribution: Portrait 25%, Landscape 20%, Street 15%, Wildlife 12%, Architecture 10%, Macro 8%, Event 6%, Abstract 4%. Implemented the `ProgressScreen` displaying total critiques, overall average score, best score, current streak, longest streak, and per-category average bars (composition, lighting, technical) using `StatsDao` aggregation queries. Formatted the dataset into the Qwen2-VL ChatML conversation format: system prompt ("You are a professional photography critic"), user message (image + "Analyse this photograph"), assistant response (structured JSON critique).

### Problems Encountered

DataStore `stringSetPreferencesKey` returned a null set on first launch; added a null-safe `emptySet()` default value fallback in the repository.

### Plan for Next Period

Implement the `LearnScreen` and lesson detail pages. Begin LoRA fine-tuning on Kaggle with 2× T4 GPUs.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 8

| | |
|---|---|
| **Date** | Week 3, November 2025 (17/11/2025 – 21/11/2025) |
| **Log No.** | 08 |

### Work Done This Period

Implemented the `LearnScreen` displaying 8 curated photography lessons across four categories. Lessons cover: Composition (Rule of Thirds, Leading Lines, Framing, Symmetry), Lighting (Golden Hour, Portrait Lighting Basics), Technical (Exposure Triangle), and Creative (Minimalist Composition). Built `LessonDetailScreen` with scrollable content (text explanations, pro tips, bullet point summaries, practice exercises). Implemented lesson completion tracking via `DataStore` (`completed_lessons` string set) with progress indicators on lesson cards. Began LoRA fine-tuning on Kaggle (2× NVIDIA T4, 16 GB VRAM each): loaded Qwen2-VL-2B-Instruct with 4-bit NF4 quantisation via Unsloth + bitsandbytes; applied LoRA adapters (rank r=16, α=16, dropout=0) to all major components — vision encoder, language decoder, attention projections, and MLP layers.

### Problems Encountered

The `PhotographyCollator` class initially loaded image `PIL` objects into the Arrow dataset object, causing serialisation failures. Fixed by loading images from disk paths at collation time rather than pre-loading them into the dataset.

### Plan for Next Period

Complete the 3-epoch LoRA training run. Monitor training loss. Configure Hilt DI for the full navigation graph. Implement end-to-end navigation flow.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 9

| | |
|---|---|
| **Date** | Week 1, December 2025 (01/12/2025 – 05/12/2025) |
| **Log No.** | 09 |

### Work Done This Period

Completed the 3-epoch LoRA fine-tuning run on Kaggle (~45 minutes total). Training loss decreased monotonically from ~2.5 to ~0.8; no overfitting observed (validation loss tracked at every 50 steps). Configured `SFTTrainer` with: LR 2×10⁻⁴, cosine scheduler, 50 warmup steps, effective batch size 16 (1 per device × 16 gradient accumulation steps), `fp16=True` (T4 does not support bf16), `max_seq_length=2048`, checkpoint every 200 steps. Implemented the full Compose navigation graph in `NavHost` covering all 7 routes: camera → critique/{imageUri} → gallery → learn → lesson/{lessonId} → progress → settings. Integrated `Photo Picker` (`ActivityResultContracts.PickVisualMedia`) for gallery import as an alternative to camera capture.

### Problems Encountered

Navigating back from `CritiqueScreen` recomposed the screen and re-triggered the upload. Fixed by wrapping the upload call inside `LaunchedEffect(Unit)` so it executes only once per screen entry.

### Plan for Next Period

Export LoRA adapters to HuggingFace Hub. Run GGUF quantisation pipeline. Deploy FastAPI inference server on Kaggle with ngrok tunnel.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 10

| | |
|---|---|
| **Date** | Week 3, December 2025 (15/12/2025 – 19/12/2025) |
| **Log No.** | 10 |

### Work Done This Period

Pushed fine-tuned LoRA adapters to HuggingFace Hub at `dulshanbandara/qwen2vl-2b-photography-critique` (~40 MB: `adapter_config.json` + `adapter_model.safetensors`). Executed the GGUF quantisation pipeline: (1) merged LoRA adapters back into the base weights using `peft.PeftModel.merge_and_unload()`; (2) converted to GGUF using `llama.cpp`'s `convert_hf_to_gguf.py`; (3) quantised the language model component to Q4_K_M (~1.3 GB); (4) kept the multimodal projector/vision encoder at F16 (~400 MB). Total deployment size: ~1.7 GB (down from ~4.5 GB full precision). Pushed GGUF files to `dulshanbandara/qwen2vl-2b-photography-critique-GGUF`. Implemented the FastAPI inference server (`qwen2vl-inference.ipynb`) using `llama-cpp-python` with `Qwen2VLChatHandler`, `n_ctx=4096`, CPU-only (`n_gpu_layers=0`). Deployed on Kaggle with ngrok tunnel and tested end-to-end with cURL.

### Problems Encountered

`llama-cpp-python` on Kaggle required manual compilation with `CMAKE_ARGS="-DLLAMA_BLAS=ON"` for acceptable CPU performance. Used a pre-built wheel from the releases page matching the Kaggle Python version to avoid the build overhead.

### Plan for Next Period

Connect the Android app to the live ngrok endpoint. Run end-to-end integration tests across the full pipeline. Begin quantitative model evaluation on the 175-sample test set.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 11

| | |
|---|---|
| **Date** | Week 1, January 2026 (05/01/2026 – 09/01/2026) |
| **Log No.** | 11 |

### Work Done This Period

Configured the Android app's Settings screen with the live ngrok URL and performed end-to-end integration testing: camera capture → JPEG resize (max 1024 px) → multipart POST → FastAPI VLM inference → JSON response → `CritiqueMapper` → Room persistence → `CritiqueScreen` display → `GalleryScreen` history → `ProgressScreen` stats update. Confirmed average inference latency of ~15 s per image on CPU (within design target). The three-step `ScanningAnimation` (Resizing → Uploading → Analysing) effectively masked the latency. Ran quantitative evaluation on the held-out test set (n=175): JSON validity 98.4%, score range adherence 100%, average response length 380 tokens, Pearson r = 0.72 (overall), MAE = 0.82 points, ±1 score agreement 78%.

### Problems Encountered

Occasional JSON parse failure (~1.6%) on malformed model outputs (truncated JSON). Added a server-side retry with `temperature=0` fallback and a client-side error state in `CritiqueViewModel` displaying a user-facing snackbar with a "Retry" action.

### Plan for Next Period

Conduct expert review of 50 AI-generated critiques. Implement UI polish and animations. Write unit tests for ViewModels and integration tests for Room DAOs.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 12

| | |
|---|---|
| **Date** | Week 3, January 2026 (19/01/2026 – 23/01/2026) |
| **Log No.** | 12 |

### Work Done This Period

Conducted expert review: five experienced photographers independently rated 50 AI-generated critiques on a 1–5 scale. Results: Critique Accuracy 4.2/5.0, Actionability 4.0/5.0, Technical Correctness 4.3/5.0, Tone 4.5/5.0. Computed per-dimension Pearson correlations with expert scores: Overall r=0.74, Technical r=0.73, Composition r=0.71, Lighting r=0.69 (all p<0.001). Compared to baseline: zero-shot Qwen2-VL-2B had 65% JSON validity and r=0.45; fine-tuned model achieves 98.4% validity and r=0.72. Implemented smooth Compose animations: `AnimatedVisibility` with `fadeIn`/`fadeOut` for critique cards, `animateFloatAsState` for score ring progress. Wrote unit tests for `CameraViewModel` and `CritiqueViewModel` using `kotlinx-coroutines-test` and Mockito. Wrote Room DAO integration tests with an in-memory database.

### Problems Encountered

`animateFloatAsState` for the score ring caused recomposition loops when state updated rapidly during the loading phase. Fixed by only updating the animated score target after the `Success` state is reached.

### Plan for Next Period

Deploy app to a physical Android device for hardware testing. Begin interim report writing. Design the user study protocol.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 13

| | |
|---|---|
| **Date** | Week 1, February 2026 (02/02/2026 – 06/02/2026) |
| **Log No.** | 13 |

### Work Done This Period

Built the debug APK (`./gradlew assembleDebug`) and deployed to a physical Android device (API 34, Snapdragon 778G) via ADB. Verified: CameraX preview rendering, grid overlay toggle, flash mode cycling (Off → On → Auto), photo picker integration, multipart upload to ngrok endpoint, full critique display (score rings, expandable cards, improvement checklist), gallery persistence with Coil image loading, lesson navigation and completion tracking, and progress statistics. Identified and fixed a NullPointerException in `ImageProcessor` triggered by images with no EXIF orientation tag; added a null-safe fallback to `ExifInterface.ORIENTATION_NORMAL`. Designed the user study protocol: repeated-measures design, n=9 university participants, single session (pre-feedback photo → AI critique review → post-feedback photo), scoring on composition/lighting/technical (1–10) by the AI system.

### Problems Encountered

Physical device network timeout to the ngrok endpoint was shorter than the 60 s configured in OkHttp. Confirmed the OkHttp `readTimeout` was set correctly; the issue was a Kaggle session that had idled. Restarted the Kaggle kernel and tested successfully.

### Plan for Next Period

Complete interim report. Recruit user study participants. Begin running study sessions.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 14

| | |
|---|---|
| **Date** | Week 3, February 2026 (16/02/2026 – 20/02/2026) |
| **Log No.** | 14 |

### Work Done This Period

Submitted the interim project report. Recruited 9 participants from the university community for the user study (no formal photography training required or excluded). Ran Sessions 1–5 of the user study. Each session: participant photographed a self-chosen subject freely (Photo x.1), reviewed the AI critique displayed in the app, then re-photographed the same subject applying the feedback (Photo x.2). Recorded pre/post scores per dimension. Early results: Session 1 showed the largest gain (+2.00 overall, from 4.67 to 6.67); Sessions 2 and 3 showed moderate gains; Session 3 showed no change across any dimension. Received supervisor feedback on the interim report; incorporated suggestions to strengthen the evaluation section with baseline comparisons.

### Problems Encountered

Session 3 participant reported difficulty understanding the technical critique (depth of field terminology). Noted as a limitation: critique assumes baseline photography vocabulary. No system change made; documented as a finding.

### Plan for Next Period

Complete user study Sessions 6–9. Conduct statistical analysis (paired t-test). Begin writing the conference paper draft.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 15

| | |
|---|---|
| **Date** | Week 1, March 2026 (02/03/2026 – 06/03/2026) |
| **Log No.** | 15 |

### Work Done This Period

Completed user study Sessions 6–9. Conducted paired t-test analysis across all 9 sessions. Results: Overall score improved from mean 6.15 (σ=0.77) to 6.89 (σ=0.50), Δ=+0.74, t(8)=3.36, p=0.010 (statistically significant). Composition showed the largest gain: Δ=+1.11, p=0.021. Technical execution: Δ=+0.67, p=0.022. Lighting improvement (Δ=+0.44) did not reach significance (p=0.169), consistent with lighting being an environmental variable harder to adjust in a single session. Eight of nine participants improved or held steady. Began drafting the conference paper in IEEEtran format covering all five contributions: RPCD-Elite-3504 dataset, LoRA fine-tuning, GGUF deployment, mobile Clean Architecture reference, and user study results.

### Problems Encountered

The `DailyStatsEntity` streak calculation had an off-by-one error when the last critique was submitted at exactly midnight local time. Fixed by normalising timestamp comparison using `LocalDate` from Java Time API rather than raw Unix timestamp day-boundary arithmetic.

### Plan for Next Period

Finalise and polish the conference paper. Complete all app documentation (README-APP.md, README-DATASET.md, README-VLM-MODEL.md). Begin deployment cost analysis write-up.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 16

| | |
|---|---|
| **Date** | Week 3, March 2026 (16/03/2026 – 20/03/2026) |
| **Log No.** | 16 |

### Work Done This Period

Completed the conference paper draft (IEEEtran, ~8 pages). Paper covers: Introduction (access gap in photography education), Related Work (VLMs, PEFT, mobile AI), Methodology (system architecture, RPCD-Elite-3504 curation, LoRA fine-tuning, GGUF deployment, mobile app modules), Evaluation (technical benchmarks, inference latency, deployment cost analysis, baseline comparisons), User Study (design, per-session results, paired t-test analysis, discussion), and Conclusion. Completed deployment cost analysis: CPU-based inference on a \$20–50/month entry-level cloud instance supports over 5,000 critiques/month at approximately \$0.01 per critique — comparable to or cheaper than commercial vision API pricing. Documented the dynamic ngrok URL distribution mechanism via a HuggingFace dataset repository for zero-configuration server updates on the Android client.

### Problems Encountered

The IEEEtran two-column format caused the wide user study summary table to overflow. Resolved by using `table*` (full-width float) for the summary statistics table.

### Plan for Next Period

Submit paper for supervisor review. Conduct final regression testing of the full Android app. Begin preparing the viva presentation.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 17

| | |
|---|---|
| **Date** | Week 1, April 2026 (06/04/2026 – 10/04/2026) |
| **Log No.** | 17 |

### Work Done This Period

Submitted conference paper for supervisor review and incorporated feedback. Conducted final regression testing of the complete Android application across all modules: camera capture (grid, flash, photo picker), critique upload and display (score rings, expandable cards, improvement checklist, scanning animation), gallery (Room persistence, Coil loading, date filtering), learning management (8 lessons, completion tracking), progress tracking (daily and all-time stats, streak calculation), and settings (ngrok URL config, grid toggle, lesson completion reset). Verified all error states: invalid ngrok URL validation, 60 s network timeout with retry, malformed JSON fallback, camera permission denial flow, storage access. Completed `README-APP.md`, `README-DATASET.md`, and `README-VLM-MODEL.md` documentation. Began preparing the viva presentation slides.

### Problems Encountered

Retrofit `readTimeout` and `connectTimeout` were both needed; initially only `readTimeout` was set, causing silent connection failures on cold-start Kaggle kernels. Added explicit `connectTimeout(30, TimeUnit.SECONDS)` in `NetworkModule`.

### Plan for Next Period

Finalise viva presentation. Conduct a mock viva session. Prepare final project report. Archive project repository and upload final model card to HuggingFace.

---

| **Project ID** | 25-26J-427 |
| **Student ID** | IT22572660 |
| **Name** | Banadara W.K.D.H.K. |
| **Individual Component** | Composition Sandbox |
| **Project Title** | AI Photo Mentor: A Mobile Vision-Language System for Automated Photography Critique and Skill Development |

## Log Entry 18

| | |
|---|---|
| **Date** | Week 3, April 2026 (20/04/2026 – 25/04/2026) |
| **Log No.** | 18 |

### Work Done This Period

Finalised the viva presentation covering: system architecture (three subsystems — Mobile Client, Cloud Inference Service, Data Management), RPCD-Elite-3504 dataset curation pipeline (31,983 → 3,504 samples), LoRA fine-tuning methodology and rationale (why Qwen2-VL-2B, why LoRA, 4-bit quantisation), GGUF deployment rationale (CPU efficiency, \$0.01/critique cost), Clean Architecture design decisions (MVVM+MVI, Hilt, Repository pattern), and user study results (t(8)=3.36, p=0.010, composition Δ=+1.11). Conducted a mock viva session with a peer; refined explanations of the LoRA rank selection (r=16), the annotation pipeline using Gemma 4 31B, and the lighting non-significance result. Completed and submitted the final project report. Uploaded the final HuggingFace model card with full evaluation metrics. Archived the project Git repository with all documentation and notebooks.

### Problems Encountered

During the mock viva, the question "Why not use a larger VLM (7B+)?" required a well-structured answer. Prepared a concise response: the 2B variant was necessary to meet CPU deployment constraints (\$0.01/image on entry-level instances); the 7B model would require GPU infrastructure costing ~\$120–150/month, undermining the democratisation objective.

### Plan for Next Period

Attend the project viva. Submit all final deliverables through the university portal. Potential future work identified: on-device inference via model distillation, longitudinal user study with multiple sessions, and integration with formal photography curricula.

---

*Logbook prepared by Banadara W.K.D.H.K. (IT22572660) — Project 25-26J-427*
