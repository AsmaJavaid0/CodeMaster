package com.example.codemaster

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.codemaster.ui.stages.StageSelectionScreen
import com.example.codemaster.ui.theme.CodeMasterTheme
import com.example.codemaster.ui.variables.VariablesStageActivity

/**
 * Main entry activity hosting the Code Master Stage Selection screen.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                StageSelectionScreen(
                    onBackClick = { finish() },
                    onStageSelected = { stage ->
                        if (stage.id == 1) {
                            startActivity(Intent(this, VariablesStageActivity::class.java))
                        }
                    }
                )
            }
        }
    }
}
