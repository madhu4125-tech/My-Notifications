package com.madhu.notificationvault.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.madhu.notificationvault.ui.theme.CanvasAccent
import com.madhu.notificationvault.ui.theme.CanvasAccentSoft
import com.madhu.notificationvault.ui.theme.CanvasInk
import com.madhu.notificationvault.ui.theme.CanvasSand

@Composable
fun NotificationCanvasMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawRoundRect(
            color = CanvasAccentSoft,
            topLeft = Offset(w * 0.14f, h * 0.08f),
            size = Size(w * 0.72f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )

        drawRoundRect(
            color = CanvasAccent,
            topLeft = Offset(w * 0.08f, h * 0.18f),
            size = Size(w * 0.78f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
        )

        val bellPath = Path().apply {
            moveTo(w * 0.30f, h * 0.66f)
            lineTo(w * 0.64f, h * 0.66f)
            cubicTo(
                w * 0.60f, h * 0.60f,
                w * 0.60f, h * 0.42f,
                w * 0.47f, h * 0.40f
            )
            cubicTo(
                w * 0.34f, h * 0.42f,
                w * 0.34f, h * 0.60f,
                w * 0.30f, h * 0.66f
            )
            close()
        }
        drawPath(
            path = bellPath,
            color = Color.White,
            style = Stroke(
                width = w * 0.06f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawCircle(
            color = Color.White,
            radius = w * 0.045f,
            center = Offset(w * 0.47f, h * 0.74f)
        )

        drawCircle(
            color = CanvasSand,
            radius = w * 0.10f,
            center = Offset(w * 0.80f, h * 0.24f)
        )
        drawCircle(
            color = CanvasInk.copy(alpha = 0.08f),
            radius = w * 0.10f,
            center = Offset(w * 0.80f, h * 0.24f),
            style = Stroke(width = w * 0.02f)
        )
    }
}
