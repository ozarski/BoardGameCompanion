package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens

@Composable
fun BaseFAB(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    color: Color = BaseColors.onSecondary,
    iconColor: Color = BaseColors.primary,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = color,
        contentColor = iconColor,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = Dimens.elevationMedium
        ),
        shape = CircleShape,
        interactionSource = interactionSource
    ) {
        Icon(icon, "FAB icon")
    }
}
