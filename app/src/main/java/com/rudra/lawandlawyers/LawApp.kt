package com.rudra.lawandlawyers

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LawApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationWorker.schedule(this)
        BackupWorker.schedule(this)
    }
}
