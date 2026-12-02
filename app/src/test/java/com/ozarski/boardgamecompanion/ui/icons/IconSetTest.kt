package com.ozarski.boardgamecompanion.ui.icons

import org.junit.Assert.assertEquals
import org.junit.Test

class IconSetTest {

    private val meeple = GameIcon(key = "game-icons/meeple", label = "Meeple", drawableRes = 1)
    private val star = GameIcon(key = "game-icons/star", label = "Star", drawableRes = 2)

    private val iconSet = object : IconSet(defaultKey = "game-icons/meeple") {
        override val icons: List<GameIcon> = listOf(meeple, star)
    }

    @Test
    fun `icon returns a known key`() {
        assertEquals(star, iconSet.icon("game-icons/star"))
    }

    @Test
    fun `unknown keys fall back to the default icon`() {
        assertEquals(meeple, iconSet.icon("game-icons/does-not-exist"))
    }

    @Test
    fun `null keys fall back to the default icon`() {
        assertEquals(meeple, iconSet.icon(null))
    }

    @Test
    fun `drawableRes resolves through the catalog`() {
        assertEquals(2, iconSet.drawableRes("game-icons/star"))
        assertEquals(1, iconSet.drawableRes("game-icons/does-not-exist"))
    }
}
