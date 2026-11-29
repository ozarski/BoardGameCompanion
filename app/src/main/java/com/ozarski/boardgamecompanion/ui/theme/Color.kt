package com.ozarski.boardgamecompanion.ui.theme

import androidx.compose.ui.graphics.Color

object BaseColors {
    val primary = Color(0xFFF6F4F4)
    val primaryDark = Color(0xFF7BAD41)
    val secondary = Color(0xFFE4E8D1)
    val onPrimary = Color(0xFFC3BEBD)
    val onSecondary = Color(0xFF818B59)
    val backgroundPrimary = Color(0xFFD6D3D1)
    val backgroundSecondary = Color(0xFF8D995E)
    val secondaryDark = Color(0xFF3B3D36)

    val backgroundGradientSecondary = Color(0xFF858D68)

    val textPrimary = Color.Black
    val textSecondary = Color(0xFFCECECE)

    val error = Color(0xFF984447)
    val success = Color(0xFF436852)
    val disabledButtonColor = Color(0xFF3D3D3D)
    val disabledButtonText = Color(0x4D7C985E)

    val firstPlaceGradient = Pair(
        Color(0xFFEFBF04),
        Color(0xFFECCA44)
    )
    val secondPlaceGradient = Pair(
        Color(0xFFC4C4C4),
        Color(0xFFD9D9D9)
    )
    val thirdPlaceGradient = Pair(
        Color(0xFFCE8946),
        Color(0xFFCC9152)
    )
}

object Transparency {
    const val TRANSPARENCY_0 = 0f
    const val TRANSPARENCY_10 = 0.1f
    const val TRANSPARENCY_30 = 0.3f
    const val TRANSPARENCY_50 = 0.5f
    const val TRANSPARENCY_70 = 0.7f
    const val TRANSPARENCY_90 = 0.9f
}


object PlayerColorPalette {
    val colors: List<Color> = listOf(
        // Red
        Color(0xFFFF8787), Color(0xFFFA5252), Color(0xFFE03131), Color(0xFFC92A2A),
        // Orange
        Color(0xFFFFA94D), Color(0xFFFD7E14), Color(0xFFE8590C), Color(0xFFD9480F),
        // Yellow
        Color(0xFFFFD43B), Color(0xFFFAB005), Color(0xFFF08C00), Color(0xFFE67700),
        // Lime
        Color(0xFFA9E34B), Color(0xFF82C91E), Color(0xFF66A80F), Color(0xFF5C940D),
        // Green
        Color(0xFF69DB7C), Color(0xFF40C057), Color(0xFF2F9E44), Color(0xFF2B8A3E),
        // Teal
        Color(0xFF38D9A9), Color(0xFF12B886), Color(0xFF099268), Color(0xFF087F5B),
        // Cyan
        Color(0xFF3BC9DB), Color(0xFF15AABF), Color(0xFF0C8599), Color(0xFF0B7285),
        // Blue
        Color(0xFF4DABF7), Color(0xFF228BE6), Color(0xFF1971C2), Color(0xFF1864AB),
        // Indigo
        Color(0xFF748FFC), Color(0xFF4C6EF5), Color(0xFF3B5BDB), Color(0xFF364FC7),
        // Violet
        Color(0xFF9775FA), Color(0xFF7950F2), Color(0xFF6741D9), Color(0xFF5F3DC4),
        // Grape
        Color(0xFFDA77F2), Color(0xFFBE4BDB), Color(0xFF9C36B5), Color(0xFF862E9C),
        // Pink
        Color(0xFFF783AC), Color(0xFFE64980), Color(0xFFC2255C), Color(0xFFA61E4D),
        // Neutrals
        Color(0xFFFFFFFF), Color(0xFF868E96), Color(0xFF495057), Color(0xFF000000)
    )
}
