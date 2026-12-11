package com.example.codemaster.ui.loops

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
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
 * Interactive Stage 5 — Loop Control Hero screen.
 * Fits completely inside one mobile viewport without scrolling, matching the CodeMaster
 * reference layout while teaching `break` and `continue` loop control on a 5x5 star board.
 */
@Composable
fun LoopsStage5Screen(
    onHomeClick: () -> Unit = {},
    onSelectStage: (Int) -> Unit = {},
    viewModel: LoopsStage5ViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = uiState.showCompletionScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "loopControlHeroStage5Transition",
        modifier = modifier.fillMaxSize()
    ) { isCompletedScreen ->
        if (isCompletedScreen) {
            LoopsCompletionScreen(
                rewardResult = uiState.completionResult,
                onNextStageClick = onHomeClick,
                onReplayClick = { viewModel.replayStage() },
                onBackToStagesClick = onHomeClick,
                stageNumber = uiState.spec.stageNumber,
                headline = "Loop Control Hero!",
                badgeTitle = uiState.spec.rewardBadgeName,
                defaultCoinsReward = uiState.spec.rewardCoins,
                achievementMessage = "You used continue to skip tiles and break to stop right at 5 stars!",
                emblemPrimaryColor = LoopsPrimaryBlue,
                emblemRingColor = LoopsLightBlue,
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        } else {
            LoopControlViewport(
                uiState = uiState,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onOpenInfoDialog = { viewModel.setShowInfoDialog(true) },
                onPaletteRepeatCountChange = viewModel::setPaletteRepeatCount,
                onTapPaletteBlock = { viewModel.addBlockFromPalette(it) },
                onDropPaletteBlock = { type, target -> viewModel.addBlockFromPalette(type, target) },
                onNestWorkspaceBlock = viewModel::nestExistingBlock,
                onUnnestWorkspaceBlock = viewModel::unnestExistingBlock,
                onSelectInsertTarget = viewModel::setInsertTarget,
                onUpdateBlockRepeatCount = viewModel::updateBlockRepeatCount,
                onMoveUp = viewModel::moveBlockUp,
                onMoveDown = viewModel::moveBlockDown,
                onRemoveBlock = viewModel::removeBlock,
                onClearAll = viewModel::clearProgram,
                onRunClick = viewModel::runProgram,
                onStepClick = viewModel::stepProgram,
                onResetClick = viewModel::resetPuzzle,
                onHintClick = { viewModel.setShowHintDialog(true) }
            )
        }
    }

    if (uiState.showInfoDialog) {
        LoopsStageInfoDialog(
            stageNumber = uiState.spec.stageNumber,
            totalStages = uiState.spec.totalStages,
            title = uiState.spec.title,
            accentColor = LoopsPrimaryBlue,
            containerColor = LoopsLightBlue,
            starsEarned = uiState.stage5Stars,
            rewardCoins = uiState.spec.rewardCoins,
            badgeName = uiState.spec.rewardBadgeName,
            badgeUnlocked = uiState.hasLoopControlHeroBadge,
            mode = uiState.mode,
            onModeChange = viewModel::setMode,
            onMascotTipClick = {
                viewModel.setShowInfoDialog(false)
                viewModel.setShowHintDialog(true)
            },
            onDismiss = { viewModel.setShowInfoDialog(false) }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Mission: Collect 5 stars across the 5×5 board! Use continue to skip unwanted tiles and break to stop the loop once 5 stars are collected.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoopsNavyText
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LoopsLightBlue
                ) {
                    Text(
                        text = if (uiState.mode == LoopMode.LEARN) {
                            "Learn Guide: Set repeat to 25 (or 30) times using ▾ (or nest two repeat 5 loops). Inside, place 'move forward', then 'continue', then 'break'."
                        } else {
                            "Practice: Combine repeat, move forward, continue, and break to collect all 5 stars and stop cleanly!"
                        },
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = LoopsNavyText,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }

    if (uiState.showHintDialog) {
        val hasRepeat = uiState.program.any { it is HeroBlock.RepeatBlock }
        val hasMove = hasHeroBlock(uiState.program) { it is HeroBlock.MoveForwardBlock }
        val hasContinue = hasHeroBlock(uiState.program) { it is HeroBlock.ContinueBlock }
        val hasBreak = hasHeroBlock(uiState.program) { it is HeroBlock.BreakBlock }
        val totalCapacity = estimateTotalIterations(uiState.program)

        val hintMessage = when {
            !hasRepeat ->
                "Start by dragging or tapping 'repeat' into Your Code. Tap ▾ to set it to 25 or 30 (or nest two repeat 5 blocks) to reach across the 5×5 grid."
            totalCapacity < 24 ->
                "The 5×5 grid takes 24 forward steps from start to the 5th star! Tap ▾ on repeat to change 5 to 25 or 30 (or nest repeat 5 inside repeat 5)."
            !hasMove ->
                "Place 'move forward' first inside your repeat loop so the robot advances across each tile."
            !hasContinue ->
                "Add 'continue' right after 'move forward' to skip ahead to the next iteration until 5 stars are collected."
            !hasBreak ->
                "Add 'break' after 'continue' inside your repeat loop so execution stops immediately once 5/5 stars are collected!"
            else ->
                "Awesome loop structure! Tap Run to watch your robot scan the 5×5 board, skip empty tiles, and break at 5 stars!"
        }

        AlertDialog(
            onDismissRequest = { viewModel.setShowHintDialog(false) },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuteRobotHead(bodyColor = LoopsGoldAccent, modifier = Modifier.size(28.dp))
                    Text(
                        text = "Loop Control Hint",
                        fontWeight = FontWeight.ExtraBold,
                        color = LoopsNavyText
                    )
                }
            },
            text = {
                Text(
                    text = hintMessage,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = LoopsNavyText.copy(alpha = 0.88f)
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setShowHintDialog(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = LoopsPrimaryBlue)
                ) {
                    Text("Got it!")
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun LoopControlViewport(
    uiState: LoopsStage5UiState,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onOpenInfoDialog: () -> Unit,
    onPaletteRepeatCountChange: (Int) -> Unit,
    onTapPaletteBlock: (HeroBlockType) -> Unit,
    onDropPaletteBlock: (HeroBlockType, Stage5InsertTarget) -> Unit,
    onNestWorkspaceBlock: (Int, Int) -> Unit,
    onUnnestWorkspaceBlock: (Int) -> Unit,
    onSelectInsertTarget: (Stage5InsertTarget) -> Unit,
    onUpdateBlockRepeatCount: (Int, Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit,
    onClearAll: () -> Unit,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit,
    onHintClick: () -> Unit
) {
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var mainWorkspaceBounds by remember { mutableStateOf<Rect?>(null) }
    val repeatBodyBounds = remember { mutableStateMapOf<Int, Rect>() }

    var activeDragPayload by remember { mutableStateOf<HeroDragPayload?>(null) }
    var dragTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragSizePx by remember { mutableStateOf(Size.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    var hoveredMainWorkspace by remember { mutableStateOf(false) }
    var hoveredRepeatBodyId by remember { mutableStateOf<Int?>(null) }

    fun matchesBounds(rect: Rect): Boolean {
        if (rect.contains(dragPointerInRoot)) return true
        if (dragSizePx.width <= 0f || dragSizePx.height <= 0f) return false
        val draggedRect = Rect(dragTopLeftInRoot, dragSizePx)
        return rect.overlaps(draggedRect)
    }

    fun findBestMatchingRepeatBodyId(excludeBlockId: Int? = null): Int? {
        return repeatBodyBounds.entries
            .asSequence()
            .filter { (repeatId, rect) ->
                repeatId != excludeBlockId && matchesBounds(rect)
            }
            .minByOrNull { (_, rect) -> rect.width * rect.height }
            ?.key
    }

    fun updateDropHover() {
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
        when (val payload = activeDragPayload) {
            is HeroDragPayload.Palette -> {
                val repeatId = findBestMatchingRepeatBodyId()
                if (repeatId != null) {
                    hoveredRepeatBodyId = repeatId
                    return
                }
                val mainBounds = mainWorkspaceBounds
                if (mainBounds != null && matchesBounds(mainBounds)) {
                    hoveredMainWorkspace = true
                }
            }

            is HeroDragPayload.Workspace -> {
                val repeatId = findBestMatchingRepeatBodyId(excludeBlockId = payload.blockId)
                if (repeatId != null) {
                    hoveredRepeatBodyId = repeatId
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
        when (val payload = activeDragPayload) {
            is HeroDragPayload.Palette -> {
                val repeatId = hoveredRepeatBodyId
                if (repeatId != null) {
                    onDropPaletteBlock(payload.type, Stage5InsertTarget.InsideRepeat(repeatId))
                } else if (hoveredMainWorkspace) {
                    onDropPaletteBlock(payload.type, Stage5InsertTarget.TopLevel)
                }
            }

            is HeroDragPayload.Workspace -> {
                val repeatId = hoveredRepeatBodyId
                if (repeatId != null) {
                    onNestWorkspaceBlock(payload.blockId, repeatId)
                } else if (hoveredMainWorkspace) {
                    onUnnestWorkspaceBlock(payload.blockId)
                }
            }

            null -> Unit
        }
        activeDragPayload = null
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
    }

    fun cancelDrag() {
        activeDragPayload = null
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
    }

    val currentRepeatIds = remember(uiState.program) {
        collectHeroRepeatIds(uiState.program)
    }
    repeatBodyBounds.keys.retainAll(currentRepeatIds)

    LoopsDottedBackground(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            LoopControlTopHeader(
                coins = uiState.coins,
                highestUnlockedStage = uiState.highestUnlockedStage,
                stage1Completed = uiState.stage1Completed,
                stage2Completed = uiState.stage2Completed,
                stage3Completed = uiState.stage3Completed,
                stage4Completed = uiState.stage4Completed,
                stage5Completed = uiState.stage5Completed,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onOpenInfoDialog = onOpenInfoDialog
            )

            LoopControlTitleCard(
                spec = uiState.spec,
                onInfoClick = onOpenInfoDialog
            )

            DarkLoopControlBoardCard(
                spec = uiState.spec,
                robotCoord = uiState.robotCoord,
                visitedCoords = uiState.visitedCoords,
                collectedStars = uiState.collectedStars,
                statusText = uiState.statusText,
                currentIteration = uiState.currentIteration,
                totalIterations = uiState.totalIterations
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LoopControlAvailableBlocksCard(
                    enabled = !uiState.isRunning,
                    paletteRepeatCount = uiState.paletteRepeatCount,
                    activeDragPayload = activeDragPayload,
                    onRepeatCountChange = onPaletteRepeatCountChange,
                    onTapBlock = onTapPaletteBlock,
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
                    onDragCancel = ::cancelDrag,
                    modifier = Modifier.weight(0.45f)
                )

                LoopControlCodeWorkspace(
                    program = uiState.program,
                    blocksUsed = uiState.blocksUsed,
                    insertTarget = uiState.insertTarget,
                    activeBlockId = uiState.activeBlockId,
                    isExecuting = uiState.isRunning,
                    hoveredMainWorkspace = hoveredMainWorkspace,
                    hoveredRepeatBodyId = hoveredRepeatBodyId,
                    activeDragPayload = activeDragPayload,
                    feedback = uiState.feedback,
                    onMainWorkspaceBounds = { rect -> mainWorkspaceBounds = rect },
                    onRepeatBodyBounds = { id, rect -> repeatBodyBounds[id] = rect },
                    onSelectInsertTarget = onSelectInsertTarget,
                    onUpdateBlockRepeatCount = onUpdateBlockRepeatCount,
                    onStartWorkspaceDrag = { payload, topLeft, sizePx, pointer ->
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
                    onDragCancel = ::cancelDrag,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                    onRemoveBlock = onRemoveBlock,
                    onClearAll = onClearAll,
                    modifier = Modifier.weight(0.55f)
                )
            }

            PatternControlsRow(
                isRunning = uiState.isRunning,
                onRunClick = onRunClick,
                onStepClick = onStepClick,
                onResetClick = onResetClick,
                onHintClick = onHintClick
            )

            LoopControlProgressFooter(
                starsEarned = uiState.stage5Stars
            )
        }

        val payload = activeDragPayload
        if (payload != null) {
            val (dragType, dragCount) = when (payload) {
                is HeroDragPayload.Palette -> payload.type to uiState.paletteRepeatCount
                is HeroDragPayload.Workspace -> {
                    when (val b = findHeroBlockById(uiState.program, payload.blockId)) {
                        is HeroBlock.BreakBlock -> HeroBlockType.BREAK to 5
                        is HeroBlock.ContinueBlock -> HeroBlockType.CONTINUE to 5
                        is HeroBlock.MoveForwardBlock -> HeroBlockType.MOVE_FORWARD to 5
                        is HeroBlock.RepeatBlock -> HeroBlockType.REPEAT to b.times
                        null -> HeroBlockType.REPEAT to 5
                    }
                }
            }
            val offsetX = (dragTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragTopLeftInRoot.y - rootTopLeft.y).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
            ) {
                HeroDraggedBlockPreview(
                    type = dragType,
                    repeatCount = dragCount
                )
            }
        }
    }
}

private fun collectHeroRepeatIds(blocks: List<HeroBlock>): Set<Int> {
    val ids = mutableSetOf<Int>()
    for (block in blocks) {
        if (block is HeroBlock.RepeatBlock) {
            ids += block.id
            ids += collectHeroRepeatIds(block.body)
        }
    }
    return ids
}

private fun hasHeroBlock(
    blocks: List<HeroBlock>,
    predicate: (HeroBlock) -> Boolean
): Boolean {
    return blocks.any { block ->
        predicate(block) || (block is HeroBlock.RepeatBlock && hasHeroBlock(block.body, predicate))
    }
}

private fun estimateTotalIterations(blocks: List<HeroBlock>): Int {
    var total = 0
    for (block in blocks) {
        when (block) {
            is HeroBlock.MoveForwardBlock -> total += 1
            is HeroBlock.RepeatBlock -> {
                val inner = estimateTotalIterations(block.body)
                total += block.times * if (inner > 0) inner else 1
            }

            is HeroBlock.BreakBlock,
            is HeroBlock.ContinueBlock -> Unit
        }
    }
    return total
}

@Preview(showBackground = true, widthDp = 380, heightDp = 780)
@Composable
private fun LoopsStage5Preview() {
    CodeMasterTheme(dynamicColor = false) {
        LoopControlViewport(
            uiState = LoopsStage5UiState(
                coins = 140,
                stage1Completed = true,
                stage2Completed = true,
                stage3Completed = true,
                stage4Completed = true
            ),
            onHomeClick = {},
            onSelectStage = {},
            onOpenInfoDialog = {},
            onPaletteRepeatCountChange = {},
            onTapPaletteBlock = {},
            onDropPaletteBlock = { _, _ -> },
            onNestWorkspaceBlock = { _, _ -> },
            onUnnestWorkspaceBlock = {},
            onSelectInsertTarget = {},
            onUpdateBlockRepeatCount = { _, _ -> },
            onMoveUp = {},
            onMoveDown = {},
            onRemoveBlock = {},
            onClearAll = {},
            onRunClick = {},
            onStepClick = {},
            onResetClick = {},
            onHintClick = {}
        )
    }
}
