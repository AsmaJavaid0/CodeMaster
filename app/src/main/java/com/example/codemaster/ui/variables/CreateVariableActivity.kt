package com.example.codemaster.ui.variables

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.codemaster.MainActivity
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity hosting Stage 4 of the Variables level ("Create Your Own Variables!").
 */
class CreateVariableActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                CreateVariableScreen(
                    onHomeClick = {
                        val intent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}
