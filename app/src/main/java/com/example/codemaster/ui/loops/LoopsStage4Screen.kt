package com.example.codemaster.ui.loops

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlin.math.roundToInt

/**
 * Interactive Stage 4 — The Pattern Painter screen.
 * Fits completely inside a single mobile viewport without vertical scrolling and
 * teaches nested loops by executing real student-built block trees onto an interactive 3x3 canvas.
 */
@Composable
fun LoopsStage4Screen(
    onHomeClick: () -> Unit = {},
    onSelectStage: (Int) -> Unit = {},
    onNavigateToStage5: (() -> Unit)? = null,
    viewModel: LoopsStage4ViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    AnimatedContent(
        targetState = uiState.showCompletionScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "patternPainterStage4Transition",
        modifier = modifier.fillMaxSize()
    ) { isCompletedScreen ->
        if (isCompletedScreen) {
            LoopsCompletionScreen(
                rewardResult = uiState.completionResult,
                onNextStageClick = {
                    if (onNavigateToStage5 != null) {
                        onNavigateToStage5()
                    } else {
                        viewModel.onNextStageClicked()
                    }
                },
                onReplayClick = { viewModel.replayStage() },
                onBackToStagesClick = onHomeClick,
                stageNumber = uiState.spec.stageNumber,
                headline = "Pattern painted!",
                badgeTitle = uiState.spec.rewardBadgeName,
                defaultCoinsReward = uiState.spec.rewardCoins,
                achievementMessage = "Nested loops painted a whole pattern using only ${uiState.blocksUsed} blocks!",
                emblemPrimaryColor = PatternRepeatDarkEmerald,
                emblemRingColor = PatternRepeatMintBg,
                modifier = Modifier
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        } else {
            PatternPainterViewport(
                uiState = uiState,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onOpenInfoDialog = { viewModel.setShowInfoDialog(true) },
                onTapPaletteBlock = { viewModel.addBlockFromPalette(it) },
                onDropPaletteBlock = { type, target -> viewModel.addBlockFromPalette(type, target) },
                onTapNumber = { num -> viewModel.assignNumberToRepeat(num) },
                onDropNumber = { num, repeatId -> viewModel.assignNumberToRepeat(num, repeatId) },
                onClearRepeatCount = { repeatId -> viewModel.updateBlockRepeatCount(repeatId, null) },
                onNestWorkspaceBlock = viewModel::nestExistingBlock,
                onUnnestWorkspaceBlock = viewModel::unnestExistingBlock,
                onSelectInsertTarget = viewModel::setInsertTarget,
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
        AlertDialog(
            onDismissRequest = { viewModel.setShowInfoDialog(false) },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PainterPaletteIcon(modifier = Modifier.size(32.dp))
                    Column {
                        Text(
                            text = "STAGE 4 OF 5",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LoopsPrimaryBlue
                        )
                        Text(
                            text = uiState.spec.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = LoopsNavyText
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LoopsRewardBanner(
                        starsEarned = uiState.stage4Stars,
                        rewardCoins = uiState.spec.rewardCoins,
                        badgeName = uiState.spec.rewardBadgeName,
                        badgeUnlocked = uiState.hasPatternPainterBadge
                    )

                    // Mode switcher inside Info Card (kept off the top gameplay header)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF1F5FB),
                        border = BorderStroke(1.dp, LoopsCardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PatternPainterMode.entries.forEach { entry ->
                                val selected = entry == uiState.mode
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pattern_mode_${entry.name.lowercase()}")
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            when {
                                                selected && entry == PatternPainterMode.MASTER -> Color(0xFF7C3AED)
                                                selected -> LoopsPrimaryBlue
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { viewModel.setMode(entry) }
                                        .padding(vertical = 6.dp)
                                ) {
                                    Text(
                                        text = entry.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else LoopsSlateText
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Mission: Create your own repeating star pattern on the 3×3 canvas using nested loops! Drag or tap numbers (1–4) into each repeat block's Drop slot.",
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
                            text = when (uiState.mode) {
                                PatternPainterMode.LEARN ->
                                    "Learn: Put an inner 'repeat' + 'print ⭐' AND a 'newline' inside an outer 'repeat' loop, and drag 3 into both repeat slots to paint 3 rows of 3 stars."
                                PatternPainterMode.PRACTICE ->
                                    "Practice: Drag your own repeat counts (1–4) into the repeat Drop slots and experiment with custom repeating patterns!"
                                PatternPainterMode.MASTER ->
                                    "Master: Paint a repeating multi-row nested-loop pattern using ${uiState.spec.masterMaxBlocks} blocks or fewer!"
                            },
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = LoopsNavyText,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.setShowInfoDialog(false) },
                    colors = ButtonDefaults.buttonColors(containerColor = LoopsPrimaryBlue)
                ) {
                    Text("Got it!")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.setShowInfoDialog(false)
                        viewModel.setShowHintDialog(true)
                    }
                ) {
                    Text("Hint", color = LoopsPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }

    if (uiState.showHintDialog) {
        val hasOuter = uiState.program.any { it is PatternBlock.RepeatBlock }
        val hasNested = uiState.hasNestedLoopStructure
        val missingCount = PatternPainterEngine.findFirstMissingRepeatCount(uiState.program) != null
        val hasPrint = containsPrintStar(uiState.program)
        val hasNewline = containsNewline(uiState.program)

        val hintMessage = when {
            !hasOuter ->
                "Start by dragging or tapping 'repeat' into Your Code to create the outer loop (rows)."
            !hasNested ->
                "Now drag or tap a second 'repeat' block inside the first repeat! That inner loop will repeat stars across each row."
            missingCount ->
                "Drag or tap numbers (1–4) into every repeat block's empty [Drop] slot to set how many times it repeats!"
            !hasPrint ->
                "Put 'print ⭐' inside the inner repeat loop so every iteration paints a star on the 3×3 canvas."
            !hasNewline ->
                "Add 'newline' inside the outer repeat (right after the inner repeat) so each row starts on a fresh line!"
            uiState.mode == PatternPainterMode.MASTER && uiState.blocksUsed > uiState.spec.masterMaxBlocks ->
                "Master tip: You only need 4 blocks total — outer repeat, inner repeat, print ⭐, and newline!"
            else ->
                "Your nested loop structure is ready! Tap Run to watch your pattern paint, or Step to trace each star."
        }

        AlertDialog(
            onDismissRequest = { viewModel.setShowHintDialog(false) },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PainterPaletteIcon(modifier = Modifier.size(28.dp))
                    Text(
                        text = "${uiState.mode.label} Hint",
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
                    Text("Back to Painting")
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
                    text = "Stage 5 Unlocked!",
                    fontWeight = FontWeight.ExtraBold,
                    color = LoopsNavyText
                )
            },
            text = {
                Text(
                    text = "Amazing work mastering nested loops in Stage 4! Stage 5 is unlocked and coming soon.",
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
                    Text("Replay Stage 4", color = LoopsPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun PatternPainterViewport(
    uiState: LoopsStage4UiState,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onOpenInfoDialog: () -> Unit,
    onTapPaletteBlock: (PatternBlockType) -> Unit,
    onDropPaletteBlock: (PatternBlockType, PatternInsertTarget) -> Unit,
    onTapNumber: (Int) -> Unit,
    onDropNumber: (Int, Int) -> Unit,
    onClearRepeatCount: (Int) -> Unit,
    onNestWorkspaceBlock: (Int, Int) -> Unit,
    onUnnestWorkspaceBlock: (Int) -> Unit,
    onSelectInsertTarget: (PatternInsertTarget) -> Unit,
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
    val repeatSlotBounds = remember { mutableStateMapOf<Int, Rect>() }

    var activeDragPayload by remember { mutableStateOf<PatternDragPayload?>(null) }
    var dragTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragSizePx by remember { mutableStateOf(Size.Zero) }
    var dragPointerInRoot by remember { mutableStateOf(Offset.Zero) }

    var hoveredMainWorkspace by remember { mutableStateOf(false) }
    var hoveredRepeatBodyId by remember { mutableStateOf<Int?>(null) }
    var hoveredRepeatSlotId by remember { mutableStateOf<Int?>(null) }

    fun matchesBounds(rect: Rect): Boolean {
        if (rect.contains(dragPointerInRoot)) return true
        if (dragSizePx.width <= 0f || dragSizePx.height <= 0f) return false
        val draggedRect = Rect(dragTopLeftInRoot, dragSizePx)
        return rect.overlaps(draggedRect)
    }

    /**
     * Picks the innermost (smallest-area) Repeat body containing the drag pointer
     * so dropping onto a nested inner loop targets the inner loop rather than its parent.
     */
    fun findBestMatchingRepeatBodyId(excludeBlockId: Int? = null): Int? {
        return repeatBodyBounds.entries
            .asSequence()
            .filter { (repeatId, rect) ->
                repeatId != excludeBlockId && matchesBounds(rect)
            }
            .minByOrNull { (_, rect) -> rect.width * rect.height }
            ?.key
    }

    fun findBestMatchingRepeatSlotId(): Int? {
        repeatSlotBounds.entries
            .asSequence()
            .filter { (_, rect) -> matchesBounds(rect) }
            .minByOrNull { (_, rect) -> rect.width * rect.height }
            ?.key
            ?.let { return it }
        return findBestMatchingRepeatBodyId()
    }

    fun updateDropHover() {
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
        hoveredRepeatSlotId = null
        when (val payload = activeDragPayload) {
            is PatternDragPayload.Palette -> {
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

            is PatternDragPayload.Number -> {
                hoveredRepeatSlotId = findBestMatchingRepeatSlotId()
            }

            is PatternDragPayload.Workspace -> {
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
            is PatternDragPayload.Palette -> {
                val repeatId = hoveredRepeatBodyId
                if (repeatId != null) {
                    onDropPaletteBlock(payload.type, PatternInsertTarget.InsideRepeat(repeatId))
                } else if (hoveredMainWorkspace) {
                    onDropPaletteBlock(payload.type, PatternInsertTarget.TopLevel)
                }
            }

            is PatternDragPayload.Number -> {
                val slotId = hoveredRepeatSlotId
                if (slotId != null) {
                    onDropNumber(payload.value, slotId)
                } else {
                    val mainBounds = mainWorkspaceBounds
                    if (mainBounds != null && matchesBounds(mainBounds)) {
                        onTapNumber(payload.value)
                    }
                }
            }

            is PatternDragPayload.Workspace -> {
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
        hoveredRepeatSlotId = null
    }

    fun cancelDrag() {
        activeDragPayload = null
        hoveredMainWorkspace = false
        hoveredRepeatBodyId = null
        hoveredRepeatSlotId = null
    }

    val currentRepeatIds = remember(uiState.program) {
        collectRepeatIds(uiState.program)
    }
    repeatBodyBounds.keys.retainAll(currentRepeatIds)
    repeatSlotBounds.keys.retainAll(currentRepeatIds)

    LoopsDottedBackground(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootTopLeft = it.positionInRoot() }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            PatternTopHeader(
                coins = uiState.coins,
                highestUnlockedStage = uiState.highestUnlockedStage,
                stage1Completed = uiState.stage1Completed,
                stage2Completed = uiState.stage2Completed,
                stage3Completed = uiState.stage3Completed,
                stage4Completed = uiState.stage4Completed,
                onHomeClick = onHomeClick,
                onSelectStage = onSelectStage,
                onOpenInfoDialog = onOpenInfoDialog
            )

            PatternStageTitleCard(
                spec = uiState.spec,
                onInfoClick = onOpenInfoDialog
            )

            DarkPatternCanvasCard(
                spec = uiState.spec,
                mode = uiState.mode,
                starredCells = uiState.starredCells,
                lastPaintedCell = uiState.lastPaintedCell,
                cursorRow = uiState.cursorRow,
                cursorCol = uiState.cursorCol,
                isExecuting = uiState.isRunning || uiState.isStepping
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                PatternAvailableBlocksCard(
                    enabled = !uiState.isRunning,
                    activeDragPayload = activeDragPayload,
                    onTapBlock = onTapPaletteBlock,
                    onTapNumber = onTapNumber,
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

                PatternCodeWorkspace(
                    program = uiState.program,
                    blocksUsed = uiState.blocksUsed,
                    insertTarget = uiState.insertTarget,
                    activeBlockId = uiState.activeBlockId,
                    isExecuting = uiState.isRunning,
                    hoveredMainWorkspace = hoveredMainWorkspace,
                    hoveredRepeatBodyId = hoveredRepeatBodyId,
                    hoveredRepeatSlotId = hoveredRepeatSlotId,
                    activeDragPayload = activeDragPayload,
                    feedback = uiState.feedback,
                    onMainWorkspaceBounds = { rect -> mainWorkspaceBounds = rect },
                    onRepeatBodyBounds = { id, rect -> repeatBodyBounds[id] = rect },
                    onRepeatSlotBounds = { id, rect -> repeatSlotBounds[id] = rect },
                    onSelectInsertTarget = onSelectInsertTarget,
                    onClearRepeatCount = onClearRepeatCount,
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
        }

        // Floating dragged block / number overlay
        val payload = activeDragPayload
        if (payload != null) {
            var dragType: PatternBlockType? = null
            var dragNumber: Int? = null
            var dragRepeatCount: Int? = null
            when (payload) {
                is PatternDragPayload.Palette -> {
                    dragType = payload.type
                }

                is PatternDragPayload.Number -> {
                    dragNumber = payload.value
                }

                is PatternDragPayload.Workspace -> {
                    when (val b = findPatternBlockById(uiState.program, payload.blockId)) {
                        is PatternBlock.PrintStarBlock -> dragType = PatternBlockType.PRINT_STAR
                        is PatternBlock.NewlineBlock -> dragType = PatternBlockType.NEWLINE
                        is PatternBlock.RepeatBlock -> {
                            dragType = PatternBlockType.REPEAT
                            dragRepeatCount = b.times
                        }

                        null -> dragType = PatternBlockType.REPEAT
                    }
                }
            }
            val offsetX = (dragTopLeftInRoot.x - rootTopLeft.x).roundToInt()
            val offsetY = (dragTopLeftInRoot.y - rootTopLeft.y).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
            ) {
                PatternDraggedBlockPreview(
                    type = dragType,
                    numberValue = dragNumber,
                    repeatCount = dragRepeatCount
                )
            }
        }
    }
}

private fun collectRepeatIds(blocks: List<PatternBlock>): Set<Int> {
    val ids = mutableSetOf<Int>()
    for (block in blocks) {
        if (block is PatternBlock.RepeatBlock) {
            ids += block.id
            ids += collectRepeatIds(block.body)
        }
    }
    return ids
}

private fun containsPrintStar(blocks: List<PatternBlock>): Boolean {
    return blocks.any { block ->
        block is PatternBlock.PrintStarBlock ||
            (block is PatternBlock.RepeatBlock && containsPrintStar(block.body))
    }
}

private fun containsNewline(blocks: List<PatternBlock>): Boolean {
    return blocks.any { block ->
        block is PatternBlock.NewlineBlock ||
            (block is PatternBlock.RepeatBlock && containsNewline(block.body))
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 780)
@Composable
private fun LoopsStage4Preview() {
    CodeMasterTheme(dynamicColor = false) {
        PatternPainterViewport(
            uiState = LoopsStage4UiState(coins = 140, stage1Completed = true, stage2Completed = true, stage3Completed = true),
            onHomeClick = {},
            onSelectStage = {},
            onOpenInfoDialog = {},
            onTapPaletteBlock = {},
            onDropPaletteBlock = { _, _ -> },
            onTapNumber = {},
            onDropNumber = { _, _ -> },
            onClearRepeatCount = {},
            onNestWorkspaceBlock = { _, _ -> },
            onUnnestWorkspaceBlock = {},
            onSelectInsertTarget = {},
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
