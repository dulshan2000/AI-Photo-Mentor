package com.aiphoto.mentor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PhotoMentorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
