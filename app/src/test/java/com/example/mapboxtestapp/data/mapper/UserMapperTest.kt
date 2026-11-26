package com.example.mapboxtestapp.data.mapper

import com.example.mapboxtestapp.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Test

/** Round-trip for the cached `/api/me` profile used by the Profile screen. */
class UserMapperTest {

    @Test
    fun `user entity keeps identity, role and stats`() {
        val user = User(
            id = "mongo_1",
            name = "Maya",
            email = "maya@example.com",
            userId = "usr_9842a7f1",
            role = User.ROLE_ADMIN,
            displayName = "Maya Lin",
            avatarUrl = "https://example.com/a.png",
            bio = "Halo",
            phone = "+6281234567890",
            totalSubmitted = 3,
            totalApproved = 2,
            rating = 0.0,
            createdAt = "2026-11-18T13:23:03.047Z",
            updatedAt = "2026-11-22T05:00:00.000Z",
        )

        val entity = user.toEntity(cachedAt = 42L)
        val restored = entity.toUser()

        assertEquals("usr_9842a7f1", entity.userId)
        assertEquals(42L, entity.cachedAt)
        assertEquals(user, restored)
    }

    @Test
    fun `blank business id falls back to the mongo id`() {
        val user = User(
            id = "mongo_2",
            name = "Budi",
            email = "budi@example.com",
            userId = "",
        )

        assertEquals("mongo_2", user.toEntity().userId)
    }

    @Test
    fun `admin role is recognized regardless of casing and spacing`() {
        val user = User(
            id = "mongo_admin",
            name = "Rina",
            email = "rina@example.com",
            role = "  Admin ",
        )

        assertEquals(true, user.isAdmin)
    }
}
