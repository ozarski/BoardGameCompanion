package com.ozarski.boardgamecompanion.ui.addgamescreen

import android.R.id.message
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract
import com.ozarski.boardgamecompanion.feature.addgame.AddGameViewModel
import com.ozarski.boardgamecompanion.ui.base.BaseBackground

@Composable
fun AddGameScreen(onDone: () -> Unit) {
    val viewModel: AddGameViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    BackHandler {
        viewModel.sendIntent(AddGameContract.Intent.PreviousPhase)
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddGameContract.Effect.NavigateToMain -> onDone()
                is AddGameContract.Effect.ShowError -> {
                    Toast.makeText(context, "$message", Toast.LENGTH_SHORT).show()
                }

                is AddGameContract.Effect.ShowSuccess -> {
                    Toast.makeText(context, "$message", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    BaseBackground {
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            }
        ) { phase ->
            when (phase) {
                AddGameContract.Phase.CONTINUE_GAME -> ContinueGameScreen()
                AddGameContract.Phase.ADDING_PLAYERS -> PlayerPickPhaseScreen(viewModel)
                AddGameContract.Phase.ADDING_POINTS -> PointInputScreen(viewModel)
                AddGameContract.Phase.FINAL_RESULTS -> FinalResultsScreen()
            }
        }
    }
}

