package com.ozarski.boardgamecompanion.ui.addgamescreen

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract
import com.ozarski.boardgamecompanion.feature.addgame.AddGameViewModel
import com.ozarski.boardgamecompanion.feature.typeslist.TypeContract
import com.ozarski.boardgamecompanion.feature.typeslist.TypeViewModel
import com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard.PlayerScore
import com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard.ScoreBoard
import com.ozarski.boardgamecompanion.ui.addgamescreen.scoreboard.StackAdjustDialog
import com.ozarski.boardgamecompanion.ui.base.AddNameIconColorEntityComposable
import com.ozarski.boardgamecompanion.ui.base.BaseButton
import com.ozarski.boardgamecompanion.ui.base.BasePopupContainer
import com.ozarski.boardgamecompanion.ui.base.ConfirmationPopup
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens

@Composable
fun PointInputScreen(viewModel: AddGameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var addPointTypePopup by remember { mutableStateOf(false) }
    var finishPopup by remember { mutableStateOf(false) }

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
                state.playerColors[player.id] ?: player.color,
                state.playersWithPoints.filter { it.playerId == player.id }.sumOf { it.score }
            )
        }
        val tappedPlayers = remember { mutableStateSetOf<PlayerScore>() }
        val pulseRequest = remember { mutableStateOf<Pair<String, Long>?>(null) }


        Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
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
        Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))

        if (tappedPlayers.isNotEmpty()) {
            StackAdjustDialog(
                players = tappedPlayers,
                pointType = state.selectedPointType?.name,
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
                },
                onColorChange = { id, color ->
                    viewModel.sendIntent(AddGameContract.Intent.ChangePlayerColor(id, color))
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
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            PointTypeDropdown(viewModel, state, Modifier.weight(1f))
            Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
            IconButton(
                onClick = {
                    addPointTypePopup = true
                },
                modifier = Modifier
                    .background(BaseColors.secondary, CircleShape)
                    .size(Dimens.pointTypeDropdownCollapsedHeight)
            ) {
                Icon(
                    Icons.Default.Add,
                    "add point type icon",
                    tint = BaseColors.textPrimary
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        BaseButton(
            "Continue",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.paddingMedium, vertical = Dimens.paddingLarge),
            buttonColor = BaseColors.secondary,
            enabled = !state.isSaving
        ) {
            finishPopup = true
        }
    }

    if (addPointTypePopup) {
        AddPointTypePopup {
            addPointTypePopup = false
            viewModel.sendIntent(AddGameContract.Intent.TogglePointTypeDropdown(false))
        }
    }
    if (finishPopup) {
        ConfirmationPopup(
            onAccept = {
                finishPopup = false
                viewModel.sendIntent(AddGameContract.Intent.NextPhase)
            },
            onDecline = { finishPopup = false }
        )
    }
}

@Composable
fun AddPointTypePopup(onDismiss: () -> Unit) {
    val viewModel: TypeViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    BasePopupContainer(onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(Dimens.paddingLarge)
                .fillMaxWidth()
        ) {
            AddNameIconColorEntityComposable(
                "Add point type to ${state.selectedGameType?.name}"
            ) { name, icon, color ->
                viewModel.sendIntent(TypeContract.Intent.AddPointType(name, color, icon.key))
                onDismiss()
            }
        }
    }
}

@Composable
fun PointTypeDropdown(
    viewModel: AddGameViewModel,
    state: AddGameContract.State,
    modifier: Modifier
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxWidth()
    ) {
        val transition =
            updateTransition(targetState = state.pointTypeDropdownVisible, label = "typesDropdown")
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
                    viewModel.sendIntent(AddGameContract.Intent.TogglePointTypeDropdown(false))
                }
            } else {
                PointTypeDropdownCollapsed(
                    state.selectedPointType ?: throw Exception("invalid point type")
                ) {
                    openedWith = state
                    viewModel.sendIntent(AddGameContract.Intent.TogglePointTypeDropdown(true))
                }
            }
        }
    }
}