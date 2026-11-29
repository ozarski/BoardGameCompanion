package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Brushes
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Transparency
import com.ozarski.boardgamecompanion.ui.theme.Typography

@Composable
fun BaseButton(
    label: String,
    modifier: Modifier = Modifier,
    buttonColor: Color = BaseColors.primary,
    textColor: Color = BaseColors.textPrimary,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    val animatedColor by animateColorAsState(
        targetValue = if (enabled) buttonColor.copy(alpha = Transparency.TRANSPARENCY_70)
        else BaseColors.disabledButtonColor.copy(Transparency.TRANSPARENCY_70)
    )

    CompositionLocalProvider(
        LocalRippleConfiguration provides RippleConfiguration(color = BaseColors.secondaryDark)
    ) {
        ElevatedButton(
            modifier = modifier,
            onClick = onClick,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = Dimens.elevationExtraSmall),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = animatedColor,
                contentColor = textColor,
                disabledContainerColor = animatedColor,
                disabledContentColor = BaseColors.disabledButtonText
            ),
            border = BorderStroke(Dimens.strokeWidthMedium, Brushes.Button),
            enabled = enabled
        ) {
            Text(label, style = Typography.labelMedium)
        }
    }
}

@Preview
@Composable
fun BaseButtonPreview() {
    BaseButton(
        label = "Continue",
        buttonColor = BaseColors.secondaryDark,
        textColor = BaseColors.textSecondary
    ) { }
}