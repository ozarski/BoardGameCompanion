package com.zi.carcassonecompanion.ui.base

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import codes.side.color.Hsl
import codes.side.color.Okhsl
import codes.side.colorpicker.material3.ChannelSlider
import codes.side.colorpicker.material3.HslColorPicker
import codes.side.colorpicker.state.rememberSaveableColorPickerState
import com.zi.carcassonecompanion.core.hueDegrees
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.PlayerColorPalette
import com.zi.carcassonecompanion.ui.theme.Transparency

enum class PickerMode {
    Palette,
    Plane
}

@Composable
fun ColorPicker(onColorSelect: (Color) -> Unit) {
    val colors = PlayerColorPalette.colors.sortedBy { color ->
        val hue = color.hueDegrees()
        if (hue < 0f) Float.MAX_VALUE else hue
    }
    val scrollableState = rememberLazyGridState()
    var selectedColor by remember { mutableStateOf(PlayerColorPalette.colors.first()) }
    val state = rememberSaveableColorPickerState(Okhsl(250.0, 0.8, 0.6))
    var mode by remember { mutableStateOf(PickerMode.Palette) }
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Row(
                modifier = Modifier.background(
                    color = BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_30),
                    RoundedCornerShape(Dimens.cornerRadiusMax)
                )
            ) {
                AnimatedContent(
                    targetState = mode
                ) {
                    Icon(
                        rememberVectorPainter(Icons.Default.GridView),
                        "palette picker option",
                        modifier = Modifier
                            .padding(Dimens.paddingSmall)
                            .size(Dimens.iconSizeLarge)
                            .background(
                                if (it == PickerMode.Palette) BaseColors.secondaryDark else Color.Transparent,
                                shape = CircleShape
                            )
                            .padding(Dimens.paddingMedium)
                            .clip(CircleShape)
                            .clickable {
                                mode = PickerMode.Palette
                            },
                        tint = if (it == PickerMode.Palette) BaseColors.textSecondary else BaseColors.textPrimary
                    )
                }
                AnimatedContent(
                    targetState = mode
                ) {
                    Icon(
                        rememberVectorPainter(Icons.Default.Colorize),
                        "plane picker option",
                        modifier = Modifier
                            .padding(Dimens.paddingSmall)
                            .size(Dimens.iconSizeLarge)
                            .background(
                                if (it == PickerMode.Plane) BaseColors.secondaryDark else Color.Transparent,
                                shape = CircleShape
                            )
                            .padding(Dimens.paddingMedium)
                            .clip(CircleShape)
                            .clickable {
                                mode = PickerMode.Plane
                            },
                        tint = if (it == PickerMode.Plane) BaseColors.textSecondary else BaseColors.textPrimary
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
        AnimatedContent(targetState = mode) {
            if (it == PickerMode.Palette) {
                Column {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(Dimens.COLOR_PICKER_GRID_SIZE),
                        modifier = Modifier
                            .heightIn(max = Dimens.colorGridMaxHeight)
                            .drawFadingEdgesRounded(
                                scrollableState,
                                edgeHeight = Dimens.colorPickerFadeGradient,
                                cornerRadius = Dimens.cornerRadiusZero,
                                gradientSourceColor = BaseColors.onSecondary
                            ),
                        state = scrollableState
                    ) {
                        items(colors.size) { index ->
                            val color = colors[index]
                            Box(
                                modifier = Modifier
                                    .padding(Dimens.paddingSmall)
                                    .background(
                                        color = color,
                                        shape = RoundedCornerShape(Dimens.cornerRadiusMedium)
                                    )
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(Dimens.cornerRadiusMedium))
                                    .clickable {
                                        selectedColor = color
                                        onColorSelect(color)
                                    }
                                    .border(
                                        width = Dimens.strokeWidthMedium,
                                        color = if (selectedColor == color) BaseColors.secondaryDark else Color.Transparent,
                                        shape = RoundedCornerShape(Dimens.cornerRadiusMedium)
                                    )
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = Dimens.paddingSmall)
                ) {
                    HslColorPicker(
                        state,
                        channelSlider = { part ->
                            if (part.channel === Hsl.H) {
                                ChannelSlider(part.state, part.channel)
                            } else {
                                // For Saturation and Lightness, render an empty composable
                                Spacer(Modifier.height(0.dp))
                            }
                        },
                        alphaSlider = null,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.pickedColorIndicatorHeight)
                            .background(
                                color = state.color,
                                shape = RoundedCornerShape(Dimens.cornerRadiusMedium)
                            )
                            .border(
                                Dimens.strokeWidthSmall,
                                color = BaseColors.secondary,
                                shape = RoundedCornerShape(Dimens.cornerRadiusMedium)
                            )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
        BaseButton(
            "Confirm",
            buttonColor = BaseColors.secondary,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (mode == PickerMode.Palette) {
                onColorSelect(selectedColor)
            } else {
                onColorSelect(state.color)
            }
        }
    }
}

@Preview
@Composable
fun ColorPickerPreview() {
    BaseBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.paddingLarge)
        ) {
            BasePopupContainer({}) {
                ColorPicker {}
            }
        }
    }
}
