package com.ozarski.boardgamecompanion.ui.base

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import com.ozarski.boardgamecompanion.ui.theme.Brushes
import com.ozarski.boardgamecompanion.ui.theme.Typography

enum class BackgroundOrientation(val brush: Brush) {
    Vertical(Brushes.BackgroundVertical),
    Horizontal(Brushes.BackgroundHorizontal)
}

@Composable
fun BaseBackground(
    modifier: Modifier = Modifier,
    orientation: BackgroundOrientation = BackgroundOrientation.Vertical,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(orientation.brush)
            .systemBarsPadding(),
    ) {
        content()
    }
}

@Composable
@Preview
fun BaseBackgroundPreview() {
    BaseBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text("TEST BACKGROUND CONTENT", style = Typography.titleLarge)
        }
    }
}
