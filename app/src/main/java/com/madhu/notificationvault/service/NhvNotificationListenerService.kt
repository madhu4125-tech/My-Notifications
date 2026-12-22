package com.madhu.notificationvault.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.madhu.notificationvault.NhvApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NhvNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val repository by lazy {
        (application as NhvApplication).repository
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        serviceScope.launch {
            runCatching { activeNotifications }.getOrNull()?.forEach { sbn ->
                captureIfEligible(sbn)
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        serviceScope.launch {
            captureIfEligible(sbn)
        }
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification?,
        rankingMap: RankingMap?,
        reason: Int
    ) {
        if (sbn == null || sbn.packageName == packageName) return
        val removedAt = System.currentTimeMillis()
        val reasonLabel = NotificationExtractor.mapRemovalReason(reason)
        serviceScope.launch {
            runCatching {
                repository.recordRemoval(
                    key = sbn.key,
                    removedAt = removedAt,
                    reasonLabel = reasonLabel
                )
            }
        }
    }

    private suspend fun captureIfEligible(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return
        runCatching {
            val record = NotificationExtractor.extract(sbn, packageManager)
            repository.upsertCapturedNotification(record)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
