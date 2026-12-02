package com.ozarski.boardgamecompanion.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.util.Locale

fun Color.toHexString(includeAlpha: Boolean = true): String {
    val argb = this.toArgb()
    return if (includeAlpha) {
        String.format(Locale.ROOT, "#%08X", argb) // Includes alpha (AARRGGBB)
    } else {
        String.format(Locale.ROOT, "#%06X", 0xFFFFFF and argb) // Excludes alpha (RRGGBB)
    }
}

fun String.toComposeColor(): Color {
    val hex = trim().removePrefix("#")
    if (hex.length != 3 && hex.length != 4 && hex.length != 6 && hex.length != 8) {
        return Color.Black
    }
    if (hex.any { it.digitToIntOrNull(16) == null }) {
        return Color.Black
    }

    val expanded = when (hex.length) {
        3 -> "FF" + hex.map { "$it$it" }.joinToString("")
        4 -> hex.map { "$it$it" }.joinToString("")
        6 -> "FF$hex"
        else -> hex
    }
    val argb = expanded.toLong(16).toInt()

    return Color(
        red = (argb shr 16) and 0xFF,
        green = (argb shr 8) and 0xFF,
        blue = argb and 0xFF,
        alpha = (argb ushr 24) and 0xFF,
    )
}

fun Color.hueDegrees(): Float {
    val r = red;
    val g = green;
    val b = blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    if (delta < 1e-6f) return -1f
    val h = when (max) {
        r -> 60f * (((g - b) / delta) % 6f)
        g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    return (h + 360f) % 360f
}
