package com.zi.carcassonecompanion.feature.typeslist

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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zi.carcassonecompanion.domain.models.GameTypeModel
import com.zi.carcassonecompanion.domain.models.PointTypeModel
import com.zi.carcassonecompanion.ui.base.BackgroundOrientation
import com.zi.carcassonecompanion.ui.base.BaseBackground
import com.zi.carcassonecompanion.ui.base.BaseCheckbox
import com.zi.carcassonecompanion.ui.playerstab.ExtendedIcons
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Brushes
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Transparency
import com.zi.carcassonecompanion.ui.theme.Typography
import com.zi.carcassonecompanion.ui.typestab.IconCard

@Composable
fun TypesListScreen(viewModel: TypeViewModel = hiltViewModel()) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium)
            .padding(top = Dimens.tabbedListBottomSpacer),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            state.pointTypeList,
            transitionSpec = {
                fadeIn(animationSpec = tween(Dimens.ANIMATION_DURATION_VERY_LONG)) togetherWith
                        fadeOut(animationSpec = tween(Dimens.ANIMATION_DURATION_VERY_LONG))
            }
        ) {
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            TypeGrid(it)
        }
    }

    TopBar(viewModel, state)
}

@Composable
fun TopBar(viewModel: TypeViewModel, state: TypeContract.State) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.paddingMedium),
        contentAlignment = Alignment.TopCenter
    ) {
        var popupVisible by remember { mutableStateOf(false) }
        val transition = updateTransition(targetState = popupVisible, label = "typesDropdown")
        //temporary state snapshot to ensure smooth animation of collapsing dropdown
        var openedWith by remember { mutableStateOf<TypeContract.State?>(null) }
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
                TopBarExpanded(
                    dropdownState.selectedGameType,
                    dropdownState.gameTypeList
                ) { game ->
                    viewModel.sendIntent(TypeContract.Intent.SelectGameType(game))
                    popupVisible = false
                }
            } else {
                TopBarCollapsed(state.selectedGameType?.name ?: "-") {
                    openedWith = state
                    popupVisible = true
                }
            }
        }
    }
}

@Composable
fun TopBarCollapsed(selectedGame: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }

    CompositionLocalProvider(
        LocalRippleConfiguration provides RippleConfiguration(
            color = BaseColors.primary.copy(
                Transparency.TRANSPARENCY_50
            )
        )
    ) {
        Box(
            modifier = Modifier
                //.shadow(
                //    Dimens.elevationExtraLarge,
                //    shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                //)
                .background(
                    shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                    color = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_70)
                )
                .border(
                    width = Dimens.strokeWidthSmall,
                    shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                    brush = Brushes.BorderBrush
                )
                .combinedClickable(
                    interactionSource = interactionSource,
                    onLongClick = { },
                    onClick = {
                        onClick()
                    },
                    indication = null
                )
                .indication(
                    interactionSource = interactionSource,
                    indication = remember { ripple() }
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    selectedGame,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    }
                ) {
                    Text(
                        it,
                        style = Typography.labelMedium,
                        color = BaseColors.textSecondary,
                        modifier = Modifier.padding(
                            Dimens.paddingLarge
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TopBarExpanded(
    selectedGame: GameTypeModel?,
    games: List<GameTypeModel>,
    onClick: (GameTypeModel) -> Unit
) {
    Box(
        modifier = Modifier
            .border(
                width = Dimens.strokeWidthSmall,
                shape = RoundedCornerShape(Dimens.cornerRadiusExtraLarge),
                brush = Brushes.BorderBrush
            )
            //.shadow(
            //    Dimens.elevationExtraLarge,
            //    shape = RoundedCornerShape(Dimens.cornerRadiusExtraLarge),
            //)
            .background(
                shape = RoundedCornerShape(Dimens.cornerRadiusExtraLarge),
                color = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_90)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(games.size) { index ->
                    val game = games[index]
                    BaseCheckbox(
                        checked = selectedGame == games[index],
                        label = game.name,
                        checkedIcon = rememberVectorPainter(Icons.Filled.Circle),
                        uncheckedIcon = rememberVectorPainter(Icons.Outlined.Circle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = Dimens.paddingSmall,
                                horizontal = Dimens.paddingMedium
                            ),
                        colorChecked = BaseColors.secondary.copy(Transparency.TRANSPARENCY_50),
                        colorUnchecked = Color.Transparent
                    ) {
                        onClick(game)
                    }
                }
            }
        }
    }
}

@Composable
fun TypeGrid(types: List<PointTypeModel>) {
    LazyVerticalGrid(columns = GridCells.Fixed(2)) {
        items(types.size) { index ->
            Box(modifier = Modifier.padding(Dimens.paddingMedium)) {
                val type = types[index]
                IconCard(
                    type.name,
                    icon = ExtendedIcons.imageVector(type.iconKey),
                    iconColor = type.color
                )
            }
        }
    }
}

@Preview
@Composable
fun TypesListScreenPreview() {
    BaseBackground(orientation = BackgroundOrientation.Horizontal) {
        TypesListScreen()
    }
}