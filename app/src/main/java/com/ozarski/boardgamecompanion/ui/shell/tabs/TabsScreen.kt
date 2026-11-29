package com.ozarski.boardgamecompanion.ui.shell.tabs

import android.R.id.message
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.ui.base.BackgroundOrientation
import com.ozarski.boardgamecompanion.ui.base.BaseBackground
import com.ozarski.boardgamecompanion.ui.gamestab.GameListScreen
import com.ozarski.boardgamecompanion.ui.playerstab.AddPlayerPopup
import com.ozarski.boardgamecompanion.ui.playerstab.PlayerListScreen
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.typestab.AddTypePopup
import com.ozarski.boardgamecompanion.ui.typestab.TypesListScreen

@Composable
fun TabsScreen(onAddGame: () -> Unit) {

    val viewModel: TabsViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var addTypePopup by remember { mutableStateOf(false) }
    var addPlayerPopup by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TabsContract.Effect.NavigateToAddGameScreen -> onAddGame()
                is TabsContract.Effect.ShowError -> Toast.makeText(
                    context,
                    "$message",
                    Toast.LENGTH_SHORT
                ).show()

                is TabsContract.Effect.ShowSuccess -> Toast.makeText(
                    context,
                    "$message",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Box {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BaseBackground(
                modifier = Modifier.fillMaxSize(), orientation = BackgroundOrientation.Horizontal
            ) {
                AnimatedContent(
                    targetState = state.selectedTab, transitionSpec = {
                        if (targetState > initialState) {
                            slideInHorizontally(animationSpec = tween(durationMillis = Dimens.ANIMATION_DURATION_SHORT)) { height -> height } + fadeIn() togetherWith
                                    slideOutHorizontally(animationSpec = tween(durationMillis = Dimens.ANIMATION_DURATION_SHORT)) { height -> -height } + fadeOut()
                        } else {
                            slideInHorizontally(animationSpec = tween(durationMillis = Dimens.ANIMATION_DURATION_SHORT)) { height -> -height } + fadeIn() togetherWith
                                    slideOutHorizontally(animationSpec = tween(durationMillis = Dimens.ANIMATION_DURATION_SHORT)) { height -> height } + fadeOut()
                        }
                    }
                ) {
                    when (it) {
                        TabsContract.Tabs.Games -> {
                            GameListScreen()
                        }

                        TabsContract.Tabs.Players -> {
                            PlayerListScreen()
                        }

                        TabsContract.Tabs.Types -> {
                            TypesListScreen()
                        }
                    }
                }
            }
        }
        TabsBar(
            viewModel,
            modifier = Modifier.align(alignment = Alignment.BottomCenter),
            onTypeAdd = {
                addTypePopup = true
            },
            onPlayerAdd = {
                addPlayerPopup = true
            },
        ) { tab ->
            viewModel.sendIntent(TabsContract.Intent.SelectTab(tab))
        }
    }
    if (addTypePopup) {
        AddTypePopup {
            addTypePopup = false
        }
    }
    if (addPlayerPopup) {
        AddPlayerPopup {
            addPlayerPopup = false
        }
    }
}
