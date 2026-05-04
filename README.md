# ICRS – Intelligent Course Recommendation System

A working Android prototype built with **Clean Architecture** and a **Multi-Module** structure.

---

## Architecture Overview

```
:app                          ← Entry point (Activity + Hilt app class)
:domain                       ← Pure Kotlin; zero Android dependencies
  └─ model/Course.kt
  └─ repository/CourseRepository.kt   (interface)
  └─ usecase/GetRecommendationsUseCase.kt
:data                         ← Android; Room + Hilt implementations
  └─ local/{CourseEntity, CourseDao, AppDatabase}
  └─ repository/CourseRepositoryImpl.kt
  └─ di/{DatabaseModule, RepositoryModule}
:feature:recommendations      ← Android; Compose UI + ViewModel
  └─ RecommendationsViewModel.kt
  └─ RecommendationsScreen.kt
  └─ di/UseCaseModule.kt
```

### Dependency graph
```
:app ──────────────────────────────────────────────┐
      depends on :data, :domain, :feature:recs     │
:feature:recommendations ──────────────────────────┤
      depends on :domain                            │
:data ─────────────────────────────────────────────┤
      depends on :domain                            │
:domain ────────────────────────────────────────── ┘ (no deps)
```

---

## Functional Requirements

| Requirement | Implementation |
|-------------|---------------|
| **FR1** – GPA < 3.0 → suggest "Easy" courses | `GetRecommendationsUseCase` filters by `difficulty == "Easy"` |
| **FR3** – GPA ≥ 3.0 → suggest career-growth | `GetRecommendationsUseCase` filters by `difficulty == "Medium" or "Hard"` |
| **Risk Indicator** – `failureRate > 40%` → Red | `CourseCard` applies red border + background + `⚠ HIGH RISK` label |

---

## Tech Stack

| Technology | Usage |
|------------|-------|
| **Hilt** | DI across all modules |
| **Room** | Local SQLite database with pre-seeded data |
| **Jetpack Compose** | Entire UI (`RecommendationsScreen`) |
| **Kotlin Flow / Coroutines** | Reactive data layer + ViewModel state |
| **Material 3** | Theming, Cards, TopAppBar, Snackbar |

---

## Pre-populated Courses

| # | Title | Difficulty | Failure Rate | Risk |
|---|-------|-----------|--------------|------|
| 1 | Intro to AI | Easy | 15 % | ✔ Safe |
| 2 | Calculus I | Medium | 45 % | ⚠ HIGH |
| 3 | Data Structures | Hard | 52 % | ⚠ HIGH |
| 4 | English Composition | Easy | 10 % | ✔ Safe |
| 5 | Machine Learning | Hard | 38 % | ✔ Safe |

---

## How to Open in Android Studio

1. **Clone / unzip** this project.
2. Open the **root folder** in Android Studio (Hedgehog 2023.1.1 or later).
3. Wait for Gradle sync to complete.
4. Run the `:app` configuration on an emulator (API 26+) or physical device.

> **Note**: The project uses the **version catalog** (`gradle/libs.versions.toml`).  
> AGP 8.5.2 · Kotlin 2.0.21 · Compose BOM 2024.09.03 · Hilt 2.52 · Room 2.6.1

---

## Usage

1. Launch the app → **ICRS – Course Recommendations** screen appears.
2. Type your GPA (e.g. `2.5` or `3.8`) into the text field.
3. Tap **Get Recommendations**.
4. The `LazyColumn` displays filtered courses. Cards with `failureRate > 40 %` are highlighted in **red**.

---

## Package Structure

All packages are prefixed with `com.example.icrs`.

```
com.example.icrs            (app module)
com.example.icrs.domain.*   (domain module)
com.example.icrs.data.*     (data module)
com.example.icrs.recommendations.*  (feature module)
```
