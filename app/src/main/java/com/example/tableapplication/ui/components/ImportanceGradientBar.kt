package com.example.tableapplication.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.tableapplication.ui.util.importanceToColor

@Composable
fun ImportanceGradientBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val clamped = value.coerceIn(0f, 1f)
    val gradient = Brush.horizontalGradient(
        colors = listOf(
            importanceToColor(0f),
            importanceToColor(0.5f),
            importanceToColor(1f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(30.dp)
            .background(Color.Transparent, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onValueChange((offset.x / widthPx).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    onValueChange((change.position.x / widthPx).coerceIn(0f, 1f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            widthPx = size.width
            drawRoundRect(brush = gradient, cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
            drawCircle(
                color = Color.White,
                radius = 10.dp.toPx(),
                center = Offset(x = clamped * size.width, y = size.height / 2f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 11.dp.toPx(),
                center = Offset(x = clamped * size.width, y = size.height / 2f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }
    }
}
