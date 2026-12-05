package com.example.codemaster.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.codemaster.data.repository.AuthResult
import com.example.codemaster.data.repository.AuthenticatedUser
import com.example.codemaster.ui.stages.CodeSymbolBadge
import com.example.codemaster.ui.stages.GameControllerIllustration
import com.example.codemaster.ui.stages.StarDecoration
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlinx.coroutines.launch

/**
 * Stateful Sign In screen connected to [SignInViewModel] and Room SQLite authentication.
 */
@Composable
fun SignInScreen(
    viewModel: SignInViewModel,
    onSignInSuccess: (user: AuthenticatedUser, rememberMe: Boolean) -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.authenticatedUser) {
        val user = uiState.authenticatedUser
        if (user != null) {
            viewModel.consumeAuthenticatedUser()
            onSignInSuccess(user, uiState.rememberMe)
        }
    }

    SignInContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
        onRememberMeChange = viewModel::onRememberMeChange,
        onSubmitSignIn = viewModel::submitSignIn,
        onForgotPasswordClick = { showForgotPasswordDialog = true },
        onNavigateToSignUp = onNavigateToSignUp,
        modifier = modifier
    )

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            initialEmail = uiState.email,
            onDismiss = { showForgotPasswordDialog = false },
            onResetPassword = { email, newPassword, onError ->
                viewModel.resetPassword(email, newPassword) { result ->
                    when (result) {
                        is AuthResult.Success -> {
                            showForgotPasswordDialog = false
                            viewModel.onEmailChange(email)
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar("Password updated for $email. Please sign in.")
                            }
                        }
                        is AuthResult.Error -> onError(result.message)
                    }
                }
            }
        )
    }
}

/**
 * Stateless Sign In layout for clean rendering and Android Studio previews.
 */
@Composable
fun SignInContent(
    uiState: SignInUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onEmailChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onTogglePasswordVisibility: () -> Unit = {},
    onRememberMeChange: (Boolean) -> Unit = {},
    onSubmitSignIn: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                AuthBrandHeader(
                    title = "Welcome Back!",
                    subtitle = "Sign in to continue your coding adventure."
                )

                Spacer(modifier = Modifier.height(24.dp))

                AuthFormCard {
                    if (uiState.authError != null) {
                        AuthErrorBanner(message = uiState.authError)
                        Spacer(modifier = Modifier.height(14.dp))
                    }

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
                        placeholder = "Enter your password",
                        isPasswordVisible = uiState.isPasswordVisible,
                        onTogglePasswordVisibility = onTogglePasswordVisibility,
                        errorMessage = uiState.passwordError,
                        enabled = !uiState.isLoading,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onSubmitSignIn()
                            }
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !uiState.isLoading) {
                                    onRememberMeChange(!uiState.rememberMe)
                                }
                                .padding(end = 8.dp)
                        ) {
                            Checkbox(
                                checked = uiState.rememberMe,
                                onCheckedChange = onRememberMeChange,
                                enabled = !uiState.isLoading,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = AuthPrimaryBlue,
                                    uncheckedColor = AuthMutedText
                                )
                            )
                            Text(
                                text = "Remember me",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = AuthNavyText,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        TextButton(
                            onClick = onForgotPasswordClick,
                            enabled = !uiState.isLoading
                        ) {
                            Text(
                                text = "Forgot password?",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = AuthPrimaryBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    AuthPrimaryButton(
                        text = "Sign In",
                        isLoading = uiState.isLoading,
                        onClick = {
                            focusManager.clearFocus()
                            onSubmitSignIn()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                AuthSwitchPrompt(
                    promptText = "Don't have an account?",
                    actionText = "Sign Up",
                    onActionClick = {
                        if (!uiState.isLoading) onNavigateToSignUp()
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
            }
        }
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onResetPassword: (email: String, newPassword: String, onError: (String) -> Unit) -> Unit
) {
    var resetEmail by remember { mutableStateOf(initialEmail) }
    var newPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var resetEmailError by remember { mutableStateOf<String?>(null) }
    var newPasswordError by remember { mutableStateOf<String?>(null) }
    var backendError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    fun submitReset() {
        val emailErr = AuthValidators.validateEmail(resetEmail)
        val passErr = AuthValidators.validateSignUpPassword(newPassword)
        resetEmailError = emailErr
        newPasswordError = passErr
        backendError = null

        if (emailErr == null && passErr == null && !isSubmitting) {
            isSubmitting = true
            onResetPassword(resetEmail.trim(), newPassword) { err ->
                isSubmitting = false
                backendError = err
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = Color.White,
        title = {
            Text(
                text = "Reset Password",
                fontWeight = FontWeight.ExtraBold,
                color = AuthNavyText
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter your account email and choose a new password.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AuthMutedText)
                )
                if (backendError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    AuthErrorBanner(message = backendError.orEmpty())
                }
                Spacer(modifier = Modifier.height(12.dp))
                AuthTextField(
                    value = resetEmail,
                    onValueChange = { updated ->
                        resetEmail = updated
                        resetEmailError = null
                        backendError = null
                    },
                    label = "Email",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.Email,
                    errorMessage = resetEmailError,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                AuthPasswordField(
                    value = newPassword,
                    onValueChange = { updated ->
                        newPassword = updated
                        newPasswordError = null
                        backendError = null
                    },
                    label = "New Password",
                    placeholder = "At least 6 characters",
                    isPasswordVisible = isPasswordVisible,
                    onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
                    errorMessage = newPasswordError,
                    enabled = !isSubmitting,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { submitReset() })
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { submitReset() },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthPrimaryBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = if (isSubmitting) "Updating..." else "Update", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text(text = "Cancel", color = AuthMutedText)
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignInScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        SignInContent(uiState = SignInUiState())
    }
}
