package com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreboardGeometryTest {

    private fun twoByFourPath() = ScoreboardGeometry.buildSnakePath(
        width = 400f,
        height = 200f,
        rows = 2,
        cols = 4,
    )

    @Test
    fun `buildSnakePath creates the expected segments`() {
        val path = twoByFourPath()

        assertEquals(5, path.elements.size)

        val first = path.elements.first() as PathElement.Line
        assertEquals(50f, first.start.x, 0.001f)
        assertEquals(150f, first.start.y, 0.001f)
        assertEquals(300f, first.end.x, 0.001f)
        assertEquals(150f, first.end.y, 0.001f)

        val last = path.elements.last() as PathElement.Line
        assertEquals(300f, last.start.x, 0.001f)
        assertEquals(50f, last.start.y, 0.001f)
        assertEquals(50f, last.end.x, 0.001f)
        assertEquals(50f, last.end.y, 0.001f)

        val expectedArcLength = 50f * (PI / 2).toFloat()
        assertEquals(500f + 2 * expectedArcLength, path.totalLength, 0.05f)
    }

    @Test
    fun `pointAtDistance interpolates along a horizontal line`() {
        val point = ScoreboardGeometry.pointAtDistance(twoByFourPath().elements, 125f)

        assertEquals(175f, point.offset.x, 0.001f)
        assertEquals(150f, point.offset.y, 0.001f)
        assertTrue(point.isHorizontal)
    }

    @Test
    fun `pointAtDistance interpolates around an arc`() {
        val path = twoByFourPath()
        val firstArc = path.elements[1] as PathElement.Arc

        val point = ScoreboardGeometry.pointAtDistance(
            path.elements,
            firstArc.length / 2f + (path.elements[0] as PathElement.Line).length,
        )

        assertEquals(300f + 50f * 0.707106f, point.offset.x, 0.01f)
        assertEquals(100f + 50f * 0.707106f, point.offset.y, 0.01f)
        assertFalse(point.isHorizontal)
    }

    @Test
    fun `pointAtDistance clamps distances past the end`() {
        val path = twoByFourPath()
        val last = path.elements.last() as PathElement.Line

        val point = ScoreboardGeometry.pointAtDistance(path.elements, path.totalLength + 1_000f)

        assertEquals(last.end.x, point.offset.x, 0.001f)
        assertEquals(last.end.y, point.offset.y, 0.001f)
    }

    @Test
    fun `zero length segments do not produce NaN offsets`() {
        val elements = listOf(
            PathElement.Line(Offset(0f, 0f), Offset(0f, 0f), length = 0f),
            PathElement.Line(Offset(0f, 0f), Offset(10f, 0f), length = 10f),
        )

        val start = ScoreboardGeometry.pointAtDistance(elements, 0f)
        val middle = ScoreboardGeometry.pointAtDistance(elements, 5f)

        assertFalse(start.offset.x.isNaN())
        assertFalse(start.offset.y.isNaN())
        assertEquals(0f, start.offset.x, 0.001f)
        assertEquals(5f, middle.offset.x, 0.001f)
        assertTrue(middle.isHorizontal)
    }

    @Test
    fun `an empty path returns the origin`() {
        val point = ScoreboardGeometry.pointAtDistance(emptyList(), 10f)

        assertEquals(Offset.Zero, point.offset)
        assertFalse(point.isHorizontal)
    }
}
