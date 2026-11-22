package com.example.mapboxtestapp.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mapboxtestapp.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Keeps the outbox moving:
 * - [schedule] asks WorkManager for a network-constrained flush with exponential backoff,
 *   which also covers "network came back while the app was closed".
 * - [flushNow] tries immediately when the app is running, so an online create appears on
 *   the map without waiting for the worker.
 */
class OutboxScheduler(
    context: Context,
    private val processor: OutboxProcessor,
) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun schedule() {
        WorkManager.getInstance(appContext).enqueueUniqueWork(
            WORK_NAME,
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<OutboxWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build(),
        )
    }

    fun flushNow() {
        scope.launch { runCatching { processor.flush() } }
        schedule()
    }

    companion object {
        private const val WORK_NAME = "spoonshare-outbox-flush"
    }
}

/** WorkManager entry point; safe to run when the app process was restarted. */
class OutboxWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        AppContainer.init(applicationContext)

        return try {
            AppContainer.outboxProcessor.flush()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount >= MAX_ATTEMPTS) Result.failure() else Result.retry()
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 6
    }
}
