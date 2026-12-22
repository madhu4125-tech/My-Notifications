package com.madhu.notificationvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CanvasBackground = Color(0xFFF7F8FA)
val CanvasSurface = Color(0xFFFFFFFF)
val CanvasInk = Color(0xFF1E293B)
val CanvasMutedInk = Color(0xFF64748B)
val CanvasAccent = Color(0xFF2C6E75)
val CanvasAccentSoft = Color(0xFFE6F1F2)
val CanvasSand = Color(0xFFB47B44)
val CanvasOutline = Color(0xFFE2E8F0)

private val CanvasColorScheme = lightColorScheme(
    primary = CanvasAccent,
    onPrimary = Color.White,
    primaryContainer = CanvasAccentSoft,
    onPrimaryContainer = CanvasInk,
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    tertiary = CanvasSand,
    background = CanvasBackground,
    onBackground = CanvasInk,
    surface = CanvasSurface,
    onSurface = CanvasInk,
    surfaceVariant = Color(0xFFEEF2F6),
    onSurfaceVariant = CanvasMutedInk,
    outlineVariant = CanvasOutline
)

@Composable
fun MyNotificationCanvasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CanvasColorScheme,
        content = content
    )
}
