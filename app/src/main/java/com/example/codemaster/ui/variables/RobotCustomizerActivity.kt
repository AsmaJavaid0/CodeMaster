package com.example.codemaster.ui.variables

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.codemaster.MainActivity
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity hosting Stage 3 of the Variables level ("Robot Customizer").
 */
class RobotCustomizerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                RobotCustomizerScreen(
                    onHomeClick = {
                        val intent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(intent)
                        finish()
                    },
                    onContinueToStage4 = {
                        startActivity(Intent(this, CreateVariableActivity::class.java))
                    }
                )
            }
        }
    }
}
