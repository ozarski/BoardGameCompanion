package com.zi.carcassonecompanion.core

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
