package com.ozarski.boardgamecompanion.ui.gamestab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import com.ozarski.boardgamecompanion.domain.models.GameModel
import com.ozarski.boardgamecompanion.feature.gamelist.GameListContract
import com.ozarski.boardgamecompanion.feature.gamelist.GameListViewModel
import com.ozarski.boardgamecompanion.ui.base.ConfirmationPopup
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun GameListScreen(
    viewModel: GameListViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedGame by remember { mutableStateOf<GameModel?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        if (state.games.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "No games found. Add game with \"+\"",
                    style = Typography.bodyLarge,
                    color = BaseColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        LazyColumn {
            item {
                Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
            }
            items(state.games.size, key = { index -> state.games[index].id }) { index ->
                val game = state.games[index]
                Box(modifier = Modifier.animateItem()) {
                    GameCard(game, onHold = { game ->
                        selectedGame = game
                    })
                }
                Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            }
            item {
                Spacer(modifier = Modifier.size(Dimens.tabbedListBottomSpacer))
            }
        }
    }

    if (selectedGame != null) {
        ConfirmationPopup(
            label = "Delete game?",
            onAccept = {
                viewModel.sendIntent(
                    GameListContract.Intent.DeleteGame(
                        selectedGame ?: throw Exception("no game selected")
                    )
                )
                selectedGame = null
            },
            onDecline = {
                selectedGame = null
            }
        )
    }
}