package com.example.codemaster.ui.variables

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity hosting Stage 1 of the Variables level ("The Storage Boxes!").
 */
class VariablesStageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                VariablesStageScreen(
                    onHomeClick = { finish() },
                    onContinueToStage2 = {
                        startActivity(Intent(this, DataTypesStageActivity::class.java))
                    }
                )
            }
        }
    }
}
