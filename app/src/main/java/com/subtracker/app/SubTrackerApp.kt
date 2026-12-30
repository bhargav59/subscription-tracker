package com.subtracker.app

import android.app.Application
import com.subtracker.app.util.NotificationHelper

/**
 * Application class for SubTracker.
 * Initializes notification channel on app start.
 */
class SubTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Create notification channel early (safe to call multiple times)
        NotificationHelper.createChannel(this)
    }
}
