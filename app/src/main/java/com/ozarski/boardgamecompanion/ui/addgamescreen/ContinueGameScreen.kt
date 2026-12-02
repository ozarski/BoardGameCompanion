package com.ozarski.boardgamecompanion.ui.addgamescreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract
import com.ozarski.boardgamecompanion.feature.addgame.AddGameViewModel
import com.ozarski.boardgamecompanion.ui.base.BaseButton
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun ContinueGameScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val viewModel: AddGameViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val players = state.playersWithPoints.distinctBy { it.playerId }.map { playerScoreEntry ->
            state.players.firstOrNull {
                it.id == playerScoreEntry.playerId
            }?.name ?: ""
        }.joinToString(", ")
        if (state.isLoading) {
            CircularProgressIndicator(
                color = BaseColors.textSecondary
            )
        } else {
            Text(
                "Found game with $players",
                style = Typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = BaseColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            BaseButton(
                "Continue game",
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            }
            Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
            BaseButton(
                "Start new game",
                modifier = Modifier.fillMaxWidth()
            ) {

                viewModel.sendIntent(AddGameContract.Intent.ClearTemporaryGame)
            }
        }
    }
}