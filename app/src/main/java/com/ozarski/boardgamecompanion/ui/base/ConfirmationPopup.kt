package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun ConfirmationPopup(
    label: String = "Are you sure?",
    acceptButtonColor: Color = BaseColors.onSecondary,
    declineColor: Color = BaseColors.error,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    BasePopupContainer(
        onDecline
    ) {
        Column(
            modifier = Modifier.padding(
                vertical = Dimens.paddingLarge,
                horizontal = Dimens.paddingMedium
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = Typography.titleMedium, color = BaseColors.textSecondary)
            Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BaseButton(
                    "Yes",
                    buttonColor = acceptButtonColor,
                    onClick = onAccept,
                    textColor = BaseColors.textSecondary
                )
                Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
                BaseButton(
                    "No",
                    buttonColor = declineColor,
                    onClick = onDecline,
                    textColor = BaseColors.textSecondary
                )
            }
        }
    }
}


@Preview
@Composable
fun ConfirmationPopupPreview() {
    BaseBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ConfirmationPopup(
                "Are you sure?",
                onAccept = { },
                onDecline = { }
            )
        }
    }
}