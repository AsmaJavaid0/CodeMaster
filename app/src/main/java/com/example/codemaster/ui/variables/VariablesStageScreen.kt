package com.example.codemaster.ui.variables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlin.math.roundToInt

/**
 * Interactive Stage 1 screen teaching programming variables using the storage-box analogy.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VariablesStageScreen(
    onHomeClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var availableCards by remember { mutableStateOf(defaultValueCards()) }
    val placedCards = remember { mutableStateMapOf<StorageBoxType, ValueCard?>() }
    val validationStates = remember { mutableStateMapOf<StorageBoxType, BoxValidationState>() }

    var isAllCorrect by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var showStage2Placeholder by remember { mutableStateOf(false) }

    // Drag-and-drop tracking in root coordinates
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val boxBoundsInRoot = remember { mutableStateMapOf<StorageBoxType, Rect>() }
    var activeDragCard by remember { mutableStateOf<ValueCard?>(null) }
    var dragCardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredBox by remember { mutableStateOf<StorageBoxType?>(null) }

    fun clearValidationFeedback() {
        validationStates.clear()
        feedbackMessage = null
        isAllCorrect = false
    }

    fun placeCardInBox(card: ValueCard, targetBox: StorageBoxType) {
        val previous = placedCards[targetBox]
        val updatedAvailable = availableCards.toMutableList()
        updatedAvailable.removeAll { it.id == card.id }
        if (previous != null) {
            updatedAvailable.add(previous)
        }
        availableCards = updatedAvailable.sortedBy { it.id }
        placedCards[targetBox] = card
        clearValidationFeedback()
    }

    fun returnCardFromBox(boxType: StorageBoxType) {
        val removed = placedCards.remove(boxType) ?: return
        availableCards = (availableCards + removed).sortedBy { it.id }
        clearValidationFeedback()
    }

    fun checkAnswers() {
        var allCorrect = true
        StorageBoxType.entries.forEach { box ->
            val placed = placedCards[box]
            val isBoxCorrect = placed != null && placed.category == box.expectedCategory
            validationStates[box] = if (isBoxCorrect) {
                BoxValidationState.CORRECT
            } else {
                allCorrect = false
                BoxValidationState.INCORRECT
            }
        }
        isAllCorrect = allCorrect
        feedbackMessage = if (allCorrect) {
            "Excellent! You understand variables!"
        } else {
            "Not quite! Try again."
        }
    }

    fun resetGame() {
        placedCards.clear()
        availableCards = defaultValueCards()
        clearValidationFeedback()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
    ) {
        Scaffold(
            containerColor = Color.White,
            topBar = {
                VariablesTopBar(onHomeClick = onHomeClick)
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                IntroMascotCard()

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Your Mission",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = VariablesNavyText
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Drag each value into its matching storage box.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = VariablesNavyText.copy(alpha = 0.78f),
                        fontSize = 14.sp
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Three storage boxes (horizontal row on normal phones, wraps on very narrow screens)
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val useHorizontalRow = maxWidth >= 300.dp
                    if (useHorizontalRow) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StorageBoxType.entries.forEach { boxType ->
                                StorageBoxCard(
                                    boxType = boxType,
                                    placedCard = placedCards[boxType],
                                    validationState = validationStates[boxType] ?: BoxValidationState.NEUTRAL,
                                    isHoveredTarget = hoveredBox == boxType,
                                    onClearPlacedCard = { returnCardFromBox(boxType) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .onGloballyPositioned { coords ->
                                            boxBoundsInRoot[boxType] = coords.boundsInRoot()
                                        }
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StorageBoxType.entries.forEach { boxType ->
                                StorageBoxCard(
                                    boxType = boxType,
                                    placedCard = placedCards[boxType],
                                    validationState = validationStates[boxType] ?: BoxValidationState.NEUTRAL,
                                    isHoveredTarget = hoveredBox == boxType,
                                    onClearPlacedCard = { returnCardFromBox(boxType) },
                                    modifier = Modifier
                                        .width(136.dp)
                                        .onGloballyPositioned { coords ->
                                            boxBoundsInRoot[boxType] = coords.boundsInRoot()
                                        }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Available Values",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = VariablesNavyText
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VariablesLightBlueBg.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE0ECFC), RoundedCornerShape(18.dp))
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        availableCards.forEach { card ->
                            var chipTopLeftInRoot by remember(card.id) { mutableStateOf(Offset.Zero) }
                            val isBeingDragged = activeDragCard?.id == card.id

                            ValueCardChip(
                                card = card,
                                modifier = Modifier
                                    .alpha(if (isBeingDragged) 0.25f else 1f)
                                    .onGloballyPositioned { coords ->
                                        chipTopLeftInRoot = coords.positionInRoot()
                                    }
                                    .pointerInput(card.id) {
                                        detectDragGestures(
                                            onDragStart = { localOffset ->
                                                activeDragCard = card
                                                dragCardTopLeftInRoot = chipTopLeftInRoot
                                                dragPointerInRoot = chipTopLeftInRoot + localOffset
                                                hoveredBox = boxBoundsInRoot.entries
                                                    .firstOrNull { (_, rect) -> rect.contains(dragPointerInRoot) }
                                                    ?.key
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragCardTopLeftInRoot += dragAmount
                                                dragPointerInRoot += dragAmount
                                                hoveredBox = boxBoundsInRoot.entries
                                                    .firstOrNull { (_, rect) -> rect.contains(dragPointerInRoot) }
                                                    ?.key
                                            },
                                            onDragEnd = {
                                                val target = hoveredBox
                                                if (target != null) {
                                                    placeCardInBox(card, target)
                                                }
                                                activeDragCard = null
                                                hoveredBox = null
                                            },
                                            onDragCancel = {
                                                activeDragCard = null
                                                hoveredBox = null
                                            }
                                        )
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feedback banner (success or retry)
                AnimatedVisibility(
                    visible = feedbackMessage != null,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut()
                ) {
                    val bannerColor = if (isAllCorrect) Color(0xFFEAF8EC) else Color(0xFFFFEFEF)
                    val accentColor = if (isAllCorrect) VariablesGreen else VariablesCoral
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bannerColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .border(1.5.dp, accentColor, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (isAllCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = feedbackMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = VariablesNavyText
                                )
                            )
                        }
                    }
                }

                // Controls: Run & Reset (wrap cleanly on very small screens)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { checkAnswers() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VariablesGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                        modifier = Modifier.weight(1f, fill = true)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Run",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }

                    Button(
                        onClick = { resetGame() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VariablesCoral,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                        modifier = Modifier.weight(1f, fill = true)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reset",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }

                // Continue button appears only when all three answers are correct
                AnimatedVisibility(
                    visible = isAllCorrect,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut()
                ) {
                    Button(
                        onClick = { showStage2Placeholder = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VariablesPrimaryBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text(
                            text = "Continue to Stage 2",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Floating dragged card overlay
        val draggingCard = activeDragCard
        if (draggingCard != null) {
            val offsetX = (dragCardTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragCardTopLeftInRoot.y - rootTopLeft.y).roundToInt()
            ValueCardChip(
                card = draggingCard,
                isDragging = true,
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .scale(1.08f)
            )
        }
    }

    if (showStage2Placeholder) {
        AlertDialog(
            onDismissRequest = { showStage2Placeholder = false },
            title = {
                Text(
                    text = "Stage 2 Coming Soon!",
                    fontWeight = FontWeight.Bold,
                    color = VariablesNavyText
                )
            },
            text = {
                Text(
                    text = "Awesome work completing Stage 1 of Variables! Stage 2 is not built yet.",
                    color = VariablesNavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStage2Placeholder = false
                        onHomeClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VariablesPrimaryBlue)
                ) {
                    Text("Back to Stages")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStage2Placeholder = false }) {
                    Text("Stay Here", color = VariablesPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun VariablesStageScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        VariablesStageScreen()
    }
}
