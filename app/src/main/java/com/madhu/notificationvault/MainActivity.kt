package com.madhu.notificationvault

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationManagerCompat
import com.madhu.notificationvault.ui.VaultScreen
import com.madhu.notificationvault.ui.VaultViewModel
import com.madhu.notificationvault.ui.theme.MyNotificationCanvasTheme

class MainActivity : ComponentActivity() {

    private val viewModel: VaultViewModel by viewModels()
    private val listenerEnabled = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            MyNotificationCanvasTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    VaultScreen(
                        viewModel = viewModel,
                        isListenerEnabled = listenerEnabled.value
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        listenerEnabled.value = NotificationManagerCompat
            .getEnabledListenerPackages(this)
            .contains(packageName)
    }
}
