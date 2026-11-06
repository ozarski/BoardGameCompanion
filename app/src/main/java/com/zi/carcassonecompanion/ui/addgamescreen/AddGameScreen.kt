package com.zi.carcassonecompanion.ui.addgamescreen

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zi.carcassonecompanion.feature.addgame.AddGameContract
import com.zi.carcassonecompanion.feature.addgame.AddGameViewModel
import com.zi.carcassonecompanion.ui.base.BaseBackground

@Composable
fun AddGameScreen() {
    val viewModel: AddGameViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    BaseBackground {
        AnimatedContent(
            targetState = state.phase
        ) { phase ->
            when (phase) {
                AddGameContract.Phase.ADDING_PLAYERS -> PlayerPickPhaseScreen(viewModel)
                AddGameContract.Phase.ADDING_POINTS -> TODO("Adding points screen")
                AddGameContract.Phase.FINAL_RESULTS -> TODO("Final results screen")
            }
        }
    }
}

