package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ozarski.boardgamecompanion.ui.theme.BaseColors
import com.ozarski.boardgamecompanion.ui.theme.Dimens
import com.ozarski.boardgamecompanion.ui.theme.Typography


@Composable
fun BaseCheckbox(
    modifier: Modifier = Modifier,
    checked: Boolean,
    checkedIcon: Painter,
    uncheckedIcon: Painter,
    label: String,
    colorChecked: Color = BaseColors.primary,
    colorUnchecked: Color = BaseColors.primary,
    contentColorChecked: Color = BaseColors.textPrimary,
    contentColorUnchecked: Color = BaseColors.textSecondary,
    onLongClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val animatedColor by animateColorAsState(
        targetValue = if (checked) colorChecked else colorUnchecked
    )
    val animatedContentColor by animateColorAsState(
        targetValue = if (checked) contentColorChecked else contentColorUnchecked
    )
    Surface(
        modifier = modifier
            .clip(
                RoundedCornerShape(Dimens.cornerRadiusMax)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(Dimens.cornerRadiusMax),
        color = animatedColor
    ) {

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AnimatedContent(
                targetState = checked
            ) { checked ->
                DefaultCheckboxIcon(
                    checked,
                    animatedContentColor,
                    checkedIcon,
                    uncheckedIcon
                )
            }
            Text(
                label,
                style = Typography.labelMedium,
                modifier = Modifier.padding(
                    horizontal = Dimens.paddingLarge,
                    vertical = Dimens.paddingMedium
                ),
                color = animatedContentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DefaultCheckboxIcon(
    checked: Boolean,
    color: Color,
    iconChecked: Painter = rememberVectorPainter(Icons.Filled.Done),
    iconUnchecked: Painter = rememberVectorPainter(Icons.Filled.Clear),
) {
    Icon(
        painter = if (checked) iconChecked else iconUnchecked,
        tint = color,
        contentDescription = "checkbox icon",
        modifier = Modifier
            .padding(
                horizontal = Dimens.paddingMedium,
                vertical = Dimens.paddingMedium
            )
            .size(Dimens.iconSizeSmall)
    )
}

@Composable
@Preview
fun BaseCheckboxPreview() {
    BaseBackground(modifier = Modifier.fillMaxSize()) {
        val checked = remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(BaseColors.backgroundSecondary)
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BaseCheckbox(
                checked = checked.value,
                label = "checkbox test",
                modifier = Modifier.fillMaxWidth(),
                checkedIcon = rememberVectorPainter(Icons.Filled.Add),
                uncheckedIcon = rememberVectorPainter(Icons.Outlined.Clear)
            ) {
                checked.value = !checked.value
            }
        }
    }
}
