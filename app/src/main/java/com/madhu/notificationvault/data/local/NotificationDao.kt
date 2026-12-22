package com.madhu.notificationvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Query(
        """
        SELECT * FROM notifications
        WHERE (:packageFilter IS NULL OR packageName = :packageFilter)
          AND (
            :query = ''
            OR appName LIKE '%' || :query || '%'
            OR title LIKE '%' || :query || '%'
            OR sender LIKE '%' || :query || '%'
            OR message LIKE '%' || :query || '%'
          )
        ORDER BY updatedAt DESC
        LIMIT 500
        """
    )
    fun observeNotifications(
        query: String,
        packageFilter: String?
    ): Flow<List<NotificationRecord>>

    @Query("SELECT DISTINCT packageName, appName FROM notifications ORDER BY appName ASC")
    fun observeTrackedApps(): Flow<List<TrackedApp>>

    @Query(
        """
        SELECT * FROM notifications
        WHERE notificationKey = :key AND removedAt IS NULL
        ORDER BY updatedAt DESC
        LIMIT 1
        """
    )
    suspend fun findActiveByKey(key: String): NotificationRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: NotificationRecord): Long

    @Update
    suspend fun update(record: NotificationRecord)

    @Query(
        """
        UPDATE notifications
        SET removedAt = :removedAt, removalReason = :reason
        WHERE id = (
            SELECT id FROM notifications
            WHERE notificationKey = :key AND removedAt IS NULL
            ORDER BY updatedAt DESC
            LIMIT 1
        )
        """
    )
    suspend fun markRemovedByKey(key: String, removedAt: Long, reason: String)

    @Query("DELETE FROM notifications WHERE capturedAt < :cutoffMillis")
    suspend fun deleteOlderThan(cutoffMillis: Long): Int

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}

data class TrackedApp(
    val packageName: String,
    val appName: String
)
