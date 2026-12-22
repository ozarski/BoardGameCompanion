package com.ozarski.boardgamecompanion.ui.addgamescreen

import android.R.id.message
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract
import com.ozarski.boardgamecompanion.feature.addgame.AddGameViewModel
import com.ozarski.boardgamecompanion.ui.base.BaseBackground
import com.ozarski.boardgamecompanion.ui.theme.BaseColors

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
        if (state.isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = BaseColors.textSecondary
                )
            }
        } else {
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
}

