package com.example.codemaster.ui.auth

import com.example.codemaster.data.repository.AuthenticatedUser

/**
 * UI state for the Sign In screen backed by Room SQLite authentication.
 */
data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val authError: String? = null,
    val authenticatedUser: AuthenticatedUser? = null
)

/**
 * UI state for the Sign Up screen backed by Room SQLite registration.
 */
data class SignUpUiState(
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val authError: String? = null,
    val authenticatedUser: AuthenticatedUser? = null
)
