package com.zi.carcassonecompanion.ui.playerstab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.zi.carcassonecompanion.domain.models.PlayerModel
import com.zi.carcassonecompanion.ui.base.BaseBackground
import com.zi.carcassonecompanion.ui.base.BaseCard
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Typography

@Composable
fun PlayerCard(player: PlayerModel) {
    BaseCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                player.name,
                style = Typography.titleLarge
            )
        }
    }
}

@Preview
@Composable
fun PlayerCardPreview() {
    val player = PlayerModel(
        id = 1,
        name = "John Doe"
    )
    BaseBackground {
        Column(modifier = Modifier.padding(Dimens.paddingMedium)) {
            PlayerCard(player)
        }
    }
}