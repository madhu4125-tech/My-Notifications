package com.madhu.notificationvault.service

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.madhu.notificationvault.data.local.NotificationRecord

object NotificationExtractor {

    fun extract(
        sbn: StatusBarNotification,
        packageManager: PackageManager,
        nowMillis: Long = System.currentTimeMillis()
    ): NotificationRecord {
        val notification = sbn.notification
        val extras = notification.extras

        val appName = runCatching {
            val appInfo = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        }.getOrDefault(sbn.packageName)

        val rawTitle = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
        val rawText = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
        val subText = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim()
        val textLines = extras?.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.mapNotNull { it?.toString()?.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()

        val messagingStyle = runCatching {
            NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
        }.getOrNull()

        val conversationTitle = messagingStyle?.conversationTitle?.toString()?.trim()
        val messagingLines = messagingStyle?.messages
            ?.mapNotNull { msg ->
                val text = msg.text?.toString()?.trim()
                val person = msg.person?.name?.toString()?.trim()
                when {
                    !person.isNullOrEmpty() && !text.isNullOrEmpty() -> "$person: $text"
                    !text.isNullOrEmpty() -> text
                    else -> null
                }
            }
            .orEmpty()

        val latestSender = messagingStyle?.messages
            ?.lastOrNull()
            ?.person
            ?.name
            ?.toString()
            ?.trim()
            ?: conversationTitle
            ?: subText

        val bestMessage = when {
            messagingLines.isNotEmpty() -> messagingLines.joinToString("\n")
            !bigText.isNullOrEmpty() -> bigText
            textLines.isNotEmpty() -> textLines.joinToString("\n")
            !rawText.isNullOrEmpty() -> rawText
            else -> null
        }

        val resolvedTitle = conversationTitle ?: rawTitle

        return NotificationRecord(
            notificationKey = sbn.key,
            packageName = sbn.packageName,
            appName = appName,
            title = resolvedTitle?.ifBlank { null },
            sender = latestSender?.ifBlank { null },
            message = bestMessage?.ifBlank { null },
            postedAt = sbn.postTime,
            capturedAt = nowMillis,
            updatedAt = nowMillis,
            category = notification.category
        )
    }

    fun mapRemovalReason(reason: Int): String = when (reason) {
        NotificationListenerService.REASON_CLICK -> "Opened by user"
        NotificationListenerService.REASON_CANCEL -> "Dismissed by user"
        NotificationListenerService.REASON_CANCEL_ALL -> "Cleared all by user"
        NotificationListenerService.REASON_APP_CANCEL,
        NotificationListenerService.REASON_APP_CANCEL_ALL -> "Cancelled by app"
        NotificationListenerService.REASON_TIMEOUT -> "Timed out"
        NotificationListenerService.REASON_PACKAGE_CHANGED,
        NotificationListenerService.REASON_PACKAGE_SUSPENDED,
        NotificationListenerService.REASON_PACKAGE_BANNED,
        NotificationListenerService.REASON_CHANNEL_BANNED -> "Removed by system"
        else -> "Notification removed"
    }
}
