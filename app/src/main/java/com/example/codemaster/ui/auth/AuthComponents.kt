package com.example.codemaster.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.R
import com.example.codemaster.ui.stages.  CodeSymbolBadge
import com.example.codemaster.ui.stages.SoftCloudShape
import com.example.codemaster.ui.stages.StarDecoration

internal val AuthPrimaryBlue = Color(0xFF4A90E2)
internal val AuthAccentBlue = Color(0xFF5B8DEF)
internal val AuthLavender = Color(0xFF9EA8F8)
internal val AuthNavyText = Color(0xFF1A2744)
internal val AuthMutedText = Color(0xFF64748B)
internal val AuthCardBg = Color(0xFFF3F7FF)
internal val AuthCardBorder = Color(0xFFDCE8FF)
internal val AuthFieldBorder = Color(0xFFCADBF7)
internal val AuthErrorRed = Color(0xFFE53935)

/**
 * Lightweight flat-2D decorative shapes placed behind the auth card.
 */
@Composable
fun BoxScope.AuthBackgroundDecorations() {
    SoftCloudShape(
        width = 92.dp,
        height = 42.dp,
        color = Color(0xFFEAF1FF),
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-18).dp, y = 28.dp)
    )
    SoftCloudShape(
        width = 80.dp,
        height = 36.dp,
        color = Color(0xFFF0EDFF),
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = 16.dp, y = 84.dp)
    )
    StarDecoration(
        size = 18.dp,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-36).dp, y = 94.dp)
    )
    CodeSymbolBadge(
        symbol = "{ }",
        modifier = Modifier
            .align(Alignment.TopStart)
            .offset(x = 22.dp, y = 32.dp)
    )
}

/**
 * Branded header featuring the Code Master logo, title, and playful subtitle.
 */
@Composable
fun AuthBrandHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val logoBorderBrush = Brush.linearGradient(listOf(AuthAccentBlue, AuthLavender))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier
                .size(88.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x335B8DEF),
                    spotColor = Color(0x335B8DEF)
                )
                .border(width = 3.5.dp, brush = logoBorderBrush, shape = CircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Code Master logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(5.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = AuthCardBg,
            modifier = Modifier.border(1.dp, AuthCardBorder, RoundedCornerShape(50))
        ) {
            Text(
                text = "CODE MASTER",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    color = AuthPrimaryBlue
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = AuthNavyText
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AuthMutedText,
                fontSize = 14.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Rounded light-blue card container for Sign In / Sign Up form fields.
 */
@Composable
fun AuthFormCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = AuthCardBg,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0x225B8DEF),
                spotColor = Color(0x225B8DEF)
            )
            .border(width = 1.dp, color = AuthCardBorder, shape = RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            content = content
        )
    }
}

/**
 * Reusable text input field styled to match Code Master's rounded flat-2D UI.
 */
@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    errorMessage: String?,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            label = { Text(text = label) },
            placeholder = { Text(text = placeholder, color = AuthMutedText.copy(alpha = 0.7f)) },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (errorMessage != null) AuthErrorRed else AuthPrimaryBlue
                )
            },
            isError = errorMessage != null,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                focusedBorderColor = AuthPrimaryBlue,
                unfocusedBorderColor = AuthFieldBorder,
                errorBorderColor = AuthErrorRed,
                focusedLabelColor = AuthPrimaryBlue,
                unfocusedLabelColor = AuthMutedText,
                focusedTextColor = AuthNavyText,
                unfocusedTextColor = AuthNavyText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AuthErrorRed,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

/**
 * Reusable password input field with show/hide visibility toggle and inline error display.
 */
@Composable
fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    errorMessage: String?,
    helperText: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            label = { Text(text = label) },
            placeholder = { Text(text = placeholder, color = AuthMutedText.copy(alpha = 0.7f)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (errorMessage != null) AuthErrorRed else AuthPrimaryBlue
                )
            },
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (isPasswordVisible) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = if (isPasswordVisible) "Hide password" else "Show password",
                        tint = AuthMutedText
                    )
                }
            },
            visualTransformation = if (isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            isError = errorMessage != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction
            ),
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                focusedBorderColor = AuthPrimaryBlue,
                unfocusedBorderColor = AuthFieldBorder,
                errorBorderColor = AuthErrorRed,
                focusedLabelColor = AuthPrimaryBlue,
                unfocusedLabelColor = AuthMutedText,
                focusedTextColor = AuthNavyText,
                unfocusedTextColor = AuthNavyText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AuthErrorRed,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(start = 6.dp)
            )
        } else if (helperText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AuthMutedText
                ),
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

/**
 * Inline error banner for backend authentication or registration failures.
 */
@Composable
fun AuthErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFEFEF),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, AuthErrorRed.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = AuthErrorRed,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AuthNavyText,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

/**
 * Primary action button for Sign In and Sign Up forms.
 */
@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthPrimaryBlue,
            contentColor = Color.White,
            disabledContainerColor = AuthPrimaryBlue.copy(alpha = 0.6f),
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(vertical = 15.dp),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x334A90E2),
                spotColor = Color(0x334A90E2)
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Text(
                text = text,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        }
    }
}

/**
 * Bottom prompt to switch between Sign In and Sign Up screens.
 */
@Composable
fun AuthSwitchPrompt(
    promptText: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = promptText,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AuthMutedText
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = actionText,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AuthPrimaryBlue,
                fontWeight = FontWeight.ExtraBold
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}
