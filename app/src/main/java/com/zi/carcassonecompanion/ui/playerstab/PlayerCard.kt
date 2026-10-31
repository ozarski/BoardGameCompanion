package com.zi.carcassonecompanion.ui.playerstab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                PlayerIcons.imageVector(player.iconKey),
                contentDescription = "player icon",
                modifier = Modifier.size(Dimens.iconSizeLarge),
                tint = player.color
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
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