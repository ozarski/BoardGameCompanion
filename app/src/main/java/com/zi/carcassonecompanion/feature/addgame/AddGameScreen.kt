package com.zi.carcassonecompanion.feature.addgame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.zi.carcassonecompanion.ui.base.BaseBackground
import com.zi.carcassonecompanion.ui.theme.Typography

@Composable
fun AddGameScreen() {
    BaseBackground {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Add Game Screen", style = Typography.titleLarge)
        }
    }
}