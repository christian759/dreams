package com.ceo3.dreams

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.ceo3.dreams.core.ui.theme.DreamsColorScheme
import com.ceo3.dreams.core.ui.theme.DreamsPalette
import com.ceo3.dreams.feature.editor.*
import com.ceo3.dreams.feature.export.ExportScreen
import com.ceo3.dreams.feature.home.HomeScreen
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    val viewModel = remember { EditorViewModel() }
    val state by viewModel.state.collectAsState()

    MaterialTheme(colorScheme = DreamsColorScheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DreamsPalette.DeepSpace)
        ) {
            when (state.currentScreen) {
                AppScreen.HOME -> HomeScreen(state = state, onIntent = { viewModel.onIntent(it) })
                AppScreen.EDITOR -> EditorScreen(state = state, onIntent = { viewModel.onIntent(it) })
                AppScreen.EXPORT -> ExportScreen(state = state, onIntent = { viewModel.onIntent(it) })
                AppScreen.LAYERS_PANEL -> LayersPanel(state = state, onIntent = { viewModel.onIntent(it) })
            }
        }
    }
}