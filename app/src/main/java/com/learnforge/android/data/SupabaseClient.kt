clapackage com.learnforge.android.data

import com.learnforge.android.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Single Supabase client for the whole app. URL + anon key are injected at build
 * time from local.properties via BuildConfig (see app/build.gradle.kts).
 *
 * Manual DI: everything that needs Supabase goes through [SessionRepository],
 * which defaults to this client.
 */
object SupabaseProvider {

    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY,
        ) {
            install(Auth) {
                // Deep link scheme for OAuth callbacks (must match AndroidManifest intent-filter).
                scheme = "com.learnforge.android"
                host = "callback"
            }
            install(Postgrest)
        }
    }
}
