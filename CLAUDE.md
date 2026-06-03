# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project status

**LearnForge** is a newly created Android Studio project that has **not been scaffolded yet**. As of this writing the repository contains only IDE configuration (`.idea/`) and `local.properties` — there is no source code, no Gradle build scripts, no `app/` module, and no `gradlew` wrapper. The notes below record what is known about the *intended* setup so a future scaffold stays consistent; verify against actual files once they exist.

This is also not yet a git repository (`git init` has not been run).

## Intended stack (inferred from IDE config)

- **Platform:** Android, Gradle build system (`.idea/AndroidProjectSystem.xml` → `GradleProjectSystem`).
- **Language:** Kotlin (the configured JUnit run-config producers in `.idea/runConfigurations.xml` are Kotlin's).
- **JDK / bytecode:** JDK 21, bytecode target 21 (`.idea/misc.xml`, `.idea/compiler.xml`).
- **Modules:** root project plus an `app` module (`.idea/gradle.xml`).
- **Backend:** Supabase. The project URL and anon key live in `local.properties` as `SUPABASE_URL` and `SUPABASE_ANON_KEY`.

## Secrets / configuration

`local.properties` is machine-local and must never be committed. It currently holds:

- `sdk.dir` — Android SDK path.
- `SUPABASE_URL`, `SUPABASE_ANON_KEY` — Supabase credentials. Read these into the build via `BuildConfig` fields or a Gradle `Properties` load in `app/build.gradle(.kts)`; do not hardcode them in source. When `.gitignore` is added, ensure `local.properties` is listed.

## Commands (apply once the Gradle project is scaffolded)

These are the standard commands that will work after the Android Gradle project exists; none are runnable yet.

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew installDebug           # build + install on a connected device/emulator
./gradlew test                   # run JVM unit tests
./gradlew connectedAndroidTest   # run instrumented tests on a device/emulator
./gradlew lint                   # Android lint
./gradlew clean                  # clean build outputs

# run a single unit test
./gradlew test --tests "com.example.learnforge.SomeTest.someMethod"
```
