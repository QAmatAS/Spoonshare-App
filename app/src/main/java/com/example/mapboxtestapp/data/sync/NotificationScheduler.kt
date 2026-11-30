package com.example.mapboxtestapp.data.sync

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mapboxtestapp.BuildConfig
import com.example.mapboxtestapp.data.local.NotificationSettingsStore
import com.example.mapboxtestapp.data.location.CurrentLocationProvider
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.notification.NotificationHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class NotificationScheduler(
    context: Context,
    private val settingsStore: NotificationSettingsStore,
) {
    private val appContext = context.applicationContext

    private val networkConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun schedule() {
        if (!BuildConfig.NOTIFICATIONS_ENABLED) return
        if (!settingsStore.settings().enabled) return

        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            PeriodicWorkRequestBuilder<NotificationPollWorker>(15, TimeUnit.MINUTES)
                .setConstraints(networkConstraints)
                .build(),
        )
    }

    fun runNow() {
        if (!BuildConfig.NOTIFICATIONS_ENABLED) return
        if (!settingsStore.settings().enabled) return

        WorkManager.getInstance(appContext).enqueueUniqueWork(
            ONE_TIME_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<NotificationPollWorker>()
                .setConstraints(networkConstraints)
                .build(),
        )
    }

    fun cancel() {
        WorkManager.getInstance(appContext).cancelUniqueWork(PERIODIC_WORK_NAME)
        WorkManager.getInstance(appContext).cancelUniqueWork(ONE_TIME_WORK_NAME)
    }

    private companion object {
        const val PERIODIC_WORK_NAME = "spoonshare-notification-poll"
        const val ONE_TIME_WORK_NAME = "spoonshare-notification-poll-now"
    }
}

class NotificationPollWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        AppContainer.init(applicationContext)
        if (!BuildConfig.NOTIFICATIONS_ENABLED) return Result.success()

        val settings = AppContainer.notificationSettingsStore.settings()
        if (!settings.enabled) return Result.success()

        val session = withTimeoutOrNull(SESSION_WAIT_MS) {
            AppContainer.sessionRepository.state.first { it !is SessionState.Loading }
        }
        if (session == null) return Result.retry()
        if (session !is SessionState.LoggedIn) return Result.success()

        if (!NotificationHelper.canPostNotifications(applicationContext)) {
            AppContainer.notificationSettingsStore.setEnabled(false)
            AppContainer.notificationScheduler.cancel()
            Log.i(TAG, "Notification permission revoked; polling disabled")
            return Result.success()
        }

        val cached = AppContainer.notificationLocationStore.location()
        val location = cached?.let { it.latitude to it.longitude }
            ?: CurrentLocationProvider.getCurrentLocation(applicationContext)
                ?.let { it.latitude to it.longitude }
            ?: return Result.success()

        val now = System.currentTimeMillis()
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return try {
            val poll = AppContainer.notificationPoller.pollAndCommit(
                latitude = location.first,
                longitude = location.second,
                radiusKm = settings.radiusKm,
            ) { items ->
                if (AppContainer.sessionRepository.state.value is SessionState.LoggedIn) {
                    val allowed = NotificationPolicy.maxToPost(
                        settings = settings,
                        notifiedToday = AppContainer.notificationSettingsStore.notifiedToday(dateKey),
                        lastNotifiedAt = AppContainer.notificationSettingsStore.lastNotifiedAt(),
                        now = now,
                        hourOfDay = hourOfDay,
                        candidateCount = items.size,
                    )

                    items.take(allowed).forEach { preview ->
                        NotificationHelper.showNewListing(applicationContext, preview)
                        AppContainer.notificationSettingsStore.markNotified(dateKey, now)
                    }

                    if (allowed > 0) {
                        Log.i(TAG, "Posted $allowed notification(s)")
                    } else if (items.isNotEmpty()) {
                        Log.i(TAG, "Suppressed ${items.size} notification(s) by policy")
                    }
                }
            }

            Log.i(
                TAG,
                "Notification poll: baseline=${poll.isBaseline} new=${poll.items.size}",
            )
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Notification poll failed: ${e.message}", e)
            NotificationPollFailurePolicy.resultFor(e)
        }
    }

    private companion object {
        const val TAG = "NotificationPoll"
        const val SESSION_WAIT_MS = 15_000L
    }
}

internal object NotificationPollFailurePolicy {
    fun resultFor(error: Throwable): ListenableWorker.Result = when (error) {
        is HttpException -> when {
            error.code() == 401 -> ListenableWorker.Result.success()
            error.code() in 400..499 -> ListenableWorker.Result.failure()
            else -> ListenableWorker.Result.retry()
        }
        is IOException -> ListenableWorker.Result.retry()
        else -> ListenableWorker.Result.retry()
    }
}
