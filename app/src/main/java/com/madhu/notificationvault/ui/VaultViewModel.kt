package com.madhu.notificationvault.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.madhu.notificationvault.NhvApplication
import com.madhu.notificationvault.data.local.NotificationRecord
import com.madhu.notificationvault.data.local.TrackedApp
import com.madhu.notificationvault.data.prefs.RetentionPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NhvApplication
    private val repository = app.repository
    private val prefs = app.retentionPreferences

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedPackage = MutableStateFlow<String?>(null)
    val selectedPackage: StateFlow<String?> = _selectedPackage

    val notifications: StateFlow<List<NotificationRecord>> =
        combine(_searchQuery, _selectedPackage) { query, pkg -> query to pkg }
            .flatMapLatest { (query, pkg) -> repository.observeNotifications(query, pkg) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trackedApps: StateFlow<List<TrackedApp>> = repository.observeTrackedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val retentionDays: StateFlow<Int> = prefs.retentionDays
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            RetentionPreferences.DEFAULT_RETENTION_DAYS
        )

    fun onSearchChange(query: String) {
        _searchQuery.value = query
    }

    fun onSelectPackage(packageName: String?) {
        _selectedPackage.value = if (_selectedPackage.value == packageName) null else packageName
    }

    fun setRetentionDays(days: Int) {
        viewModelScope.launch {
            prefs.setRetentionDays(days)
            repository.pruneExpired(days)
        }
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch { repository.deleteRecord(id) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }
}
