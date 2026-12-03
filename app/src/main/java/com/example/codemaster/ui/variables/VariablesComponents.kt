package com.example.codemaster.ui.variables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextOverflow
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
 * Top bar with Home button, "Variables" title, "Stage 1 of 5" label,
 * and a 5-segment progress indicator with the first segment highlighted.
 */
@Composable
fun VariablesTopBar(
    onHomeClick: () -> Unit,
    currentStage: Int = 1,
    totalStages: Int = 5,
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
 * Light-blue intro card explaining the storage-box analogy with a small robot mascot
 * and speech bubble.
 */
@Composable
fun IntroMascotCard(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = VariablesLightBlueBg,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0x1A4A90E2),
                spotColor = Color(0x1A4A90E2)
            )
            .border(1.dp, Color(0xFFD7E7FC), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "The Storage Boxes!",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = VariablesNavyText
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Learn how variables store information.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = VariablesNavyText.copy(alpha = 0.78f),
                    fontSize = 14.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RobotMascotIllustration(modifier = Modifier.size(56.dp))

                Surface(
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 16.dp,
                        bottomEnd = 16.dp,
                        bottomStart = 16.dp
                    ),
                    color = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFFDCE9FB), RoundedCornerShape(
                            topStart = 4.dp,
                            topEnd = 16.dp,
                            bottomEnd = 16.dp,
                            bottomStart = 16.dp
                        ))
                ) {
                    Text(
                        text = "\"A variable is like a box. It has a name and stores something inside!\"",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = VariablesNavyText,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                            fontSize = 12.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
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

        // Antenna
        drawLine(
            color = VariablesPrimaryBlue,
            start = Offset(w * 0.5f, h * 0.10f),
            end = Offset(w * 0.5f, h * 0.24f),
            strokeWidth = w * 0.06f
        )
        drawCircle(
            color = VariablesYellow,
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.10f)
        )

        // Ears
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

        // Head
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
            style = Stroke(width = w * 0.05f)
        )

        // Visor
        drawRoundRect(
            color = VariablesNavyText,
            topLeft = Offset(w * 0.26f, h * 0.36f),
            size = Size(w * 0.48f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        // Eyes
        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.055f,
            center = Offset(w * 0.40f, h * 0.50f)
        )
        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.055f,
            center = Offset(w * 0.60f, h * 0.50f)
        )
    }
}

/**
 * Labeled storage container acting as a drop target for a variable value.
 */
@Composable
fun StorageBoxCard(
    boxType: StorageBoxType,
    placedCard: ValueCard?,
    validationState: BoxValidationState,
    isHoveredTarget: Boolean,
    onClearPlacedCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetBorderColor = when {
        isHoveredTarget -> VariablesPrimaryBlue
        validationState == BoxValidationState.CORRECT -> VariablesGreen
        validationState == BoxValidationState.INCORRECT -> VariablesCoral
        else -> boxType.accentColor.copy(alpha = 0.6f)
    }
    val borderColor by animateColorAsState(targetValue = targetBorderColor, label = "boxBorder")

    val targetContainerColor = when (validationState) {
        BoxValidationState.CORRECT -> Color(0xFFEAF8EC)
        BoxValidationState.INCORRECT -> Color(0xFFFFEFEF)
        BoxValidationState.NEUTRAL -> boxType.containerColor
    }
    val containerColor by animateColorAsState(targetValue = targetContainerColor, label = "boxBg")

    val scale by animateFloatAsState(
        targetValue = if (isHoveredTarget || validationState == BoxValidationState.CORRECT) 1.03f else 1f,
        label = "boxScale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isHoveredTarget) 8.dp else 3.dp,
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = if (isHoveredTarget || validationState != BoxValidationState.NEUTRAL) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            StorageBoxIllustration(
                accentColor = when (validationState) {
                    BoxValidationState.CORRECT -> VariablesGreen
                    BoxValidationState.INCORRECT -> VariablesCoral
                    BoxValidationState.NEUTRAL -> boxType.accentColor
                },
                modifier = Modifier.size(44.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Variable name tag
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = boxType.accentColor.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp)
                )
            ) {
                Text(
                    text = boxType.variableName,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = VariablesNavyText,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Drop slot area
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.85f))
                    .then(
                        if (placedCard == null) {
                            Modifier
                        } else {
                            Modifier.clickable { onClearPlacedCard() }
                        }
                    )
            ) {
                if (placedCard == null) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = borderColor.copy(alpha = 0.65f),
                            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        )
                    }
                    Text(
                        text = if (isHoveredTarget) "Drop!" else "Drop here",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VariablesNavyText.copy(alpha = 0.45f)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = placedCard.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = VariablesNavyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove value",
                            tint = VariablesNavyText.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Simple flat 2D open storage box illustration drawn with Compose Canvas.
 */
@Composable
private fun StorageBoxIllustration(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left & right open flaps
        val leftFlap = Path().apply {
            moveTo(w * 0.16f, h * 0.34f)
            lineTo(w * 0.06f, h * 0.18f)
            lineTo(w * 0.46f, h * 0.18f)
            lineTo(w * 0.50f, h * 0.34f)
            close()
        }
        val rightFlap = Path().apply {
            moveTo(w * 0.50f, h * 0.34f)
            lineTo(w * 0.54f, h * 0.18f)
            lineTo(w * 0.94f, h * 0.18f)
            lineTo(w * 0.84f, h * 0.34f)
            close()
        }
        drawPath(leftFlap, color = accentColor.copy(alpha = 0.55f))
        drawPath(rightFlap, color = accentColor.copy(alpha = 0.72f))

        // Main box body
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.72f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )

        // Front label strip
        drawRoundRect(
            color = Color.White.copy(alpha = 0.88f),
            topLeft = Offset(w * 0.28f, h * 0.52f),
            size = Size(w * 0.44f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
    }
}

/**
 * Rounded value card chip that matches the app's color palette.
 */
@Composable
fun ValueCardChip(
    card: ValueCard,
    isDragging: Boolean = false,
    modifier: Modifier = Modifier
) {
    val chipColor = when (card.category) {
        ValueCategory.NAME -> Color(0xFFEAF3FF)
        ValueCategory.AGE -> Color(0xFFF3EDFE)
        ValueCategory.SCORE -> Color(0xFFFFF5D6)
    }
    val borderColor = when (card.category) {
        ValueCategory.NAME -> VariablesPrimaryBlue.copy(alpha = 0.55f)
        ValueCategory.AGE -> Color(0xFF9C7CE8).copy(alpha = 0.55f)
        ValueCategory.SCORE -> Color(0xFFE0A82E).copy(alpha = 0.65f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = chipColor,
        modifier = modifier
            .shadow(
                elevation = if (isDragging) 12.dp else 2.dp,
                shape = RoundedCornerShape(14.dp)
            )
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
    ) {
        Text(
            text = card.label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = VariablesNavyText
            ),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}
