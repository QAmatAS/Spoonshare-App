package com.example.mapboxtestapp

import android.app.Application
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.notification.NotificationHelper

class SpoonShareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
        NotificationHelper.createChannel(this)
    }
}
