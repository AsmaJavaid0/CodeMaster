package com.example.codemaster.ui.conditionals

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity hosting Stage 1 of the Conditionals level ("Basic IF Condition").
 */
class ConditionalsStageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                val gameViewModel: ConditionalGameViewModel = viewModel(
                    factory = ConditionalGameViewModel.factory(this)
                )
                ConditionalGameRoute(
                    viewModel = gameViewModel,
                    onBackClick = { finish() }
                )
            }
        }
    }
}
