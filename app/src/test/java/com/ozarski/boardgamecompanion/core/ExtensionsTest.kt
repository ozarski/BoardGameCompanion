package com.ozarski.boardgamecompanion.core

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ExtensionsTest {

    @Test
    fun `toHexString includes alpha by default`() {
        assertEquals("#FF112233", Color(0xFF112233).toHexString())
    }

    @Test
    fun `toHexString respects alpha`() {
        assertEquals("#80112233", Color(0x80112233).toHexString())
    }

    @Test
    fun `toHexString can omit alpha`() {
        assertEquals("#112233", Color(0xFF112233).toHexString(includeAlpha = false))
        assertEquals("#112233", Color(0x80112233).toHexString(includeAlpha = false))
    }

    @Test
    fun `hueDegrees returns primary hues`() {
        assertEquals(0f, Color(0xFFFF0000).hueDegrees(), 0.01f)
        assertEquals(120f, Color(0xFF00FF00).hueDegrees(), 0.01f)
        assertEquals(240f, Color(0xFF0000FF).hueDegrees(), 0.01f)
    }

    @Test
    fun `hueDegrees returns minus one for greys`() {
        assertEquals(-1f, Color(0xFF808080).hueDegrees(), 0.01f)
        assertEquals(-1f, Color.White.hueDegrees(), 0.01f)
        assertEquals(-1f, Color.Black.hueDegrees(), 0.01f)
    }
}
