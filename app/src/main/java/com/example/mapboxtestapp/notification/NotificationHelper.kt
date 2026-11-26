package com.example.mapboxtestapp.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mapboxtestapp.MainActivity
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.sync.NotificationPreview

/** Notification channel setup and rendering for nearby-listing notifications. */
object NotificationHelper {

    const val CHANNEL_ID = "new_nearby_listings"
    const val CHANNEL_NAME = "Nearby listings"
    const val CHANNEL_DESCRIPTION = "New approved food listings near you"

    /** Intent extra consumed by [MainActivity] to open a listing detail. */
    const val EXTRA_FOOD_ID = "notification_food_id"

    /** Safe to call on every app start; creates the channel only once. */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = CHANNEL_DESCRIPTION
        }
        manager.createNotificationChannel(channel)
    }

    /** Posts one notification for [preview]; silently no-ops without permission. */
    @SuppressLint("MissingPermission")
    fun showNewListing(context: Context, preview: NotificationPreview) {
        if (!canPostNotifications(context)) return
        createChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_FOOD_ID, preview.foodId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            preview.foodId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val text = "${preview.portionText} • Listing baru di sekitarmu"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(preview.title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(preview.foodId.hashCode(), notification)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }
}
