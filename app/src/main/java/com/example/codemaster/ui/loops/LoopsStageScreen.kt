package com.example.codemaster.ui.loops

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlin.math.roundToInt

/**
 * Interactive Loops Stage 1 ("Repeat It!") screen combining gameplay, Learn/Practice modes,
 * real drag-and-drop & tap number selection, step/run loop execution, and the completion screen.
 */
@Composable
fun LoopsStageScreen(
    onHomeClick: () -> Unit = {},
    onSelectStage: (Int) -> Unit = {},
    onNavigateToStage2: (() -> Unit)? = null,
    viewModel: LoopsStageViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = uiState.showCompletionScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "loopsStageTransition",
        modifier = modifier.fillMaxSize()
    ) { isCompletedScreen ->
        if (isCompletedScreen) {
            LoopsCompletionScreen(
                rewardResult = uiState.completionResult,
                onNextStageClick = {
                    if (onNavigateToStage2 != null) {
                        onNavigateToStage2()
                    } else {
                        viewModel.onNextStageClicked()
                    }
                },
                onReplayClick = { viewModel.replayStage() },
                onBackToStagesClick = onHomeClick,
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        } else {
            LoopsGameplayContent(
                uiState = uiState,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onModeChange = viewModel::setMode,
                onSelectNumber = viewModel::selectRepeatCount,
                onClearNumber = viewModel::clearRepeatCount,
                onRunClick = viewModel::runProgram,
                onStepClick = viewModel::stepProgram,
                onResetClick = viewModel::resetPuzzle,
                onHintClick = { viewModel.setShowTipDialog(true) }
            )
        }
    }

    if (uiState.showTipDialog) {
        val tipMessage = when (uiState.selectedRepeatCount) {
            null -> "Count each hop from the robot to the green flag, then drag or tap that number into the Drop slot and press Run."
            2 -> "2 repetitions stops before the flag. Count every hop to the green flag and try again!"
            3 -> "You're ready! Tap Run to watch the robot move, or Step to move one hop at a time."
            else -> "${uiState.selectedRepeatCount} repetitions goes past the green flag! Count the exact number of hops from the start tile to the flag."
        }

        AlertDialog(
            onDismissRequest = { viewModel.setShowTipDialog(false) },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CuteRobotHead(modifier = Modifier.size(30.dp))
                    Text(
                        text = "Robot Hint",
                        fontWeight = FontWeight.ExtraBold,
                        color = LoopsNavyText
                    )
                }
            },
            text = {
                Text(
                    text = tipMessage,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = LoopsNavyText.copy(alpha = 0.88f)
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setShowTipDialog(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = LoopsPrimaryBlue)
                ) {
                    Text("Got it!")
                }
            },
            containerColor = Color.White
        )
    }

    if (uiState.showNextStageComingSoonDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissNextStageDialog() },
            title = {
                Text(
                    text = "Stage 2 Unlocked!",
                    fontWeight = FontWeight.ExtraBold,
                    color = LoopsNavyText
                )
            },
            text = {
                Text(
                    text = "Great work completing Stage 1: Repeat It! Stage 2 is now unlocked and coming soon.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = LoopsNavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissNextStageDialog()
                        onHomeClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LoopsPrimaryBlue)
                ) {
                    Text("Back to Map")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissNextStageDialog()
                        viewModel.replayStage()
                    }
                ) {
                    Text("Replay Stage 1", color = LoopsPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun LoopsGameplayContent(
    uiState: LoopsStageUiState,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onModeChange: (LoopMode) -> Unit,
    onSelectNumber: (Int) -> Unit,
    onClearNumber: () -> Unit,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit,
    onHintClick: () -> Unit
) {
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var dropSlotBoundsInRoot by remember { mutableStateOf<Rect?>(null) }

    var activeDragNumber by remember { mutableStateOf<Int?>(null) }
    var dragChipTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragChipSizePx by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }
    var isHoveringDropSlot by remember { mutableStateOf(false) }
    var showInfoCard by remember { mutableStateOf(false) }

    fun updateHoverState() {
        val bounds = dropSlotBoundsInRoot
        if (bounds == null) {
            isHoveringDropSlot = false
            return
        }
        val chipRect = Rect(
            left = dragChipTopLeftInRoot.x,
            top = dragChipTopLeftInRoot.y,
            right = dragChipTopLeftInRoot.x + dragChipSizePx.width,
            bottom = dragChipTopLeftInRoot.y + dragChipSizePx.height
        )
        isHoveringDropSlot = bounds.contains(dragPointerInRoot) ||
            (dragChipSizePx.width > 0f && bounds.overlaps(chipRect))
    }

    LoopsDottedBackground(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            LoopsTopBar(
                coins = uiState.coins,
                currentStage = uiState.spec.stageNumber,
                totalStages = uiState.spec.totalStages,
                stageTitle = uiState.spec.title,
                onHomeClick = onHomeClick
            )

            LoopsStageStepper(
                currentStage = uiState.spec.stageNumber,
                totalStages = uiState.spec.totalStages,
                highestUnlockedStage = uiState.highestUnlockedStage,
                stage1Completed = uiState.stage1Completed,
                stage2Completed = uiState.stage2Completed,
                stage3Completed = uiState.stage3Completed,
                onStageSelected = onSelectStage
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                LoopsCompactActionBar(
                    accentColor = LoopsPrimaryBlue,
                    containerColor = LoopsLightBlue,
                    mode = uiState.mode,
                    onModeChange = onModeChange,
                    onOpenInfoCard = { showInfoCard = true }
                )

                LoopsTilePathBoard(
                    robotPosition = uiState.robotPosition,
                    visitedTiles = uiState.visitedTiles,
                    currentIteration = uiState.currentIteration,
                    selectedRepeatCount = uiState.selectedRepeatCount,
                    isOvershot = uiState.isOvershot,
                    goalPosition = uiState.spec.goalPosition
                )

                LoopsCodeWorkspace(
                    selectedRepeatCount = uiState.selectedRepeatCount,
                    isHoveredDropTarget = isHoveringDropSlot,
                    activeBodyStep = uiState.activeBodyStep,
                    isRunning = uiState.isRunning,
                    onSlotBoundsChanged = { dropSlotBoundsInRoot = it },
                    onClearSlot = onClearNumber
                )

                LoopFeedbackBanner(feedback = uiState.feedback)

                NumberBlocksTray(
                    numbers = uiState.spec.availableCounts,
                    selectedNumber = uiState.selectedRepeatCount,
                    activeDragNumber = activeDragNumber,
                    enabled = !uiState.isRunning,
                    onTapNumber = onSelectNumber,
                    onDragStart = { number, chipTopLeft, chipSize, pointerInRoot ->
                        activeDragNumber = number
                        dragChipTopLeftInRoot = chipTopLeft
                        dragChipSizePx = chipSize
                        dragPointerInRoot = pointerInRoot
                        updateHoverState()
                    },
                    onDragMove = { dragDelta ->
                        dragChipTopLeftInRoot += dragDelta
                        dragPointerInRoot += dragDelta
                        updateHoverState()
                    },
                    onDragEnd = {
                        val dragged = activeDragNumber
                        if (dragged != null && isHoveringDropSlot) {
                            onSelectNumber(dragged)
                        }
                        activeDragNumber = null
                        isHoveringDropSlot = false
                    },
                    onDragCancel = {
                        activeDragNumber = null
                        isHoveringDropSlot = false
                    }
                )

                LoopsControlsBar(
                    isRunning = uiState.isRunning,
                    onRunClick = onRunClick,
                    onStepClick = onStepClick,
                    onResetClick = onResetClick,
                    onHintClick = onHintClick
                )

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Floating dragged number chip overlay
        val draggedNumber = activeDragNumber
        if (draggedNumber != null) {
            val offsetX = (dragChipTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragChipTopLeftInRoot.y - rootTopLeft.y).roundToInt()
            val chipWidthDp = with(LocalDensity.current) {
                if (dragChipSizePx.width > 0f) dragChipSizePx.width.toDp() else 72.dp
            }
            NumberBlockChip(
                number = draggedNumber,
                isDragging = true,
                modifier = Modifier
                    .width(chipWidthDp)
                    .offset { IntOffset(offsetX, offsetY) }
                    .scale(1.08f)
            )
        }

        if (showInfoCard) {
            LoopsStageInfoDialog(
                stageNumber = uiState.spec.stageNumber,
                totalStages = uiState.spec.totalStages,
                title = uiState.spec.title,
                accentColor = LoopsPrimaryBlue,
                containerColor = LoopsLightBlue,
                starsEarned = uiState.stage1Stars,
                rewardCoins = uiState.spec.rewardCoins,
                badgeName = uiState.spec.rewardBadgeName,
                badgeUnlocked = uiState.hasLoopStarterBadge,
                mode = uiState.mode,
                onModeChange = onModeChange,
                onMascotTipClick = {
                    showInfoCard = false
                    onHintClick()
                },
                onDismiss = { showInfoCard = false }
            ) {
                MissionSummaryCard(
                    selectedCount = uiState.selectedRepeatCount,
                    mode = uiState.mode
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoopsStageScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        LoopsStageScreen(
            viewModel = remember { LoopsStageViewModel() }
        )
    }
}
