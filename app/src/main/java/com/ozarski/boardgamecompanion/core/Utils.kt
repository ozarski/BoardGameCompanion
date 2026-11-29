package com.ozarski.boardgamecompanion.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Utils {

    fun formatDate(millis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
    }

    fun formatDateTime(millis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy mm:HH", Locale.ROOT)
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
    }

    fun bestTextColor(backgroundColor: Color): Color {
        val contrastWithPrimary =
            ColorUtils.calculateContrast(BaseColors.textPrimary.toArgb(), backgroundColor.toArgb())
        val contrastWithSecondary = ColorUtils.calculateContrast(
            BaseColors.textSecondary.toArgb(),
            backgroundColor.toArgb()
        )

        return if (contrastWithPrimary >= contrastWithSecondary) {
            BaseColors.textPrimary
        } else {
            BaseColors.textSecondary
        }
    }
}