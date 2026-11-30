package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.ozarski.boardgamecompanion.ui.icons.AllIcons
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography

private const val GAME_ICONS_URL = "https://game-icons.net"
private const val CC_BY_URL = "https://creativecommons.org/licenses/by/3.0/"

@Composable
fun IconCreditsPopup(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val authors = remember {
        AllIcons.icons.mapNotNull { it.author }.distinct().sorted()
    }

    BasePopupContainer(onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(max = Dimens.creditsPopupMaxHeight)
                .padding(
                    horizontal = Dimens.paddingMedium,
                    vertical = Dimens.paddingLarge
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Icon credits",
                style = Typography.titleMedium,
                color = BaseColors.textSecondary
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            Text(
                "The icons in this app come from game-icons.net and were created by:",
                style = Typography.bodyMedium,
                color = BaseColors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
            Text(
                authors.joinToString(", "),
                style = Typography.bodyMedium,
                color = BaseColors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            Text(
                "They are licensed under Creative Commons Attribution 3.0 (CC BY 3.0). " +
                    "The original SVGs were converted to Android vector drawables and are tinted at runtime.",
                style = Typography.bodyMedium,
                color = BaseColors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CreditLink("game-icons.net") {
                    uriHandler.openUri(GAME_ICONS_URL)
                }
                Text(
                    "  ·  ",
                    style = Typography.bodyMedium,
                    color = BaseColors.textSecondary
                )
                CreditLink("CC BY 3.0") {
                    uriHandler.openUri(CC_BY_URL)
                }
            }
            Spacer(modifier = Modifier.size(Dimens.spacerSizeLarge))
            BaseButton(
                label = "Close",
                buttonColor = BaseColors.secondary,
                textColor = BaseColors.textPrimary,
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun CreditLink(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = Typography.bodyMedium,
        color = BaseColors.secondary,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable(onClick = onClick)
    )
}

@Preview
@Composable
private fun IconCreditsPopupPreview() {
    BaseBackground {
        IconCreditsPopup {}
    }
}
