package com.example.mapboxtestapp.data.local

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Applies the Room v2 -> v3 migration SQL to a real SQLite database and verifies the
 * notification dedupe table works.
 *
 * This deliberately avoids `room-testing` (its bundled kotlinx.serialization version is
 * incompatible with this project's Kotlin toolchain); the exported `3.json` schema is still
 * produced by KSP for review.
 */
@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    @Test
    fun migrate2To3_createsNotificationLog() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(TEST_DB)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(TEST_DB)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) = Unit

                    override fun onUpgrade(
                        db: SupportSQLiteDatabase,
                        oldVersion: Int,
                        newVersion: Int,
                    ) = Unit
                })
                .build()
        )

        try {
            val db = helper.writableDatabase
            AppDatabase.MIGRATION_2_3.migrate(db)

            db.execSQL(
                "INSERT INTO notification_log (foodId, notifiedAt) VALUES ('food_test', 123)"
            )
            db.query("SELECT COUNT(*) FROM notification_log").use { cursor ->
                cursor.moveToFirst()
                assertEquals(1, cursor.getInt(0))
            }
        } finally {
            helper.close()
            context.deleteDatabase(TEST_DB)
        }
    }

    private companion object {
        const val TEST_DB = "notification-migration-test"
    }
}
