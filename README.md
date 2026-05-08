<div align="center">

# 📸 AI Photo Mentor

**An intelligent mobile photography assistant powered by a fine-tuned Vision-Language Model**

[![Android](https://img.shields.io/badge/Platform-Android%208.0%2B-brightgreen?logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Model](https://img.shields.io/badge/Model-Qwen2--VL--2B%20(Fine--tuned)-orange?logo=huggingface)](https://huggingface.co/dulshanbandara/qwen2vl-2b-photography-critique)
[![License](https://img.shields.io/badge/License-Apache%202.0-lightgrey)](LICENSE)

*Research Project · ID: 25-26J-427*

</div>

---

## Overview

AI Photo Mentor is an Android application that gives photographers **instant, professional-grade AI critiques** of their photos. Users capture or import an image, the app sends it to a cloud-hosted fine-tuned VLM, and receives a structured JSON critique across **composition**, **lighting**, and **technical** dimensions — complete with actionable improvement steps and a 1–10 score.

The system was developed as an undergraduate research project and validated through a user study with 30 participants, presented at the **Innovative Research Symposium 2026**.

---

## System Architecture

```
┌─────────────────────────────────────────────────┐
│              Android App (Kotlin + Compose)      │
│  Camera → Resize (1024px) → Multipart POST      │
└────────────────────┬────────────────────────────┘
                     │ HTTPS (ngrok tunnel)
                     ▼
┌─────────────────────────────────────────────────┐
│          FastAPI Inference Server (Kaggle)       │
│  Qwen2-VL-2B (GGUF Q4_K_M) via llama-cpp-python │
└────────────────────┬────────────────────────────┘
                     │ JSON Response
                     ▼
┌─────────────────────────────────────────────────┐
│    Local Persistence (Room DB + DataStore)       │
│    Progress Analytics · Learning Modules         │
└─────────────────────────────────────────────────┘
```

The app follows **Clean Architecture** (Presentation → Domain → Data) with MVVM + Hilt dependency injection.

---

## Features

| Feature | Description |
|---------|-------------|
| 📷 **Smart Camera** | CameraX viewfinder with rule-of-thirds grid, flash modes & haptic feedback |
| 🤖 **AI Critique** | Per-photo scores + detailed feedback across composition, lighting & technical quality |
| 📈 **Progress Tracking** | Daily stats, streaks, per-category score trends over time |
| 📚 **Learning Modules** | 8 curated photography lessons (beginner → intermediate) |
| 🖼 **Gallery** | Full history of past critiques with stored images |
| ⚙️ **Settings** | Configure the backend ngrok URL, toggle grid overlay |

---

## The Model: Qwen2-VL-2B (Fine-Tuned)

A **2-billion parameter Vision-Language Model** fine-tuned on the RPCD-Elite-5K dataset using LoRA + 4-bit quantization on Kaggle (2× T4 GPUs, ~45 min).

| Metric | Base Model | Fine-Tuned (Ours) |
|--------|------------|-------------------|
| JSON Validity | 65% | **98.4%** |
| Expert Correlation (Pearson r) | 0.45 | **0.72** |
| ±1 Score Agreement | — | **78%** |

The quantized GGUF model (~1.7 GB total) is served via **llama-cpp-python + FastAPI** and exposed over an ngrok tunnel to the Android app.

- **HuggingFace (LoRA adapter)**: [`dulshanbandara/qwen2vl-2b-photography-critique`](https://huggingface.co/dulshanbandara/qwen2vl-2b-photography-critique)
- **HuggingFace (GGUF)**: [`dulshanbandara/qwen2vl-2b-photography-critique-GGUF`](https://huggingface.co/dulshanbandara/qwen2vl-2b-photography-critique-GGUF)
- **Training dataset**: [`dulshanbandara/rpcd-elite-5k-v4`](https://www.kaggle.com/datasets/dulshanbandara/rpcd-elite-5k-v4)

---

## The Dataset: RPCD-Elite-5K

A curated multimodal dataset derived from **r/photocritique** (Reddit), processed from 31,983 raw submissions down to **5,000 high-quality image–critique pairs**.

- Structured JSON annotations: composition score/critique, lighting score/critique, technical score/critique, improvement steps
- GPT-4 used to extract and structure raw community feedback
- Available on Kaggle under **CC BY-SA 4.0**

See [`README-DATASET.md`](README-DATASET.md) for full methodology.

---

## Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Language | Kotlin | 2.0.21 |
| UI | Jetpack Compose | BOM 2024.09 |
| Architecture | MVVM + Clean Architecture + Hilt | — |
| Camera | CameraX | 1.3.4 |
| Networking | Retrofit + OkHttp | 2.11.0 / 4.12.0 |
| Local DB | Room | 2.6.1 |
| Preferences | DataStore | 1.1.4 |
| Image Loading | Coil | 2.6.0 |
| Navigation | Compose Navigation | 2.8.9 |
| Build | Gradle KSP | 8.12.1 |

---

## Getting Started

### Prerequisites

- Android Studio Ladybug (or newer)
- Android device / emulator running **API 26+**
- A running instance of the inference server (see below)

### 1. Clone the repo

```bash
git clone https://github.com/dulshan2000/AI-Photo-Mentor.git
cd AI-Photo-Mentor
```

### 2. Build the app

```bash
./gradlew assembleDebug
```

Or open the project in Android Studio and run directly.

### 3. Start the inference server

The simplest path is to run the Kaggle inference notebook (`qwen2vl-inference.ipynb`) and copy the generated ngrok URL. Alternatively, run locally:

```bash
pip install fastapi uvicorn llama-cpp-python

# Download GGUF files from HuggingFace
# Then start the server:
uvicorn app:app --host 0.0.0.0 --port 8000
```

### 4. Configure the app

1. Open the app → tap the **⚙ Settings** icon
2. Paste your ngrok URL (e.g. `https://xxxx.ngrok.io`)
3. Tap **Save Settings**

### API contract

```
POST {ngrok_url}/critique
Content-Type: multipart/form-data
Body: file=<JPEG image, max 1024px>

Response (JSON):
{
  "overall_score": 7,
  "composition": { "score": 8, "critique": "..." },
  "lighting":     { "score": 7, "critique": "..." },
  "technical":    { "score": 6, "critique": "..." },
  "improvement_steps": ["...", "..."]
}
```

---

## Project Structure

```
AI-Photo-Mentor/
├── app/
│   └── src/main/java/com/aiphoto/mentor/
│       ├── data/           # Room, Retrofit, repositories
│       ├── di/             # Hilt modules
│       ├── domain/         # Models, repository interfaces
│       └── presentation/   # Compose screens & ViewModels
│           ├── camera/
│           ├── critique/
│           ├── gallery/
│           ├── learn/
│           ├── progress/
│           └── settings/
├── README.md               # ← You are here
├── README-APP.md           # Detailed app architecture docs
├── README-DATASET.md       # RPCD-Elite-5K dataset docs
├── README-VLM-MODEL.md     # Model fine-tuning & deployment docs
├── AI_Photo_Mentor_Conference_Paper.pdf
├── Conference paper.tex
├── logbook.md              # Project research logbook
└── create_thesis.py        # Thesis generation utility
```

---

## Documentation

| Document | Contents |
|----------|----------|
| [`README-APP.md`](README-APP.md) | Full app architecture, UI system, data models, error handling |
| [`README-VLM-MODEL.md`](README-VLM-MODEL.md) | LoRA fine-tuning, GGUF quantization, inference API, evaluation |
| [`README-DATASET.md`](README-DATASET.md) | RPCD-Elite-5K curation pipeline, schema, statistics |
| [`logbook.md`](logbook.md) | Week-by-week research log (Aug 2025 – Apr 2026) |

---

## Research Paper

> **"AI Photo Mentor: A Cloud-Based Vision-Language Model System for Real-Time Photography Critique on Mobile Devices"**  
> Dulshan Bandara · Innovative Research Symposium 2026  
> [`AI_Photo_Mentor_Conference_Paper.pdf`](AI_Photo_Mentor_Conference_Paper.pdf)

---

## Citation

```bibtex
@software{ai_photo_mentor_2026,
  author    = {Bandara, Dulshan},
  title     = {AI Photo Mentor: VLM-Powered Photography Critique on Android},
  year      = {2026},
  url       = {https://github.com/dulshan2000/AI-Photo-Mentor}
}
```

---

## License

- **App source code**: Apache 2.0  
- **Fine-tuned model**: Apache 2.0  
- **Dataset (RPCD-Elite-5K)**: CC BY-SA 4.0

---

<div align="center">

Made with ☕ by [Dulshan Bandara](https://github.com/dulshan2000)

</div>
