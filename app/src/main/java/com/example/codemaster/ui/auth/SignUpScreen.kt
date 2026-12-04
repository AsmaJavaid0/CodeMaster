package com.example.codemaster.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.codemaster.ui.stages.CodeSymbolBadge
import com.example.codemaster.ui.stages.GameControllerIllustration
import com.example.codemaster.ui.stages.StarDecoration
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Frontend Sign Up screen styled to match Code Master's flat-2D playful UI.
 */
@Composable
fun SignUpScreen(
    onSignUpSuccess: (displayName: String) -> Unit = {},
    onNavigateToSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var uiState by remember { mutableStateOf(SignUpUiState()) }
    val focusManager = LocalFocusManager.current

    fun submitSignUp() {
        focusManager.clearFocus()
        val nameError = AuthValidators.validateDisplayName(uiState.displayName)
        val emailError = AuthValidators.validateEmail(uiState.email)
        val passwordError = AuthValidators.validateSignUpPassword(uiState.password)
        val confirmError = AuthValidators.validateConfirmPassword(
            password = uiState.password,
            confirmPassword = uiState.confirmPassword
        )
        uiState = uiState.copy(
            displayNameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmError
        )
        if (nameError == null && emailError == null && passwordError == null && confirmError == null) {
            onSignUpSuccess(uiState.displayName.trim())
        }
    }

    Scaffold(
        containerColor = Color.White,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .imePadding()
        ) {
            AuthBackgroundDecorations()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onNavigateToSignIn,
                        modifier = Modifier
                            .size(42.dp)
                            .background(AuthCardBg, CircleShape)
                            .border(1.dp, AuthCardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Sign In",
                            tint = AuthNavyText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                AuthBrandHeader(
                    title = "Create Account",
                    subtitle = "Join Code Master and start building logic!"
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthFormCard {
                    AuthTextField(
                        value = uiState.displayName,
                        onValueChange = { updated ->
                            uiState = uiState.copy(displayName = updated, displayNameError = null)
                        },
                        label = "Full Name",
                        placeholder = "e.g. Sara Ali",
                        leadingIcon = Icons.Rounded.Person,
                        errorMessage = uiState.displayNameError,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AuthTextField(
                        value = uiState.email,
                        onValueChange = { updated ->
                            uiState = uiState.copy(email = updated, emailError = null)
                        },
                        label = "Email",
                        placeholder = "you@example.com",
                        leadingIcon = Icons.Rounded.Email,
                        errorMessage = uiState.emailError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AuthPasswordField(
                        value = uiState.password,
                        onValueChange = { updated ->
                            uiState = uiState.copy(
                                password = updated,
                                passwordError = null,
                                confirmPasswordError = null
                            )
                        },
                        label = "Password",
                        placeholder = "Create a password",
                        isPasswordVisible = uiState.isPasswordVisible,
                        onTogglePasswordVisibility = {
                            uiState = uiState.copy(isPasswordVisible = !uiState.isPasswordVisible)
                        },
                        errorMessage = uiState.passwordError,
                        helperText = "At least 6 characters",
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AuthPasswordField(
                        value = uiState.confirmPassword,
                        onValueChange = { updated ->
                            uiState = uiState.copy(confirmPassword = updated, confirmPasswordError = null)
                        },
                        label = "Confirm Password",
                        placeholder = "Re-enter your password",
                        isPasswordVisible = uiState.isConfirmPasswordVisible,
                        onTogglePasswordVisibility = {
                            uiState = uiState.copy(
                                isConfirmPasswordVisible = !uiState.isConfirmPasswordVisible
                            )
                        },
                        errorMessage = uiState.confirmPasswordError,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = { submitSignUp() }
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    AuthPrimaryButton(
                        text = "Sign Up",
                        onClick = { submitSignUp() }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                AuthSwitchPrompt(
                    promptText = "Already have an account?",
                    actionText = "Sign In",
                    onActionClick = onNavigateToSignIn
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StarDecoration(size = 16.dp)
                    GameControllerIllustration()
                    CodeSymbolBadge(symbol = "</>")
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignUpScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        SignUpScreen()
    }
}
