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
 * ViewModel coordinating Stage 5 ("Loop Control Hero"):
 * draggable `repeat`, `break`, `continue`, and `move forward` blocks,
 * live 5x5 robot animation, block highlighting, star counter, Run/Step/Reset/Hint,
 * and Stage 5 completion & reward persistence.
 */
class LoopsStage5ViewModel(
    private val progressStore: LoopsProgressStore? = null,
    private val stepDelayMs: Long = 160L,
    private val completionDelayMs: Long = 600L
) : ViewModel() {

    private var nextBlockId = 1
    private var runJob: Job? = null
    private var activeSession: LoopControlExecutionSession? = null

    private val initialProgress: LoopsProgressSnapshot =
        progressStore?.loadProgress() ?: LoopsProgressSnapshot(highestUnlockedStage = 5)

    private val _uiState = MutableStateFlow(
        LoopsStage5UiState(
            coins = initialProgress.coins,
            stage1Completed = initialProgress.stage1Completed,
            stage2Completed = initialProgress.stage2Completed,
            stage3Completed = initialProgress.stage3Completed,
            stage4Completed = initialProgress.stage4Completed,
            stage5Completed = initialProgress.stage5Completed,
            stage5Stars = initialProgress.stage5Stars,
            highestUnlockedStage = initialProgress.highestUnlockedStage.coerceAtLeast(5),
            unlockedBadges = initialProgress.unlockedBadges
        )
    )
    val uiState: StateFlow<LoopsStage5UiState> = _uiState.asStateFlow()

    fun refreshProgress() {
        val progress = progressStore?.loadProgress() ?: return
        _uiState.update { state ->
            state.copy(
                coins = progress.coins,
                stage1Completed = progress.stage1Completed,
                stage2Completed = progress.stage2Completed,
                stage3Completed = progress.stage3Completed,
                stage4Completed = progress.stage4Completed,
                stage5Completed = progress.stage5Completed,
                stage5Stars = progress.stage5Stars,
                highestUnlockedStage = progress.highestUnlockedStage,
                unlockedBadges = progress.unlockedBadges
            )
        }
    }

    fun setMode(mode: LoopMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setPaletteRepeatCount(count: Int) {
        if (_uiState.value.isRunning) return
        val clamped = count.coerceIn(1, 35)
        _uiState.update { it.copy(paletteRepeatCount = clamped) }
    }

    fun updateBlockRepeatCount(blockId: Int, newTimes: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null
        val clamped = newTimes.coerceIn(1, 35)
        _uiState.update { state ->
            val updated = updateRepeatTimesRecursive(state.program, blockId, clamped)
            resetSimulationState(state).copy(program = updated)
        }
    }

    fun setInsertTarget(target: Stage5InsertTarget) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(insertTarget = target) }
    }

    fun addBlockFromPalette(
        type: HeroBlockType,
        explicitTarget: Stage5InsertTarget? = null
    ) {
        if (_uiState.value.isRunning) return
        activeSession = null
        val newId = nextBlockId++
        val currentState = _uiState.value
        val newBlock = when (type) {
            HeroBlockType.REPEAT -> HeroBlock.RepeatBlock(id = newId, times = currentState.paletteRepeatCount)
            HeroBlockType.BREAK -> HeroBlock.BreakBlock(id = newId)
            HeroBlockType.CONTINUE -> HeroBlock.ContinueBlock(id = newId)
            HeroBlockType.MOVE_FORWARD -> HeroBlock.MoveForwardBlock(id = newId)
        }

        _uiState.update { state ->
            val target = explicitTarget ?: state.insertTarget
            val (updatedProgram, nextTarget) = insertBlockAtTarget(
                program = state.program,
                newBlock = newBlock,
                target = target
            )
            resetSimulationState(state).copy(
                program = updatedProgram,
                insertTarget = nextTarget
            )
        }
    }

    fun nestExistingBlock(blockId: Int, targetRepeatId: Int) {
        if (_uiState.value.isRunning) return
        if (blockId == targetRepeatId) return
        activeSession = null

        _uiState.update { state ->
            val moving = findBlockById(state.program, blockId) ?: return@update state
            if (moving is HeroBlock.RepeatBlock) {
                if (containsBlockId(moving.body, targetRepeatId)) return@update state
                if (depthOfBlock(state.program, targetRepeatId) >= 1) return@update state
                if (moving.body.any { it is HeroBlock.RepeatBlock }) return@update state
            }
            val without = removeBlockRecursive(state.program, blockId)
            val (updated, _) = insertBlockAtTarget(
                program = without,
                newBlock = moving,
                target = Stage5InsertTarget.InsideRepeat(targetRepeatId)
            )
            resetSimulationState(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
    }

    fun unnestExistingBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null

        _uiState.update { state ->
            val moving = findBlockById(state.program, blockId) ?: return@update state
            val without = removeBlockRecursive(state.program, blockId)
            val updated = without + moving
            resetSimulationState(state).copy(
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
            resetSimulationState(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
    }

    fun moveBlockUp(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null
        _uiState.update { state ->
            resetSimulationState(state).copy(
                program = moveBlockRecursive(state.program, blockId, -1)
            )
        }
    }

    fun moveBlockDown(blockId: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null
        _uiState.update { state ->
            resetSimulationState(state).copy(
                program = moveBlockRecursive(state.program, blockId, 1)
            )
        }
    }

    fun clearProgram() {
        if (_uiState.value.isRunning) return
        runJob?.cancel()
        activeSession = null
        _uiState.update { state ->
            resetSimulationState(state).copy(
                program = emptyList(),
                insertTarget = Stage5InsertTarget.TopLevel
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
        val session = LoopControlExecutionSession(snapshot.program, snapshot.spec)
        session.initialOutcomeIfEmpty?.let { emptyOutcome ->
            handleOutcome(emptyOutcome)
            return
        }
        activeSession = session

        _uiState.update {
            resetSimulationState(it).copy(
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
            val fresh = LoopControlExecutionSession(snapshot.program, snapshot.spec)
            fresh.initialOutcomeIfEmpty?.let { emptyOutcome ->
                handleOutcome(emptyOutcome)
                return
            }
            _uiState.update { resetSimulationState(it).copy(isStepping = true) }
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
            resetSimulationState(state).copy(isRunning = false)
        }
    }

    fun replayStage() {
        runJob?.cancel()
        activeSession = null
        _uiState.update { state ->
            resetSimulationState(state).copy(
                isRunning = false,
                showCompletionScreen = false,
                completionResult = null
            )
        }
    }

    private fun applyStep(step: HeroStepResult, stepping: Boolean) {
        _uiState.update { state ->
            state.copy(
                robotCoord = step.robotCoord,
                visitedCoords = step.visitedCoords,
                collectedStars = step.collectedStars,
                currentIteration = step.currentIteration,
                totalIterations = step.totalIterations,
                stepsTaken = step.stepsTaken,
                statusText = step.statusText,
                activeBlockId = step.activeBlockId,
                isStepping = stepping
            )
        }
    }

    private suspend fun handleOutcomeAnimated(outcome: HeroOutcome) {
        if (outcome is HeroOutcome.Success) {
            handleOutcome(outcome)
            if (completionDelayMs > 0L) {
                delay(completionDelayMs)
            }
            _uiState.update { it.copy(showCompletionScreen = true) }
        } else {
            handleOutcome(outcome)
        }
    }

    private fun handleOutcome(outcome: HeroOutcome) {
        val spec = _uiState.value.spec
        when (outcome) {
            is HeroOutcome.Success -> {
                val rewardResult = progressStore?.recordStageCompletion(
                    stageNumber = spec.stageNumber,
                    stars = outcome.starsEarned,
                    coinsReward = spec.rewardCoins,
                    badgeName = spec.rewardBadgeName
                )
                val updatedProgress = progressStore?.loadProgress()

                _uiState.update { state ->
                    state.copy(
                        coins = updatedProgress?.coins ?: (state.coins + if (!state.stage5Completed) spec.rewardCoins else 0),
                        stage5Completed = true,
                        stage5Stars = updatedProgress?.stage5Stars ?: maxOf(state.stage5Stars, outcome.starsEarned),
                        highestUnlockedStage = updatedProgress?.highestUnlockedStage ?: state.highestUnlockedStage,
                        unlockedBadges = updatedProgress?.unlockedBadges ?: (state.unlockedBadges + spec.rewardBadgeName),
                        completionResult = rewardResult,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.SUCCESS,
                            title = "Loop Control Hero!",
                            message = "Collected all ${outcome.collectedStarsCount} stars in ${outcome.stepsTaken} steps using continue and break!"
                        )
                    )
                }
            }

            HeroOutcome.EmptyProgram -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.INFO,
                            title = "Your workspace is empty!",
                            message = "Drag 'repeat' (set to 25+), put 'move forward', 'continue', and 'break' inside it!"
                        )
                    )
                }
            }

            is HeroOutcome.ControlOutsideLoop -> {
                val label = if (outcome.isBreak) "break" else "continue"
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "'$label' outside loop!",
                            message = "Place '$label' inside a 'repeat' block so it controls loop iterations."
                        )
                    )
                }
            }

            is HeroOutcome.OutOfBounds -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "Walked past the 5×5 board!",
                            message = "Collected ${outcome.collectedStarsCount}/${outcome.targetStars} stars. Add 'break' after collecting 5 stars so the loop stops in time!"
                        )
                    )
                }
            }

            is HeroOutcome.BrokeTooEarly -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Loop broke too early!",
                            message = "Stopped with ${outcome.collectedStarsCount}/${outcome.targetStars} stars. Put 'continue' right before 'break' so empty tiles keep looping!"
                        )
                    )
                }
            }

            HeroOutcome.ContinueSkippedMoves -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "'continue' skipped moves!",
                            message = "Put 'move forward' BEFORE 'continue' so the robot moves first."
                        )
                    )
                }
            }

            is HeroOutcome.NotEnoughStars -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Found ${outcome.collectedStarsCount}/${outcome.targetStars} stars!",
                            message = "The 5×5 board needs 24 steps. Tap ▾ on repeat to pick 25 (or nest two repeat 5 loops)!"
                        )
                    )
                }
            }

            is HeroOutcome.MissingBreakOrContinue -> {
                val needed = when {
                    outcome.missingBreak && outcome.missingContinue -> "'continue' and 'break'"
                    outcome.missingBreak -> "'break'"
                    else -> "'continue'"
                }
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Collected 5 stars! Add $needed",
                            message = "Great movement! Now include $needed inside your loop to control skipping and stopping."
                        )
                    )
                }
            }
        }
    }

    private fun resetSimulationState(state: LoopsStage5UiState): LoopsStage5UiState {
        return state.copy(
            robotCoord = state.spec.startCoord,
            visitedCoords = setOf(state.spec.startCoord),
            collectedStars = emptySet(),
            currentIteration = 0,
            totalIterations = 0,
            stepsTaken = 0,
            statusText = null,
            activeBlockId = null,
            isStepping = false,
            feedback = null
        )
    }

    private fun insertBlockAtTarget(
        program: List<HeroBlock>,
        newBlock: HeroBlock,
        target: Stage5InsertTarget
    ): Pair<List<HeroBlock>, Stage5InsertTarget> {
        return when (target) {
            Stage5InsertTarget.TopLevel -> {
                val updated = program + newBlock
                val autoTarget = if (newBlock is HeroBlock.RepeatBlock) {
                    Stage5InsertTarget.InsideRepeat(newBlock.id)
                } else {
                    target
                }
                updated to autoTarget
            }

            is Stage5InsertTarget.InsideRepeat -> {
                val depth = depthOfBlock(program, target.repeatBlockId)
                if (depth == -1) {
                    val updated = program + newBlock
                    val autoTarget = if (newBlock is HeroBlock.RepeatBlock) {
                        Stage5InsertTarget.InsideRepeat(newBlock.id)
                    } else {
                        Stage5InsertTarget.TopLevel
                    }
                    return updated to autoTarget
                }
                if (newBlock is HeroBlock.RepeatBlock && depth >= 1) {
                    val updated = program + newBlock
                    return updated to Stage5InsertTarget.InsideRepeat(newBlock.id)
                }
                val updated = insertInsideRepeatById(program, target.repeatBlockId, newBlock)
                val nextTarget = if (newBlock is HeroBlock.RepeatBlock) {
                    Stage5InsertTarget.InsideRepeat(newBlock.id)
                } else {
                    target
                }
                updated to nextTarget
            }
        }
    }

    private fun insertInsideRepeatById(
        blocks: List<HeroBlock>,
        repeatId: Int,
        newBlock: HeroBlock
    ): List<HeroBlock> {
        return blocks.map { block ->
            if (block is HeroBlock.RepeatBlock) {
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

    private fun updateRepeatTimesRecursive(
        blocks: List<HeroBlock>,
        blockId: Int,
        newTimes: Int
    ): List<HeroBlock> {
        return blocks.map { block ->
            if (block is HeroBlock.RepeatBlock) {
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
        program: List<HeroBlock>,
        target: Stage5InsertTarget
    ): Stage5InsertTarget {
        if (target is Stage5InsertTarget.InsideRepeat) {
            if (findBlockById(program, target.repeatBlockId) == null) {
                return Stage5InsertTarget.TopLevel
            }
        }
        return target
    }

    private fun findBlockById(blocks: List<HeroBlock>, id: Int): HeroBlock? {
        for (block in blocks) {
            if (block.id == id) return block
            if (block is HeroBlock.RepeatBlock) {
                findBlockById(block.body, id)?.let { return it }
            }
        }
        return null
    }

    private fun containsBlockId(blocks: List<HeroBlock>, targetId: Int): Boolean {
        for (block in blocks) {
            if (block.id == targetId) return true
            if (block is HeroBlock.RepeatBlock && containsBlockId(block.body, targetId)) return true
        }
        return false
    }

    private fun depthOfBlock(blocks: List<HeroBlock>, id: Int, depth: Int = 0): Int {
        for (block in blocks) {
            if (block.id == id) return depth
            if (block is HeroBlock.RepeatBlock) {
                val found = depthOfBlock(block.body, id, depth + 1)
                if (found != -1) return found
            }
        }
        return -1
    }

    private fun removeBlockRecursive(blocks: List<HeroBlock>, blockId: Int): List<HeroBlock> {
        return blocks.mapNotNull { block ->
            when {
                block.id == blockId -> null
                block is HeroBlock.RepeatBlock ->
                    block.copy(body = removeBlockRecursive(block.body, blockId))
                else -> block
            }
        }
    }

    private fun moveBlockRecursive(
        blocks: List<HeroBlock>,
        blockId: Int,
        delta: Int
    ): List<HeroBlock> {
        val index = blocks.indexOfFirst { it.id == blockId }
        if (index != -1) {
            val targetIdx = index + delta
            if (targetIdx !in blocks.indices) return blocks
            val mutable = blocks.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(targetIdx, item)
            return mutable
        }
        return blocks.map { block ->
            if (block is HeroBlock.RepeatBlock) {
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
                    return LoopsStage5ViewModel(
                        progressStore = SharedPrefsLoopsProgressStore(context)
                    ) as T
                }
            }
    }
}
