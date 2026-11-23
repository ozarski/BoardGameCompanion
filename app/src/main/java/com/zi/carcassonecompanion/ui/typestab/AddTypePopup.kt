package com.zi.carcassonecompanion.ui.typestab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.zi.carcassonecompanion.feature.typeslist.TypeContract
import com.zi.carcassonecompanion.feature.typeslist.TypeViewModel
import com.zi.carcassonecompanion.ui.base.BaseButton
import com.zi.carcassonecompanion.ui.base.BaseInputField
import com.zi.carcassonecompanion.ui.base.BasePopupContainer
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Typography

enum class AddingType {
    GameType,
    PointType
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
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
                    BaseButton(
                        "Add Game Type"
                    ) {
                        addingType = AddingType.GameType
                    }
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
                    BaseButton(
                        "Add Point Type"
                    ) {
                        addingType = AddingType.PointType
                    }
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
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
    BaseButton(
        modifier = Modifier.fillMaxWidth(),
        label = "Add"
    ) {
        viewModel.sendIntent(TypeContract.Intent.AddPointType(name))
        name = ""
    }
}