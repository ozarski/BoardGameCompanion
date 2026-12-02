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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract
import com.ozarski.boardgamecompanion.feature.addgame.AddGameViewModel
import com.ozarski.boardgamecompanion.ui.base.BaseButton
import com.ozarski.boardgamecompanion.ui.base.GameTypeDropdownCollapsed
import com.ozarski.boardgamecompanion.ui.base.GameTypeDropdownExpanded
import com.ozarski.boardgamecompanion.ui.base.NumberedCheckbox
import com.ozarski.boardgamecompanion.ui.base.Validators
import com.ozarski.boardgamecompanion.ui.base.drawFadingEdgesRounded
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Transparency
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun PlayerPickPhaseScreen(viewModel: AddGameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (state.players.isEmpty()) {
            Text(
                "No players found. Add players before adding a game",
                style = Typography.bodyLarge,
                color = BaseColors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
            BaseButton(
                "Back",
                buttonColor = BaseColors.secondary
            ) {
                viewModel.sendIntent(AddGameContract.Intent.Done)
            }
        } else if (state.availableGameTypes.isEmpty()) {
            Text(
                "No game types found. Add game type before adding a game",
                style = Typography.bodyLarge,
                color = BaseColors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
            BaseButton(
                "Back",
                buttonColor = BaseColors.secondary
            ) {
                viewModel.sendIntent(AddGameContract.Intent.Done)
            }
        } else {
            GameTypeDropdown(viewModel, state)
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            val listState = rememberLazyListState()
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.playerPickListSize)
                    .border(
                        width = Dimens.strokeWidthMedium,
                        color = BaseColors.primary.copy(alpha = Transparency.TRANSPARENCY_30),
                        shape = RoundedCornerShape(Dimens.cornerRadiusLarge)
                    )
                    .background(
                        color = BaseColors.primary.copy(Transparency.TRANSPARENCY_10),
                        shape = RoundedCornerShape(Dimens.cornerRadiusLarge)
                    )
                    .drawFadingEdgesRounded(
                        listState,
                        edgeHeight = Dimens.playerListFadeGradient,
                        cornerRadius = Dimens.cornerRadiusMedium,
                        gradientSourceColor = BaseColors.secondaryDark
                    )
                    .padding(horizontal = Dimens.paddingExtraLarge),
                state = listState
            ) {
                item {
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
                }
                items(state.players.size) { index ->
                    val player = state.players[index]
                    val playerPicked = state.pickedPlayers.contains(player)
                    NumberedCheckbox(
                        checked = playerPicked,
                        number = state.pickedPlayers.indexOf(player) + 1,
                        uncheckedIcon = rememberVectorPainter(Icons.Filled.Clear),
                        label = player.name,
                        modifier = Modifier.fillMaxWidth(),
                        colorChecked = BaseColors.secondary.copy(Transparency.TRANSPARENCY_70),
                        colorUnchecked = BaseColors.secondaryDark.copy(Transparency.TRANSPARENCY_50),
                        contentColorChecked = BaseColors.textPrimary,
                        contentColorUnchecked = BaseColors.textSecondary
                    ) {
                        viewModel.sendIntent(AddGameContract.Intent.TogglePlayer(player))
                    }
                }
                item {
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
                }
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
            enabled = Validators.canStartGame(state.pickedPlayers)
        ) {
            viewModel.sendIntent(AddGameContract.Intent.NextPhase)
        }
    }
}

@Composable
fun GameTypeDropdown(viewModel: AddGameViewModel, state: AddGameContract.State) {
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
                GameTypeDropdownExpanded(
                    dropdownState.selectedGameType,
                    dropdownState.availableGameTypes
                ) { game ->
                    viewModel.sendIntent(AddGameContract.Intent.SelectGameType(game))
                    dropdownVisible = false
                }
            } else {
                GameTypeDropdownCollapsed(state.selectedGameType?.name ?: "-") {
                    openedWith = state
                    dropdownVisible = true
                }
            }
        }
    }
}