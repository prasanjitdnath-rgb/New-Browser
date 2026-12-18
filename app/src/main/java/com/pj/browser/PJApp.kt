package com.pj.browser

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class PJApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        AppCompatDelegate.setDefaultNightMode(
            if (Prefs.nightMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
        ResumeStore.init(this)
        DownloadEngine.init(this)
        AdBlocker.migrate()
        AdBlocker.preload(this)
    }
}
