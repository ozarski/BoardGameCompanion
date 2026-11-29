package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp

fun Modifier.drawFadingEdgesRounded(
    scrollableState: ScrollableState,
    edgeHeight: Dp,
    cornerRadius: Dp,
    gradientSourceColor: Color = Color.Black
) = then(
    Modifier
        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()

            val topPx = edgeHeight.toPx()
            val bottomPx = edgeHeight.toPx()
            // Clamp so the arc never extends past the rect's edge height
            val topR = minOf(cornerRadius.toPx(), topPx)
            val bottomR = minOf(cornerRadius.toPx(), bottomPx)
            val w = size.width
            val h = size.height

            // ---- Top fade (rounded top-left & top-right) ----
            if (scrollableState.canScrollBackward && topPx >= 1f) {
                val path = Path().apply {
                    moveTo(0f, topPx)
                    lineTo(0f, topR)
                    arcTo(
                        rect = Rect(0f, 0f, topR * 2, topR * 2),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(w - topR, 0f)
                    arcTo(
                        rect = Rect(w - topR * 2, 0f, w, topR * 2),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false,
                    )
                    lineTo(w, topPx)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, gradientSourceColor),
                        startY = 0f,
                        endY = topPx,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }

            // ---- Bottom fade (rounded bottom-left & bottom-right) ----
            if (scrollableState.canScrollForward && bottomPx >= 1f) {
                val path = Path().apply {
                    moveTo(0f, h - bottomPx)
                    lineTo(0f, h - bottomR)
                    arcTo(
                        rect = Rect(0f, h - bottomR * 2, bottomR * 2, h),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false,
                    )
                    lineTo(w - bottomR, h)
                    arcTo(
                        rect = Rect(w - bottomR * 2, h - bottomR * 2, w, h),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false,
                    )
                    lineTo(w, h - bottomPx)
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(gradientSourceColor, Color.Transparent),
                        startY = h - bottomPx,
                        endY = h,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
        }
)

fun Modifier.squareByHeight(): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val size = placeable.height
    layout(size, size) {
        placeable.placeRelative(
            x = (size - placeable.width) / 2,
            y = (size - placeable.height) / 2
        )
    }
}