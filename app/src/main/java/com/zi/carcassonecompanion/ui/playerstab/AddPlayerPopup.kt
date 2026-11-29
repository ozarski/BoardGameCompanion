package com.zi.carcassonecompanion.ui.playerstab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.zi.carcassonecompanion.feature.playerlist.PlayerContract
import com.zi.carcassonecompanion.feature.playerlist.PlayerListViewModel
import com.zi.carcassonecompanion.ui.base.AddNameIconColorEntityComposable
import com.zi.carcassonecompanion.ui.base.BasePopupContainer
import com.zi.carcassonecompanion.ui.theme.Dimens


@Composable
fun AddPlayerPopup(onDismiss: () -> Unit) {
    val viewModel: PlayerListViewModel = hiltViewModel()
    BasePopupContainer(onDismiss) {
        Column(modifier = Modifier.padding(Dimens.paddingMedium)) {
            AddNameIconColorEntityComposable(
                "Add new player"
            ) { name, icon, color ->
                viewModel.sendIntent(PlayerContract.Intent.AddPlayer(name, icon.key, color))
            }
        }
    }
}

