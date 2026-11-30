package com.example.mapboxtestapp.data.local

import android.content.Context

class PermissionPromptStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasPrompted(): Boolean = prefs.getBoolean(KEY_PROMPTED, false)

    fun markPrompted() {
        prefs.edit().putBoolean(KEY_PROMPTED, true).apply()
    }

    private companion object {
        const val PREFS_NAME = "spoonshare_permission_prompt"
        const val KEY_PROMPTED = "prompted"
    }
}
