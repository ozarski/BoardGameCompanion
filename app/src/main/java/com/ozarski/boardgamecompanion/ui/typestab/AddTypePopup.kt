package com.ozarski.boardgamecompanion.ui.typestab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.feature.typeslist.TypeContract
import com.ozarski.boardgamecompanion.feature.typeslist.TypeViewModel
import com.ozarski.boardgamecompanion.ui.base.AddNameEntityComposable
import com.ozarski.boardgamecompanion.ui.base.AddNameIconColorEntityComposable
import com.ozarski.boardgamecompanion.ui.base.BaseCard
import com.ozarski.boardgamecompanion.ui.base.BasePopupContainer
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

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
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                    AddNameEntityComposable(
                        "Add new game type"
                    ) { name ->
                        viewModel.sendIntent(TypeContract.Intent.AddGameType(name))
                        viewModel.sendIntent(TypeContract.Intent.ToggleGameTypeDropdown(false))
                        onDismiss()
                    }
                }

                AddingType.PointType -> {
                    AddNameIconColorEntityComposable(
                        label = "Add point type to ${state.selectedGameType?.name}"
                    ) { name, icon, color ->
                        viewModel.sendIntent(
                            (TypeContract.Intent.AddPointType(
                                name,
                                color,
                                icon.key
                            ))
                        )
                    }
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