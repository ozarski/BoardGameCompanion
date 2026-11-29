package com.ozarski.boardgamecompanion.ui.gamestab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.ozarski.boardgamecompanion.R
import com.ozarski.boardgamecompanion.core.Utils
import com.ozarski.boardgamecompanion.domain.models.GameModel
import com.ozarski.boardgamecompanion.domain.models.PlayerModel
import com.ozarski.boardgamecompanion.ui.base.BaseBackground
import com.ozarski.boardgamecompanion.ui.base.BaseCard
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography
import java.util.Calendar
import kotlin.random.Random

@Composable
fun GameCard(game: GameModel, onClick: (GameModel) -> Unit = {}, onHold: (GameModel) -> Unit = {}) {

    val playerResults = game.playersWithPoints.map {
        Pair(it.key, it.value)
    }.sortedByDescending { it.second }

    BaseCard(
        onClick = {
            onClick(game)
        },
        onHold = {
            onHold(game)
        }
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacerSizeSmall),
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(R.drawable.dice1),
                        contentDescription = "game name icon",
                        tint = BaseColors.textSecondary
                    )
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeExtraSmall))
                    Text(
                        text = game.gameTypeName,
                        style = Typography.labelMedium,
                        color = BaseColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(R.drawable.calendar1),
                        contentDescription = "date icon",
                        tint = BaseColors.textSecondary
                    )
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeExtraSmall))
                    Text(
                        text = Utils.formatDate(game.date),
                        style = Typography.labelMedium,
                        color = BaseColors.textSecondary,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
            Column {
                playerResults.forEachIndexed { index, (player, points) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.Start) {
                            Text(
                                "${index + 1}. ",
                                style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = BaseColors.textSecondary
                            )
                            Text(
                                player.name,
                                style = Typography.bodyLarge,
                                color = BaseColors.textPrimary
                            )
                        }
                        Text(
                            "$points pts",
                            style = Typography.bodyLarge,
                            color = BaseColors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.size(Dimens.spacerSizeExtraSmall))
                }
            }
        }
    }

}

@Preview
@Composable
fun GameCardPreview() {
    val game = GameModel(
        id = 1,
        gameTypeId = 1,
        gameTypeName = "Carcassone",
        date = Calendar.getInstance().timeInMillis,
        playersWithPoints = mapOf(
            Pair(PlayerModel(id = 1, name = "Kalina"), Random.nextInt(40, 80)),
            Pair(PlayerModel(id = 2, name = "Kamil"), Random.nextInt(40, 80)),
            Pair(PlayerModel(id = 3, name = "Justyna"), Random.nextInt(40, 80)),
            Pair(PlayerModel(id = 4, name = "Szymon"), Random.nextInt(40, 80)),
            Pair(PlayerModel(id = 5, name = "Wojtek"), Random.nextInt(40, 80)),
        )
    )
    BaseBackground {
        Column(
            modifier = Modifier.padding(Dimens.paddingMedium)
        ) {
            GameCard(game)
        }
    }
}