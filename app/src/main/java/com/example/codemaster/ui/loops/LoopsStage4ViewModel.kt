package com.example.codemaster.ui.loops

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.codemaster.data.local.LoopsProgressSnapshot
import com.example.codemaster.data.local.LoopsProgressStore
import com.example.codemaster.data.local.SharedPrefsLoopsProgressStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for Stage 4 ("The Pattern Painter"):
 * manages nested Repeat block construction, interactive 3x3 canvas animation,
 * Learn / Practice / Master evaluation, Step/Run/Reset, and Stage 5 unlock persistence.
 */
class LoopsStage4ViewModel(
    private val progressStore: LoopsProgressStore? = null,
    private val stepDelayMs: Long = 220L,
    private val completionDelayMs: Long = 600L
) : ViewModel() {

    private var nextBlockId = 1
    private var runJob: Job? = null
    private var activeSession: PatternPainterExecutionSession? = null

    private val initialProgress: LoopsProgressSnapshot =
        progressStore?.loadProgress() ?: LoopsProgressSnapshot(highestUnlockedStage = 4)

    private val _uiState = MutableStateFlow(
        LoopsStage4UiState(
            coins = initialProgress.coins,
            stage1Completed = initialProgress.stage1Completed,
            stage2Completed = initialProgress.stage2Completed,
            stage3Completed = initialProgress.stage3Completed,
            stage4Completed = initialProgress.stage4Completed,
            stage4Stars = initialProgress.stage4Stars,
            highestUnlockedStage = initialProgress.highestUnlockedStage.coerceAtLeast(4),
            unlockedBadges = initialProgress.unlockedBadges
        )
    )
    val uiState: StateFlow<LoopsStage4UiState> = _uiState.asStateFlow()

    fun refreshProgress() {
        val progress = progressStore?.loadProgress() ?: return
        _uiState.update { state ->
            state.copy(
                coins = progress.coins,
                stage1Completed = progress.stage1Completed,
                stage2Completed = progress.stage2Completed,
                stage3Completed = progress.stage3Completed,
                stage4Completed = progress.stage4Completed,
                stage4Stars = progress.stage4Stars,
                highestUnlockedStage = progress.highestUnlockedStage,
                unlockedBadges = progress.unlockedBadges
            )
        }
    }

    fun setMode(mode: PatternPainterMode) {
        if (_uiState.value.isRunning) return
        runJob?.cancel()
        activeSession = null
        _uiState.update { state ->
            resetCanvasState(state).copy(mode = mode)
        }
    }

    fun assignNumberToRepeat(number: Int, explicitRepeatId: Int? = null) {
        if (_uiState.value.isRunning) return
        activeSession = null
        val clamped = number.coerceIn(1, 4)
        _uiState.update { state ->
            val targetRepeatId = resolveTargetRepeatId(state, explicitRepeatId)
            if (targetRepeatId == null) {
                return@update state.copy(
                    feedback = LoopFeedback(
                        tone = FeedbackTone.INFO,
                        title = "Add a repeat block first!",
                        message = "Drag or tap 'repeat' into Your Code, then drag or tap $clamped into its Drop slot."
                    )
                )
            }
            val updatedProgram = updateRepeatTimesRecursive(state.program, targetRepeatId, clamped)
            resetCanvasState(state).copy(
                program = updatedProgram,
                insertTarget = PatternInsertTarget.InsideRepeat(targetRepeatId)
            )
        }
    }

    fun updateBlockRepeatCount(blockId: Int, newTimes: Int?) {
        if (_uiState.value.isRunning) return
        activeSession = null
        val clamped = newTimes?.coerceIn(1, 4)
        _uiState.update { state ->
            val updatedProgram = updateRepeatTimesRecursive(state.program, blockId, clamped)
            resetCanvasState(state).copy(program = updatedProgram)
        }
    }

    fun setInsertTarget(target: PatternInsertTarget) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(insertTarget = target) }
    }

    fun addBlockFromPalette(
        type: PatternBlockType,
        explicitTarget: PatternInsertTarget? = null
    ) {
        if (_uiState.value.isRunning) return
        activeSession = null
        val newId = nextBlockId++
        val newBlock = when (type) {
            PatternBlockType.REPEAT -> PatternBlock.RepeatBlock(id = newId, times = null)
            PatternBlockType.PRINT_STAR -> PatternBlock.PrintStarBlock(id = newId)
            PatternBlockType.NEWLINE -> PatternBlock.NewlineBlock(id = newId)
        }

        _uiState.update { state ->
            val target = explicitTarget ?: state.insertTarget
            val (updatedProgram, newTarget) = insertBlockAtTarget(
                program = state.program,
                newBlock = newBlock,
                target = target
            )
            resetCanvasState(state).copy(
                program = updatedProgram,
                insertTarget = newTarget
            )
        }
    }

    fun nestExistingBlock(blockId: Int, targetRepeatId: Int) {
        if (_uiState.value.isRunning) return
        if (blockId == targetRepeatId) return
        activeSession = null

        _uiState.update { state ->
            val movingBlock = findBlockById(state.program, blockId) ?: return@update state
            // Guard against nesting a repeat inside its own child or deeper than 2 repeat levels
            if (movingBlock is PatternBlock.RepeatBlock) {
                if (containsBlockId(movingBlock.body, targetRepeatId)) return@update state
                if (hasRepeatAncestor(state.program, targetRepeatId)) return@update state
                if (PatternPainterEngine.hasNestedRepeat(listOf(movingBlock))) return@update state
            }
            val without = removeBlockRecursive(state.program, blockId)
            val (updated, _) = insertBlockAtTarget(
                program = without,
                newBlock = movingBlock,
                target = PatternInsertTarget.InsideRepeat(targetRepeatId)
            )
            resetCanvasState(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
    }

    fun unnestExistingBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null

        _uiState.update { state ->
            val movingBlock = findBlockById(state.program, blockId) ?: return@update state
            val without = removeBlockRecursive(state.program, blockId)
            val updated = without + movingBlock
            resetCanvasState(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
    }

    fun removeBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null

        _uiState.update { state ->
            val updated = removeBlockRecursive(state.program, blockId)
            resetCanvasState(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
    }

    fun moveBlockUp(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null
        _uiState.update { state ->
            resetCanvasState(state).copy(
                program = moveBlockRecursive(state.program, blockId, -1)
            )
        }
    }

    fun moveBlockDown(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null
        _uiState.update { state ->
            resetCanvasState(state).copy(
                program = moveBlockRecursive(state.program, blockId, 1)
            )
        }
    }

    fun clearProgram() {
        if (_uiState.value.isRunning) return
        runJob?.cancel()
        activeSession = null
        _uiState.update { state ->
            resetCanvasState(state).copy(
                program = emptyList(),
                insertTarget = PatternInsertTarget.TopLevel
            )
        }
    }

    fun setShowInfoDialog(show: Boolean) {
        _uiState.update { it.copy(showInfoDialog = show) }
    }

    fun setShowHintDialog(show: Boolean) {
        _uiState.update { it.copy(showHintDialog = show) }
    }

    fun runProgram() {
        val snapshot = _uiState.value
        if (snapshot.isRunning) return

        runJob?.cancel()
        val session = PatternPainterExecutionSession(
            program = snapshot.program,
            mode = snapshot.mode,
            spec = snapshot.spec
        )
        session.initialOutcomeIfEmpty?.let { emptyOutcome ->
            handleOutcome(emptyOutcome)
            return
        }
        activeSession = session

        _uiState.update {
            resetCanvasState(it).copy(
                isRunning = true,
                isStepping = false
            )
        }

        runJob = viewModelScope.launch {
            while (!session.isFinished) {
                val step = session.nextStep() ?: break
                applyStep(step, stepping = false)
                val outcome = step.outcomeIfFinished
                if (outcome != null) {
                    _uiState.update { it.copy(isRunning = false, activeBlockId = null) }
                    handleOutcomeAnimated(outcome)
                    return@launch
                }
                if (stepDelayMs > 0L) {
                    delay(stepDelayMs)
                }
            }
            _uiState.update { it.copy(isRunning = false, activeBlockId = null) }
        }
    }

    fun stepProgram() {
        val snapshot = _uiState.value
        if (snapshot.isRunning) return

        val existing = activeSession
        val session = if (existing != null && !existing.isFinished) {
            existing
        } else {
            val fresh = PatternPainterExecutionSession(
                program = snapshot.program,
                mode = snapshot.mode,
                spec = snapshot.spec
            )
            fresh.initialOutcomeIfEmpty?.let { emptyOutcome ->
                handleOutcome(emptyOutcome)
                return
            }
            _uiState.update { resetCanvasState(it).copy(isStepping = true) }
            activeSession = fresh
            fresh
        }

        val step = session.nextStep() ?: return
        applyStep(step, stepping = step.outcomeIfFinished == null)
        step.outcomeIfFinished?.let { outcome ->
            _uiState.update { it.copy(isStepping = false, activeBlockId = null) }
            viewModelScope.launch {
                handleOutcomeAnimated(outcome)
            }
        }
    }

    fun resetPuzzle() {
        runJob?.cancel()
        activeSession = null
        _uiState.update { state ->
            resetCanvasState(state).copy(isRunning = false)
        }
    }

    fun replayStage() {
        runJob?.cancel()
        activeSession = null
        _uiState.update { state ->
            resetCanvasState(state).copy(
                isRunning = false,
                showCompletionScreen = false,
                completionResult = null,
                showNextStageComingSoonDialog = false
            )
        }
    }

    fun onNextStageClicked() {
        _uiState.update { it.copy(showNextStageComingSoonDialog = true) }
    }

    fun dismissNextStageDialog() {
        _uiState.update { it.copy(showNextStageComingSoonDialog = false) }
    }

    private fun applyStep(step: PatternStepResult, stepping: Boolean) {
        _uiState.update { state ->
            state.copy(
                starredCells = step.starredCells,
                lastPaintedCell = step.lastPaintedCell,
                cursorRow = step.cursorRow,
                cursorCol = step.cursorCol,
                activeBlockId = step.activeBlockId,
                isStepping = stepping
            )
        }
    }

    private suspend fun handleOutcomeAnimated(outcome: PatternOutcome) {
        if (outcome is PatternOutcome.Success) {
            handleOutcome(outcome)
            if (completionDelayMs > 0L) {
                delay(completionDelayMs)
            }
            _uiState.update { it.copy(showCompletionScreen = true) }
        } else {
            handleOutcome(outcome)
        }
    }

    private fun handleOutcome(outcome: PatternOutcome) {
        val spec = _uiState.value.spec
        when (outcome) {
            is PatternOutcome.Success -> {
                val rewardResult = progressStore?.recordStageCompletion(
                    stageNumber = spec.stageNumber,
                    stars = outcome.starsEarned,
                    coinsReward = spec.rewardCoins,
                    badgeName = spec.rewardBadgeName
                )
                val updatedProgress = progressStore?.loadProgress()

                val msg = when (outcome.mode) {
                    PatternPainterMode.LEARN ->
                        "Painted 3×3 (${outcome.starredCells.size} stars) with nested loops in ${outcome.blocksUsed} blocks!"
                    PatternPainterMode.PRACTICE ->
                        "Painted custom ${outcome.rowsUsed}×${outcome.maxColsUsed} pattern (${outcome.starredCells.size} stars) with nested loops!"
                    PatternPainterMode.MASTER ->
                        "Mastery achieved! Painted ${outcome.starredCells.size} stars using only ${outcome.blocksUsed} blocks!"
                }

                _uiState.update { state ->
                    state.copy(
                        coins = updatedProgress?.coins ?: (state.coins + if (!state.stage4Completed) spec.rewardCoins else 0),
                        stage4Completed = true,
                        stage4Stars = updatedProgress?.stage4Stars ?: maxOf(state.stage4Stars, outcome.starsEarned),
                        highestUnlockedStage = updatedProgress?.highestUnlockedStage ?: maxOf(state.highestUnlockedStage, 5),
                        unlockedBadges = updatedProgress?.unlockedBadges ?: (state.unlockedBadges + spec.rewardBadgeName),
                        completionResult = rewardResult,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.SUCCESS,
                            title = "Pattern painted!",
                            message = msg
                        )
                    )
                }
            }

            PatternOutcome.EmptyProgram -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.INFO,
                            title = "Your workspace is empty!",
                            message = "Drag or tap 'repeat', nest another 'repeat' inside it, then add 'print ⭐' and 'newline'."
                        )
                    )
                }
            }

            PatternOutcome.NoStarsPrinted -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "No stars painted yet",
                            message = "Put a 'print ⭐' block inside your inner 'repeat' block!"
                        )
                    )
                }
            }

            is PatternOutcome.NoNestedLoop -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Use nested loops!",
                            message = "Painted ${outcome.starsPainted} stars, but needs a 'repeat' inside another 'repeat' block."
                        )
                    )
                }
            }

            is PatternOutcome.MissingRepeatCount -> {
                _uiState.update {
                    it.copy(
                        activeBlockId = outcome.repeatBlockId,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Choose repeat count!",
                            message = "Drag or tap a number (1–4) into the empty repeat [Drop] slot."
                        )
                    )
                }
            }

            is PatternOutcome.RowOverflow -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "Row ${outcome.row + 1} overflow!",
                            message = "Canvas is ${outcome.maxCols} columns wide. Put 'newline' inside the outer repeat after the inner loop."
                        )
                    )
                }
            }

            is PatternOutcome.GridOverflow -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "Past bottom of 3×3 canvas!",
                            message = "Canvas has ${outcome.maxRows} rows. Set outer repeat to 3 or fewer (or remove extra newlines)."
                        )
                    )
                }
            }

            is PatternOutcome.LearnNeeds3By3 -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Almost there!",
                            message = "Learn mode aims for 3 rows × 3 stars (got ${outcome.rowsUsed} rows, ${outcome.starsPainted} stars). Set both loops to 3!"
                        )
                    )
                }
            }

            is PatternOutcome.PracticeNeedsMoreStars -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Paint a bigger pattern!",
                            message = "Try painting at least 2 rows / multiple stars using your nested loops."
                        )
                    )
                }
            }

            is PatternOutcome.MasterTooManyBlocks -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Use fewer blocks for Master!",
                            message = "Painted ${outcome.starsPainted} stars with ${outcome.blocksUsed} blocks. Master goal: ${outcome.maxBlocks} blocks or fewer!"
                        )
                    )
                }
            }
        }
    }

    private fun resetCanvasState(state: LoopsStage4UiState): LoopsStage4UiState {
        return state.copy(
            starredCells = emptySet(),
            lastPaintedCell = null,
            cursorRow = 0,
            cursorCol = 0,
            activeBlockId = null,
            isStepping = false,
            feedback = null
        )
    }

    private fun insertBlockAtTarget(
        program: List<PatternBlock>,
        newBlock: PatternBlock,
        target: PatternInsertTarget
    ): Pair<List<PatternBlock>, PatternInsertTarget> {
        return when (target) {
            PatternInsertTarget.TopLevel -> {
                val updated = program + newBlock
                val autoTarget = if (newBlock is PatternBlock.RepeatBlock) {
                    PatternInsertTarget.InsideRepeat(newBlock.id)
                } else {
                    target
                }
                updated to autoTarget
            }

            is PatternInsertTarget.InsideRepeat -> {
                val targetDepth = depthOfBlock(program, target.repeatBlockId)
                if (targetDepth == -1) {
                    // Fallback to TopLevel if target no longer exists
                    val updated = program + newBlock
                    val autoTarget = if (newBlock is PatternBlock.RepeatBlock) {
                        PatternInsertTarget.InsideRepeat(newBlock.id)
                    } else {
                        PatternInsertTarget.TopLevel
                    }
                    return updated to autoTarget
                }

                // Prevent nesting a Repeat inside a depth-2 Repeat (max 2 loop levels)
                if (newBlock is PatternBlock.RepeatBlock && targetDepth >= 1) {
                    val insertedAtTop = program + newBlock
                    return insertedAtTop to PatternInsertTarget.InsideRepeat(newBlock.id)
                }

                val updated = insertInsideRepeatById(program, target.repeatBlockId, newBlock)
                val nextTarget = if (newBlock is PatternBlock.RepeatBlock) {
                    PatternInsertTarget.InsideRepeat(newBlock.id)
                } else {
                    target
                }
                updated to nextTarget
            }
        }
    }

    private fun insertInsideRepeatById(
        blocks: List<PatternBlock>,
        repeatId: Int,
        newBlock: PatternBlock
    ): List<PatternBlock> {
        return blocks.map { block ->
            if (block is PatternBlock.RepeatBlock) {
                if (block.id == repeatId) {
                    block.copy(body = block.body + newBlock)
                } else {
                    block.copy(body = insertInsideRepeatById(block.body, repeatId, newBlock))
                }
            } else {
                block
            }
        }
    }

    private fun resolveTargetRepeatId(
        state: LoopsStage4UiState,
        explicitRepeatId: Int?
    ): Int? {
        if (explicitRepeatId != null) {
            return if (findBlockById(state.program, explicitRepeatId) is PatternBlock.RepeatBlock) {
                explicitRepeatId
            } else {
                null
            }
        }
        val currentTarget = state.insertTarget
        if (currentTarget is PatternInsertTarget.InsideRepeat) {
            val targetBlock = findBlockById(state.program, currentTarget.repeatBlockId)
            if (targetBlock is PatternBlock.RepeatBlock && targetBlock.times == null) {
                return targetBlock.id
            }
        }
        PatternPainterEngine.findFirstMissingRepeatCount(state.program)?.let { return it }
        if (currentTarget is PatternInsertTarget.InsideRepeat &&
            findBlockById(state.program, currentTarget.repeatBlockId) is PatternBlock.RepeatBlock
        ) {
            return currentTarget.repeatBlockId
        }
        return findLastRepeatBlockId(state.program)
    }

    private fun findLastRepeatBlockId(blocks: List<PatternBlock>): Int? {
        var lastId: Int? = null
        for (block in blocks) {
            if (block is PatternBlock.RepeatBlock) {
                lastId = block.id
                findLastRepeatBlockId(block.body)?.let { lastId = it }
            }
        }
        return lastId
    }

    private fun updateRepeatTimesRecursive(
        blocks: List<PatternBlock>,
        blockId: Int,
        newTimes: Int?
    ): List<PatternBlock> {
        return blocks.map { block ->
            if (block is PatternBlock.RepeatBlock) {
                val updatedBody = updateRepeatTimesRecursive(block.body, blockId, newTimes)
                if (block.id == blockId) {
                    block.copy(times = newTimes, body = updatedBody)
                } else {
                    block.copy(body = updatedBody)
                }
            } else {
                block
            }
        }
    }

    private fun sanitizeInsertTarget(
        program: List<PatternBlock>,
        target: PatternInsertTarget
    ): PatternInsertTarget {
        if (target is PatternInsertTarget.InsideRepeat) {
            if (findBlockById(program, target.repeatBlockId) == null) {
                return PatternInsertTarget.TopLevel
            }
        }
        return target
    }

    private fun findBlockById(blocks: List<PatternBlock>, id: Int): PatternBlock? {
        for (block in blocks) {
            if (block.id == id) return block
            if (block is PatternBlock.RepeatBlock) {
                findBlockById(block.body, id)?.let { return it }
            }
        }
        return null
    }

    private fun containsBlockId(blocks: List<PatternBlock>, targetId: Int): Boolean {
        for (block in blocks) {
            if (block.id == targetId) return true
            if (block is PatternBlock.RepeatBlock && containsBlockId(block.body, targetId)) {
                return true
            }
        }
        return false
    }

    private fun depthOfBlock(blocks: List<PatternBlock>, id: Int, depth: Int = 0): Int {
        for (block in blocks) {
            if (block.id == id) return depth
            if (block is PatternBlock.RepeatBlock) {
                val found = depthOfBlock(block.body, id, depth + 1)
                if (found != -1) return found
            }
        }
        return -1
    }

    private fun hasRepeatAncestor(blocks: List<PatternBlock>, targetId: Int): Boolean {
        return depthOfBlock(blocks, targetId) > 0
    }

    private fun removeBlockRecursive(blocks: List<PatternBlock>, blockId: Int): List<PatternBlock> {
        return blocks.mapNotNull { block ->
            when {
                block.id == blockId -> null
                block is PatternBlock.RepeatBlock ->
                    block.copy(body = removeBlockRecursive(block.body, blockId))
                else -> block
            }
        }
    }

    private fun moveBlockRecursive(
        blocks: List<PatternBlock>,
        blockId: Int,
        delta: Int
    ): List<PatternBlock> {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index != -1) {
            val targetIndex = index + delta
            if (targetIndex !in blocks.indices) return blocks
            val mutable = blocks.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(targetIndex, item)
            return mutable
        }
        return blocks.map { block ->
            if (block is PatternBlock.RepeatBlock) {
                block.copy(body = moveBlockRecursive(block.body, blockId, delta))
            } else {
                block
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoopsStage4ViewModel(
                        progressStore = SharedPrefsLoopsProgressStore(context)
                    ) as T
                }
            }
    }
}
