package com.ozarski.boardgamecompanion.ui.typestab

import android.widget.Toast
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.feature.typeslist.TypeContract
import com.ozarski.boardgamecompanion.feature.typeslist.TypeViewModel
import com.ozarski.boardgamecompanion.ui.base.BackgroundOrientation
import com.ozarski.boardgamecompanion.ui.base.BaseBackground
import com.ozarski.boardgamecompanion.ui.base.ConfirmationPopup
import com.ozarski.boardgamecompanion.ui.base.GameTypeDropdownCollapsed
import com.ozarski.boardgamecompanion.ui.base.GameTypeDropdownExpanded
import com.ozarski.boardgamecompanion.ui.base.IconCard
import com.ozarski.boardgamecompanion.ui.icons.AllIcons
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun TypesListScreen(viewModel: TypeViewModel = hiltViewModel()) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TypeContract.Effect.ShowError -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.paddingMedium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (state.gameTypeList.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dimens.paddingMedium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "No game types found. Add game type with \"+\"",
                    style = Typography.bodyLarge,
                    color = BaseColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        TypeGrid(
            state.pointTypeList,
            onHold = { pointType ->
                viewModel.sendIntent(TypeContract.Intent.DeletePointTypeAction(pointType))
            },
            onClick = { pointType ->
                viewModel.sendIntent(TypeContract.Intent.EditPointTypeAction(pointType))
            }
        )
    }

    TopBar(viewModel, state, onHold = { gameType ->
        viewModel.sendIntent(TypeContract.Intent.DeleteGameTypeAction(gameType))
    })

    with(state.selectedPointType){
        if (this!= null) {
            if (state.showDeleteDialog) {
                ConfirmationPopup(
                    label = "Delete point type?",
                    onAccept = {
                        if (state.pointTypeList.size > 1) {
                            viewModel.sendIntent(
                                TypeContract.Intent.DeletePointType(
                                    state.selectedPointType ?: throw Exception("no point type selected")
                                )
                            )
                        } else {
                            viewModel.sendIntent(TypeContract.Intent.OnlyOnePointTypeDeletionError)
                            viewModel.sendIntent(TypeContract.Intent.DismissDeleteDialog)
                        }
                    },
                    onDecline = {
                        viewModel.sendIntent(TypeContract.Intent.DismissDeleteDialog)
                    }
                )
            } else if (state.showEditDialog){
                EditPointTypePopup(
                    this
                ) {
                    viewModel.sendIntent(TypeContract.Intent.DismissEditDialog)
                }
            }
        }
    }

    with(state.selectedGameType){
        if (this != null) {
            if(state.showDeleteDialog){
                ConfirmationPopup(
                    label = "Delete game type?",
                    onAccept = {
                        viewModel.sendIntent(
                            TypeContract.Intent.DeleteGameType(
                                state.selectedGameType ?: throw Exception("no point type selected")
                            )
                        )
                        viewModel.sendIntent(TypeContract.Intent.ToggleGameTypeDropdown(false))
                    },
                    onDecline = {
                        viewModel.sendIntent(TypeContract.Intent.DismissDeleteDialog)
                    }
                )
            } else if (state.showEditDialog){
                TODO("Implement edit game type dialog")
            }
        }
    }

}

@Composable
fun TopBar(
    viewModel: TypeViewModel,
    state: TypeContract.State,
    onHold: (GameTypeModel) -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.paddingMedium),
        contentAlignment = Alignment.TopCenter
    ) {
        val transition =
            updateTransition(targetState = state.gameTypeDropdownExpanded, label = "typesDropdown")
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
                    dropdownState.activeGameType,
                    dropdownState.gameTypeList,
                    onHold = onHold
                ) { game ->
                    viewModel.sendIntent(TypeContract.Intent.ChangeActiveGameType(game))
                    viewModel.sendIntent(TypeContract.Intent.ToggleGameTypeDropdown(false))
                }
            } else {
                GameTypeDropdownCollapsed(state.activeGameType?.name ?: "-") {
                    if (state.gameTypeList.isNotEmpty()) {
                        openedWith = state
                        viewModel.sendIntent(TypeContract.Intent.ToggleGameTypeDropdown(true))
                    }
                }
            }
        }
    }
}

@Composable
fun TypeGrid(
    types: List<PointTypeModel>,
    onClick: (PointTypeModel) -> Unit = {},
    onHold: (PointTypeModel) -> Unit = {}
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(vertical = Dimens.tabbedListBottomSpacer)
    ) {
        items(types.size, key = { index -> types[index].id }) { index ->
            Box(
                modifier = Modifier
                    .padding(Dimens.paddingMedium)
                    .animateItem()
            ) {
                val type = types[index]
                IconCard(
                    type.name,
                    icon = painterResource(AllIcons.drawableRes(type.iconKey)),
                    iconColor = type.color,
                    onHold = {
                        onHold(type)
                    },
                    onClick = {
                        onClick(type)
                    }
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