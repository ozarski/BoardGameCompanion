package com.zi.carcassonecompanion.ui.shell.tabs

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.zi.carcassonecompanion.feature.gamelist.GameListScreen
import com.zi.carcassonecompanion.feature.playerlist.PlayerListScreen
import com.zi.carcassonecompanion.feature.typeslist.TypesListScreen
import com.zi.carcassonecompanion.ui.base.BackgroundOrientation
import com.zi.carcassonecompanion.ui.base.BaseBackground
import com.zi.carcassonecompanion.ui.base.BaseFAB
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TabsScreen(navController: NavController) {

    val viewModel: TabsViewModel = hiltViewModel()
    val state = viewModel.state.collectAsState().value

    Box {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BaseBackground(
                modifier = Modifier.fillMaxSize(),
                orientation = BackgroundOrientation.Horizontal
            ) {
                Crossfade(
                    targetState = state.selectedTab,
                    animationSpec = tween(Dimens.ANIMATION_DURATION_SHORT)
                ) { tab ->
                    when (tab) {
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
            modifier = Modifier.align(alignment = Alignment.BottomCenter),
        ) { tab ->
            viewModel.sendIntent(TabsContract.Intent.SelectTab(tab))
        }
    }
}

