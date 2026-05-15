package com.efoy.money

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EfoyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase manually if the plugin is disabled
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            // If it fails (missing google-services.json), we can initialize with dummy values
            // to prevent crashes on FirebaseAuth.getInstance()
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:1234567890:android:1234567890")
                .setApiKey("fake_api_key")
                .setProjectId("fake-project-id")
                .build()
            FirebaseApp.initializeApp(this, options)
        }
    }
}
