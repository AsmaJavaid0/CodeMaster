package com.example.codemaster.ui.loops

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlin.math.roundToInt

/**
 * Interactive Loops Stage 2 ("Shrink the Code!") screen reusing Stage 1 components
 * and adding multi-block nesting, reordering, removal, and block-efficiency star scoring.
 */
@Composable
fun LoopsStage2Screen(
    onHomeClick: () -> Unit = {},
    onSelectStage: (Int) -> Unit = {},
    onNavigateToStage3: (() -> Unit)? = null,
    viewModel: LoopsStage2ViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = uiState.showCompletionScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "loopsStage2Transition",
        modifier = modifier.fillMaxSize()
    ) { isCompletedScreen ->
        if (isCompletedScreen) {
            val used = uiState.lastCompletedBlocksUsed.coerceAtLeast(1)
            val achievementMsg = if (used <= uiState.spec.threeStarMaxBlocks) {
                "6 blocks became $used. Fewer blocks means fewer mistakes."
            } else {
                "6 blocks became $used. Shrink to 2 blocks or fewer for 3 stars!"
            }

            LoopsCompletionScreen(
                rewardResult = uiState.completionResult,
                onNextStageClick = {
                    if (onNavigateToStage3 != null) {
                        onNavigateToStage3()
                    } else {
                        viewModel.onNextStageClicked()
                    }
                },
                onReplayClick = { viewModel.replayStage() },
                onBackToStagesClick = onHomeClick,
                stageNumber = uiState.spec.stageNumber,
                headline = "Short and smart!",
                badgeTitle = uiState.spec.rewardBadgeName,
                defaultCoinsReward = uiState.spec.rewardCoins,
                achievementMessage = achievementMsg,
                emblemPrimaryColor = LoopsMintBorder,
                emblemRingColor = LoopsMintBg,
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        } else {
            Stage2GameplayContent(
                uiState = uiState,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onModeChange = viewModel::setMode,
                onHintClick = { viewModel.setShowTipDialog(true) },
                onTapPaletteBlock = { viewModel.addBlockFromPalette(it) },
                onTapPaletteNumber = { viewModel.assignRepeatCount(it) },
                onDropPaletteBlock = { type, target -> viewModel.addBlockFromPalette(type, target) },
                onReplaceLeafBlock = viewModel::replaceBlock,
                onDropNumberOnRepeat = { count, repeatId -> viewModel.assignRepeatCount(count, repeatId) },
                onNestWorkspaceBlock = viewModel::nestExistingBlock,
                onUnnestWorkspaceBlock = viewModel::unnestExistingBlock,
                onSelectInsertTarget = viewModel::setInsertTarget,
                onClearRepeatCount = viewModel::clearRepeatCount,
                onMoveUp = viewModel::moveBlockUp,
                onMoveDown = viewModel::moveBlockDown,
                onRemoveBlock = viewModel::removeBlock,
                onRunClick = viewModel::runProgram,
                onStepClick = viewModel::stepProgram,
                onResetClick = viewModel::resetPuzzle
            )
        }
    }

    if (uiState.showTipDialog) {
        val tipText = when {
            uiState.program.isEmpty() ->
                "Add repeat 3 with step forward inside to walk to the corner, turn right, and use repeat 3 to walk down to the flag!"
            uiState.program.none { it is LoopProgramBlock.RepeatBlock } ->
                "Try using repeat blocks with number 3 and turn right to guide the robot through the maze in 5 blocks or fewer!"
            else ->
                "Check your repeat numbers (3 for each corridor) and make sure you turn right at the corner!"
        }

        AlertDialog(
            onDismissRequest = { viewModel.setShowTipDialog(false) },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CuteRobotHead(bodyColor = LoopsMintBorder, modifier = Modifier.size(30.dp))
                    Text(
                        text = "Robot Hint",
                        fontWeight = FontWeight.ExtraBold,
                        color = LoopsNavyText
                    )
                }
            },
            text = {
                Text(
                    text = tipText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = LoopsNavyText.copy(alpha = 0.88f)
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setShowTipDialog(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = LoopsMintBorder)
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
                    text = "Stage 3 Unlocked!",
                    fontWeight = FontWeight.ExtraBold,
                    color = LoopsNavyText
                )
            },
            text = {
                Text(
                    text = "Awesome job completing Stage 2: Shrink the Code! Stage 3 is now unlocked and coming soon.",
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
                    Text("Replay Stage 2", color = LoopsPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun Stage2GameplayContent(
    uiState: LoopsStage2UiState,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onModeChange: (LoopMode) -> Unit,
    onHintClick: () -> Unit,
    onTapPaletteBlock: (LoopPaletteBlockType) -> Unit,
    onTapPaletteNumber: (Int) -> Unit,
    onDropPaletteBlock: (LoopPaletteBlockType, Stage2InsertTarget) -> Unit,
    onReplaceLeafBlock: (Int, LoopPaletteBlockType) -> Unit,
    onDropNumberOnRepeat: (Int, Int) -> Unit,
    onNestWorkspaceBlock: (Int, Int) -> Unit,
    onUnnestWorkspaceBlock: (Int) -> Unit,
    onSelectInsertTarget: (Stage2InsertTarget) -> Unit,
    onClearRepeatCount: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit
) {
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var toolboxBounds by remember { mutableStateOf<Rect?>(null) }
    var mainWorkspaceBounds by remember { mutableStateOf<Rect?>(null) }
    val repeatBodyBounds = remember { mutableStateMapOf<Int, Rect>() }
    val repeatCountBounds = remember { mutableStateMapOf<Int, Rect>() }
    val leafBlockBounds = remember { mutableStateMapOf<Int, Rect>() }

    var activeDragPayload by remember { mutableStateOf<Stage2DragPayload?>(null) }
    var dragTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragSizePx by remember { mutableStateOf(Size.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    var hoveredToolboxDelete by remember { mutableStateOf(false) }
    var hoveredMainWorkspace by remember { mutableStateOf(false) }
    var hoveredRepeatBodyId by remember { mutableStateOf<Int?>(null) }
    var hoveredRepeatCountId by remember { mutableStateOf<Int?>(null) }
    var hoveredReplaceBlockId by remember { mutableStateOf<Int?>(null) }
    var showInfoCard by remember { mutableStateOf(false) }

    fun matchesBounds(rect: Rect): Boolean {
        if (rect.contains(dragPointerInRoot)) return true
        if (dragSizePx.width <= 0f || dragSizePx.height <= 0f) return false
        val dragRect = Rect(
            left = dragTopLeftInRoot.x,
            top = dragTopLeftInRoot.y,
            right = dragTopLeftInRoot.x + dragSizePx.width,
            bottom = dragTopLeftInRoot.y + dragSizePx.height
        )
        return rect.overlaps(dragRect)
    }

    fun updateDropHover() {
        val payload = activeDragPayload
        hoveredToolboxDelete = false
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
        hoveredRepeatCountId = null
        hoveredReplaceBlockId = null

        when (payload) {
            is Stage2DragPayload.PaletteNumber -> {
                hoveredRepeatCountId = repeatCountBounds.entries
                    .firstOrNull { (_, rect) -> matchesBounds(rect) }
                    ?.key
            }

            is Stage2DragPayload.PaletteBlock -> {
                if (payload.type != LoopPaletteBlockType.REPEAT) {
                    val replaceTarget = leafBlockBounds.entries
                        .firstOrNull { (_, rect) -> rect.contains(dragPointerInRoot) }
                        ?.key
                    if (replaceTarget != null) {
                        hoveredReplaceBlockId = replaceTarget
                        return
                    }
                    val bodyTarget = repeatBodyBounds.entries
                        .firstOrNull { (_, rect) -> matchesBounds(rect) }
                        ?.key
                    if (bodyTarget != null) {
                        hoveredRepeatBodyId = bodyTarget
                        return
                    }
                }
                val mainBounds = mainWorkspaceBounds
                if (mainBounds != null && matchesBounds(mainBounds)) {
                    hoveredMainWorkspace = true
                }
            }

            is Stage2DragPayload.WorkspaceBlock -> {
                val tbBounds = toolboxBounds
                if (tbBounds != null && tbBounds.contains(dragPointerInRoot)) {
                    hoveredToolboxDelete = true
                    return
                }
                val bodyTarget = repeatBodyBounds.entries
                    .firstOrNull { (_, rect) -> matchesBounds(rect) }
                    ?.key
                if (bodyTarget != null) {
                    hoveredRepeatBodyId = bodyTarget
                    return
                }
                val mainBounds = mainWorkspaceBounds
                if (mainBounds != null && matchesBounds(mainBounds)) {
                    hoveredMainWorkspace = true
                }
            }

            null -> Unit
        }
    }

    fun finishDrag() {
        val payload = activeDragPayload
        when (payload) {
            is Stage2DragPayload.PaletteNumber -> {
                val repeatId = hoveredRepeatCountId
                if (repeatId != null) {
                    onDropNumberOnRepeat(payload.value, repeatId)
                }
            }

            is Stage2DragPayload.PaletteBlock -> {
                val replaceId = hoveredReplaceBlockId
                val bodyRepeatId = hoveredRepeatBodyId
                if (replaceId != null && payload.type != LoopPaletteBlockType.REPEAT) {
                    onReplaceLeafBlock(replaceId, payload.type)
                } else if (bodyRepeatId != null && payload.type != LoopPaletteBlockType.REPEAT) {
                    onDropPaletteBlock(payload.type, Stage2InsertTarget.InsideRepeat(bodyRepeatId))
                } else if (hoveredMainWorkspace) {
                    onDropPaletteBlock(payload.type, Stage2InsertTarget.TopLevel)
                }
            }

            is Stage2DragPayload.WorkspaceBlock -> {
                val bodyRepeatId = hoveredRepeatBodyId
                if (hoveredToolboxDelete) {
                    onRemoveBlock(payload.blockId)
                } else if (bodyRepeatId != null) {
                    onNestWorkspaceBlock(payload.blockId, bodyRepeatId)
                } else if (hoveredMainWorkspace) {
                    onUnnestWorkspaceBlock(payload.blockId)
                }
            }

            null -> Unit
        }

        activeDragPayload = null
        hoveredToolboxDelete = false
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
        hoveredRepeatCountId = null
        hoveredReplaceBlockId = null
    }

    fun cancelDrag() {
        activeDragPayload = null
        hoveredToolboxDelete = false
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
        hoveredRepeatCountId = null
        hoveredReplaceBlockId = null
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
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                LoopsCompactActionBar(
                    accentColor = LoopsMintBorder,
                    containerColor = LoopsMintBg,
                    mode = uiState.mode,
                    onModeChange = onModeChange,
                    onOpenInfoCard = { showInfoCard = true },
                    showModeToggle = false
                )

                LoopsMazeGridBoard(
                    spec = uiState.spec.toMazeSpec(),
                    robotCoord = uiState.robotCoord,
                    robotDirection = uiState.robotDirection,
                    visitedTiles = uiState.visitedTiles,
                    collectedCoins = emptySet(),
                    hitWallCoord = uiState.hitWallCoord,
                    executedStepsCount = uiState.executedStepsCount,
                    totalCompiledSteps = uiState.totalCompiledSteps,
                    currentIteration = uiState.currentIteration,
                    totalIterationsForActiveRepeat = uiState.totalIterationsForActiveRepeat,
                    maxBoardSize = 135.dp
                )

                // Prune stale bounds for removed blocks
                val currentRepeatIds = uiState.program
                    .filterIsInstance<LoopProgramBlock.RepeatBlock>()
                    .map { it.id }
                    .toSet()
                val currentLeafIds = collectStage2LeafIds(uiState.program)
                repeatBodyBounds.keys.retainAll(currentRepeatIds)
                repeatCountBounds.keys.retainAll(currentRepeatIds)
                leafBlockBounds.keys.retainAll(currentLeafIds)

                Stage2BlocklyWorkspaceCard(
                    program = uiState.program,
                    blocksUsed = uiState.blocksUsed,
                    availableCounts = uiState.spec.availableCounts,
                    insertTarget = uiState.insertTarget,
                    activeBlockId = uiState.activeBlockId,
                    isRunning = uiState.isRunning,
                    hoveredToolboxDelete = hoveredToolboxDelete,
                    hoveredMainWorkspace = hoveredMainWorkspace,
                    hoveredRepeatBodyId = hoveredRepeatBodyId,
                    hoveredRepeatCountId = hoveredRepeatCountId,
                    hoveredReplaceBlockId = hoveredReplaceBlockId,
                    activeDragPayload = activeDragPayload,
                    onToolboxBounds = { toolboxBounds = it },
                    onMainWorkspaceBounds = { mainWorkspaceBounds = it },
                    onRepeatBodyBounds = { repeatId, rect -> repeatBodyBounds[repeatId] = rect },
                    onRepeatCountBounds = { repeatId, rect -> repeatCountBounds[repeatId] = rect },
                    onLeafBlockBounds = { blockId, rect -> leafBlockBounds[blockId] = rect },
                    onSelectInsertTarget = onSelectInsertTarget,
                    onTapPaletteBlock = onTapPaletteBlock,
                    onTapPaletteNumber = onTapPaletteNumber,
                    onClearRepeatCount = onClearRepeatCount,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                    onRemoveBlock = onRemoveBlock,
                    onToggleTurnDirection = onReplaceLeafBlock,
                    onStartDrag = { payload, topLeft, sizePx, pointer ->
                        activeDragPayload = payload
                        dragTopLeftInRoot = topLeft
                        dragSizePx = sizePx
                        dragPointerInRoot = pointer
                        updateDropHover()
                    },
                    onDragMove = { delta ->
                        dragTopLeftInRoot += delta
                        dragPointerInRoot += delta
                        updateDropHover()
                    },
                    onDragEnd = ::finishDrag,
                    onDragCancel = ::cancelDrag
                )

                LoopFeedbackBanner(feedback = uiState.feedback)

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

        // Floating drag overlay
        val payload = activeDragPayload
        if (payload != null) {
            val offsetX = (dragTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragTopLeftInRoot.y - rootTopLeft.y).roundToInt()

            when (payload) {
                is Stage2DragPayload.PaletteNumber -> {
                    NumberBlockChip(
                        number = payload.value,
                        isDragging = true,
                        modifier = Modifier
                            .width(56.dp)
                            .offset { IntOffset(offsetX, offsetY) }
                            .scale(1.08f)
                    )
                }

                is Stage2DragPayload.PaletteBlock -> {
                    val isRepeat = payload.type == LoopPaletteBlockType.REPEAT
                    val label = when (payload.type) {
                        LoopPaletteBlockType.REPEAT -> "repeat"
                        LoopPaletteBlockType.STEP_FORWARD -> "step forward"
                        LoopPaletteBlockType.TURN_RIGHT -> "turn right"
                        LoopPaletteBlockType.TURN_LEFT -> "turn left"
                    }
                    val turnBadge = when (payload.type) {
                        LoopPaletteBlockType.TURN_RIGHT -> "right ↻"
                        LoopPaletteBlockType.TURN_LEFT -> "left ↺"
                        else -> null
                    }
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .offset { IntOffset(offsetX, offsetY) }
                            .scale(1.06f)
                    ) {
                        PaletteActionChip(
                            label = label,
                            bgColor = if (isRepeat) Color(0xFF009B7D) else Color(0xFF9346B2),
                            borderColor = if (isRepeat) Color(0xFF00765E) else Color(0xFF6B2A85),
                            contentColor = Color.White,
                            usePuzzleShape = true,
                            turnDirectionBadge = turnBadge,
                            isDraggingOverlay = true
                        )
                    }
                }

                is Stage2DragPayload.WorkspaceBlock -> {
                    val draggedBlock = findWorkspaceBlockForPreview(uiState.program, payload.blockId)
                    val label = when (draggedBlock) {
                        is LoopProgramBlock.TurnRightBlock -> "turn right"
                        is LoopProgramBlock.TurnLeftBlock -> "turn left"
                        else -> "step forward"
                    }
                    val turnBadge = when (draggedBlock) {
                        is LoopProgramBlock.TurnRightBlock -> "right ↻"
                        is LoopProgramBlock.TurnLeftBlock -> "left ↺"
                        else -> null
                    }
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .offset { IntOffset(offsetX, offsetY) }
                            .scale(1.05f)
                    ) {
                        PaletteActionChip(
                            label = label,
                            bgColor = Color(0xFF9346B2),
                            borderColor = Color(0xFF6B2A85),
                            contentColor = Color.White,
                            usePuzzleShape = true,
                            turnDirectionBadge = turnBadge,
                            isDraggingOverlay = true
                        )
                    }
                }
            }
        }

        if (showInfoCard) {
            LoopsStageInfoDialog(
                stageNumber = uiState.spec.stageNumber,
                totalStages = uiState.spec.totalStages,
                title = uiState.spec.title,
                accentColor = LoopsMintBorder,
                containerColor = LoopsMintBg,
                starsEarned = uiState.stage2Stars,
                rewardCoins = uiState.spec.rewardCoins,
                badgeName = uiState.spec.rewardBadgeName,
                badgeUnlocked = uiState.hasCodeShrinkerBadge,
                mode = uiState.mode,
                onModeChange = onModeChange,
                onMascotTipClick = {
                    showInfoCard = false
                    onHintClick()
                },
                onDismiss = { showInfoCard = false },
                showModeToggle = false
            ) {
                Stage2MissionCard(
                    blocksUsed = uiState.blocksUsed,
                    mode = uiState.mode
                )
            }
        }
    }
}

private fun collectStage2LeafIds(program: List<LoopProgramBlock>): Set<Int> {
    val ids = mutableSetOf<Int>()
    for (block in program) {
        when (block) {
            is LoopProgramBlock.RepeatBlock -> ids.addAll(collectStage2LeafIds(block.body))
            else -> ids.add(block.id)
        }
    }
    return ids
}

private fun findWorkspaceBlockForPreview(
    program: List<LoopProgramBlock>,
    blockId: Int
): LoopProgramBlock? {
    for (block in program) {
        if (block.id == blockId) return block
        if (block is LoopProgramBlock.RepeatBlock) {
            block.body.firstOrNull { it.id == blockId }?.let { return it }
        }
    }
    return null
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoopsStage2ScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        LoopsStage2Screen(
            viewModel = remember { LoopsStage2ViewModel() }
        )
    }
}
