// Top-level build file. Plugin versions are declared here and applied per-module.
plugins {
    // Kotlin 2.3.x is required: supabase-kt 3.6.0 (and its Ktor/serialization deps)
    // ship Kotlin 2.3 metadata that a 2.1 compiler cannot read.
    id("com.android.application") version "8.9.1" apply false
    id("org.jetbrains.kotlin.android") version "2.3.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.21" apply false
}
