package com.example.mapboxtestapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.mapboxtestapp.data.local.dao.ListingDao
import com.example.mapboxtestapp.data.local.dao.NotificationLogDao
import com.example.mapboxtestapp.data.local.dao.OutboxDao
import com.example.mapboxtestapp.data.local.dao.SyncStateDao
import com.example.mapboxtestapp.data.local.dao.UserDao
import com.example.mapboxtestapp.data.local.entity.ListingEntity
import com.example.mapboxtestapp.data.local.entity.NotificationLogEntity
import com.example.mapboxtestapp.data.local.entity.OutboxEntity
import com.example.mapboxtestapp.data.local.entity.SyncStateEntity
import com.example.mapboxtestapp.data.local.entity.UserEntity

/**
 * Local source of truth for everything the UI renders.
 *
 * v2 adds the offline write queue ([OutboxEntity]) and the pending-photo/error columns on
 * listings. v3 adds the notification dedupe log ([NotificationLogEntity]).
 */
@Database(
    entities = [
        UserEntity::class,
        ListingEntity::class,
        SyncStateEntity::class,
        OutboxEntity::class,
        NotificationLogEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun listingDao(): ListingDao

    abstract fun userDao(): UserDao

    abstract fun syncStateDao(): SyncStateDao

    abstract fun outboxDao(): OutboxDao

    abstract fun notificationLogDao(): NotificationLogDao

    companion object {
        private const val NAME = "spoonshare.db"

        /** Adds the outbox table and the pending-photo/error columns without data loss. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `outbox` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `foodId` TEXT NOT NULL,
                        `operation` TEXT NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `lastError` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_outbox_foodId` ON `outbox` (`foodId`)")
                db.execSQL(
                    "ALTER TABLE `listings` ADD COLUMN `localPhotoUris` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL("ALTER TABLE `listings` ADD COLUMN `lastSyncError` TEXT")
            }
        }

        /** Adds the notification dedupe log used by the polling worker. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notification_log` (
                        `foodId` TEXT NOT NULL,
                        `notifiedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`foodId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                // Development safety net for schema experiments; remove before release.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
