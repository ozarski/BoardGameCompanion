package com.zi.carcassonecompanion.ui.addgamescreen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object PathConstants {
    const val START_PADDING = 3
    const val END_PADDING = 5
    const val INITIAL_MAX = 50
    const val DEFAULT_ROWS = 5
    const val DEFAULT_COLUMNS = 4
    const val PULSE_ANIMATION_NORMAL = 1f
    const val PULSE_ANIMATION_EXPANDED = 1.35f
    const val MARKER_VS_SCREEN_SIZE_MULTIPLIER = 0.04f
    const val TEXT_VS_MARKER_SIZE_MULTIPLIER = 0.9f
    const val MARKER_DETECTION_RADIUS_MULTIPLIER = 4f
}

data class PlayerScore(
    val id: Long,
    val name: String,
    val color: Color,
    val score: Int,
)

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

private data class PathInfo(
    val elements: List<PathElement>,
    val totalLength: Float
)

private fun buildSnakePath(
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
                elements.add(PathElement.Arc(arc2Center, arcR, 0f, -90f, vertEnd, arc2End, arcLen))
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
                elements.add(PathElement.Arc(arc2Center, arcR, 180f, 90f, vertEnd, arc2End, arcLen))
            }
        }
    }

    return PathInfo(elements, elements.sumOf { it.length.toDouble() }.toFloat())
}

private data class PointInfo(val offset: Offset, val isHorizontal: Boolean)

// Converts the fraction of the score (distance) to actual position on the track
private fun pointAtDistance(elements: List<PathElement>, distance: Float): PointInfo {
    var remaining = distance
    for (el in elements) {
        when (el) {
            is PathElement.Line -> {
                if (remaining <= el.length) {
                    val t = remaining / el.length
                    return PointInfo(
                        Offset(
                            el.start.x + (el.end.x - el.start.x) * t,
                            el.start.y + (el.end.y - el.start.y) * t
                        ),
                        el.start.y == el.end.y
                    )
                }
                remaining -= el.length
            }

            is PathElement.Arc -> {
                if (remaining <= el.length) {
                    val angleFraction = remaining / el.length
                    val currentAngle = Math.toRadians(
                        (el.startAngleDegrees + el.sweepAngleDegrees * angleFraction).toDouble()
                    )
                    return PointInfo(
                        Offset(
                            el.center.x + el.radius * cos(currentAngle).toFloat(),
                            el.center.y + el.radius * sin(currentAngle).toFloat()
                        ),
                        false
                    )
                }
                remaining -= el.length
            }
        }
    }
    return when (val last = elements.last()) {
        is PathElement.Line -> PointInfo(last.end, last.start.y == last.end.y)
        is PathElement.Arc -> PointInfo(last.end, false)
    }
}

