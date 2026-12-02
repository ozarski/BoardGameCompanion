package com.ozarski.boardgamecompanion.core

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object Utils {

    fun formatDate(millis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
    }

    fun formatDateTime(millis: Long): String {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT)
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
    }

    fun bestTextColor(backgroundColor: Color): Color {
        val contrastWithPrimary = contrastRatio(BaseColors.textPrimary, backgroundColor)
        val contrastWithSecondary = contrastRatio(BaseColors.textSecondary, backgroundColor)

        return if (contrastWithPrimary >= contrastWithSecondary) {
            BaseColors.textPrimary
        } else {
            BaseColors.textSecondary
        }
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val foregroundLuminance = relativeLuminance(foreground)
        val backgroundLuminance = relativeLuminance(background)
        return (max(foregroundLuminance, backgroundLuminance) + 0.05) /
            (min(foregroundLuminance, backgroundLuminance) + 0.05)
    }

    /**
     * WCAG 2.x relative luminance for an sRGB color.
     */
    private fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= 0.03928) {
                value / 12.92
            } else {
                ((value + 0.055) / 1.055).pow(2.4)
            }
        }

        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }
}
