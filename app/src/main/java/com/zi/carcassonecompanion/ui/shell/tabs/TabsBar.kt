package com.zi.carcassonecompanion.ui.shell.tabs

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.zi.carcassonecompanion.ui.base.BaseFAB
import com.zi.carcassonecompanion.ui.navigation.Screens
import com.zi.carcassonecompanion.ui.shell.tabs.TabsContract.Tabs
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Transparency

@Composable
fun TabsBar(
    viewModel: TabsViewModel,
    modifier: Modifier = Modifier,
    navController: NavController,
    onTypeAdd: () -> Unit,
    onPlayerAdd: () -> Unit,
    onTabSelect: (Tabs) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedIndex = Tabs.entries.indexOf(state.selectedTab).coerceAtLeast(0)

    val density = LocalDensity.current
    val spacerPx = with(density) { Dimens.spacerSizeMedium.roundToPx() }

    Layout(
        modifier = modifier
            .padding(horizontal = Dimens.paddingLarge, vertical = Dimens.paddingLarge)
            .fillMaxWidth(),
        content = {
            TabStrip(
                selectedTab = state.selectedTab,
                selectedIndex = selectedIndex,
                onTabSelect = onTabSelect,
                modifier = Modifier
                    .shadow(
                        Dimens.elevationMedium,
                        shape = RoundedCornerShape(Dimens.cornerRadiusMax)
                    )
                    .background(
                        shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                        color = BaseColors.secondaryDark.copy(alpha = Transparency.TRANSPARENCY_90)
                    )
            )
            AddButton(
                state.selectedTab,
                modifier = Modifier,
                onPlayerAdd = onPlayerAdd,
                onGameAdd = {
                    navController.navigate(Screens.AddGame.route)
                },
                onTypeAdd = onTypeAdd,
                onHold = {},
            )
        }
    ) { measurables, constraints ->
        val stripMeasurable = measurables[0]
        val fabMeasurable = measurables[1]

        val fabPlaceable = fabMeasurable.measure(
            constraints.copy(minWidth = 0, minHeight = 0)
        )
        val barHeight = fabPlaceable.height

        val stripWidth =
            (constraints.maxWidth - fabPlaceable.width - spacerPx).coerceAtLeast(0)

        val stripPlaceable = stripMeasurable.measure(
            Constraints.fixed(width = stripWidth, height = barHeight)
        )

        layout(constraints.maxWidth, barHeight) {
            stripPlaceable.placeRelative(0, 0)
            fabPlaceable.placeRelative(
                x = constraints.maxWidth - fabPlaceable.width,
                y = 0
            )
        }
    }
}

@Composable
private fun TabStrip(
    selectedTab: Tabs,
    selectedIndex: Int,
    onTabSelect: (Tabs) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxHeight()) {
        val tabWidth = maxWidth / Tabs.entries.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = tween(Dimens.ANIMATION_DURATION_MEDIUM),
            label = "tabIndicatorOffset"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                .width(tabWidth)
                .fillMaxHeight()
                .padding(
                    vertical = Dimens.paddingMedium,
                    horizontal = Dimens.paddingMedium
                )
                .background(
                    shape = RoundedCornerShape(Dimens.cornerRadiusMax),
                    color = BaseColors.secondary.copy(alpha = Transparency.TRANSPARENCY_90)
                )
        )

        Row(
            modifier = Modifier.fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Tabs.entries.forEach { tab ->
                TabItem(
                    selected = selectedTab,
                    screen = tab,
                    icon = when (tab) {
                        Tabs.Games -> Icons.Filled.Casino
                        Tabs.Players -> Icons.Filled.Face
                        Tabs.Types -> Icons.AutoMirrored.Filled.ListAlt
                    },
                    modifier = Modifier.weight(1f),
                    onTabSelected = onTabSelect
                )
            }
        }
    }
}

@Composable
fun AddButton(
    selectedTab: Tabs,
    modifier: Modifier,
    onPlayerAdd: () -> Unit,
    onGameAdd: () -> Unit,
    onTypeAdd: () -> Unit,
    onHold: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    BaseFAB(
        onClick = {
            when (selectedTab) {
                Tabs.Players -> onPlayerAdd()
                Tabs.Games -> onGameAdd()
                Tabs.Types -> onTypeAdd()
            }
        },
        color = BaseColors.secondary,
        iconColor = BaseColors.secondaryDark,
        icon = Icons.Filled.Add,
        interactionSource = interactionSource,
        modifier = modifier,
    )
}

@Composable
fun TabItem(
    selected: Tabs,
    screen: Tabs,
    icon: ImageVector,
    modifier: Modifier,
    onTabSelected: (Tabs) -> Unit
) {
    val isSelected = screen == selected
    Box(
        modifier = modifier
            .padding(
                vertical = Dimens.paddingMedium,
                horizontal = Dimens.paddingMedium
            )
            .clickable(
                interactionSource = null,
                onClick = { onTabSelected(screen) },
                indication = null
            ),
    ) {
        Icon(
            icon,
            contentDescription = "Games icon",
            modifier = Modifier
                .padding(
                    vertical = Dimens.paddingMedium,
                    horizontal = Dimens.paddingSmall
                )
                .align(Alignment.Center),
            tint = if (isSelected) BaseColors.secondaryDark else BaseColors.primary,
        )
    }
}