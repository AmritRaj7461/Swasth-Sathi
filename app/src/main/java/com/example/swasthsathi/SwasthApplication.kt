package com.example.swasthsathi

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SwasthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
