package com.learnforge.android

import android.app.Application
import com.learnforge.android.data.SupabaseProvider

class LearnForgeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Touch the client early so the persisted auth session begins loading
        // before the splash gate checks it.
        SupabaseProvider.client
    }
}
