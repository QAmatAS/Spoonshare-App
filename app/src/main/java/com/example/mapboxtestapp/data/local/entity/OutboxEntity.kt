package com.example.mapboxtestapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Durable queue of writes that still have to reach the server.
 *
 * Rows are processed oldest-first and, per listing, in the order the user made the
 * changes (create → update/status → delete), so the server never sees an edit before the
 * create it belongs to.
 *
 * @property payloadJson listing JSON for `CREATE`/`UPDATE`, or the new status for `STATUS`.
 * @property attempts incremented on every failed network attempt (informational).
 */
@Entity(
    tableName = "outbox",
    indices = [Index(value = ["foodId"])],
)
data class OutboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodId: String,
    val operation: String,
    val payloadJson: String,
    val attempts: Int = 0,
    val lastError: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val CREATE = "CREATE"
        const val UPDATE = "UPDATE"
        const val STATUS = "STATUS"
        const val DELETE = "DELETE"
    }
}
