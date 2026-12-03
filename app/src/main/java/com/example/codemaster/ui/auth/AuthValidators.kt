package com.example.codemaster.ui.auth

/**
 * Pure frontend validation helpers for Sign In and Sign Up forms.
 */
object AuthValidators {

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateDisplayName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your name."
            trimmed.length < 2 -> "Name must be at least 2 characters."
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your email address."
            !emailRegex.matches(trimmed) -> "Please enter a valid email address."
            else -> null
        }
    }

    fun validateSignInPassword(password: String): String? {
        return if (password.isEmpty()) {
            "Please enter your password."
        } else {
            null
        }
    }

    fun validateSignUpPassword(password: String): String? {
        return when {
            password.isEmpty() -> "Please create a password."
            password.length < 6 -> "Password must be at least 6 characters."
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isEmpty() -> "Please confirm your password."
            confirmPassword != password -> "Passwords do not match."
            else -> null
        }
    }

    /**
     * Derives a friendly display name from an email address for frontend greeting.
     */
    fun displayNameFromEmail(email: String): String {
        val localPart = email.trim().substringBefore('@').trim()
        if (localPart.isEmpty()) return "Coder"
        return localPart.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase() else ch.toString()
        }
    }
}
