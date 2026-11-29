package com.ozarski.boardgamecompanion.ui.playerstab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ozarski.boardgamecompanion.feature.playerlist.PlayerContract
import com.ozarski.boardgamecompanion.feature.playerlist.PlayerListViewModel
import com.ozarski.boardgamecompanion.ui.base.AddNameIconColorEntityComposable
import com.ozarski.boardgamecompanion.ui.base.BasePopupContainer
import com.ozarski.boardgamecompanion.ui.theme.Dimens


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

