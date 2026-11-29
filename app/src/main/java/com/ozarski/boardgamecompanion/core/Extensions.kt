package com.ozarski.boardgamecompanion.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.toColorInt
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
    return try {
        val colorInt = this.toColorInt()
        Color(colorInt)
    } catch (e: IllegalArgumentException) {
        Color.Black
    }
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
