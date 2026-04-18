package com.ims.app

import android.app.Application
import com.ims.app.data.remote.FirebaseRuntime

class ImsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseRuntime.initialize(this)
    }
}
