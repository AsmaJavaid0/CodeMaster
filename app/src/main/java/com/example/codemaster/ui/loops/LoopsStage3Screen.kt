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
 * Stage 3 — The Treasure Collector screen.
 * Fits compactly inside a single mobile viewport (no vertical scrolling) while preserving
 * CodeMaster's visual identity, Learn/Practice modes, drag-and-drop while-loop debugging,
 * randomized 5..15 gold digs, infinite-loop protection, and Treasure Collector rewards.
 */
@Composable
fun LoopsStage3Screen(
    onHomeClick: () -> Unit = {},
    onSelectStage: (Int) -> Unit = {},
    onNavigateToStage4: (() -> Unit)? = null,
    viewModel: LoopsStage3ViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = uiState.showCompletionScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "treasureStage3Transition",
        modifier = modifier.fillMaxSize()
    ) { isCompletedScreen ->
        if (isCompletedScreen) {
            LoopsCompletionScreen(
                rewardResult = uiState.completionResult,
                onNextStageClick = {
                    if (onNavigateToStage4 != null) {
                        onNavigateToStage4()
                    } else {
                        viewModel.onNextStageClicked()
                    }
                },
                onReplayClick = { viewModel.replayStage() },
                onBackToStagesClick = onHomeClick,
                stageNumber = uiState.spec.stageNumber,
                headline = "Treasure collected!",
                badgeTitle = uiState.spec.rewardBadgeName,
                defaultCoinsReward = uiState.spec.rewardCoins,
                achievementMessage = "while coins < 100 kept digging until the chest could open!",
                emblemPrimaryColor = LoopsGoldAccent,
                emblemRingColor = LoopsGoldBg,
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        } else {
            TreasureGameplayViewport(
                uiState = uiState,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onOpenMissionDialog = { viewModel.setShowMissionDialog(true) },
                onTapPaletteBlock = { viewModel.addBlockFromPalette(it) },
                onDropPaletteBlock = { type, target -> viewModel.addBlockFromPalette(type, target) },
                onNestWorkspaceBlock = viewModel::nestExistingBlock,
                onUnnestWorkspaceBlock = viewModel::unnestExistingBlock,
                onSelectInsertTarget = viewModel::setInsertTarget,
                onMoveUp = viewModel::moveBlockUp,
                onMoveDown = viewModel::moveBlockDown,
                onRemoveBlock = viewModel::removeBlock,
                onRunClick = viewModel::runProgram,
                onStepClick = viewModel::stepProgram,
                onResetClick = viewModel::resetPuzzle,
                onHintClick = { viewModel.setShowHintDialog(true) }
            )
        }
    }

    // Hidden Mission & Instructions card opened by tapping the Robot + i icon button or Stage 3 header
    if (uiState.showMissionDialog) {
        LoopsStageInfoDialog(
            stageNumber = uiState.spec.stageNumber,
            totalStages = uiState.spec.totalStages,
            title = uiState.spec.title,
            accentColor = LoopsMintBorder,
            containerColor = LoopsMintBg,
            starsEarned = uiState.stage3Stars,
            rewardCoins = uiState.spec.rewardCoins,
            badgeName = uiState.spec.rewardBadgeName,
            badgeUnlocked = uiState.hasTreasureCollectorBadge,
            mode = uiState.mode,
            onModeChange = viewModel::setMode,
            onMascotTipClick = {
                viewModel.setShowMissionDialog(false)
                viewModel.setShowHintDialog(true)
            },
            onDismiss = { viewModel.setShowMissionDialog(false) }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Mission: Collect at least 100 gold coins. Each dig randomly gives 5–15 coins, then automatically opens the treasure chest!",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoopsNavyText
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LoopsMintBg
                ) {
                    Text(
                        text = if (uiState.mode == LoopMode.LEARN) {
                            "Learn Guide: The starter while loop digs forever because your total never changes! Drag or tap 'Add found coins to total' inside 'while coins < 100', keep 'Finish mission' at the end, and watch the chest open automatically once coins reach 100+."
                        } else {
                            "Practice: Debug the broken starter code using 'Dig for coins', 'Add found coins to total', and 'Finish mission' so the while loop stops at 100+ gold."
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
        val hasAddCoinsInsideWhile = uiState.program.any { block ->
            block is TreasureBlock.WhileCoinsBelow100 &&
                block.body.any { it is TreasureBlock.AddFoundCoinsToTotal }
        }
        val hasFinishAtEnd = uiState.program.lastOrNull() is TreasureBlock.FinishMission

        val hintMsg = when {
            !hasAddCoinsInsideWhile ->
                "Without 'Add found coins to total' inside the while loop, coins stay at 0 and the loop never ends! Drag or tap 'Add found coins to total' inside 'while coins < 100'."
            !hasFinishAtEnd ->
                "Make sure 'Finish mission' is placed right after 'while coins < 100' so the mission completes once your chest opens at 100+ gold!"
            else ->
                "Your loop updates the coin total and opens the chest automatically at 100+ gold! Press Run to watch the digs, or Step to trace each action."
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
                        text = "Debugging Hint",
                        fontWeight = FontWeight.ExtraBold,
                        color = LoopsNavyText
                    )
                }
            },
            text = {
                Text(
                    text = hintMsg,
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

    if (uiState.showNextStageComingSoonDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissNextStageDialog() },
            title = {
                Text(
                    text = "Stage 4 Unlocked!",
                    fontWeight = FontWeight.ExtraBold,
                    color = LoopsNavyText
                )
            },
            text = {
                Text(
                    text = "Awesome job completing Stage 3: Treasure Collector! Stage 4 is now unlocked and coming soon.",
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
                    Text("Replay Stage 3", color = LoopsPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun TreasureGameplayViewport(
    uiState: LoopsStage3UiState,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onOpenMissionDialog: () -> Unit,
    onTapPaletteBlock: (TreasureBlockType) -> Unit,
    onDropPaletteBlock: (TreasureBlockType, TreasureInsertTarget) -> Unit,
    onNestWorkspaceBlock: (Int, Int) -> Unit,
    onUnnestWorkspaceBlock: (Int) -> Unit,
    onSelectInsertTarget: (TreasureInsertTarget) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit,
    onHintClick: () -> Unit
) {
    var rootTopLeft by remember { mutableStateOf(Offset.Zero) }
    var mainWorkspaceBounds by remember { mutableStateOf<Rect?>(null) }
    val whileBodyBounds = remember { mutableStateMapOf<Int, Rect>() }

    var activeDragPayload by remember { mutableStateOf<TreasureDragPayload?>(null) }
    var dragTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragSizePx by remember { mutableStateOf(Size.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    var hoveredMainWorkspace by remember { mutableStateOf(false) }
    var hoveredWhileBodyId by remember { mutableStateOf<Int?>(null) }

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
        hoveredMainWorkspace = false
        hoveredWhileBodyId = null

        when (payload) {
            is TreasureDragPayload.Palette -> {
                if (payload.type != TreasureBlockType.WHILE_COINS_LT_100) {
                    val whileId = whileBodyBounds.entries
                        .firstOrNull { (_, rect) -> matchesBounds(rect) }
                        ?.key
                    if (whileId != null) {
                        hoveredWhileBodyId = whileId
                        return
                    }
                }
                val mainBounds = mainWorkspaceBounds
                if (mainBounds != null && matchesBounds(mainBounds)) {
                    hoveredMainWorkspace = true
                }
            }

            is TreasureDragPayload.Workspace -> {
                val whileId = whileBodyBounds.entries
                    .firstOrNull { (_, rect) -> matchesBounds(rect) }
                    ?.key
                if (whileId != null) {
                    hoveredWhileBodyId = whileId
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
            is TreasureDragPayload.Palette -> {
                val whileId = hoveredWhileBodyId
                if (whileId != null && payload.type != TreasureBlockType.WHILE_COINS_LT_100) {
                    onDropPaletteBlock(payload.type, TreasureInsertTarget.InsideWhile(whileId))
                } else if (hoveredMainWorkspace) {
                    onDropPaletteBlock(payload.type, TreasureInsertTarget.TopLevel)
                }
            }

            is TreasureDragPayload.Workspace -> {
                val whileId = hoveredWhileBodyId
                if (whileId != null) {
                    onNestWorkspaceBlock(payload.blockId, whileId)
                } else if (hoveredMainWorkspace) {
                    onUnnestWorkspaceBlock(payload.blockId)
                }
            }

            null -> Unit
        }

        activeDragPayload = null
        hoveredMainWorkspace = false
        hoveredWhileBodyId = null
    }

    fun cancelDrag() {
        activeDragPayload = null
        hoveredMainWorkspace = false
        hoveredWhileBodyId = null
    }

    // Prune stale bounds for removed while blocks
    val currentWhileIds = uiState.program
        .filterIsInstance<TreasureBlock.WhileCoinsBelow100>()
        .map { it.id }
        .toSet()
    whileBodyBounds.keys.retainAll(currentWhileIds)

    LoopsDottedBackground(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            TreasureTopHeader(
                coins = uiState.coins,
                highestUnlockedStage = uiState.highestUnlockedStage,
                stage1Completed = uiState.stage1Completed,
                stage2Completed = uiState.stage2Completed,
                stage3Completed = uiState.stage3Completed,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onOpenMissionDialog = onOpenMissionDialog
            )

            TreasureStageCompactTitleRow(
                title = uiState.spec.title,
                starsEarned = uiState.stage3Stars,
                onOpenInfoClick = onOpenMissionDialog
            )

            CompactTreasureMazeCard(
                spec = uiState.spec,
                robotCoord = uiState.robotCoord,
                gold = uiState.gold,
                lastFoundGold = uiState.lastFoundGold,
                digsCount = uiState.digsCount,
                visitedDigSites = uiState.visitedDigSites,
                activeDigSite = uiState.activeDigSite,
                chestOpened = uiState.chestOpened,
                conditionPassed = uiState.conditionPassed,
                statusText = uiState.statusText,
                goldProgressFraction = uiState.goldProgressFraction
            )

            TreasureAvailableBlocksTray(
                enabled = !uiState.isRunning,
                activeDragPayload = activeDragPayload,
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
                onDragCancel = ::cancelDrag
            )

            TreasureCodeWorkspace(
                program = uiState.program,
                blocksUsed = uiState.blocksUsed,
                mode = uiState.mode,
                insertTarget = uiState.insertTarget,
                activeBlockId = uiState.activeBlockId,
                isRunning = uiState.isRunning,
                hoveredMainWorkspace = hoveredMainWorkspace,
                hoveredWhileBodyId = hoveredWhileBodyId,
                activeDragPayload = activeDragPayload,
                feedback = uiState.feedback,
                onMainWorkspaceBounds = { mainWorkspaceBounds = it },
                onWhileBodyBounds = { whileId, rect -> whileBodyBounds[whileId] = rect },
                onSelectInsertTarget = onSelectInsertTarget,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onRemove = onRemoveBlock,
                onStartWorkspaceDrag = { blockId, topLeft, sizePx, pointer ->
                    activeDragPayload = TreasureDragPayload.Workspace(blockId)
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
                modifier = Modifier.weight(1f)
            )

            TreasureControlsRow(
                isRunning = uiState.isRunning,
                onRunClick = onRunClick,
                onStepClick = onStepClick,
                onResetClick = onResetClick,
                onHintClick = onHintClick
            )
        }

        // Floating dragged block overlay
        val payload = activeDragPayload
        if (payload != null) {
            val dragType = when (payload) {
                is TreasureDragPayload.Palette -> payload.type
                is TreasureDragPayload.Workspace -> {
                    when (findTreasureBlock(uiState.program, payload.blockId)) {
                        is TreasureBlock.DigForCoins -> TreasureBlockType.DIG_FOR_COINS
                        is TreasureBlock.AddFoundCoinsToTotal -> TreasureBlockType.ADD_FOUND_COINS
                        is TreasureBlock.FinishMission -> TreasureBlockType.FINISH_MISSION
                        else -> TreasureBlockType.WHILE_COINS_LT_100
                    }
                }
            }
            val offsetX = (dragTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragTopLeftInRoot.y - rootTopLeft.y).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .scale(1.06f)
            ) {
                TreasureBlockChip(
                    type = dragType,
                    isDraggingOverlay = true
                )
            }
        }
    }
}

private fun findTreasureBlock(program: List<TreasureBlock>, id: Int): TreasureBlock? {
    for (block in program) {
        if (block.id == id) return block
        if (block is TreasureBlock.WhileCoinsBelow100) {
            block.body.firstOrNull { it.id == id }?.let { return it }
        }
    }
    return null
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoopsStage3ScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        LoopsStage3Screen(
            viewModel = remember { LoopsStage3ViewModel() }
        )
    }
}