@Composable
fun ScoreBoard(
    players: List<PlayerScore>,
    modifier: Modifier = Modifier,
    onStackTap: (playersNearby: List<PlayerScore>) -> Unit = { _ -> },
    pulseRequest: Pair<String, Long>? = null,
    rows: Int = PathConstants.DEFAULT_ROWS,
    cols: Int = PathConstants.DEFAULT_COLUMNS
) {
    val stackOffset = 4.dp
    val trackStroke = 4.dp

    val animatedScores = remember(players.map { it.name }) {
        players.associate { it.name to Animatable(it.score.toFloat()) }
    }

    players.forEach { player ->
        LaunchedEffect(player.name, player.score) {
            animatedScores.getValue(player.name).animateTo(
                player.score.toFloat(),
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )
        }
    }

    val pulseScale = remember { Animatable(PathConstants.PULSE_ANIMATION_NORMAL) }
    LaunchedEffect(pulseRequest) {
        if (pulseRequest != null) {
            pulseScale.snapTo(PathConstants.PULSE_ANIMATION_NORMAL)
            pulseScale.animateTo(
                PathConstants.PULSE_ANIMATION_EXPANDED,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
            pulseScale.animateTo(PathConstants.PULSE_ANIMATION_NORMAL, tween(durationMillis = 250))
        }
    }

    val maxPlayerScoreVal = players.maxOfOrNull { it.score } ?: 0
    val minPlayerScoreVal = players.minOfOrNull { it.score } ?: 0
    val targetTrackMax =
        if (maxPlayerScoreVal >= PathConstants.INITIAL_MAX) (maxPlayerScoreVal + PathConstants.START_PADDING).toFloat() else PathConstants.INITIAL_MAX.toFloat()
    val targetTrackMin = maxOf(0, minPlayerScoreVal - PathConstants.END_PADDING).toFloat()
    val animatedTrackMax = remember { Animatable(targetTrackMax) }
    val animatedTrackMin = remember { Animatable(targetTrackMin) }
    LaunchedEffect(targetTrackMax) {
        animatedTrackMax.animateTo(
            targetTrackMax,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(targetTrackMin) {
        animatedTrackMin.animateTo(
            targetTrackMin,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
    }

    // Present a score as value between min and max scores visible on the track ([0, 1] clamped value)
    fun trackFraction(score: Float): Float {
        val range = (animatedTrackMax.value - animatedTrackMin.value).coerceAtLeast(1f)
        return ((score - animatedTrackMin.value) / range).coerceIn(0f, 1f)
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(players) {
                detectTapGestures { tap ->
                    val snapshot = players.toList()
                    // Rebuild the path geometry seen on screen
                    val path =
                        buildSnakePath(size.width.toFloat(), size.height.toFloat(), rows, cols)

                    // Reproduce track range
                    val tapMax = snapshot.maxOfOrNull { it.score } ?: 0
                    val tapMin = snapshot.minOfOrNull { it.score } ?: 0
                    val tapTrackMax =
                        if (tapMax >= PathConstants.INITIAL_MAX) tapMax + PathConstants.START_PADDING else PathConstants.INITIAL_MAX
                    val tapTrackMin = maxOf(0, tapMin - PathConstants.END_PADDING)
                    val tapRange = (tapTrackMax - tapTrackMin).coerceAtLeast(1)

                    // Reproduce marker radius
                    val markerR = min(
                        size.width,
                        size.height
                    ) * PathConstants.MARKER_VS_SCREEN_SIZE_MULTIPLIER

                    // Group players by score
                    val grouped = snapshot.groupBy { it.score }


                    val nearby = mutableListOf<PlayerScore>()
                    for ((score, group) in grouped) {
                        // Get the marker/stack position on the track
                        val fraction = ((score - tapTrackMin).toFloat() / tapRange).coerceIn(0f, 1f)
                        val pointInfo = pointAtDistance(path.elements, fraction * path.totalLength)
                        val clampedY = pointInfo.offset.y.coerceIn(markerR, size.height - markerR)
                        val stackCenter = Offset(pointInfo.offset.x, clampedY)

                        // Calculate distance from tap to stack center and add to nearby list if it's close enough
                        val dx = tap.x - stackCenter.x
                        val dy = tap.y - stackCenter.y
                        if (sqrt(dx * dx + dy * dy) <= markerR * PathConstants.MARKER_DETECTION_RADIUS_MULTIPLIER) {
                            nearby.addAll(group)
                        }
                    }
                    if (nearby.isNotEmpty()) {
                        onStackTap(nearby)
                        return@detectTapGestures
                    }
                }
            }
    ) {
        val path = buildSnakePath(size.width, size.height, rows, cols)
        val strokeW = trackStroke.toPx()

        for (el in path.elements) {
            when (el) {
                is PathElement.Line -> {
                    drawLine(
                        color = Color.Gray,
                        start = el.start,
                        end = el.end,
                        strokeWidth = strokeW
                    )
                }

                is PathElement.Arc -> {
                    val sweep = el.sweepAngleDegrees
                    val startAngle = el.startAngleDegrees
                    val rect = Rect(
                        left = el.center.x - el.radius,
                        top = el.center.y - el.radius,
                        right = el.center.x + el.radius,
                        bottom = el.center.y + el.radius
                    )
                    val path = Path().apply {
                        addArc(rect, startAngle, sweep)
                    }
                    drawPath(
                        path = path,
                        color = Color.Gray,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }
        }

        val markerR = min(size.width, size.height) * PathConstants.MARKER_VS_SCREEN_SIZE_MULTIPLIER
        val scoreTextSize = (markerR * PathConstants.TEXT_VS_MARKER_SIZE_MULTIPLIER).toSp()
        val offsetPx = stackOffset.toPx()

        data class Placed(
            val player: PlayerScore,
            val animatedScore: Float,
            val point: Offset,
            val clampedY: Float,
            val isHorizontal: Boolean
        )

        fun place(p: PlayerScore): Placed {
            val animated = animatedScores[p.name]?.value ?: p.score.toFloat()
            val pointInfo =
                pointAtDistance(path.elements, trackFraction(animated) * path.totalLength)
            val clampedY = pointInfo.offset.y.coerceIn(markerR, size.height - markerR)
            return Placed(p, animated, pointInfo.offset, clampedY, pointInfo.isHorizontal)
        }

        val placed = players.map(::place).sortedBy { it.animatedScore }

        val clusters = mutableListOf<MutableList<Placed>>()
        for (pl in placed) {
            val last = clusters.lastOrNull()
            if (last != null && pl.animatedScore - last.first().animatedScore < 1.0f) {
                last.add(pl)
            } else {
                clusters.add(mutableListOf(pl))
            }
        }

        for (cluster in clusters) {
            val anchor = cluster.first()
            val refX = cluster.maxByOrNull { it.point.x }!!.point.x
            val refY = cluster.maxByOrNull { it.clampedY }!!.clampedY
            val topMarkerY = refY - (cluster.size - 1) * offsetPx

            val realScore = cluster.maxOf { it.player.score }
            if (realScore > 0) {
                val labelX: Float
                val labelY: Float
                val align: android.graphics.Paint.Align

                if (anchor.isHorizontal) {
                    labelX = refX
                    labelY = topMarkerY - markerR - scoreTextSize.toPx() * 0.15f
                    align = android.graphics.Paint.Align.CENTER
                } else {
                    align = android.graphics.Paint.Align.LEFT
                    labelX = refX + markerR * 1.5f
                    labelY = topMarkerY + scoreTextSize.toPx() * 0.35f
                }

                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        textSize = scoreTextSize.toPx()
                        color = android.graphics.Color.WHITE
                        textAlign = align
                        isFakeBoldText = true
                        setShadowLayer(3f, 0f, 0f, android.graphics.Color.BLACK)
                    }
                    drawText("$realScore", labelX, labelY, paint)
                }
            }

            val pulsed =
                pulseRequest != null && cluster.any { it.player.name == pulseRequest.first }
            val markerRadius = markerR * if (pulsed) pulseScale.value else 1f
            for ((i, item) in cluster.withIndex()) {
                val markerCenter = Offset(
                    item.point.x + i * offsetPx,
                    item.clampedY - i * offsetPx
                )

                drawCircle(
                    color = item.player.color,
                    radius = markerRadius,
                    center = markerCenter
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.3f),
                    radius = markerRadius,
                    center = markerCenter,
                    style = Stroke(width = 1.dp.toPx())
                )

                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        textSize = markerR * 0.75f
                        color = android.graphics.Color.WHITE
                        textAlign = android.graphics.Paint.Align.CENTER
                        isFakeBoldText = true
                    }
                    drawText(
                        "${item.player.name.first()}",
                        markerCenter.x,
                        markerCenter.y + markerR * 0.28f,
                        paint
                    )
                }
            }
        }

        // End marker: top of the visible track range
        val endPoint = when (val last = path.elements.last()) {
            is PathElement.Line -> last.end
            is PathElement.Arc -> last.end
        }
        drawCircle(
            color = Color.Gray,
            radius = markerR * 1.2f,
            center = endPoint
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.3f),
            radius = markerR * 1.2f,
            center = endPoint,
            style = Stroke(width = 1.dp.toPx())
        )
        drawContext.canvas.nativeCanvas.apply {
            val paint = android.graphics.Paint().apply {
                textSize = markerR * 1.2f * 0.8f
                color = android.graphics.Color.WHITE
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
            }
            drawText(
                "${targetTrackMax.toInt()}",
                endPoint.x,
                endPoint.y + markerR * 1.2f * 0.28f,
                paint
            )
        }

        // Start marker: range minimum, or START when everyone moved past 0
        if (targetTrackMin > 0f || minPlayerScoreVal > 0) {
            val startPoint = when (val first = path.elements.first()) {
                is PathElement.Line -> first.start
                is PathElement.Arc -> first.start
            }
            val startR = markerR * 1.2f
            drawCircle(
                color = Color.Gray,
                radius = startR,
                center = startPoint
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.3f),
                radius = startR,
                center = startPoint,
                style = Stroke(width = 1.dp.toPx())
            )
            val startLabel = if (targetTrackMin > 0f) "${targetTrackMin.toInt()}" else "START"
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    textSize = startR * 0.6f
                    color = android.graphics.Color.WHITE
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                }
                drawText(startLabel, startPoint.x, startPoint.y + startR * 0.28f, paint)
            }
        }
    }
}
