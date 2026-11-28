package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sromiksathi.SromikSathiAppRoot
import com.example.sromiksathi.core.firebase.FirebaseBootstrap
import com.example.sromiksathi.notifications.ReminderScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseBootstrap.installCrashLogger(applicationContext)
        try {
            ReminderScheduler.ensureChannel(this)
        } catch (e: Exception) {
            Log.e("MainActivity", "Failed to create notification channel", e)
        }
        val firebaseInitResult = FirebaseBootstrap.ensureInitialized(applicationContext)
        enableEdgeToEdge()
        setContent {
            SromikSathiAppRoot(initialFirebaseState = firebaseInitResult)
        }
    }
}
