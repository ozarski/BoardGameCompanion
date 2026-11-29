package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import kotlin.math.cos
import kotlin.math.sin

private const val OUTLINE_STEPS = 16

@Composable
fun OutlinedIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    outlineColor: Color = BaseColors.textPrimary,
    outlineWidth: Dp = Dimens.strokeWidthExtraSmall,
    iconSize: Dp = Dimens.iconSizeMedium,
) {
    val tintFilter = remember(tint) { ColorFilter.tint(tint) }
    val outlineFilter = remember(outlineColor) { ColorFilter.tint(outlineColor) }
    val outlinePx = with(LocalDensity.current) { outlineWidth.toPx() }

    Canvas(
        modifier = modifier
            .size(iconSize)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            }
    ) {
        drawOutline(painter, outlineFilter, outlinePx)
        with(painter) {
            draw(size, colorFilter = tintFilter)
        }
    }
}

private fun DrawScope.drawOutline(
    painter: Painter,
    colorFilter: ColorFilter,
    outlinePx: Float
) {
    val stepRadians = (2 * Math.PI / OUTLINE_STEPS).toFloat()
    repeat(OUTLINE_STEPS) { index ->
        val angle = stepRadians * index
        translate(cos(angle) * outlinePx, sin(angle) * outlinePx) {
            with(painter) {
                draw(size, colorFilter = colorFilter)
            }
        }
    }
}

@Preview
@Composable
private fun OutlinedIconPreview() {
    BaseBackground {
        OutlinedIcon(
            painter = rememberVectorPainter(Icons.Filled.Star),
            contentDescription = "Star",
            tint = BaseColors.primaryDark,
            outlineColor = BaseColors.secondaryDark,
            iconSize = Dimens.iconSizeExtraLarge,
        )
    }
}
