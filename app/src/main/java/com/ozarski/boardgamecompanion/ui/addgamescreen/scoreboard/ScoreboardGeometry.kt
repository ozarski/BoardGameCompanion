package com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class PointInfo(val offset: Offset, val isHorizontal: Boolean)

sealed class PathElement {
    abstract val length: Float

    data class Line(
        val start: Offset,
        val end: Offset,
        override val length: Float
    ) : PathElement()

    data class Arc(
        val center: Offset,
        val radius: Float,
        val startAngleDegrees: Float,
        val sweepAngleDegrees: Float,
        val start: Offset,
        val end: Offset,
        override val length: Float
    ) : PathElement()
}

data class PathInfo(
    val elements: List<PathElement>,
    val totalLength: Float
)


object ScoreboardGeometry {

    fun buildSnakePath(
        width: Float,
        height: Float,
        rows: Int,
        cols: Int
    ): PathInfo {
        val rowH = height / rows
        val colW = width / cols
        val arcR = min(rowH, colW) * 0.5f
        val elements = mutableListOf<PathElement>()

        for (row in 0 until rows) {
            val y = height - (row + 0.5f) * rowH
            val isEven = row % 2 == 0
            val x0 = colW * 0.5f
            val x1 = width - colW * 0.5f

            // Horizontal line
            val isLast = row == rows - 1
            val hStart: Offset
            val hEnd: Offset
            if (isEven) {
                hStart = if (row == 0) Offset(x0, y) else {
                    when (val prev = elements.last()) {
                        is PathElement.Line -> prev.end
                        is PathElement.Arc -> prev.end
                    }
                }
                hEnd = if (isLast) Offset(x1, y) else Offset(x1 - arcR, y)
            } else {
                val prev = elements.last()
                hStart = when (prev) {
                    is PathElement.Line -> prev.end
                    is PathElement.Arc -> prev.end
                }
                hEnd = if (isLast) Offset(x0, y) else Offset(x0 + arcR, y)
            }
            elements.add(PathElement.Line(hStart, hEnd, abs(hEnd.x - hStart.x)))

            // Arc at turn (except after last row)
            if (row < rows - 1) {
                val nextY = height - (row + 1 + 0.5f) * rowH
                val turnX = if (isEven) x1 else x0
                val arcLen = arcR * (Math.PI / 2).toFloat()

                if (isEven) {
                    // Right edge — arc from horizontal end up to vertical start
                    val arcCenter = Offset(turnX - arcR, y - arcR)
                    val arcEnd = Offset(turnX, y - arcR)
                    elements.add(PathElement.Arc(arcCenter, arcR, 90f, -90f, hEnd, arcEnd, arcLen))

                    // Vertical line
                    val vertEnd = Offset(turnX, nextY + arcR)
                    elements.add(PathElement.Line(arcEnd, vertEnd, abs(vertEnd.y - arcEnd.y)))

                    // Arc from vertical end to next horizontal start — same formula as left edge
                    val arc2Center = Offset(turnX - arcR, nextY + arcR)
                    val arc2End = Offset(turnX - arcR, nextY)
                    elements.add(
                        PathElement.Arc(
                            arc2Center,
                            arcR,
                            0f,
                            -90f,
                            vertEnd,
                            arc2End,
                            arcLen
                        )
                    )
                } else {
                    // Left edge — arc from horizontal end up to vertical start
                    val arcCenter = Offset(turnX + arcR, y - arcR)
                    val arcEnd = Offset(turnX, y - arcR)
                    elements.add(PathElement.Arc(arcCenter, arcR, 90f, 90f, hEnd, arcEnd, arcLen))

                    // Vertical line
                    val vertEnd = Offset(turnX, nextY + arcR)
                    elements.add(PathElement.Line(arcEnd, vertEnd, abs(vertEnd.y - arcEnd.y)))

                    // Arc from vertical end to next horizontal start — curves inward LEFT
                    val arc2Center = Offset(turnX + arcR, nextY + arcR)
                    val arc2End = Offset(turnX + arcR, nextY)
                    elements.add(
                        PathElement.Arc(
                            arc2Center,
                            arcR,
                            180f,
                            90f,
                            vertEnd,
                            arc2End,
                            arcLen
                        )
                    )
                }
            }
        }

        return PathInfo(elements, elements.sumOf { it.length.toDouble() }.toFloat())
    }


    // Converts the fraction of the score (distance) to actual position on the track
    fun pointAtDistance(elements: List<PathElement>, distance: Float): PointInfo {
        if (elements.isEmpty()) return PointInfo(Offset.Zero, false)

        var remaining = distance.coerceAtLeast(0f)
        for (el in elements) {
            // Zero-length segments can appear when the horizontal and vertical
            // sections of a turn meet. Skipping them avoids 0/0 and NaN offsets.
            if (el.length <= 0f) continue

            if (remaining <= el.length) {
                val fraction = (remaining / el.length).coerceIn(0f, 1f)
                when (el) {
                    is PathElement.Line -> {
                        return PointInfo(
                            Offset(
                                el.start.x + (el.end.x - el.start.x) * fraction,
                                el.start.y + (el.end.y - el.start.y) * fraction
                            ),
                            el.start.y == el.end.y
                        )
                    }

                    is PathElement.Arc -> {
                        val currentAngle = Math.toRadians(
                            (el.startAngleDegrees + el.sweepAngleDegrees * fraction).toDouble()
                        )
                        return PointInfo(
                            Offset(
                                el.center.x + el.radius * cos(currentAngle).toFloat(),
                                el.center.y + el.radius * sin(currentAngle).toFloat()
                            ),
                            false
                        )
                    }
                }
            }
            remaining -= el.length
        }
        return when (val last = elements.last()) {
            is PathElement.Line -> PointInfo(last.end, last.start.y == last.end.y)
            is PathElement.Arc -> PointInfo(last.end, false)
        }
    }
}