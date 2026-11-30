package com.example.mapboxtestapp.data.sync

import com.example.mapboxtestapp.data.local.NotificationLocationStore
import com.example.mapboxtestapp.data.local.NotificationSettingsStore
import com.example.mapboxtestapp.data.local.dao.NotificationLogDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity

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
