package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.ozarski.boardgamecompanion.ui.base.BaseBackground
import com.ozarski.boardgamecompanion.ui.base.BaseCard
import com.ozarski.boardgamecompanion.ui.base.OutlinedIcon
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun IconCard(
    label: String,
    textColor: Color = BaseColors.textSecondary,
    iconColor: Color = BaseColors.textSecondary,
    icon: Painter? = null,
    onClick: () -> Unit = {},
    onHold: () -> Unit = {}
) {
    BaseCard(
        onClick = onClick,
        onHold = onHold
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedIcon(
                painter = icon ?: rememberVectorPainter(Icons.Filled.Circle),
                contentDescription = "player icon",
                tint = iconColor,
                iconSize = Dimens.iconSizeLarge,
            )
            //Icon(
            //    painter = icon ?: rememberVectorPainter(Icons.Filled.Circle),
            //    contentDescription = "player icon",
            //    modifier = Modifier.size(Dimens.iconSizeLarge),
            //    tint = iconColor
            //)
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            Text(
                label,
                style = Typography.titleMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
fun IconCardPreview() {
    BaseBackground {
        Column(modifier = Modifier.padding(Dimens.paddingMedium)) {
            IconCard("Card Name")
        }
    }
}