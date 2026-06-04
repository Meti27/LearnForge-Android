package com.learnforge.android

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.learnforge.android.data.SupabaseProvider
import com.learnforge.android.ui.navigation.LearnForgeNavGraph
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.LearnForgeTheme
import io.github.jan.supabase.auth.handleDeeplinks

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Handle a deep link that opened this activity cold (app was killed while browser was open).
        handleOAuthDeeplink(intent)
        enableEdgeToEdge()
        setContent {
            LearnForgeTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                    LearnForgeNavGraph()
                }
            }
        }
    }

    // Called when the app is already running and the OAuth browser redirects back.
    // singleTask launch mode ensures this fires instead of creating a new Activity instance.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent) // Must update the activity's intent so getIntent() returns the new one.
        handleOAuthDeeplink(intent)
    }

    private fun handleOAuthDeeplink(intent: Intent?) {
        if (intent == null) return
        try {
            SupabaseProvider.client.handleDeeplinks(intent)
        } catch (e: Exception) {
            Log.e("LearnForge", "Deep link handling failed", e)
        }
    }
}
