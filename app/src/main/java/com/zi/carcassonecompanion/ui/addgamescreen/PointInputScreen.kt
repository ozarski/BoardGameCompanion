package com.zi.carcassonecompanion.ui.addgamescreen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zi.carcassonecompanion.domain.models.PlayerScoreEntry
import com.zi.carcassonecompanion.feature.addgame.AddGameContract
import com.zi.carcassonecompanion.feature.addgame.AddGameViewModel
import com.zi.carcassonecompanion.ui.theme.Dimens

@Composable
fun PointInputScreen(viewModel: AddGameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val playersWithScores = state.pickedPlayers.map { player ->
            PlayerScore(
                player.id,
                player.name,
                player.color,
                state.playersWithPoints.filter { it.playerId == player.id }.sumOf { it.score }
            )
        }
        val tappedPlayers = remember { mutableStateSetOf<PlayerScore>() }
        val pulseRequest = remember { mutableStateOf<Pair<String, Long>?>(null) }


        Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
        ScoreBoard(
            players = playersWithScores,
            onStackTap = { group ->
                tappedPlayers.addAll(group)
            },
            pulseRequest = pulseRequest.value,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        if (tappedPlayers.isNotEmpty()) {
            StackAdjustDialog(
                players = tappedPlayers,
                onDismiss = { tappedPlayers.clear() },
                onApply = { playerIndex, delta ->
                    val player = tappedPlayers.elementAt(playerIndex)
                    val idx = playersWithScores.indexOfFirst { it.name == player.name }
                    if (idx >= 0) {
                        state.selectedPointType?.let { pointType ->
                            viewModel.sendIntent(
                                AddGameContract.Intent.AddPoints(
                                    PlayerScoreEntry(
                                        player.id,
                                        pointType.id,
                                        delta
                                    )
                                )
                            )
                        }
                    }
                    tappedPlayers.clear()
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium, vertical = Dimens.paddingMedium),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            PointTypeDropdown(viewModel, state)
        }
    }
}

@Composable
fun PointTypeDropdown(viewModel: AddGameViewModel, state: AddGameContract.State) {
    Box(
        contentAlignment = Alignment.TopCenter
    ) {
        var dropdownVisible by remember { mutableStateOf(false) }
        val transition = updateTransition(targetState = dropdownVisible, label = "typesDropdown")
        //temporary state snapshot to ensure smooth animation of collapsing dropdown
        var openedWith by remember { mutableStateOf<AddGameContract.State?>(null) }
        val duration = Dimens.ANIMATION_DURATION_MEDIUM
        val fadeSpec: FiniteAnimationSpec<Float> = tween(duration)
        val sizeSpec: FiniteAnimationSpec<IntSize> = tween(duration)

        transition.AnimatedContent(
            transitionSpec = {
                (fadeIn(fadeSpec) +
                        expandVertically(expandFrom = Alignment.Top, animationSpec = sizeSpec))
                    .togetherWith(
                        fadeOut(fadeSpec) +
                                shrinkVertically(
                                    shrinkTowards = Alignment.Top,
                                    animationSpec = sizeSpec
                                )
                    )
                    .using(SizeTransform(clip = true) { _, _ -> sizeSpec })
            }
        ) {
            if (it) {
                val dropdownState = openedWith ?: state
                PointTypeDropdownExpanded(
                    dropdownState.selectedPointType,
                    dropdownState.availablePointTypes
                ) { type ->
                    viewModel.sendIntent(AddGameContract.Intent.SelectPointType(type))
                    dropdownVisible = false
                }
            } else {
                PointTypeDropdownCollapsed(state.selectedPointType?.name ?: "-") {
                    openedWith = state
                    dropdownVisible = true
                }
            }
        }
    }
}