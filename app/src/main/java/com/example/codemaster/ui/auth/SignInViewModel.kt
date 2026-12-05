package com.example.codemaster.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.codemaster.data.local.AuthSessionStore
import com.example.codemaster.data.local.CodeMasterDatabase
import com.example.codemaster.data.repository.AuthRepository
import com.example.codemaster.data.repository.AuthResult
import com.example.codemaster.data.repository.RoomAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel coordinating Sign In validation and Room SQLite authentication.
 */
class SignInViewModel(
    private val authRepository: AuthRepository,
    initialEmail: String = ""
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState(email = initialEmail))
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null, authError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, authError = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRememberMeChange(rememberMe: Boolean) {
        _uiState.update { it.copy(rememberMe = rememberMe) }
    }

    fun submitSignIn() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailError = AuthValidators.validateEmail(current.email)
        val passwordError = AuthValidators.validateSignInPassword(current.password)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    authError = null
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            when (val result = authRepository.signIn(current.email, current.password)) {
                is AuthResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, authenticatedUser = result.user)
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, authError = result.message)
                    }
                }
            }
        }
    }

    fun resetPassword(
        email: String,
        newPassword: String,
        onResult: (AuthResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = authRepository.resetPassword(email, newPassword)
            onResult(result)
        }
    }

    fun consumeAuthenticatedUser() {
        _uiState.update { it.copy(authenticatedUser = null) }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val dao = CodeMasterDatabase.getInstance(appContext).userDao()
                    val repo = RoomAuthRepository(dao)
                    val rememberedEmail = AuthSessionStore(appContext).getRememberedEmail()
                    return SignInViewModel(repo, initialEmail = rememberedEmail) as T
                }
            }
        }
    }
}
