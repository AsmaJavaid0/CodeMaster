package com.example.codemaster.ui.variables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val VariablesPrimaryBlue = Color(0xFF4A90E2)
val VariablesLightBlueBg = Color(0xFFF2F7FF)
val VariablesLavender = Color(0xFFDCCBFA)
val VariablesGreen = Color(0xFF55B95F)
val VariablesYellow = Color(0xFFFFE5A3)
val VariablesCoral = Color(0xFFFF6868)
val VariablesNavyText = Color(0xFF192C50)

/**
 * Top bar with Home button, "Variables" title, "Stage X of Y" label,
 * and a 5-segment horizontal progress indicator.
 */
@Composable
fun VariablesTopBar(
    onHomeClick: () -> Unit,
    currentStage: Int = 1,
    totalStages: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onHomeClick,
                modifier = Modifier
                    .size(42.dp)
                    .background(VariablesLightBlueBg, CircleShape)
                    .border(1.dp, Color(0xFFD9E8FC), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Home",
                    tint = VariablesPrimaryBlue
                )
            }

            Text(
                text = "Variables",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = VariablesNavyText
                )
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = VariablesLightBlueBg,
                modifier = Modifier.border(1.dp, Color(0xFFD9E8FC), RoundedCornerShape(50))
            ) {
                Text(
                    text = "Stage $currentStage of $totalStages",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = VariablesPrimaryBlue
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            for (segment in 1..totalStages) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (segment <= currentStage) VariablesPrimaryBlue
                            else Color(0xFFE3ECF8)
                        )
                )
            }
        }
    }
}

/**
 * Compact mission header paired with an interactive, floaty robot mascot.
 * Tapping the robot opens the centered scroll dialog over a blurred background.
 */
@Composable
fun InteractiveRobotHeader(
    missionTitle: String = "Your Mission",
    missionSubtitle: String,
    isScrollOpen: Boolean,
    onToggleScroll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "robotFloat")
    val floatOffsetY by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val tiltAngle by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )
    val badgeScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgePulse"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = missionTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = VariablesNavyText
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = missionSubtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = VariablesNavyText.copy(alpha = 0.78f),
                    fontSize = 13.5.sp
                )
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleScroll
            )
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                RobotMascotIllustration(
                    modifier = Modifier
                        .size(64.dp)
                        .offset(y = floatOffsetY.dp)
                        .rotate(tiltAngle)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isScrollOpen) VariablesPrimaryBlue else VariablesYellow,
                    modifier = Modifier
                        .scale(if (isScrollOpen) 1f else badgeScale)
                        .shadow(3.dp, RoundedCornerShape(50))
                        .border(1.dp, Color.White, RoundedCornerShape(50))
                ) {
                    Text(
                        text = if (isScrollOpen) "Open" else "Tap me!",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isScrollOpen) Color.White else VariablesNavyText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Centered mini scroll dialog displayed over a blurred/dimmed activity overlay.
 */
@Composable
fun ScrollExplanationOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220)),
        exit = fadeOut(animationSpec = tween(200))
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66192C50))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.86f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ) + fadeIn(),
                exit = scaleOut(targetScale = 0.9f) + fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {} // Consume clicks inside the scroll card
                        )
                ) {
                    // Top scroll roller
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.96f)
                            .height(12.dp)
                            .shadow(4.dp, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .background(VariablesPrimaryBlue)
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = VariablesLightBlueBg,
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .shadow(12.dp, RoundedCornerShape(6.dp))
                            .border(1.5.dp, Color(0xFFD5E6FC), RoundedCornerShape(6.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            content()

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VariablesPrimaryBlue,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Got it!",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    // Bottom scroll roller
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.96f)
                            .height(12.dp)
                            .shadow(4.dp, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .background(VariablesPrimaryBlue)
                    )
                }
            }
        }
    }
}

/**
 * Small decorative flat-2D robot mascot drawn with Compose Canvas.
 */
@Composable
private fun RobotMascotIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawLine(
            color = VariablesPrimaryBlue,
            start = Offset(w * 0.5f, h * 0.10f),
            end = Offset(w * 0.5f, h * 0.24f),
            strokeWidth = w * 0.06f
        )
        drawCircle(
            color = VariablesYellow,
            radius = w * 0.085f,
            center = Offset(w * 0.5f, h * 0.10f)
        )

        drawCircle(
            color = VariablesPrimaryBlue,
            radius = w * 0.10f,
            center = Offset(w * 0.14f, h * 0.54f)
        )
        drawCircle(
            color = VariablesPrimaryBlue,
            radius = w * 0.10f,
            center = Offset(w * 0.86f, h * 0.54f)
        )

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            color = VariablesPrimaryBlue,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.055f)
        )

        drawRoundRect(
            color = VariablesNavyText,
            topLeft = Offset(w * 0.26f, h * 0.36f),
            size = Size(w * 0.48f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.06f,
            center = Offset(w * 0.40f, h * 0.50f)
        )
        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.06f,
            center = Offset(w * 0.60f, h * 0.50f)
        )
    }
}

