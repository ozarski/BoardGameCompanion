package com.zi.carcassonecompanion.ui.typestab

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.zi.carcassonecompanion.feature.typeslist.TypeContract
import com.zi.carcassonecompanion.feature.typeslist.TypeViewModel
import com.zi.carcassonecompanion.ui.base.BaseButton
import com.zi.carcassonecompanion.ui.base.BaseCard
import com.zi.carcassonecompanion.ui.base.BaseInputField
import com.zi.carcassonecompanion.ui.base.BasePopupContainer
import com.zi.carcassonecompanion.ui.base.ColorPicker
import com.zi.carcassonecompanion.ui.base.IconPicker
import com.zi.carcassonecompanion.ui.icons.CuratedIcons
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.PlayerColorPalette
import com.zi.carcassonecompanion.ui.theme.Transparency
import com.zi.carcassonecompanion.ui.theme.Typography

enum class AddingType {
    GameType,
    PointType
}

enum class TypePickerMode {
    None,
    ColorPick,
    IconPick
}

@Composable
fun AddTypePopup(onDismiss: () -> Unit) {
    val viewModel: TypeViewModel = hiltViewModel()
    var addingType by remember { mutableStateOf<AddingType?>(null) }

    BasePopupContainer(
        onDismiss
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(Dimens.paddingLarge)
                .fillMaxWidth()
        ) {
            when (addingType) {
                AddingType.GameType -> {
                    AddGameType(viewModel, onDismiss)
                }

                AddingType.PointType -> {
                    AddPointType(viewModel)
                }

                null -> {
                    Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                        BaseCard(
                            onClick = {
                                addingType = AddingType.GameType
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    "Game Type",
                                    style = Typography.titleMedium,
                                    color = BaseColors.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
                        BaseCard(
                            onClick = {
                                addingType = AddingType.PointType
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    "Point Type",
                                    style = Typography.titleMedium,
                                    color = BaseColors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddGameType(viewModel: TypeViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    Text(
        "Add new game type",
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
        name = it.text
    }
    Spacer(modifier = Modifier.size(Dimens.paddingLarge))
    BaseButton(
        modifier = Modifier.fillMaxWidth(),
        label = "Add"
    ) {
        viewModel.sendIntent(TypeContract.Intent.AddGameType(name))
        viewModel.sendIntent(TypeContract.Intent.ToggleGameTypeDropdown(false))
        onDismiss()
    }
}

@Composable
fun AddPointType(viewModel: TypeViewModel) {
    var name by remember { mutableStateOf("") }
    val gameName = viewModel.state.collectAsState().value.selectedGameType?.name ?: "game"
    var icon by remember { mutableStateOf(CuratedIcons.icons.first()) }
    var color by remember { mutableStateOf(PlayerColorPalette.colors.first()) }
    var pickerMode by remember { mutableStateOf(TypePickerMode.None) }

    when (pickerMode) {
        TypePickerMode.None -> {
            Text(
                "Add point type to $gameName",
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
                name = it.text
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
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Icon(
                    painter = painterResource(icon.drawableRes),
                    "type icon",
                    tint = color,
                    modifier = Modifier
                        .size(Dimens.pointTypeAddIconSize)
                        .clickable {
                            pickerMode = TypePickerMode.IconPick
                        }
                )
                Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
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
                label = "Add"
            ) {
                viewModel.sendIntent(TypeContract.Intent.AddPointType(name, color, icon.key))
                name = ""
                icon = CuratedIcons.icons.first()
            }
        }

        TypePickerMode.ColorPick -> {
            Column {
                var pickerColor by remember { mutableStateOf(PlayerColorPalette.colors.first()) }
                ColorPicker {
                    pickerColor = it
                }
                Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
                BaseButton("Done", modifier = Modifier.fillMaxWidth()) {
                    color = pickerColor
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