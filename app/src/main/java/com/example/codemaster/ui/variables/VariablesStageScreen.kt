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
 * Interactive Stage 1 screen teaching programming variables using the storage-box analogy.
 * Each box holds multiple matching values (e.g., Ali, Sara, Hadi, liza inside "name").
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VariablesStageScreen(
    onHomeClick: () -> Unit = {},
    onContinueToStage2: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var availableCards by remember { mutableStateOf(defaultValueCards()) }
    val boxPlacements = remember {
        mutableStateMapOf<StorageBoxType, List<ValueCard>>().apply {
            StorageBoxType.entries.forEach { put(it, emptyList()) }
        }
    }
    val validationStates = remember { mutableStateMapOf<StorageBoxType, BoxValidationState>() }

    var hasCheckedAnswers by remember { mutableStateOf(false) }
    var isAllCorrect by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var showStage2Placeholder by remember { mutableStateOf(false) }
    var isScrollOpen by remember { mutableStateOf(false) }

    // Drag-and-drop tracking in root coordinates
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val boxBoundsInRoot = remember { mutableStateMapOf<StorageBoxType, Rect>() }
    var activeDragCard by remember { mutableStateOf<ValueCard?>(null) }
    var dragSourceBox by remember { mutableStateOf<StorageBoxType?>(null) }
    var dragCardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredBox by remember { mutableStateOf<StorageBoxType?>(null) }

    fun clearValidationFeedback() {
        hasCheckedAnswers = false
        validationStates.clear()
        feedbackMessage = null
        isAllCorrect = false
    }

    fun moveCardToBox(card: ValueCard, sourceBox: StorageBoxType?, targetBox: StorageBoxType) {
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
        clearValidationFeedback()
    }

    fun returnCardFromBox(card: ValueCard, sourceBox: StorageBoxType) {
        boxPlacements[sourceBox] = boxPlacements[sourceBox].orEmpty().filterNot { it.id == card.id }
        if (availableCards.none { it.id == card.id }) {
            availableCards = (availableCards + card).sortedBy { it.id }
        }
        clearValidationFeedback()
    }

    fun checkAnswers() {
        hasCheckedAnswers = true
        val totalPlaced = StorageBoxType.entries.sumOf { boxPlacements[it].orEmpty().size }
        var allBoxesValid = totalPlaced == defaultValueCards().size

        StorageBoxType.entries.forEach { box ->
            val cards = boxPlacements[box].orEmpty()
            val expectedCount = defaultValueCards().count { it.category == box.expectedCategory }
            val hasWrongCard = cards.any { it.category != box.expectedCategory }
            val isBoxCompleteAndCorrect = !hasWrongCard && cards.size == expectedCount

            if (!isBoxCompleteAndCorrect) {
                allBoxesValid = false
            }

            validationStates[box] = when {
                hasWrongCard -> BoxValidationState.INCORRECT
                isBoxCompleteAndCorrect -> BoxValidationState.CORRECT
                cards.isEmpty() -> BoxValidationState.INCORRECT
                else -> BoxValidationState.NEUTRAL
            }
        }

        isAllCorrect = allBoxesValid
        feedbackMessage = if (allBoxesValid) {
            "Excellent! You understand variables!"
        } else {
            "Not quite! Try again."
        }
    }

    fun resetGame() {
        StorageBoxType.entries.forEach { boxPlacements[it] = emptyList() }
        availableCards = defaultValueCards()
        clearValidationFeedback()
    }

    @Composable
    fun DraggableCardInArea(
        card: ValueCard,
        sourceBox: StorageBoxType?,
        chipValidationState: BoxValidationState
    ) {
        key(card.id, sourceBox) {
            var chipTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
            val isBeingDragged = activeDragCard?.id == card.id

            ValueCardChip(
                card = card,
                validationState = chipValidationState,
                showRemoveHint = sourceBox != null,
                onRemoveClick = if (sourceBox != null) {
                    { returnCardFromBox(card, sourceBox) }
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

    @Composable
    fun Stage1Box(boxType: StorageBoxType, boxModifier: Modifier = Modifier) {
        val placed = boxPlacements[boxType].orEmpty()
        OpenStorageBox(
            label = boxType.variableName,
            baseContainerColor = boxType.containerColor,
            baseAccentColor = boxType.accentColor,
            validationState = validationStates[boxType] ?: BoxValidationState.NEUTRAL,
            isHoveredTarget = hoveredBox == boxType,
            isEmpty = placed.isEmpty(),
            placedContent = {
                placed.forEach { card ->
                    val chipState = if (!hasCheckedAnswers) {
                        BoxValidationState.NEUTRAL
                    } else if (card.category == boxType.expectedCategory) {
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
            modifier = boxModifier.onGloballyPositioned { coords ->
                boxBoundsInRoot[boxType] = coords.boundsInRoot()
            }
        )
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
                    missionSubtitle = "Sort all values into their matching storage boxes!",
                    isScrollOpen = isScrollOpen,
                    onToggleScroll = { isScrollOpen = !isScrollOpen }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2 + 1 layout so up to 4 values fit comfortably inside each open box
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Stage1Box(boxType = StorageBoxType.NAME, boxModifier = Modifier.weight(1f))
                    Stage1Box(boxType = StorageBoxType.AGE, boxModifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Stage1Box(
                        boxType = StorageBoxType.SCORE,
                        boxModifier = Modifier.fillMaxWidth(0.56f)
                    )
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
                    if (availableCards.isEmpty()) {
                        Text(
                            text = "All values placed! Tap Run to check your boxes.",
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

                Spacer(modifier = Modifier.height(16.dp))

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

                AnimatedVisibility(
                    visible = isAllCorrect,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut()
                ) {
                    Button(
                        onClick = {
                            if (onContinueToStage2 != null) {
                                onContinueToStage2()
                            } else {
                                showStage2Placeholder = true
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

        // Centered mini scroll dialog over blurred background
        ScrollExplanationOverlay(
            visible = isScrollOpen,
            onDismiss = { isScrollOpen = false }
        ) {
            Text(
                text = "The Storage Boxes!",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = VariablesNavyText
                )
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Learn how variables store information.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = VariablesNavyText.copy(alpha = 0.78f),
                    fontSize = 13.sp
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFDCE9FB), RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "\"A variable is like a box. It has a name and stores something inside!\"",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = VariablesNavyText,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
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
