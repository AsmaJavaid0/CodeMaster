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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.codemaster.data.repository.AuthenticatedUser
import com.example.codemaster.ui.stages.CodeSymbolBadge
import com.example.codemaster.ui.stages.GameControllerIllustration
import com.example.codemaster.ui.stages.StarDecoration
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Stateful Sign Up screen connected to [SignUpViewModel] and Room SQLite registration.
 */
@Composable
fun SignUpScreen(
    viewModel: SignUpViewModel,
    onSignUpSuccess: (AuthenticatedUser) -> Unit,
    onNavigateToSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.authenticatedUser) {
        val user = uiState.authenticatedUser
        if (user != null) {
            viewModel.consumeAuthenticatedUser()
            onSignUpSuccess(user)
        }
    }

    SignUpContent(
        uiState = uiState,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onToggleConfirmPasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
        onSubmitSignUp = viewModel::submitSignUp,
        onNavigateToSignIn = onNavigateToSignIn,
        modifier = modifier
    )
}

/**
 * Stateless Sign Up layout for clean rendering and Android Studio previews.
 */
@Composable
fun SignUpContent(
    uiState: SignUpUiState,
    onDisplayNameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onConfirmPasswordChange: (String) -> Unit = {},
    onTogglePasswordVisibility: () -> Unit = {},
    onToggleConfirmPasswordVisibility: () -> Unit = {},
    onSubmitSignUp: () -> Unit = {},
    onNavigateToSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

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
                        enabled = !uiState.isLoading,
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
                    if (uiState.authError != null) {
                        AuthErrorBanner(message = uiState.authError)
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    AuthTextField(
                        value = uiState.displayName,
                        onValueChange = onDisplayNameChange,
                        label = "Full Name",
                        placeholder = "e.g. Sara Ali",
                        leadingIcon = Icons.Rounded.Person,
                        errorMessage = uiState.displayNameError,
                        enabled = !uiState.isLoading,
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
                        onValueChange = onEmailChange,
                        label = "Email",
                        placeholder = "you@example.com",
                        leadingIcon = Icons.Rounded.Email,
                        errorMessage = uiState.emailError,
                        enabled = !uiState.isLoading,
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
                        onValueChange = onPasswordChange,
                        label = "Password",
                        placeholder = "Create a password",
                        isPasswordVisible = uiState.isPasswordVisible,
                        onTogglePasswordVisibility = onTogglePasswordVisibility,
                        errorMessage = uiState.passwordError,
                        helperText = "At least 6 characters",
                        enabled = !uiState.isLoading,
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AuthPasswordField(
                        value = uiState.confirmPassword,
                        onValueChange = onConfirmPasswordChange,
                        label = "Confirm Password",
                        placeholder = "Re-enter your password",
                        isPasswordVisible = uiState.isConfirmPasswordVisible,
                        onTogglePasswordVisibility = onToggleConfirmPasswordVisibility,
                        errorMessage = uiState.confirmPasswordError,
                        enabled = !uiState.isLoading,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onSubmitSignUp()
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    AuthPrimaryButton(
                        text = "Sign Up",
                        isLoading = uiState.isLoading,
                        onClick = {
                            focusManager.clearFocus()
                            onSubmitSignUp()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                AuthSwitchPrompt(
                    promptText = "Already have an account?",
                    actionText = "Sign In",
                    onActionClick = {
                        if (!uiState.isLoading) onNavigateToSignIn()
                    }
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
        SignUpContent(uiState = SignUpUiState())
    }
}
