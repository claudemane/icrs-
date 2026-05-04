# ICRS — Clean Architecture Refactor

## Module & Layer Map

```
┌──────────────────────────────────────────────────────────────────────────────┐
│  :app  (Presentation entry-point)                                            │
│   └── MainActivity  ← NavHost + deeplink handling                            │
│   └── ICRSApplication  ← @HiltAndroidApp                                    │
├──────────────────────────────────────────────────────────────────────────────┤
│  :feature:recommendations  (Presentation layer)                              │
│   ├── RecommendationsScreen.kt       — Composable UI, no business logic      │
│   ├── RecommendationsViewModel.kt    — Injects ONLY UseCases (not Repos!)    │
│   ├── RecommendationsUiState         — sealed: Idle / Loading / Success / Err│
│   ├── model/RecommendedCourseUiModel — flat, display-ready UI model          │
│   ├── model/RecommendationResultUiModel                                      │
│   ├── model/UiMapper.kt             — Domain → UI model mapping              │
│   └── di/UseCaseModule.kt           — @ViewModelScoped provides              │
├──────────────────────────────────────────────────────────────────────────────┤
│  :domain  (Business logic — pure Kotlin, zero Android dependency)            │
│   ├── model/  Course, UserProfile, PrivacyMode, RecommendationResult …       │
│   ├── repository/  CourseRepository (interface), UserProfileRepository (if.) │
│   └── usecase/                                                               │
│        ├── GetRecommendationsUseCase   ← core scoring algorithm              │
│        ├── GetSpecialtiesUseCase                                             │
│        ├── GetAcademicYearsUseCase                                           │
│        ├── GetCourseSemestersUseCase   ← deduplicate+sort (business rule)    │
│        ├── SignInUseCase               ← create-or-load profile              │
│        └── SaveProfileUseCase                                                │
├──────────────────────────────────────────────────────────────────────────────┤
│  :data  (Data layer — Room + Hilt)                                           │
│   ├── local/  AppDatabase, CourseDao, UserProfileDao                         │
│   ├── local/  CourseEntity, UserProfileEntity   ← Room @Entity               │
│   ├── repository/  CourseRepositoryImpl         ← implements domain interface│
│   ├── repository/  UserProfileRepositoryImpl                                 │
│   └── di/  DatabaseModule, RepositoryModule                                  │
└──────────────────────────────────────────────────────────────────────────────┘
```

## Data Flow (Presentation → Domain → Data)

```
UI Event (button click)
  ↓
ViewModel.onSignIn()
  ↓
SignInUseCase.invoke(studentId)       ← business rule: create-or-load
  ↓
UserProfileRepository.getProfileByStudentId()   ← domain interface
  ↓
UserProfileRepositoryImpl (data layer)          ← Room DAO call
  ↓
UserProfileDao.getByStudentId()                 ← SQLite
```

## Model Layers

| Layer      | Class                     | Purpose                              |
|------------|---------------------------|--------------------------------------|
| Data       | `CourseEntity`            | Room @Entity, maps to DB columns     |
| Domain     | `Course`                  | Pure Kotlin, no Android imports      |
| UI         | `RecommendedCourseUiModel`| Pre-formatted strings for Composable |

**Mapping chain:**
```
CourseEntity  →(toDomainModel in RepositoryImpl)→  Course
Course        →(toUiModel in UiMapper)           →  RecommendedCourseUiModel
```

## Product Flavors

| Flavor | App ID suffix | BASE_URL         | Logging | Crash reporting |
|--------|---------------|------------------|---------|-----------------|
| dev    | `.dev`        | api.dev.icrs...  | true    | false           |
| prod   | (none)        | api.icrs...      | false   | true            |

Build commands:
```bash
./gradlew assembleDevDebug       # dev build for development
./gradlew assembleProdRelease    # production release build
./gradlew testDevDebugUnitTest   # run unit tests for dev flavor
```

## Deeplinks

| Pattern                                    | Destination             |
|--------------------------------------------|-------------------------|
| `icrs://course/{courseId}`                 | RecommendationsScreen   |
| `https://icrs.example.com/course/{courseId}` | RecommendationsScreen |

Test with ADB:
```bash
adb shell am start -W -a android.intent.action.VIEW \
    -d "icrs://course/42" com.example.icrs
```

## Dependency Injection Scopes

| Component         | Scope            | Lifespan             |
|-------------------|------------------|----------------------|
| AppDatabase       | @Singleton       | App lifetime         |
| CourseDao         | @Singleton       | App lifetime         |
| CourseRepositoryImpl | @Singleton    | App lifetime         |
| GetRecommendationsUseCase | @ViewModelScoped | ViewModel lifetime |
| RecommendationsViewModel  | @HiltViewModel   | ViewModel lifetime |

## Unit Tests

Located in `:domain/src/test/`:
- `GetRecommendationsUseCaseTest` — 6 tests covering GPA filter, sorting, privacy modes
- `SignInUseCaseTest`            — 4 tests covering create/load profile logic
- `GetCourseSemestersUseCaseTest`— 2 tests covering dedup + sort

All tests use **fake repository implementations** (no mocking framework needed).
Flow testing uses **Turbine** library.
