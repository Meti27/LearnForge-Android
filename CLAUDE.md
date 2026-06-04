# CLAUDE.md

This file provides guidance to Claude Code when working with this repository.

## Project overview

**LearnForge Android** is a study-only companion app for the LearnForge Chrome extension. The extension scrapes learning pages, uses AI to generate flashcards and quiz questions, and syncs sessions to Supabase. **This app does not generate content** — it only lets users study sessions the extension already created.

The project is fully scaffolded and buildable. Chrome extension is live and syncing real data.

## Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3), dark theme only
- **Architecture:** MVVM + StateFlow + sealed `UiState` (`Loading` / `Success` / `Error`)
- **Backend:** Supabase (`supabase-kt` 3.6.0 — `auth-kt` + `postgrest-kt`, Ktor Android engine)
- **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose`)
- **Serialization:** `kotlinx.serialization`
- **Async:** Kotlin Coroutines
- **DI:** Manual (no Hilt) — `SessionRepository` is passed through constructors

## Secrets / configuration

`local.properties` is machine-local and must **never** be committed. It must contain:

```properties
sdk.dir=...
SUPABASE_URL=https://YOUR-PROJECT.supabase.co
SUPABASE_ANON_KEY=your-anon-public-key
```

These are read in `app/build.gradle.kts` and exposed as `BuildConfig.SUPABASE_URL` / `BuildConfig.SUPABASE_ANON_KEY`. Never hardcode them in source.

## Supabase schema

Single table: `sessions`

| Column | Type | Notes |
|---|---|---|
| `id` | TEXT PK | |
| `user_id` | UUID | RLS: `auth.uid() = user_id` |
| `title` | TEXT | |
| `url` | TEXT | |
| `domain` | TEXT | |
| `deck` | TEXT | default `'LearnForge'` |
| `timestamp` | BIGINT | milliseconds since epoch |
| `quiz` | JSONB | `[{ question, options: string[4], correct: 0-3 }]` |
| `flashcards` | JSONB | `[{ front, back }]` |
| `quiz_results` | JSONB nullable | `{ completed, correct, total, takenAt }` |
| `cards_reviewed` | JSONB | `[{ cardIdx, rating: "again"\|"hard"\|"good"\|"easy", at }]` |
| `added_to_anki` | INTEGER | |
| `synced_at` | TIMESTAMPTZ | |

JSONB keys inside arrays are **camelCase**; top-level column names are **snake_case** and mapped with `@SerialName`.

## Architecture rules

- All Supabase queries live in `SessionRepository` only — never in ViewModels or Composables.
- `appendCardsReviewed` does a read-modify-write (no atomic JSONB array-append over REST).
- Google OAuth uses a deep-link callback (`com.learnforge.android://callback`) — handled in `MainActivity`; `NavGraph` observes `sessionStatus` flow and auto-navigates to Home when it becomes `Authenticated`.
- `SplashScreen` calls `repository.hasActiveSession()` (waits for Supabase init) to decide the initial route.

## File structure

```
app/src/main/java/com/learnforge/android/
├── data/
│   ├── SupabaseClient.kt          # Singleton SupabaseProvider
│   ├── models/Session.kt          # All data classes (Session, QuizQuestion, Flashcard, …)
│   └── repository/SessionRepository.kt
├── ui/
│   ├── UiState.kt                 # sealed class Loading / Success / Error
│   ├── theme/                     # Color.kt, Theme.kt, Type.kt
│   ├── navigation/LearnForgeNavGraph.kt   # Routes, bottom nav, SplashScreen
│   ├── screens/
│   │   ├── auth/      AuthScreen + AuthViewModel
│   │   ├── home/      HomeScreen + HomeViewModel
│   │   ├── detail/    SessionDetailScreen + SessionDetailViewModel
│   │   ├── quiz/      QuizScreen + QuizViewModel
│   │   ├── review/    FlashcardReviewScreen + FlashcardReviewViewModel
│   │   └── stats/     StatsScreen + StatsViewModel
│   └── components/
│       ├── SessionCard.kt
│       ├── StatCard.kt
│       ├── FlashCard.kt           # flip uses graphicsLayer rotationY animation
│       └── QuizOption.kt
├── LearnForgeApp.kt
└── MainActivity.kt
```

## Design system

Colors defined in `ui/theme/Color.kt`:

| Name | Hex |
|---|---|
| Background | `#07070D` |
| Surface | `#11111C` |
| Outline | `#1E1E2E` |
| Primary | `#7C3AED` (purple) |
| Secondary | `#06B6D4` (cyan) |
| Success | `#22C55E` |
| Error | `#EF4444` |
| Warning | `#F59E0B` |
| OnBackground | `#E2E8F0` |
| Muted | `#64748B` |

Shapes: cards 16 dp, buttons 8 dp, pills 100 dp.

## Build commands

```bash
./gradlew assembleDebug          # build debug APK
./gradlew installDebug           # build + install on connected device/emulator
./gradlew test                   # JVM unit tests
./gradlew connectedAndroidTest   # instrumented tests
./gradlew lint
./gradlew clean
```

`compileSdk = 36` (required by `browser:1.10.0` pulled in by `auth-kt`), `targetSdk = 35`, `minSdk = 26`, JVM target 11.
