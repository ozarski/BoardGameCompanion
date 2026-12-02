package com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard

import android.graphics.Paint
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.ozarski.boardgamecompanion.core.Utils
import com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard.ScoreboardGeometry.buildSnakePath
import com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard.ScoreboardGeometry.pointAtDistance
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import kotlin.math.min
import kotlin.math.sqrt

object PathConstants {
    const val START_PADDING = 3
    const val END_PADDING = 5
    const val INITIAL_MAX = 25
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
                        buildSnakePath(
                            size.width.toFloat(),
                            size.height.toFloat(),
                            rows,
                            cols
                        )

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
                        val pointInfo = pointAtDistance(
                            path.elements,
                            fraction * path.totalLength
                        )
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
                        color = BaseColors.secondary,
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
                        color = BaseColors.secondary,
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
                val align: Paint.Align

                if (anchor.isHorizontal) {
                    labelX = refX
                    labelY = topMarkerY - markerR - scoreTextSize.toPx() * 0.15f
                    align = Paint.Align.CENTER
                } else {
                    align = Paint.Align.LEFT
                    labelX = refX + markerR * 1.5f
                    labelY = topMarkerY + scoreTextSize.toPx() * 0.35f
                }

                drawContext.canvas.nativeCanvas.apply {
                    val paint = Paint().apply {
                        textSize = scoreTextSize.toPx()
                        color = BaseColors.textSecondary.toArgb()
                        textAlign = align
                        isFakeBoldText = true
                        setShadowLayer(3f, 0f, 0f, android.graphics.Color.TRANSPARENT)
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
                    val paint = Paint().apply {
                        textSize = markerR * 0.75f
                        color = Utils.bestTextColor(item.player.color).toArgb()
                        textAlign = Paint.Align.CENTER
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
            color = BaseColors.secondary,
            radius = markerR * 1.2f,
            center = endPoint
        )
        drawContext.canvas.nativeCanvas.apply {
            val paint = Paint().apply {
                textSize = markerR * 1.2f * 0.8f
                color = BaseColors.textPrimary.toArgb()
                textAlign = Paint.Align.CENTER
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
                color = BaseColors.secondary,
                radius = startR,
                center = startPoint
            )
            val startLabel = if (targetTrackMin > 0f) "${targetTrackMin.toInt()}" else "START"
            drawContext.canvas.nativeCanvas.apply {
                val paint = Paint().apply {
                    textSize = startR * 0.6f
                    color = BaseColors.textPrimary.toArgb()
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }
                drawText(startLabel, startPoint.x, startPoint.y + startR * 0.28f, paint)
            }
        }
    }
}
