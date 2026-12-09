package com.example.codemaster.ui.functions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity hosting Level 1 of the Functions section ("Introduction to Functions").
 */
class FunctionsStageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                val gameViewModel: FunctionsGameViewModel = viewModel(
                    factory = FunctionsGameViewModel.factory(this)
                )
                FunctionsGameRoute(
                    viewModel = gameViewModel,
                    onBackClick = { finish() }
                )
            }
        }
    }
}
