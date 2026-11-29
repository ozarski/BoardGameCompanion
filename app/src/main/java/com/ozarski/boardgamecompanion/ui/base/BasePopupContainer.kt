package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Brushes
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Transparency

@Composable
fun BasePopupContainer(
    onDismiss: () -> Unit, popupBody: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            border = BorderStroke(
                Dimens.strokeWidthMedium,
                Brushes.Popup
            ),
            colors = CardDefaults.cardColors(
                containerColor = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_90)
            ),
            shape = RoundedCornerShape(Dimens.cornerRadiusExtraLarge)
        ) {
            Box(modifier = Modifier.padding(Dimens.paddingMedium)) {
                popupBody()
            }
        }
    }
}

@Composable
@Preview
fun BasePopupContainerPreview() {
    BasePopupContainer(
        {
            println("Dismiss")
        }
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.paddingMedium),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            BaseButton(
                label = "YES",
                buttonColor = BaseColors.success,
                textColor = BaseColors.textSecondary,
                onClick = { println("YES") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(Dimens.paddingMedium))
            BaseButton(
                label = "NO",
                buttonColor = BaseColors.error,
                textColor = BaseColors.textSecondary,
                onClick = { println("NO") },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.size(Dimens.paddingMedium))
    }
}