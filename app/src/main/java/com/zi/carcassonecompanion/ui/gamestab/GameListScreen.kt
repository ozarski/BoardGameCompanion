package com.zi.carcassonecompanion.ui.gamestab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zi.carcassonecompanion.feature.gamelist.GameListViewModel
import com.zi.carcassonecompanion.ui.theme.Dimens

@Composable
fun GameListScreen(
    viewModel: GameListViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        LazyColumn {
            item {
                Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
            }
            items(state.games.size) { index ->
                val game = state.games[index]
                GameCard(game)
                Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            }
            item {
                Spacer(modifier = Modifier.size(Dimens.tabbedListBottomSpacer))
            }
        }
    }
}