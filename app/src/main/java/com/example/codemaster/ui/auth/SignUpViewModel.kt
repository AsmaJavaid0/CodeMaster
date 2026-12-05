package com.example.codemaster.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
 * ViewModel coordinating Sign Up validation and Room SQLite account creation.
 */
class SignUpViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onDisplayNameChange(displayName: String) {
        _uiState.update {
            it.copy(displayName = displayName, displayNameError = null, authError = null)
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(email = email, emailError = null, authError = null)
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = null,
                confirmPasswordError = null,
                authError = null
            )
        }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update {
            it.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = null,
                authError = null
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun submitSignUp() {
        val current = _uiState.value
        if (current.isLoading) return

        val nameError = AuthValidators.validateDisplayName(current.displayName)
        val emailError = AuthValidators.validateEmail(current.email)
        val passwordError = AuthValidators.validateSignUpPassword(current.password)
        val confirmError = AuthValidators.validateConfirmPassword(
            password = current.password,
            confirmPassword = current.confirmPassword
        )

        if (nameError != null || emailError != null || passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    displayNameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    authError = null
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            when (
                val result = authRepository.signUp(
                    displayName = current.displayName,
                    email = current.email,
                    password = current.password
                )
            ) {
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
                    return SignUpViewModel(repo) as T
                }
            }
        }
    }
}
