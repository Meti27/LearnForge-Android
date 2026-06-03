# LearnForge (Android)

A study-only companion app for the LearnForge Chrome extension. It does **not**
generate flashcards or quizzes — it lets you study sessions the extension already
generated and synced to Supabase.

Built with Kotlin + Jetpack Compose (Material 3), MVVM + StateFlow, Supabase
(`supabase-kt`: auth + postgrest), Navigation Compose, and kotlinx.serialization.
Manual dependency passing (no Hilt). Dark theme only.

## Configuration — Supabase credentials

Credentials are **not** committed. They are read from `local.properties` at build
time and exposed through `BuildConfig`. Add these two lines to `local.properties`
in the project root (alongside `sdk.dir`):

```properties
SUPABASE_URL=https://YOUR-PROJECT.supabase.co
SUPABASE_ANON_KEY=your-anon-public-key
```

Use the project URL and the **anon/public** key from your Supabase project's
API settings — never the service-role key. After editing `local.properties`,
sync/rebuild so the new `BuildConfig` fields are generated.

`local.properties` is machine-local and should stay out of version control.

## Backend expectations

A single `sessions` table with row-level security (`auth.uid() = user_id`), so a
signed-in user only ever sees their own rows. JSONB columns (`quiz`,
`flashcards`, `quiz_results`, `cards_reviewed`) are decoded directly into typed
Kotlin models.

## Build & run

This module targets `minSdk 26` / `targetSdk 35`.

```bash
./gradlew assembleDebug      # build the debug APK
./gradlew installDebug       # install on a connected device/emulator
```

> Note: the Gradle wrapper is pinned to a JDK-21-compatible Gradle, and
> `gradle.properties` points `org.gradle.java.home` at a local JDK 21. If your
> JDK lives elsewhere, update or remove that line (Android Studio uses its
> bundled JBR automatically).

## App structure

```
data/            Supabase client, models, SessionRepository (all queries live here)
ui/theme/        Color, Theme, Type
ui/navigation/   NavGraph + splash gate + bottom nav (Home / Stats)
ui/screens/      auth, home, detail, quiz, review, stats  (Screen + ViewModel each)
ui/components/   SessionCard, StatCard, FlashCard, QuizOption
```

Screens render an exhaustive `UiState` (`Loading` / `Success` / `Error`). All
Supabase access is funneled through `SessionRepository`.
