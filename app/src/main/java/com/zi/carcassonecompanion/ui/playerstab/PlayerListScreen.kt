package com.zi.carcassonecompanion.ui.playerstab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zi.carcassonecompanion.domain.models.PlayerModel
import com.zi.carcassonecompanion.feature.playerlist.PlayerContract
import com.zi.carcassonecompanion.feature.playerlist.PlayerListViewModel
import com.zi.carcassonecompanion.ui.base.ConfirmationPopup
import com.zi.carcassonecompanion.ui.icons.AllIcons
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Typography
import com.zi.carcassonecompanion.ui.typestab.IconCard

@Composable
fun PlayerListScreen(viewModel: PlayerListViewModel = hiltViewModel()) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedPlayer by remember { mutableStateOf<PlayerModel?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        if (state.players.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "No players found. Add players type with \"+\"",
                    style = Typography.bodyLarge,
                    color = BaseColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = Dimens.tabbedListBottomSpacer)
        ) {
            items(state.players.size, key = { index -> state.players[index].id }) { index ->
                val player = state.players[index]
                Box(
                    modifier = Modifier
                        .padding(Dimens.paddingMedium)
                        .animateItem()
                ) {
                    IconCard(
                        player.name,
                        iconColor = player.color,
                        icon = painterResource(AllIcons.drawableRes(player.iconKey)),
                        onHold = {
                            selectedPlayer = player
                        }
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.size(Dimens.tabbedListBottomSpacer))
            }
        }
    }
    if (selectedPlayer != null) {
        ConfirmationPopup(
            label = "Delete player?",
            onAccept = {
                viewModel.sendIntent(
                    PlayerContract.Intent.DeletePlayer(
                        selectedPlayer ?: throw Exception("no player selected")
                    )
                )
                selectedPlayer = null
            },
            onDecline = {
                selectedPlayer = null
            }
        )
    }
}