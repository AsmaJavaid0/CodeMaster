package com.example.codemaster.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.example.codemaster.MainActivity
import com.example.codemaster.data.local.AuthSessionStore
import com.example.codemaster.data.local.CodeMasterDatabase
import com.example.codemaster.data.repository.RoomAuthRepository
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlinx.coroutines.launch

/**
 * Launcher activity presenting Sign In backed by Room SQLite and local session persistence.
 */
class SignInActivity : ComponentActivity() {

    private val viewModel: SignInViewModel by viewModels {
        SignInViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionStore = AuthSessionStore(this)
        val activeUserId = sessionStore.getActiveUserId()
        var isCheckingSession by mutableStateOf(activeUserId != null)

        if (activeUserId != null) {
            lifecycleScope.launch {
                val repo = RoomAuthRepository(CodeMasterDatabase.getInstance(applicationContext).userDao())
                val existingUser = repo.getUserById(activeUserId)
                if (existingUser != null) {
                    navigateToHome(existingUser.displayName)
                } else {
                    sessionStore.clearActiveSession()
                    isCheckingSession = false
                }
            }
        }

        setContent {
            CodeMasterTheme(dynamicColor = false) {
                if (isCheckingSession) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    ) {
                        CircularProgressIndicator(color = AuthPrimaryBlue)
                    }
                } else {
                    SignInScreen(
                        viewModel = viewModel,
                        onSignInSuccess = { user, rememberMe ->
                            sessionStore.saveSession(
                                userId = user.id,
                                email = user.email,
                                rememberUser = rememberMe
                            )
                            navigateToHome(user.displayName)
                        },
                        onNavigateToSignUp = {
                            startActivity(Intent(this, SignUpActivity::class.java))
                        }
                    )
                }
            }
        }
    }

    private fun navigateToHome(playerName: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_PLAYER_NAME, playerName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
}
