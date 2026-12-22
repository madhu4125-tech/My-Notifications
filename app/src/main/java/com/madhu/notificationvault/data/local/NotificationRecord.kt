package com.madhu.notificationvault.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notifications",
    indices = [
        Index(value = ["capturedAt"]),
        Index(value = ["packageName"]),
        Index(value = ["notificationKey"])
    ]
)
data class NotificationRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String?,
    val sender: String?,
    val message: String?,
    val postedAt: Long,
    val capturedAt: Long,
    val updatedAt: Long,
    val removedAt: Long? = null,
    val removalReason: String? = null,
    val category: String? = null,
    val revisionHistory: String? = null
)