/**
 * Reusable 3D-style colorful open storage box supporting multiple placed items
 * sitting on top / peeking out of the open box mouth.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpenStorageBox(
    label: String,
    subtitle: String? = null,
    baseContainerColor: Color,
    baseAccentColor: Color,
    validationState: BoxValidationState,
    isHoveredTarget: Boolean,
    isEmpty: Boolean,
    placedContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent by animateColorAsState(
        targetValue = when {
            isHoveredTarget -> VariablesPrimaryBlue
            validationState == BoxValidationState.CORRECT -> VariablesGreen
            validationState == BoxValidationState.INCORRECT -> VariablesCoral
            else -> baseAccentColor
        },
        label = "openBoxAccent"
    )

    val boxFill by animateColorAsState(
        targetValue = when (validationState) {
            BoxValidationState.CORRECT -> Color(0xFFBCECCB)
            BoxValidationState.INCORRECT -> Color(0xFFFFD5D5)
            BoxValidationState.NEUTRAL -> baseContainerColor
        },
        label = "openBoxFill"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isHoveredTarget -> 1.04f
            validationState == BoxValidationState.CORRECT -> 1.025f
            else -> 1f
        },
        label = "openBoxScale"
    )

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 166.dp)
    ) {
        // Open box flaps + shaded hollow interior drawn behind the peeking items
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height
            val mouthTop = h * 0.06f
            val mouthBottom = h * 0.30f

            val interiorPath = Path().apply {
                moveTo(w * 0.12f, mouthBottom)
                lineTo(w * 0.20f, mouthTop)
                lineTo(w * 0.80f, mouthTop)
                lineTo(w * 0.88f, mouthBottom)
                close()
            }
            drawPath(path = interiorPath, color = activeAccent.copy(alpha = 0.32f))

            val leftFlap = Path().apply {
                moveTo(w * 0.12f, mouthBottom)
                lineTo(w * 0.02f, mouthTop + h * 0.06f)
                lineTo(w * 0.14f, mouthTop - h * 0.02f)
                lineTo(w * 0.20f, mouthTop)
                close()
            }
            drawPath(leftFlap, color = boxFill)
            drawPath(leftFlap, color = activeAccent, style = Stroke(width = 1.8.dp.toPx()))

            val rightFlap = Path().apply {
                moveTo(w * 0.88f, mouthBottom)
                lineTo(w * 0.98f, mouthTop + h * 0.06f)
                lineTo(w * 0.86f, mouthTop - h * 0.02f)
                lineTo(w * 0.80f, mouthTop)
                close()
            }
            drawPath(rightFlap, color = boxFill)
            drawPath(rightFlap, color = activeAccent, style = Stroke(width = 1.8.dp.toPx()))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top open mouth where placed items sit peeking out
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .defaultMinSize(minHeight = 68.dp)
                    .padding(top = 6.dp, bottom = 4.dp)
            ) {
                if (isEmpty) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRoundRect(
                                color = activeAccent.copy(alpha = if (isHoveredTarget) 0.95f else 0.55f),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                )
                            )
                        }
                        Text(
                            text = if (isHoveredTarget) "Drop in!" else "Drop values here",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = VariablesNavyText.copy(alpha = 0.55f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        placedContent()
                    }
                }
            }

            // Front 3D box face with pinned label sticker
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(82.dp)
                    .shadow(
                        5.dp,
                        RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp, topStart = 6.dp, topEnd = 6.dp)
                    )
                    .clip(
                        RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp, topStart = 6.dp, topEnd = 6.dp)
                    )
                    .background(boxFill)
                    .border(
                        width = 2.2.dp,
                        color = activeAccent,
                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp, topStart = 6.dp, topEnd = 6.dp)
                    )
                    .padding(horizontal = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    modifier = Modifier
                        .shadow(2.dp, RoundedCornerShape(10.dp))
                        .border(1.4.dp, activeAccent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = label,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = VariablesNavyText,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VariablesNavyText.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Rounded value card chip that matches the app's color palette and supports
 * placed-in-box styling (validation border + optional remove tap).
 */
@Composable
fun ValueCardChip(
    card: ValueCard,
    isDragging: Boolean = false,
    validationState: BoxValidationState = BoxValidationState.NEUTRAL,
    showRemoveHint: Boolean = false,
    onRemoveClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val baseFill = when (card.category) {
        ValueCategory.NAME -> Color(0xFFEAF3FF)
        ValueCategory.AGE -> Color(0xFFF3EDFE)
        ValueCategory.SCORE -> Color(0xFFFFF5D6)
    }
    val fill = when (validationState) {
        BoxValidationState.CORRECT -> Color(0xFFE2F5E5)
        BoxValidationState.INCORRECT -> Color(0xFFFFE5E5)
        BoxValidationState.NEUTRAL -> baseFill
    }
    val baseBorder = when (card.category) {
        ValueCategory.NAME -> VariablesPrimaryBlue.copy(alpha = 0.55f)
        ValueCategory.AGE -> Color(0xFF9C7CE8).copy(alpha = 0.55f)
        ValueCategory.SCORE -> Color(0xFFE0A82E).copy(alpha = 0.65f)
    }
    val border = when (validationState) {
        BoxValidationState.CORRECT -> VariablesGreen
        BoxValidationState.INCORRECT -> VariablesCoral
        BoxValidationState.NEUTRAL -> baseBorder
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = fill,
        modifier = modifier
            .shadow(
                elevation = if (isDragging) 12.dp else 2.dp,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = if (validationState != BoxValidationState.NEUTRAL) 2.dp else 1.5.dp,
                color = border,
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (onRemoveClick != null) Modifier.clickable { onRemoveClick() } else Modifier
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(
                horizontal = if (showRemoveHint) 9.dp else 15.dp,
                vertical = if (showRemoveHint) 6.dp else 9.dp
            )
        ) {
            Text(
                text = card.label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (showRemoveHint) 13.sp else 15.sp,
                    color = VariablesNavyText
                )
            )
            if (showRemoveHint) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove",
                    tint = VariablesNavyText.copy(alpha = 0.5f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
