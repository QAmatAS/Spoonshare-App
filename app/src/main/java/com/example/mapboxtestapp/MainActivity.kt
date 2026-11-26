package com.example.mapboxtestapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.mapboxtestapp.notification.NotificationHelper
import com.example.mapboxtestapp.ui.AppRoot
import com.example.mapboxtestapp.ui.theme.MapboxTestAppTheme

class MainActivity : ComponentActivity() {

    /** Food id from a tapped notification; consumed by Home once it is composed. */
    private val pendingFoodId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pendingFoodId.value = intent?.getStringExtra(NotificationHelper.EXTRA_FOOD_ID)

        setContent {
            MapboxTestAppTheme {
                AppRoot(
                    notificationFoodId = pendingFoodId.value,
                    onNotificationHandled = {
                        pendingFoodId.value = null
                        intent?.removeExtra(NotificationHelper.EXTRA_FOOD_ID)
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingFoodId.value = intent.getStringExtra(NotificationHelper.EXTRA_FOOD_ID)
    }
}
