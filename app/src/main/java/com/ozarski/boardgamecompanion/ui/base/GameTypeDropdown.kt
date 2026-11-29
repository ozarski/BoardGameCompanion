package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import com.ozarski.boardgamecompanion.domain.models.GameTypeModel
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Brushes
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Transparency
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun GameTypeDropdownCollapsed(selectedGame: String, onHold: () -> Unit = {}, onClick: () -> Unit) {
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
                .background(
                    shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                    color = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_70)
                )
                .border(
                    width = Dimens.strokeWidthSmall,
                    shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                    brush = Brushes.BorderBrush
                )
                .clip(RoundedCornerShape(Dimens.cornerRadiusMax))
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
fun GameTypeDropdownExpanded(
    selectedGame: GameTypeModel?,
    games: List<GameTypeModel>,
    onHold: (GameTypeModel) -> Unit = {},
    onClick: (GameTypeModel) -> Unit
) {
    Box(
        modifier = Modifier
            .border(
                width = Dimens.strokeWidthSmall,
                shape = RoundedCornerShape(Dimens.cornerRadiusExtraLarge),
                brush = Brushes.BorderBrush
            )
            .background(
                shape = RoundedCornerShape(Dimens.cornerRadiusExtraLarge),
                color = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_90)
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val listState = rememberLazyListState()
            LazyColumn(
                modifier = Modifier
                    .drawFadingEdgesRounded(
                        scrollableState = listState,
                        edgeHeight = Dimens.dropdownFadeGradient,
                        cornerRadius = Dimens.cornerRadiusExtraLarge
                    )
                    .padding(Dimens.paddingMedium)
                    .heightIn(max = Dimens.gameTypeListMaxHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                state = listState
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
                        colorUnchecked = Color.Transparent,
                        onLongClick = {
                            onHold(game)
                        }
                    ) {
                        onClick(game)
                    }
                }
            }
        }
    }
}
