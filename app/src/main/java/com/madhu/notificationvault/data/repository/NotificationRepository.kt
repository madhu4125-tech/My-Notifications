package com.madhu.notificationvault.data.repository

import com.madhu.notificationvault.data.local.NotificationDao
import com.madhu.notificationvault.data.local.NotificationRecord
import com.madhu.notificationvault.data.local.TrackedApp
import kotlinx.coroutines.flow.Flow

class NotificationRepository(private val dao: NotificationDao) {

    fun observeNotifications(
        query: String,
        packageFilter: String?
    ): Flow<List<NotificationRecord>> = dao.observeNotifications(query.trim(), packageFilter)

    fun observeTrackedApps(): Flow<List<TrackedApp>> = dao.observeTrackedApps()

    suspend fun upsertCapturedNotification(incoming: NotificationRecord) {
        val existing = dao.findActiveByKey(incoming.notificationKey)
        if (existing == null) {
            dao.insert(incoming)
            return
        }

        val updatedHistory = buildRevisionHistory(
            existingMessage = existing.message,
            newMessage = incoming.message,
            existingHistory = existing.revisionHistory
        )

        val merged = existing.copy(
            appName = incoming.appName,
            title = incoming.title ?: existing.title,
            sender = incoming.sender ?: existing.sender,
            message = incoming.message ?: existing.message,
            postedAt = incoming.postedAt,
            updatedAt = incoming.updatedAt,
            category = incoming.category ?: existing.category,
            revisionHistory = updatedHistory
        )
        dao.update(merged)
    }

    suspend fun recordRemoval(key: String, removedAt: Long, reasonLabel: String) {
        dao.markRemovedByKey(key = key, removedAt = removedAt, reason = reasonLabel)
    }

    suspend fun pruneExpired(retentionDays: Int): Int {
        if (retentionDays <= 0) return 0
        val cutoff = System.currentTimeMillis() - retentionDays * 24L * 60L * 60L * 1000L
        return dao.deleteOlderThan(cutoff)
    }

    suspend fun deleteRecord(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()

    private fun buildRevisionHistory(
        existingMessage: String?,
        newMessage: String?,
        existingHistory: String?
    ): String? {
        val oldText = existingMessage?.trim().orEmpty()
        val newText = newMessage?.trim().orEmpty()
        if (oldText.isEmpty() || newText.isEmpty() || oldText == newText) {
            return existingHistory
        }
        val entries = existingHistory
            ?.split(HISTORY_DELIMITER)
            ?.filter { it.isNotBlank() }
            ?.toMutableList()
            ?: mutableListOf()

        if (entries.lastOrNull() != oldText) {
            entries.add(oldText)
        }
        val capped = entries.takeLast(MAX_REVISIONS)
        return capped.joinToString(HISTORY_DELIMITER)
    }

    companion object {
        const val HISTORY_DELIMITER = "\n---NHV_REV---\n"
        private const val MAX_REVISIONS = 5
    }
}
