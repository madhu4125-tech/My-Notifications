package com.madhu.notificationvault.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madhu.notificationvault.data.local.NotificationRecord
import com.madhu.notificationvault.data.prefs.RetentionPreferences
import com.madhu.notificationvault.data.repository.NotificationRepository
import com.madhu.notificationvault.ui.components.NotificationCanvasMark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    viewModel: VaultViewModel,
    isListenerEnabled: Boolean
) {
    val context = LocalContext.current
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val trackedApps by viewModel.trackedApps.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()
    val retentionDays by viewModel.retentionDays.collectAsStateWithLifecycle()

    var selectedRecord by remember { mutableStateOf<NotificationRecord?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NotificationCanvasMark(size = 28.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("My Notification", fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (!isListenerEnabled) {
                PermissionBanner(
                    onGrantClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        )
                    }
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search apps, titles, senders, messages…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true
            )

            if (trackedApps.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(trackedApps, key = { it.packageName }) { app ->
                        FilterChip(
                            selected = selectedPackage == app.packageName,
                            onClick = { viewModel.onSelectPackage(app.packageName) },
                            label = { Text(app.appName, maxLines = 1) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        NotificationCanvasMark(size = 56.dp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isListenerEnabled) "No notifications captured yet."
                            else "Enable Notification Access to start capturing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { record ->
                        NotificationCard(
                            record = record,
                            onClick = { selectedRecord = record }
                        )
                    }
                }
            }
        }
    }

    selectedRecord?.let { record ->
        NotificationDetailDialog(
            record = record,
            onDismiss = { selectedRecord = null },
            onDelete = {
                viewModel.deleteRecord(record.id)
                selectedRecord = null
            }
        )
    }

    if (showSettings) {
        SettingsDialog(
            currentRetentionDays = retentionDays,
            onSelectRetention = viewModel::setRetentionDays,
            onClearAll = {
                viewModel.clearAll()
                showSettings = false
            },
            onOpenListenerSettings = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            },
            onDismiss = { showSettings = false }
        )
    }
}

@Composable
private fun PermissionBanner(onGrantClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.NotificationsOff, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Notification Access Required", fontWeight = FontWeight.SemiBold)
                Text(
                    "Grant My Notification access to capture notifications offline.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onGrantClick) { Text("Enable") }
        }
    }
}

@Composable
private fun NotificationCard(
    record: NotificationRecord,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val appIcon = remember(record.packageName) { loadAppIconBitmap(context, record.packageName) }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (appIcon != null) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = record.appName,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = record.appName,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatTimestamp(record.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!record.title.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!record.message.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = record.message,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (record.removedAt != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${record.removalReason ?: "Notification removed"} • ${formatTimestamp(record.removedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun NotificationDetailDialog(
    record: NotificationRecord,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val revisions = remember(record.revisionHistory) {
        record.revisionHistory
            ?.split(NotificationRepository.HISTORY_DELIMITER)
            ?.filter { it.isNotBlank() }
            .orEmpty()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(record.title ?: record.appName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("App: ${record.appName} (${record.packageName})", style = MaterialTheme.typography.labelMedium)
                record.sender?.let { Text("Sender / Conversation: $it", style = MaterialTheme.typography.labelMedium) }
                record.category?.let { Text("Category: $it", style = MaterialTheme.typography.labelMedium) }
                HorizontalDivider()
                Text(record.message ?: "(No readable message text)", style = MaterialTheme.typography.bodyMedium)

                if (revisions.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Previous content revisions:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    revisions.forEach { rev ->
                        Text("• $rev", style = MaterialTheme.typography.bodySmall)
                    }
                }

                HorizontalDivider()
                Text("Posted: ${formatTimestamp(record.postedAt)}", style = MaterialTheme.typography.labelSmall)
                Text("Captured: ${formatTimestamp(record.capturedAt)}", style = MaterialTheme.typography.labelSmall)
                Text("Updated: ${formatTimestamp(record.updatedAt)}", style = MaterialTheme.typography.labelSmall)
                if (record.removedAt != null) {
                    Text(
                        "Status: ${record.removalReason ?: "Notification removed"} (${formatTimestamp(record.removedAt)})",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Delete")
            }
        }
    )
}

@Composable
private fun SettingsDialog(
    currentRetentionDays: Int,
    onSelectRetention: (Int) -> Unit,
    onClearAll: () -> Unit,
    onOpenListenerSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vault Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Auto-delete retention policy:", fontWeight = FontWeight.SemiBold)
                RetentionPreferences.RETENTION_OPTIONS.forEach { days ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRetention(days) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentRetentionDays == days,
                            onClick = { onSelectRetention(days) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (days == RetentionPreferences.KEEP_FOREVER) "Keep forever" else "$days days")
                    }
                }
                HorizontalDivider()
                TextButton(onClick = onOpenListenerSettings) {
                    Text("Notification Access Settings")
                }
                TextButton(
                    onClick = onClearAll,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All Saved Notifications")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

private fun loadAppIconBitmap(context: Context, packageName: String) = runCatching {
    context.packageManager.getApplicationIcon(packageName).toBitmap(64, 64).asImageBitmap()
}.getOrNull()

private fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}
