package com.ozarski.boardgamecompanion.ui.playerstab

import android.widget.Toast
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.feature.playerlist.PlayerContract
import com.ozarski.boardgamecompanion.feature.playerlist.PlayerListViewModel
import com.ozarski.boardgamecompanion.ui.base.ConfirmationPopup
import com.ozarski.boardgamecompanion.ui.base.IconCard
import com.ozarski.boardgamecompanion.ui.icons.AllIcons
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun PlayerListScreen(viewModel: PlayerListViewModel = hiltViewModel()) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PlayerContract.Effect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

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
                            viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))
                            viewModel.sendIntent(PlayerContract.Intent.DeleteDialogState(true))
                        },
                        onClick = {
                            viewModel.sendIntent(PlayerContract.Intent.SelectPlayer(player))
                            viewModel.sendIntent(PlayerContract.Intent.EditDialogState(true))
                        }
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.size(Dimens.tabbedListBottomSpacer))
            }
        }
    }
    with(state.selectedPlayer) {
        if (this != null) {
            if (state.showDeleteDialog) {
                ConfirmationPopup(
                    label = "Delete player?",
                    onAccept = {
                        viewModel.sendIntent(
                            PlayerContract.Intent.DeletePlayer
                        )
                    },
                    onDecline = {
                        viewModel.sendIntent(PlayerContract.Intent.ClearSelection)
                    }
                )
            } else if (state.showEditDialog) {
                EditPlayerPopup(
                    this
                ) {
                    viewModel.sendIntent(PlayerContract.Intent.ClearSelection)
                }
            }
        }
    }
}
