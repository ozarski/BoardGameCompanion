package com.ozarski.boardgamecompanion.ui.addgamescreen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.domain.models.PlayerScoreEntry
import com.ozarski.boardgamecompanion.feature.addgame.AddGameContract
import com.ozarski.boardgamecompanion.feature.addgame.AddGameViewModel
import com.ozarski.boardgamecompanion.ui.base.BaseButton
import com.ozarski.boardgamecompanion.ui.base.BaseCard
import com.ozarski.boardgamecompanion.ui.base.drawFadingEdgesRounded
import com.ozarski.boardgamecompanion.ui.icons.AllIcons
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

enum class PodiumPlacement(val colorGradient: Pair<Color, Color>, val padding: Dp) {
    FirstPlace(
        BaseColors.firstPlaceGradient,
        Dimens.podiumPaddingFirstPlace
    ),
    SecondPlace(
        BaseColors.secondPlaceGradient,
        Dimens.podiumPaddingSecondPlace
    ),
    ThirdPlace(
        BaseColors.thirdPlaceGradient,
        Dimens.podiumPaddingThirdPlace
    ),
}

@Composable
fun FinalResultsScreen() {
    val viewModel: AddGameViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val leaderboard = buildLeaderboard(
        state.players,
        state.playersWithPoints
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.paddingMedium)
            .padding(bottom = Dimens.resultsPaddingBottom),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
        ) {
            PodiumColumn(
                podiumPlacement = PodiumPlacement.SecondPlace,
                leaderboard[1]
            )
            PodiumColumn(
                podiumPlacement = PodiumPlacement.FirstPlace,
                leaderboard.first()
            )
            PodiumColumn(
                podiumPlacement = PodiumPlacement.ThirdPlace,
                if (leaderboard.size > 2) leaderboard[2] else Pair(
                    PlayerModel(
                        name = "-"
                    ),
                    -1
                )
            )
        }
        Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
        if (leaderboard.size > 3) {
            BaseCard {
                val listState = rememberLazyListState()
                LazyColumn(
                    modifier = Modifier
                        .heightIn(max = Dimens.standingsListMaxHeight)
                        .drawFadingEdgesRounded(
                            scrollableState = listState,
                            edgeHeight = Dimens.playerListFadeGradient,
                            cornerRadius = Dimens.cornerRadiusZero
                        ),
                    state = listState
                ) {
                    val standings = leaderboard.subList(3, leaderboard.size)
                    itemsIndexed(standings) { index, (player, points) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.Start) {
                                Text(
                                    "${index + 4}. ",
                                    style = Typography.labelMedium,
                                    color = BaseColors.textSecondary
                                )
                                Text(
                                    player.name,
                                    style = Typography.labelMedium.copy(fontWeight = FontWeight.W400),
                                    color = BaseColors.textPrimary
                                )
                            }
                            Text(
                                "$points pts",
                                style = Typography.labelMedium.copy(fontWeight = FontWeight.W400),
                                color = BaseColors.textPrimary
                            )
                        }
                        if (index + 3 != leaderboard.lastIndex) {
                            Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
                        }
                    }
                }
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        BaseButton(
            "Done",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.paddingMedium, vertical = Dimens.paddingLarge),
            buttonColor = BaseColors.secondary
        ) {
            viewModel.sendIntent(AddGameContract.Intent.Done)
        }
    }
}

@Composable
fun PodiumColumn(
    podiumPlacement: PodiumPlacement,
    playerResult: Pair<PlayerModel, Int>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.Top, horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(top = podiumPlacement.padding)
    ) {
        AnimatedIcon(
            podiumPlacement.colorGradient,
            AllIcons.icon(playerResult.first.iconKey).drawableRes
        )
        Spacer(modifier = Modifier.size(Dimens.spacerSizeExtraSmall))
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            podiumPlacement.colorGradient.first,
                            Color.Transparent
                        )
                    ),
                    RoundedCornerShape(Dimens.cornerRadiusMedium)
                )
                .width(Dimens.podiumBoxWidth)
                .weight(1f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier
                    .padding(
                        horizontal = Dimens.paddingMedium,
                        vertical = Dimens.paddingLarge
                    )
                    .width(Dimens.podiumBoxWidth)
            ) {
                Text(
                    playerResult.first.name,
                    style = Typography.titleSmall.copy(fontWeight = FontWeight.W400),
                    color = BaseColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
                Text(
                    "${if (playerResult.second >= 0) playerResult.second else "-"} pts",
                    style = Typography.titleSmall.copy(fontWeight = FontWeight.W400),
                    color = BaseColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            }
        }
    }
}

@Composable
fun AnimatedIcon(gradientColors: Pair<Color, Color>, iconRes: Int) {
    val transition = rememberInfiniteTransition(label = "goldShine")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart   // <-- Restart now works
        ),
        label = "progress"
    )
    Icon(
        painter = painterResource(iconRes),
        "animated icon",
        tint = Color.Unspecified,
        modifier = Modifier
            .size(
                Dimens.podiumIconSize
            )
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithContent {
                drawContent()

                val a = gradientColors.first
                val b = gradientColors.second

                val w = size.width
                val h = size.height

                val shiftY = h * 0.5f * progress

                val start = Offset(
                    x = w * (progress - 1f),
                    y = shiftY
                )
                val end = Offset(
                    x = start.x + 2f * w,
                    y = start.y + h
                )

                val brush = Brush.linearGradient(
                    colors = listOf(a, b, a, b, a),
                    start = start,
                    end = end
                )
                drawRect(brush = brush, blendMode = BlendMode.SrcIn)
            }
    )
}

fun buildLeaderboard(
    players: List<PlayerModel>,
    scores: List<PlayerScoreEntry>
): List<Pair<PlayerModel, Int>> {
    return scores
        .groupBy { it.playerId }
        .map { result ->
            Pair(
                players.first { it.id == result.key },
                result.value.sumOf { pointValue -> pointValue.score }
            )
        }.sortedByDescending { it.second }
}