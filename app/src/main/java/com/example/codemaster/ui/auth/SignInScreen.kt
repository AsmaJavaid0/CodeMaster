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
import androidx.compose.foundation.layout.width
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
import com.example.codemaster.ui.stages.CodeSymbolBadge
import com.example.codemaster.ui.stages.GameControllerIllustration
import com.example.codemaster.ui.stages.StarDecoration
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlinx.coroutines.launch

/**
 * Frontend Sign In screen styled to match Code Master's flat-2D playful UI.
 */
@Composable
fun SignInScreen(
    onSignInSuccess: (playerName: String) -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var uiState by remember { mutableStateOf(SignInUiState()) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun submitSignIn() {
        focusManager.clearFocus()
        val emailError = AuthValidators.validateEmail(uiState.email)
        val passwordError = AuthValidators.validateSignInPassword(uiState.password)
        uiState = uiState.copy(
            emailError = emailError,
            passwordError = passwordError
        )
        if (emailError == null && passwordError == null) {
            onSignInSuccess(AuthValidators.displayNameFromEmail(uiState.email))
        }
    }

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
                            uiState = uiState.copy(password = updated, passwordError = null)
                        },
                        label = "Password",
                        placeholder = "Enter your password",
                        isPasswordVisible = uiState.isPasswordVisible,
                        onTogglePasswordVisibility = {
                            uiState = uiState.copy(isPasswordVisible = !uiState.isPasswordVisible)
                        },
                        errorMessage = uiState.passwordError,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = { submitSignIn() }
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
                                .clickable {
                                    uiState = uiState.copy(rememberMe = !uiState.rememberMe)
                                }
                                .padding(end = 8.dp)
                        ) {
                            Checkbox(
                                checked = uiState.rememberMe,
                                onCheckedChange = { checked ->
                                    uiState = uiState.copy(rememberMe = checked)
                                },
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

                        TextButton(onClick = { showForgotPasswordDialog = true }) {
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
                        onClick = { submitSignIn() }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                AuthSwitchPrompt(
                    promptText = "Don't have an account?",
                    actionText = "Sign Up",
                    onActionClick = onNavigateToSignUp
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

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            initialEmail = uiState.email,
            onDismiss = { showForgotPasswordDialog = false },
            onSendReset = { email ->
                showForgotPasswordDialog = false
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar("Reset instructions preview sent to $email")
                }
            }
        )
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSendReset: (String) -> Unit
) {
    var resetEmail by remember { mutableStateOf(initialEmail) }
    var resetEmailError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                    text = "Enter your email address and we'll preview a password reset prompt.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = AuthMutedText)
                )
                Spacer(modifier = Modifier.height(12.dp))
                AuthTextField(
                    value = resetEmail,
                    onValueChange = { updated ->
                        resetEmail = updated
                        resetEmailError = null
                    },
                    label = "Email",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.Email,
                    errorMessage = resetEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val error = AuthValidators.validateEmail(resetEmail)
                            if (error != null) {
                                resetEmailError = error
                            } else {
                                onSendReset(resetEmail.trim())
                            }
                        }
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val error = AuthValidators.validateEmail(resetEmail)
                    if (error != null) {
                        resetEmailError = error
                    } else {
                        onSendReset(resetEmail.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthPrimaryBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Send Link", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = AuthMutedText)
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignInScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        SignInScreen()
    }
}
