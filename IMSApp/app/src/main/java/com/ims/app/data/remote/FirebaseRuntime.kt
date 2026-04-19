package com.ims.app.data.remote

import android.content.Context
import com.ims.app.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

object FirebaseRuntime {
    @Volatile
    var isConfigured: Boolean = false
        private set

    @Volatile
    var appContext: Context? = null
        private set

    fun initialize(context: Context) {
        appContext = context.applicationContext

        val hasFirebaseConfig = listOf(
            BuildConfig.FIREBASE_API_KEY,
            BuildConfig.FIREBASE_APP_ID,
            BuildConfig.FIREBASE_PROJECT_ID,
            BuildConfig.FIREBASE_STORAGE_BUCKET,
            BuildConfig.FIREBASE_MESSAGING_SENDER_ID
        ).all { it.isNotBlank() }

        if (hasFirebaseConfig) {
            runCatching {
                if (FirebaseApp.getApps(context).isEmpty()) {
                    val options = FirebaseOptions.Builder()
                        .setApiKey(BuildConfig.FIREBASE_API_KEY)
                        .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                        .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                        .setStorageBucket(BuildConfig.FIREBASE_STORAGE_BUCKET)
                        .setGcmSenderId(BuildConfig.FIREBASE_MESSAGING_SENDER_ID)
                        .build()
                    FirebaseApp.initializeApp(context, options)
                }
            }
        }

        isConfigured = FirebaseApp.getApps(context).isNotEmpty()

        if (isConfigured) {
            runCatching {
                val firestore = FirebaseFirestore.getInstance()
                val settings = FirebaseFirestoreSettings.Builder()
                    .setPersistenceEnabled(true)
                    .build()
                firestore.firestoreSettings = settings
            }
        }
    }
}
