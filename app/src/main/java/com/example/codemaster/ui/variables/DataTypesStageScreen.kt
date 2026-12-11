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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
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
 * Stage 2 of Level 1 (Variables): "Sort the Data!" sharing Stage 1's theme,
 * floating robot + centered blurred scroll dialog, and 3D open storage boxes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DataTypesStageScreen(
    onHomeClick: () -> Unit = {},
    onContinueToStage3: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var availableCards by remember { mutableStateOf(defaultDataValueCards()) }
    val boxPlacements = remember {
        mutableStateMapOf<DataTypeBox, List<DataValueCard>>().apply {
            DataTypeBox.entries.forEach { put(it, emptyList()) }
        }
    }
    val boxValidationStates = remember { mutableStateMapOf<DataTypeBox, BoxValidationState>() }

    var hasCheckedAnswers by remember { mutableStateOf(false) }
    var isAllCorrect by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var showStage3Placeholder by remember { mutableStateOf(false) }
    var isScrollOpen by remember { mutableStateOf(false) }

    // Drag-and-drop tracking in root coordinates
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val boxBoundsInRoot = remember { mutableStateMapOf<DataTypeBox, Rect>() }
    var activeDragCard by remember { mutableStateOf<DataValueCard?>(null) }
    var dragSourceBox by remember { mutableStateOf<DataTypeBox?>(null) }
    var dragCardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredBox by remember { mutableStateOf<DataTypeBox?>(null) }

    fun clearFeedbackOnly() {
        hasCheckedAnswers = false
        isAllCorrect = false
        feedbackMessage = null
        boxValidationStates.clear()
    }

    fun moveCardToBox(card: DataValueCard, sourceBox: DataTypeBox?, targetBox: DataTypeBox) {
        if (sourceBox == targetBox) return

        if (sourceBox == null) {
            availableCards = availableCards.filterNot { it.id == card.id }
        } else {
            boxPlacements[sourceBox] = boxPlacements[sourceBox].orEmpty().filterNot { it.id == card.id }
        }

        val currentTarget = boxPlacements[targetBox].orEmpty()
        if (currentTarget.none { it.id == card.id }) {
            boxPlacements[targetBox] = currentTarget + card
        }
        clearFeedbackOnly()
    }

    fun returnCardToAvailable(card: DataValueCard, sourceBox: DataTypeBox) {
        boxPlacements[sourceBox] = boxPlacements[sourceBox].orEmpty().filterNot { it.id == card.id }
        if (availableCards.none { it.id == card.id }) {
            availableCards = (availableCards + card).sortedBy { it.id }
        }
        clearFeedbackOnly()
    }

    fun checkAnswers() {
        hasCheckedAnswers = true
        val totalPlaced = DataTypeBox.entries.sumOf { boxPlacements[it].orEmpty().size }
        var allBoxesValid = totalPlaced == defaultDataValueCards().size

        DataTypeBox.entries.forEach { box ->
            val cards = boxPlacements[box].orEmpty()
            val expectedCountForBox = defaultDataValueCards().count { it.expectedType == box }
            val hasWrongCard = cards.any { it.expectedType != box }
            val isBoxCompleteAndCorrect = !hasWrongCard && cards.size == expectedCountForBox

            if (!isBoxCompleteAndCorrect) {
                allBoxesValid = false
            }

            boxValidationStates[box] = when {
                hasWrongCard -> BoxValidationState.INCORRECT
                isBoxCompleteAndCorrect -> BoxValidationState.CORRECT
                cards.isEmpty() -> BoxValidationState.INCORRECT
                else -> BoxValidationState.NEUTRAL
            }
        }

        isAllCorrect = allBoxesValid
        feedbackMessage = if (allBoxesValid) {
            "Excellent! You sorted all the data types correctly!"
        } else {
            "Not quite! Some values are in the wrong boxes. Try again!"
        }
    }

    fun resetGame() {
        DataTypeBox.entries.forEach { boxPlacements[it] = emptyList() }
        availableCards = defaultDataValueCards()
        clearFeedbackOnly()
    }

    @Composable
    fun DraggableCardInArea(
        card: DataValueCard,
        sourceBox: DataTypeBox?,
        chipValidationState: BoxValidationState
    ) {
        key(card.id, sourceBox) {
            var chipTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
            val isBeingDragged = activeDragCard?.id == card.id

            DataValueChip(
                card = card,
                validationState = chipValidationState,
                showRemoveHint = sourceBox != null,
                onRemoveClick = if (sourceBox != null) {
                    { returnCardToAvailable(card, sourceBox) }
                } else {
                    null
                },
                modifier = Modifier
                    .alpha(if (isBeingDragged) 0.25f else 1f)
                    .onGloballyPositioned { coords ->
                        chipTopLeftInRoot = coords.positionInRoot()
                    }
                    .pointerInput(card.id, sourceBox) {
                        detectDragGestures(
                            onDragStart = { localOffset ->
                                activeDragCard = card
                                dragSourceBox = sourceBox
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
                                    moveCardToBox(card, dragSourceBox, target)
                                }
                                activeDragCard = null
                                dragSourceBox = null
                                hoveredBox = null
                            },
                            onDragCancel = {
                                activeDragCard = null
                                dragSourceBox = null
                                hoveredBox = null
                            }
                        )
                    }
            )
        }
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
                VariablesTopBar(
                    onHomeClick = onHomeClick,
                    currentStage = 2,
                    totalStages = 4
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .then(if (isScrollOpen) Modifier.blur(10.dp) else Modifier)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                InteractiveRobotHeader(
                    missionSubtitle = "Drag each value into its correct storage box!",
                    isScrollOpen = isScrollOpen,
                    onToggleScroll = { isScrollOpen = !isScrollOpen }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2x2 grid of four 3D open storage boxes
                val boxRows = DataTypeBox.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    boxRows.forEach { rowBoxes ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowBoxes.forEach { boxType ->
                                val placed = boxPlacements[boxType].orEmpty()
                                OpenStorageBox(
                                    label = boxType.typeName,
                                    subtitle = boxType.shortDescription,
                                    baseContainerColor = boxType.containerColor,
                                    baseAccentColor = boxType.accentColor,
                                    validationState = boxValidationStates[boxType] ?: BoxValidationState.NEUTRAL,
                                    isHoveredTarget = hoveredBox == boxType,
                                    isEmpty = placed.isEmpty(),
                                    placedContent = {
                                        placed.forEach { card ->
                                            val chipState = if (!hasCheckedAnswers) {
                                                BoxValidationState.NEUTRAL
                                            } else if (card.expectedType == boxType) {
                                                BoxValidationState.CORRECT
                                            } else {
                                                BoxValidationState.INCORRECT
                                            }
                                            DraggableCardInArea(
                                                card = card,
                                                sourceBox = boxType,
                                                chipValidationState = chipState
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .onGloballyPositioned { coords ->
                                            boxBoundsInRoot[boxType] = coords.boundsInRoot()
                                        }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Available Values",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = VariablesNavyText
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VariablesLightBlueBg.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE0ECFC), RoundedCornerShape(18.dp))
                ) {
                    if (availableCards.isEmpty()) {
                        Text(
                            text = "All values placed! Tap Check Answers below.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = VariablesNavyText.copy(alpha = 0.65f),
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            availableCards.forEach { card ->
                                DraggableCardInArea(
                                    card = card,
                                    sourceBox = null,
                                    chipValidationState = BoxValidationState.NEUTRAL
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                            .padding(bottom = 12.dp)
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
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier.weight(1.3f, fill = true)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Check Answers",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = { resetGame() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VariablesCoral,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                        modifier = Modifier.weight(0.9f, fill = true)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reset",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isAllCorrect,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut()
                ) {
                    Button(
                        onClick = {
                            if (onContinueToStage3 != null) {
                                onContinueToStage3()
                            } else {
                                showStage3Placeholder = true
                            }
                        },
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
                            text = "Continue to Stage 3",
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

        // Centered mini scroll dialog over blurred background
        ScrollExplanationOverlay(
            visible = isScrollOpen,
            onDismiss = { isScrollOpen = false }
        ) {
            DataTypesScrollContent()
        }

        // Floating dragged card overlay
        val draggingCard = activeDragCard
        if (draggingCard != null) {
            val offsetX = (dragCardTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragCardTopLeftInRoot.y - rootTopLeft.y).roundToInt()
            DataValueChip(
                card = draggingCard,
                isDragging = true,
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .scale(1.08f)
            )
        }
    }

    if (showStage3Placeholder) {
        AlertDialog(
            onDismissRequest = { showStage3Placeholder = false },
            title = {
                Text(
                    text = "Stage 3 Coming Soon!",
                    fontWeight = FontWeight.Bold,
                    color = VariablesNavyText
                )
            },
            text = {
                Text(
                    text = "Great job sorting all the data types! Stage 3 is not built yet.",
                    color = VariablesNavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStage3Placeholder = false
                        onHomeClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VariablesPrimaryBlue)
                ) {
                    Text("Back to Stages")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStage3Placeholder = false }) {
                    Text("Stay Here", color = VariablesPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DataTypesStageScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        DataTypesStageScreen()
    }
}
