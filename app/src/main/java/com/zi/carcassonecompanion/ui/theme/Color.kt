package com.zi.carcassonecompanion.ui.theme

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
        Color(0xFFC0392B), // Crimson
        Color(0xFFE76F51), // Coral
        Color(0xFFD97706), // Amber
        Color(0xFFF4A261), // Apricot
        Color(0xFFE9C46A), // Sand
        Color(0xFF8A9A5B), // Moss
        Color(0xFF6A994E), // Olive
        Color(0xFF2D6A4F), // Forest
        Color(0xFF2A9D8F), // Teal
        Color(0xFF3A86A8), // Ocean
        Color(0xFF457B9D), // Steel blue
        Color(0xFF1D3557), // Navy
        Color(0xFF5E548E), // Violet
        Color(0xFF9F86C0), // Lilac
        Color(0xFFB56576), // Rose
        Color(0xFF6D597A), // Plum
        Color(0xFF8D6E63), // Cocoa
        Color(0xFF4A4E69), // Slate
        Color(0xFF7F8C8D), // Stone
        Color(0xFFBC6C25) // Copper
    )
}