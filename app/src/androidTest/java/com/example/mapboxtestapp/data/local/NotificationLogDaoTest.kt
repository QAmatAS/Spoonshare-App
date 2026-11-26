package com.example.mapboxtestapp.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mapboxtestapp.data.local.entity.NotificationLogEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Room DAO behavior for the notification dedupe log. */
@RunWith(AndroidJUnit4::class)
class NotificationLogDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: com.example.mapboxtestapp.data.local.dao.NotificationLogDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.notificationLogDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun markNotified_and_pruneBefore_keepOnlyRecentEntries() = runBlocking {
        dao.markNotified(NotificationLogEntity("food_old", 100))
        dao.markNotified(NotificationLogEntity("food_new", 200))

        assertTrue(dao.isNotified("food_old"))
        assertTrue(dao.isNotified("food_new"))

        dao.pruneBefore(150)

        assertFalse(dao.isNotified("food_old"))
        assertTrue(dao.isNotified("food_new"))
        assertEquals(1, dao.count())
    }
}
