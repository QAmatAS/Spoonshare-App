package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.NotificationLocationStore
import com.example.mapboxtestapp.data.local.NotificationSettingsStore
import com.example.mapboxtestapp.data.local.dao.NotificationLogDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity

/**
 * Session-aware notification lifecycle.
 *
 * Login resumes polling when the user previously enabled notifications. Logout stops the
 * worker and clears the cursor, dedupe log, runtime counters, and cached location so a
 * different account never inherits the previous user's notification state.
 */
class NotificationLifecycle(
    private val scheduler: NotificationScheduler,
    private val notificationLogDao: NotificationLogDao,
    private val syncStateDao: SyncStateDao,
    private val settingsStore: NotificationSettingsStore,
    private val locationStore: NotificationLocationStore,
) {

    fun onLoggedIn() {
        if (settingsStore.settings().enabled) {
            scheduler.schedule()
            scheduler.runNow()
        }
    }

    suspend fun onLoggedOut() {
        scheduler.cancel()
        notificationLogDao.clear()
        // Keep the row but reset the cursor; the next login starts with a clean baseline.
        syncStateDao.upsert(
            SyncStateEntity(
                scope = SyncStateEntity.SCOPE_NOTIFICATIONS,
                lastSyncedAt = 0,
                cursor = null,
            )
        )
        settingsStore.clearRuntimeState()
        locationStore.clear()
    }
}
