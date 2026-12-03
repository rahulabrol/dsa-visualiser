package com.rahulabrol.dsa.visualiser

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.player.PlayerViewModel
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.visualiser.VisualiserScreen

/** Until the home screen exists (Phase 1), the app opens straight into the bubble sort visualiser. */
@Composable
@Preview
fun App() {
    AppTheme {
        Surface(Modifier.fillMaxSize()) {
            VisualiserScreen(viewModel { PlayerViewModel(BubbleSort) })
        }
    }
}
