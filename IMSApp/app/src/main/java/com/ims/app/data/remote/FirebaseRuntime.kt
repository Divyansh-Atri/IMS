package com.ims.app.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseRuntime {
    @Volatile
    var isConfigured: Boolean = false
        private set

    fun initialize(context: Context) {
        val app = runCatching { FirebaseApp.initializeApp(context) }.getOrNull()
        isConfigured = app != null
    }
}
