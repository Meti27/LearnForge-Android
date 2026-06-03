package com.learnforge.android

import android.content.Intent
import android.os.Bundle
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
        // Handle a deep link that opened this activity cold (e.g. first install).
        intent?.let { SupabaseProvider.client.handleDeeplinks(it) }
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
    // singleTask launch mode ensures this runs instead of creating a new instance.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        SupabaseProvider.client.handleDeeplinks(intent)
    }
}
