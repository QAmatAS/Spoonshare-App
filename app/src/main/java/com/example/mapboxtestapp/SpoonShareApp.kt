package com.example.mapboxtestapp

import android.app.Application
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.notification.NotificationHelper

/**
 * Application entry point: initializes the manual DI container (token store, session
 * restore) before any screen is composed.
 */
class SpoonShareApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
        NotificationHelper.createChannel(this)
    }
}
