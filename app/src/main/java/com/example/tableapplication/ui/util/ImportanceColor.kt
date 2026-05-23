package com.example.tableapplication.ui.util

import androidx.compose.ui.graphics.Color

private val green = Color(0xFF2E7D32)
private val yellow = Color(0xFFF9A825)
private val red = Color(0xFFC62828)

fun importanceToColor(value: Float): Color {
    val normalized = value.coerceIn(0f, 1f)
    return if (normalized <= 0.5f) {
        lerpColor(green, yellow, normalized * 2f)
    } else {
        lerpColor(yellow, red, (normalized - 0.5f) * 2f)
    }
}

private fun lerpColor(start: Color, end: Color, progress: Float): Color {
    val p = progress.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * p,
        green = start.green + (end.green - start.green) * p,
        blue = start.blue + (end.blue - start.blue) * p,
        alpha = 1f
    )
}
