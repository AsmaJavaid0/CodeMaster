package com.example.codemaster.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.codemaster.MainActivity
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity presenting the frontend Sign Up screen.
 */
class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeMasterTheme(dynamicColor = false) {
                SignUpScreen(
                    onSignUpSuccess = { displayName ->
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra(MainActivity.EXTRA_PLAYER_NAME, displayName)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                    },
                    onNavigateToSignIn = { finish() }
                )
            }
        }
    }
}
