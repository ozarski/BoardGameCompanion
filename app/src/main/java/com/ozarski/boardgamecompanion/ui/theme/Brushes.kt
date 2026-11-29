package com.ozarski.boardgamecompanion.ui.theme

import androidx.compose.ui.graphics.Brush

object Brushes {
    val Primary = Brush.verticalGradient(
        listOf(
            BaseColors.onSecondary.copy(alpha = Transparency.TRANSPARENCY_30),
            BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_10),
        )
    )

    val Popup = Brush.verticalGradient(
        listOf(
            BaseColors.onSecondary.copy(alpha = Transparency.TRANSPARENCY_10),
            BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_10),
        )
    )

    val Button = Brush.radialGradient(
        listOf(
            BaseColors.onSecondary.copy(alpha = Transparency.TRANSPARENCY_10),
            BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_10),
        )
    )

    val BackgroundHorizontal =
        Brush.horizontalGradient(
            listOf(BaseColors.onSecondary, BaseColors.secondaryDark)
        )
    val BackgroundHorizontalReversed =
        Brush.horizontalGradient(
            listOf(BaseColors.secondaryDark, BaseColors.onSecondary)
        )

    val BackgroundVertical =
        Brush.verticalGradient(
            listOf(BaseColors.onSecondary, BaseColors.secondaryDark)
        )

    val CardBrush = Brush.horizontalGradient(
        listOf(
            BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_10),
            BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_10),
        )
    )

    val BorderBrush = Brush.horizontalGradient(
        listOf(
            BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_10),
            BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_10),
        )
    )
}