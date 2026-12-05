package com.example.codemaster.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.codemaster.MainActivity
import com.example.codemaster.data.local.AuthSessionStore
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Activity presenting Sign Up backed by Room SQLite registration.
 */
class SignUpActivity : ComponentActivity() {

    private val viewModel: SignUpViewModel by viewModels {
        SignUpViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sessionStore = AuthSessionStore(this)

        setContent {
            CodeMasterTheme(dynamicColor = false) {
                SignUpScreen(
                    viewModel = viewModel,
                    onSignUpSuccess = { user ->
                        sessionStore.saveSession(
                            userId = user.id,
                            email = user.email,
                            rememberUser = true
                        )
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra(MainActivity.EXTRA_PLAYER_NAME, user.displayName)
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
