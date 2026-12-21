package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.ozarski.boardgamecompanion.ui.icons.AllIcons
import com.ozarski.boardgamecompanion.ui.icons.CuratedIcons
import com.ozarski.boardgamecompanion.ui.icons.GameIcon
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.PlayerColorPalette
import com.ozarski.boardgamecompanion.ui.theme.Transparency
import com.ozarski.boardgamecompanion.ui.theme.Typography
import com.ozarski.boardgamecompanion.ui.typestab.TypePickerMode

@Composable
fun AddNameEntityComposable(label: String, initName: String = "", onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf(initName) }
    Text(
        label,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = Typography.titleMedium,
        color = BaseColors.textSecondary
    )
    Spacer(modifier = Modifier.size(Dimens.paddingLarge))
    BaseInputField(
        value = name,
        hint = "name",
    ) {
        name = it
    }
    Spacer(modifier = Modifier.size(Dimens.paddingLarge))
    BaseButton(
        modifier = Modifier.fillMaxWidth(),
        label = "Add"
    ) {
        if (name.isNotBlank()) {
            onAdd(name)
        }
        name = ""
    }
}

@Composable
fun AddNameIconColorEntityComposable(
    label: String,
    initName: String = "",
    initIcon: GameIcon = CuratedIcons.icons.first(),
    initColor: Color = PlayerColorPalette.colors.first(),
    onAdd: (String, GameIcon, Color) -> Unit
) {
    var name by remember { mutableStateOf(initName) }
    var icon by remember { mutableStateOf(initIcon) }
    var color by remember { mutableStateOf(initColor) }
    var pickerMode by remember { mutableStateOf(TypePickerMode.None) }

    when (pickerMode) {
        TypePickerMode.None -> {
            Text(
                label,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = Typography.titleMedium,
                color = BaseColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.size(Dimens.paddingLarge))
            BaseInputField(
                value = name,
                hint = "name",
            ) {
                name = it
            }
            Spacer(modifier = Modifier.size(Dimens.paddingLarge))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        Dimens.strokeWidthSmall,
                        BaseColors.primary.copy(alpha = Transparency.TRANSPARENCY_30),
                        RoundedCornerShape(Dimens.cornerRadiusExtraLarge)
                    )
                    .padding(vertical = Dimens.paddingExtraLarge),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedIcon(
                    painter = painterResource(icon.drawableRes),
                    "type icon",
                    tint = color,
                    modifier = Modifier
                        .clickable {
                            pickerMode = TypePickerMode.IconPick
                        },
                    iconSize = Dimens.pointTypeAddIconSize
                )
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    "random icon/color",
                    modifier = Modifier
                        .size(Dimens.iconSizeMedium)
                        .clickable(indication = null, interactionSource = null) {
                            icon = AllIcons.icons.random()
                            color = PlayerColorPalette.colors.random()
                        },
                    tint = BaseColors.primary.copy(alpha = Transparency.TRANSPARENCY_30)
                )
                Box(
                    modifier = Modifier
                        .size(Dimens.pointTypeAddIconSize)
                        .background(
                            color,
                            RoundedCornerShape(Dimens.cornerRadiusLarge)
                        )
                        .clickable {
                            pickerMode = TypePickerMode.ColorPick
                        }
                )
            }
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            BaseButton(
                modifier = Modifier.fillMaxWidth(),
                label = "Save"
            ) {
                if (name.isNotBlank()) {
                    onAdd(name, icon, color)
                    name = ""
                    icon = CuratedIcons.icons.first()
                }
            }
        }

        TypePickerMode.ColorPick -> {
            Column {
                ColorPicker(initColor = color) {
                    color = it
                }
                Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
                BaseButton("Done", modifier = Modifier.fillMaxWidth()) {
                    pickerMode = TypePickerMode.None
                }
            }
        }

        TypePickerMode.IconPick -> IconPicker {
            icon = it
            pickerMode = TypePickerMode.None
        }
    }
}