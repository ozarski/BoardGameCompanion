package com.ozarski.boardgamecompanion.core

import androidx.compose.ui.graphics.Color
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import org.junit.Assert.assertEquals
import org.junit.Test

class ColorInteropTest {

    @Test
    fun `toComposeColor parses an argb hex string`() {
        assertEquals(Color(0xFF112233), "#FF112233".toComposeColor())
        assertEquals(Color(0x80112233), "#80112233".toComposeColor())
    }

    @Test
    fun `toComposeColor parses rgb and shorthand hex strings`() {
        assertEquals(Color(0xFF112233), "#112233".toComposeColor())
        assertEquals(Color(0xFFFF1122), "#F12".toComposeColor())
        assertEquals(Color(0x88FF1122), "#8F12".toComposeColor())
    }

    @Test
    fun `toComposeColor falls back to black for invalid input`() {
        assertEquals(Color.Black, "not-a-color".toComposeColor())
        assertEquals(Color.Black, "".toComposeColor())
        assertEquals(Color.Black, "#12345".toComposeColor())
        assertEquals(Color.Black, "#GGGGGG".toComposeColor())
    }

    @Test
    fun `bestTextColor picks primary text on a light background`() {
        assertEquals(BaseColors.textPrimary, Utils.bestTextColor(Color.White))
    }

    @Test
    fun `bestTextColor picks secondary text on a dark background`() {
        assertEquals(BaseColors.textSecondary, Utils.bestTextColor(Color(0xFF202020)))
    }
}
