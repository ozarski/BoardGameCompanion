package com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ozarski.boardgamecompanion.ui.base.BaseButton
import com.ozarski.boardgamecompanion.ui.base.BaseCheckbox
import com.ozarski.boardgamecompanion.ui.base.ColorPicker
import com.ozarski.boardgamecompanion.ui.base.drawFadingEdgesRounded
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Transparency

@Composable
fun StackAdjustDialog(
    players: Set<PlayerScore>,
    pointType: String?,
    onDismiss: () -> Unit,
    onColorChange: (Long, Color) -> Unit,
    onApply: (playerIndex: Int, delta: Int) -> Unit
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val delta = remember { mutableStateOf("1") }
    var adjustColor by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf(players.elementAt(selectedIndex).color) }
    val density = LocalDensity.current
    var listHeight by remember { mutableStateOf(0.dp) }

    AlertDialog(
        onDismissRequest = {
            adjustColor = false
        },
        containerColor = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_90),
        title = {
            Text(pointType?.let { "$pointType points" } ?: "Invalid point type")
        },
        titleContentColor = BaseColors.secondary,
        text = {
            if (adjustColor) {
                ColorPicker { color ->
                    selectedColor = color
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()

                ) {
                    // Left column: player list
                    val scrollState = rememberLazyListState()
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .drawFadingEdgesRounded(
                                scrollState,
                                edgeHeight = Dimens.scoreAdjustListFadeGradient,
                                cornerRadius = Dimens.cornerRadiusZero,
                                gradientSourceColor = BaseColors.secondaryDark
                            )
                            .weight(1f)
                            .heightIn(max = Dimens.playerListMaxHeight)
                            .onGloballyPositioned { cords ->
                                val h = with(density) { cords.size.height.toDp() }
                                if (h != listHeight) listHeight = h
                            },
                        state = scrollState
                    ) {
                        items(players.size) { index ->
                            val player = players.elementAt(index)
                            val isSelected = index == selectedIndex
                            BaseCheckbox(
                                checked = isSelected,
                                checkedIcon = rememberVectorPainter(Icons.Filled.Circle),
                                uncheckedIcon = rememberVectorPainter(Icons.Outlined.Circle),
                                label = player.name,
                                colorChecked = BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_90),
                                colorUnchecked = Color.Transparent,
                                contentColorUnchecked = BaseColors.secondary,
                                onLongClick = {
                                    selectedIndex = index
                                    adjustColor = true
                                }
                            ) {
                                selectedIndex = index
                            }
                        }
                    }

                    // Right column: delta control
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .width(80.dp)
                            .heightIn(min = listHeight)
                    ) {
                        IconButton(onClick = {
                            val d = (delta.value.toIntOrNull() ?: 1) + 1
                            delta.value = d.toString()
                        }) {
                            Icon(
                                rememberVectorPainter(Icons.Default.KeyboardArrowUp),
                                "Points increase",
                                tint = BaseColors.secondary
                            )
                        }
                        OutlinedTextField(
                            value = delta.value,
                            onValueChange = { value ->
                                val filtered = value.filter { it.isDigit() || it == '-' }
                                delta.value = if (filtered.startsWith("-")) {
                                    "-" + filtered.removePrefix("-").replace("-", "")
                                } else {
                                    filtered.replace("-", "")
                                }
                            },
                            modifier = Modifier.width(64.dp),
                            textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = BaseColors.secondary,
                                focusedBorderColor = BaseColors.secondary,
                                cursorColor = BaseColors.secondary,
                                focusedTextColor = BaseColors.secondary,
                                unfocusedTextColor = BaseColors.secondary
                            )
                        )
                        IconButton(onClick = {
                            val d = (delta.value.toIntOrNull() ?: 0) - 1
                            delta.value = d.toString()
                        }) {
                            Icon(
                                rememberVectorPainter(Icons.Default.KeyboardArrowDown),
                                "Points decrease",
                                tint = BaseColors.secondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacerSizeSmall)
            ) {
                BaseButton(
                    "Cancel",
                    buttonColor = BaseColors.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (adjustColor) {
                        adjustColor = false
                    } else {
                        onDismiss()
                    }
                }

                BaseButton(
                    "Done",
                    buttonColor = BaseColors.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (adjustColor) {
                        onColorChange(players.elementAt(selectedIndex).id, selectedColor)
                        adjustColor = false
                    } else {
                        val d = delta.value.toIntOrNull() ?: 0
                        if (d != 0) onApply(selectedIndex, d) else onDismiss()
                    }
                }
            }
        }
    )
}
