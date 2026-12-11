package com.example.codemaster.ui.variables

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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Scroll content for Stage 2: shows the intro title and the 4 data-type rows
 * inside the centered scroll dialog when the floating robot is tapped.
 */
@Composable
fun DataTypesScrollContent(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Sort the Data in Datatypes!",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = VariablesNavyText
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Different data types hold different kinds of information.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = VariablesNavyText.copy(alpha = 0.8f),
                fontSize = 12.5.sp
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Learn Before You Play",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                color = VariablesNavyText
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE2ECFA), RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                DataTypeBox.entries.forEachIndexed { index, type ->
                    DataTypeExplanationRow(type = type)
                    if (index < DataTypeBox.entries.lastIndex) {
                        HorizontalDivider(
                            color = Color(0xFFF0F4FA),
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DataTypeExplanationRow(type: DataTypeBox) {
    val badgeSymbol = when (type) {
        DataTypeBox.INT -> "123"
        DataTypeBox.FLOAT -> "3.5"
        DataTypeBox.BOOL -> "✓/✕"
        DataTypeBox.STRING -> "\"Ab\""
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(type.containerColor)
                .border(1.dp, type.accentColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            Text(
                text = badgeSymbol,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp,
                color = VariablesNavyText
            )
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = type.containerColor
        ) {
            Text(
                text = type.typeName,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = VariablesNavyText,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }

        Text(
            text = type.explanation,
            style = MaterialTheme.typography.bodySmall.copy(
                color = VariablesNavyText.copy(alpha = 0.85f),
                fontSize = 12.sp,
                lineHeight = 15.sp
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Draggable value card for Stage 2, supporting numeric/text chips as well as
 * tick (true) and cross (false) boolean cards.
 */
@Composable
fun DataValueChip(
    card: DataValueCard,
    isDragging: Boolean = false,
    validationState: BoxValidationState = BoxValidationState.NEUTRAL,
    showRemoveHint: Boolean = false,
    onRemoveClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val baseFill = when (card.expectedType) {
        DataTypeBox.INT -> Color(0xFFEAF3FF)
        DataTypeBox.FLOAT -> Color(0xFFFFF5D6)
        DataTypeBox.BOOL -> Color(0xFFEAF8EC)
        DataTypeBox.STRING -> Color(0xFFF3EDFE)
    }
    val fill = when (validationState) {
        BoxValidationState.CORRECT -> Color(0xFFE2F5E5)
        BoxValidationState.INCORRECT -> Color(0xFFFFE5E5)
        BoxValidationState.NEUTRAL -> baseFill
    }
    val border = when (validationState) {
        BoxValidationState.CORRECT -> VariablesGreen
        BoxValidationState.INCORRECT -> VariablesCoral
        BoxValidationState.NEUTRAL -> card.expectedType.accentColor.copy(alpha = 0.6f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = fill,
        modifier = modifier
            .shadow(elevation = if (isDragging) 12.dp else 2.dp, shape = RoundedCornerShape(12.dp))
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
                horizontal = if (showRemoveHint) 9.dp else 12.dp,
                vertical = if (showRemoveHint) 6.dp else 8.dp
            )
        ) {
            when (card.kind) {
                DataValueKind.BOOL_TRUE -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(VariablesGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "True",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = card.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (showRemoveHint) 12.5.sp else 14.sp,
                        color = VariablesNavyText
                    )
                }

                DataValueKind.BOOL_FALSE -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(VariablesCoral)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "False",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = card.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (showRemoveHint) 12.5.sp else 14.sp,
                        color = VariablesNavyText
                    )
                }

                DataValueKind.TEXT -> {
                    Text(
                        text = card.label,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (showRemoveHint) 12.5.sp else 14.sp,
                        color = VariablesNavyText
                    )
                }
            }

            if (showRemoveHint) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove",
                    tint = VariablesNavyText.copy(alpha = 0.45f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
