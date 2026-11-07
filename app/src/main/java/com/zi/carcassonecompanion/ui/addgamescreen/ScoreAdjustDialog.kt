package com.zi.carcassonecompanion.ui.addgamescreen

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StackAdjustDialog(
    players: Set<PlayerScore>,
    onDismiss: () -> Unit,
    onApply: (playerIndex: Int, delta: Int) -> Unit
) {
    val selectedIndex = remember { mutableIntStateOf(0) }
    val delta = remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add points")
        },
        text = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Left column: player list
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    players.forEachIndexed { index, player ->
                        val isSelected = index == selectedIndex.intValue
                        val shape = RoundedCornerShape(6.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .then(
                                    if (isSelected) Modifier.border(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.primary,
                                        shape
                                    ) else Modifier
                                )
                                .clickable { selectedIndex.intValue = index }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = player.name,
                                color = player.color,
                                style = MaterialTheme.typography.titleMedium
                            )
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
                        val d = (delta.value.toIntOrNull() ?: 1) - 1
                        delta.value = d.toString()
                    }) {
                        Text("-", fontSize = 20.sp)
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
                        singleLine = true
                    )
                    IconButton(onClick = {
                        val d = (delta.value.toIntOrNull() ?: 0) + 1
                        delta.value = d.toString()
                    }) {
                        Text("+", fontSize = 20.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val d = delta.value.toIntOrNull() ?: 0
                if (d != 0) onApply(selectedIndex.intValue, d) else onDismiss()
            }) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
