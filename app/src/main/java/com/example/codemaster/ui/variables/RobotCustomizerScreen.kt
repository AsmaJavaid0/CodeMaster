package com.example.codemaster.ui.variables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlin.math.roundToInt

private const val MAX_OPERATOR_USES = 5
private const val MIN_ROBOT_SIZE = 1
private const val MAX_ROBOT_SIZE = 5

/**
 * Stage 3 of Level 1 (Variables): "Robot Customizer" teaching how variables
 * change values through drag-and-drop mood assignment and +1 / -1 size updates.
 */
@Composable
fun RobotCustomizerScreen(
    onHomeClick: () -> Unit = {},
    onContinueToStage4: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var currentMood by remember { mutableStateOf(RobotMood.SAD) }
    var currentSize by remember { mutableIntStateOf(MIN_ROBOT_SIZE) }
    var plusUses by remember { mutableIntStateOf(0) }
    var minusUses by remember { mutableIntStateOf(0) }

    var hasChangedMood by remember { mutableStateOf(false) }
    var hasChangedSize by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("Drag a block onto a variable to customize your robot!") }
    var isErrorFeedback by remember { mutableStateOf(false) }
    var showStage4Placeholder by remember { mutableStateOf(false) }
    var isScrollOpen by remember { mutableStateOf(false) }

    // Drag-and-drop state in root coordinates
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val targetBoundsInRoot = remember { mutableStateMapOf<CustomizerTarget, Rect>() }
    var activeDragBlock by remember { mutableStateOf<CustomizerDragBlock?>(null) }
    var dragBlockTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredTarget by remember { mutableStateOf<CustomizerTarget?>(null) }

    val availableMoodBlocks = remember(currentMood) {
        RobotMood.entries.filter { it != currentMood }.map { CustomizerDragBlock.MoodBlock(it) }
    }
    val canUsePlus = plusUses < MAX_OPERATOR_USES && currentSize < MAX_ROBOT_SIZE
    val canUseMinus = minusUses < MAX_OPERATOR_USES && currentSize > MIN_ROBOT_SIZE
    val isStageCompleted = hasChangedMood && hasChangedSize

    fun handleDrop(block: CustomizerDragBlock, target: CustomizerTarget) {
        when (block) {
            is CustomizerDragBlock.MoodBlock -> {
                if (target != CustomizerTarget.MOOD) {
                    isErrorFeedback = true
                    feedbackMessage = "Oops! Try dropping that block onto the correct variable."
                    return
                }
                currentMood = block.mood
                hasChangedMood = true
                isErrorFeedback = false
                feedbackMessage = block.mood.successMessage
            }

            is CustomizerDragBlock.SizeBlock -> {
                if (target != CustomizerTarget.SIZE) {
                    isErrorFeedback = true
                    feedbackMessage = "Oops! Try dropping that block onto the correct variable."
                    return
                }
                when (block.operator) {
                    SizeOperator.INCREMENT -> {
                        if (plusUses < MAX_OPERATOR_USES && currentSize < MAX_ROBOT_SIZE) {
                            currentSize += 1
                            plusUses += 1
                            hasChangedSize = true
                            isErrorFeedback = false
                            feedbackMessage = "Awesome! Your robot grew bigger!"
                        }
                    }

                    SizeOperator.DECREMENT -> {
                        if (minusUses < MAX_OPERATOR_USES && currentSize > MIN_ROBOT_SIZE) {
                            currentSize -= 1
                            minusUses += 1
                            hasChangedSize = true
                            isErrorFeedback = false
                            feedbackMessage = "Good job! Your robot became smaller!"
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun DraggableCustomizerBlock(
        block: CustomizerDragBlock,
        enabled: Boolean,
        fillColor: Color,
        borderColor: Color,
        modifier: Modifier = Modifier
    ) {
        key(block.label, enabled) {
            var blockTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
            val isBeingDragged = activeDragBlock == block

            DraggableRectBlock(
                label = "< ${block.label} >",
                enabled = enabled,
                fillColor = fillColor,
                borderColor = borderColor,
                isDragging = false,
                modifier = modifier
                    .alpha(if (isBeingDragged) 0.25f else if (enabled) 1f else 0.45f)
                    .onGloballyPositioned { coords ->
                        blockTopLeftInRoot = coords.positionInRoot()
                    }
                    .then(
                        if (enabled) {
                            Modifier.pointerInput(block) {
                                detectDragGestures(
                                    onDragStart = { localOffset ->
                                        activeDragBlock = block
                                        dragBlockTopLeftInRoot = blockTopLeftInRoot
                                        dragPointerInRoot = blockTopLeftInRoot + localOffset
                                        hoveredTarget = targetBoundsInRoot.entries
                                            .firstOrNull { (_, rect) -> rect.contains(dragPointerInRoot) }
                                            ?.key
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragBlockTopLeftInRoot += dragAmount
                                        dragPointerInRoot += dragAmount
                                        hoveredTarget = targetBoundsInRoot.entries
                                            .firstOrNull { (_, rect) -> rect.contains(dragPointerInRoot) }
                                            ?.key
                                    },
                                    onDragEnd = {
                                        val target = hoveredTarget
                                        if (target != null) {
                                            handleDrop(block, target)
                                        }
                                        activeDragBlock = null
                                        hoveredTarget = null
                                    },
                                    onDragCancel = {
                                        activeDragBlock = null
                                        hoveredTarget = null
                                    }
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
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
                    currentStage = 3,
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
                    missionTitle = "Robot Customizer",
                    missionSubtitle = "Let's customize our robot! Change its mood and size using variables.",
                    isScrollOpen = isScrollOpen,
                    onToggleScroll = { isScrollOpen = !isScrollOpen }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Central Robot Display Arena
                val animatedRobotSize by animateDpAsState(
                    targetValue = robotDisplaySizeDp(currentSize),
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "robotSize"
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = VariablesLightBlueBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .shadow(4.dp, RoundedCornerShape(22.dp))
                        .border(1.5.dp, Color(0xFFD7E7FC), RoundedCornerShape(22.dp))
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        AnimatedContent(
                            targetState = currentMood,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "robotMood"
                        ) { mood ->
                            Image(
                                painter = painterResource(id = mood.drawableRes),
                                contentDescription = "${mood.label} robot",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(animatedRobotSize)
                            )
                        }

                        // Subtle live status pill in top-right corner
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .border(1.dp, Color(0xFFDCE9FB), RoundedCornerShape(50))
                        ) {
                            Text(
                                text = "Size $currentSize / $MAX_ROBOT_SIZE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VariablesPrimaryBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // MOOD variable section
                VariableSectionCard(
                    sectionTitle = "MOOD",
                    accentColor = VariablesPrimaryBlue,
                    containerColor = Color(0xFFF3F8FF),
                    isDropTargetHighlighted = hoveredTarget == CustomizerTarget.MOOD &&
                        activeDragBlock is CustomizerDragBlock.MoodBlock,
                    isInvalidTargetHighlighted = hoveredTarget == CustomizerTarget.MOOD &&
                        activeDragBlock is CustomizerDragBlock.SizeBlock,
                    assignmentPrefix = "string mood = ",
                    currentValueText = "\"${currentMood.label}\"",
                    onDropTargetPositioned = { rect ->
                        targetBoundsInRoot[CustomizerTarget.MOOD] = rect
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        availableMoodBlocks.forEach { moodBlock ->
                            DraggableCustomizerBlock(
                                block = moodBlock,
                                enabled = true,
                                fillColor = Color(0xFFEAF3FF),
                                borderColor = VariablesPrimaryBlue,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // SIZE variable section
                VariableSectionCard(
                    sectionTitle = "SIZE",
                    accentColor = Color(0xFF9C7CE8),
                    containerColor = Color(0xFFF7F3FE),
                    isDropTargetHighlighted = hoveredTarget == CustomizerTarget.SIZE &&
                        activeDragBlock is CustomizerDragBlock.SizeBlock,
                    isInvalidTargetHighlighted = hoveredTarget == CustomizerTarget.SIZE &&
                        activeDragBlock is CustomizerDragBlock.MoodBlock,
                    assignmentPrefix = "int size = ",
                    currentValueText = currentSize.toString(),
                    onDropTargetPositioned = { rect ->
                        targetBoundsInRoot[CustomizerTarget.SIZE] = rect
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DraggableCustomizerBlock(
                            block = CustomizerDragBlock.SizeBlock(SizeOperator.INCREMENT),
                            enabled = canUsePlus,
                            fillColor = Color(0xFFEAF8EC),
                            borderColor = VariablesGreen,
                            modifier = Modifier.weight(1f)
                        )
                        DraggableCustomizerBlock(
                            block = CustomizerDragBlock.SizeBlock(SizeOperator.DECREMENT),
                            enabled = canUseMinus,
                            fillColor = Color(0xFFFFEFEF),
                            borderColor = VariablesCoral,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Feedback area
                val feedbackBg = when {
                    isErrorFeedback -> Color(0xFFFFEFEF)
                    isStageCompleted -> Color(0xFFEAF8EC)
                    else -> VariablesLightBlueBg
                }
                val feedbackBorder = when {
                    isErrorFeedback -> VariablesCoral
                    isStageCompleted -> VariablesGreen
                    else -> Color(0xFFD7E7FC)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = feedbackBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, feedbackBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isErrorFeedback -> Icons.Rounded.ErrorOutline
                                isStageCompleted -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Info
                            },
                            contentDescription = null,
                            tint = when {
                                isErrorFeedback -> VariablesCoral
                                isStageCompleted -> VariablesGreen
                                else -> VariablesPrimaryBlue
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = feedbackMessage,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = VariablesNavyText
                            )
                        )
                    }
                }

                // Continue button once the child has changed both mood and size at least once
                AnimatedVisibility(
                    visible = isStageCompleted,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f),
                    exit = fadeOut()
                ) {
                    Button(
                        onClick = {
                            if (onContinueToStage4 != null) {
                                onContinueToStage4()
                            } else {
                                showStage4Placeholder = true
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
                            text = "Continue to Stage 4",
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
                text = "Variables can change their values!",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = VariablesNavyText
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
                    text = "\"A variable can store a new value whenever we want.\"",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = VariablesNavyText,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        fontSize = 13.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        // Floating dragged block overlay
        val dragging = activeDragBlock
        if (dragging != null) {
            val offsetX = (dragBlockTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragBlockTopLeftInRoot.y - rootTopLeft.y).roundToInt()
            val (fill, border) = when (dragging) {
                is CustomizerDragBlock.MoodBlock -> Color(0xFFEAF3FF) to VariablesPrimaryBlue
                is CustomizerDragBlock.SizeBlock -> when (dragging.operator) {
                    SizeOperator.INCREMENT -> Color(0xFFEAF8EC) to VariablesGreen
                    SizeOperator.DECREMENT -> Color(0xFFFFEFEF) to VariablesCoral
                }
            }
            DraggableRectBlock(
                label = "< ${dragging.label} >",
                enabled = true,
                fillColor = fill,
                borderColor = border,
                isDragging = true,
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .scale(1.08f)
            )
        }
    }

    if (showStage4Placeholder) {
        AlertDialog(
            onDismissRequest = { showStage4Placeholder = false },
            title = {
                Text(
                    text = "Stage 4 Coming Soon!",
                    fontWeight = FontWeight.Bold,
                    color = VariablesNavyText
                )
            },
            text = {
                Text(
                    text = "Awesome job customizing your robot with variables! Stage 4 is not built yet.",
                    color = VariablesNavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStage4Placeholder = false
                        onHomeClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VariablesPrimaryBlue)
                ) {
                    Text("Back to Stages")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStage4Placeholder = false }) {
                    Text("Keep Playing", color = VariablesPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun VariableSectionCard(
    sectionTitle: String,
    accentColor: Color,
    containerColor: Color,
    isDropTargetHighlighted: Boolean,
    isInvalidTargetHighlighted: Boolean,
    assignmentPrefix: String,
    currentValueText: String,
    onDropTargetPositioned: (Rect) -> Unit,
    blocksContent: @Composable () -> Unit
) {
    val targetBorderColor by animateColorAsState(
        targetValue = when {
            isDropTargetHighlighted -> VariablesGreen
            isInvalidTargetHighlighted -> VariablesCoral
            else -> accentColor.copy(alpha = 0.7f)
        },
        label = "targetBorder"
    )
    val targetFillColor by animateColorAsState(
        targetValue = when {
            isDropTargetHighlighted -> Color(0xFFEAF8EC)
            isInvalidTargetHighlighted -> Color(0xFFFFEFEF)
            else -> Color.White
        },
        label = "targetFill"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontSize = 13.sp,
                    color = accentColor
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Variable assignment row with drop target around the current value
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        onDropTargetPositioned(coords.boundsInRoot())
                    }
                    .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                    .border(
                        width = if (isDropTargetHighlighted || isInvalidTargetHighlighted) 2.5.dp else 1.dp,
                        color = targetBorderColor,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = assignmentPrefix,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = VariablesNavyText
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = targetFillColor,
                    modifier = Modifier
                        .border(2.dp, targetBorderColor, RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = currentValueText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = VariablesNavyText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            blocksContent()
        }
    }
}

@Composable
private fun DraggableRectBlock(
    label: String,
    enabled: Boolean,
    fillColor: Color,
    borderColor: Color,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (enabled) fillColor else Color(0xFFF1F5F9),
        modifier = modifier
            .shadow(
                elevation = if (isDragging) 12.dp else if (enabled) 3.dp else 0.dp,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 2.dp,
                color = if (enabled) borderColor else Color(0xFFCBD5E1),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = if (enabled) VariablesNavyText else Color(0xFF94A3B8),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RobotCustomizerScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        RobotCustomizerScreen()
    }
}
