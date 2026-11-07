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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zi.carcassonecompanion.domain.models.PointTypeModel
import com.zi.carcassonecompanion.ui.base.BackgroundOrientation
import com.zi.carcassonecompanion.ui.base.BaseBackground
import com.zi.carcassonecompanion.ui.base.GameTypeDropdownCollapsed
import com.zi.carcassonecompanion.ui.base.GameTypeDropdownExpanded
import com.zi.carcassonecompanion.ui.playerstab.ExtendedIcons
import com.zi.carcassonecompanion.ui.theme.Dimens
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
        var dropdownVisible by remember { mutableStateOf(false) }
        val transition = updateTransition(targetState = dropdownVisible, label = "typesDropdown")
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
                GameTypeDropdownExpanded(
                    dropdownState.selectedGameType,
                    dropdownState.gameTypeList
                ) { game ->
                    viewModel.sendIntent(TypeContract.Intent.SelectGameType(game))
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