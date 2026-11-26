package com.zi.carcassonecompanion.ui.base

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.zi.carcassonecompanion.ui.icons.AllIcons
import com.zi.carcassonecompanion.ui.icons.CuratedIcons
import com.zi.carcassonecompanion.ui.icons.GameIcon
import com.zi.carcassonecompanion.ui.theme.BaseColors
import com.zi.carcassonecompanion.ui.theme.Dimens
import com.zi.carcassonecompanion.ui.theme.Typography
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
fun IconPicker(onSelect: (GameIcon) -> Unit) {
    val icons = CuratedIcons.icons
    val listState = rememberLazyGridState()
    var query by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        snapshotFlow { query }
            .debounce(200.milliseconds)
            .distinctUntilChanged()
            .collect { debouncedText ->
                searchText = debouncedText
            }
    }
    val filteredIcons = remember(searchText, icons) {
        if (searchText.isEmpty()) {
            icons
        } else {
            AllIcons.icons.filter { icon ->
                icon.label.contains(searchText, ignoreCase = true) ||
                        icon.key.contains(searchText, ignoreCase = true) ||
                        icon.tags.any { it.contains(searchText, ignoreCase = true) }
            }
        }
    }
    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
        BaseInputField(
            value = query,
            hint = "Search"
        ) { value ->
            query = value.text
        }
        Spacer(modifier = Modifier.size(Dimens.spacerSizeMedium))
        if (filteredIcons.size > 0) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(Dimens.ICON_PICKER_GRID_SIZE),
                modifier = Modifier.drawFadingEdgesRounded(
                    scrollableState = listState,
                    edgeHeight = Dimens.iconPickerFadeGradient,
                    cornerRadius = Dimens.cornerRadiusZero
                ).heightIn(max = Dimens.iconPickerMaxHeight),
                state = listState,
            ) {
                items(count = filteredIcons.size) { index ->
                    val icon = filteredIcons[index]
                    val context = LocalContext.current
                    Icon(
                        painter = painterResource(icon.drawableRes),
                        contentDescription = null,
                        modifier = Modifier
                            .size(Dimens.iconSizeLarge)
                            .clickable {
                                Toast.makeText(context, icon.key, Toast.LENGTH_SHORT).show()
                            },
                        tint = BaseColors.textSecondary
                    )
                }
            }
        } else {
            Text(
                "No icons found!",
                style = Typography.labelMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = BaseColors.textSecondary
            )
            Spacer(modifier = Modifier.size(Dimens.spacerSizeSmall))
        }
    }
}

@Preview
@Composable
fun IconPickerPreview() {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        BasePopupContainer({}) {
            IconPicker({
                Toast.makeText(context, it.label, Toast.LENGTH_SHORT).show()
            })
        }
    }
}
