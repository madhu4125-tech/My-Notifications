package com.madhu.notificationvault

import android.app.Application
import com.madhu.notificationvault.data.local.NotificationDatabase
import com.madhu.notificationvault.data.prefs.RetentionPreferences
import com.madhu.notificationvault.data.repository.NotificationRepository
import com.madhu.notificationvault.worker.RetentionCleanupWorker

class NhvApplication : Application() {

    val database by lazy { NotificationDatabase.getInstance(this) }
    val repository by lazy { NotificationRepository(database.notificationDao()) }
    val retentionPreferences by lazy { RetentionPreferences(this) }

    override fun onCreate() {
        super.onCreate()
        RetentionCleanupWorker.schedule(this)
    }
}
