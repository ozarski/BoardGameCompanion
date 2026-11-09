package com.zi.carcassonecompanion.ui.addgamescreen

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zi.carcassonecompanion.ui.base.BaseButton
import com.zi.carcassonecompanion.ui.base.BaseCheckbox
import com.zi.carcassonecompanion.ui.base.drawFadingEdgesRounded
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Transparency

@Composable
fun StackAdjustDialog(
    players: Set<PlayerScore>,
    pointType: String?,
    onDismiss: () -> Unit,
    onApply: (playerIndex: Int, delta: Int) -> Unit
) {
    val selectedIndex = remember { mutableIntStateOf(0) }
    val delta = remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_90),
        title = {
            Text(pointType?.let { "$pointType points" } ?: "Invalid point type")
        },
        titleContentColor = BaseColors.secondary,
        text = {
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
                        .heightIn(max = Dimens.playerListMaxHeight),
                    state = scrollState
                ) {
                    items(players.size) { index ->
                        val player = players.elementAt(index)
                        val isSelected = index == selectedIndex.intValue
                        BaseCheckbox(
                            checked = isSelected,
                            checkedIcon = rememberVectorPainter(Icons.Filled.Circle),
                            uncheckedIcon = rememberVectorPainter(Icons.Outlined.Circle),
                            label = player.name,
                            colorChecked = BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_90),
                            colorUnchecked = Color.Transparent,
                            contentColorUnchecked = BaseColors.secondary
                        ) {
                            selectedIndex.intValue = index
                        }
                    }
                }

                // Right column: delta control
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.width(80.dp)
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
        },
        confirmButton = {
            BaseButton(
                "Done",
                buttonColor = BaseColors.secondary
            ) {
                val d = delta.value.toIntOrNull() ?: 0
                if (d != 0) onApply(selectedIndex.intValue, d) else onDismiss()
            }
        },
        dismissButton = {
            BaseButton(
                "Cancel",
                buttonColor = BaseColors.secondary
            ) {
                onDismiss()
            }
        }
    )
}
