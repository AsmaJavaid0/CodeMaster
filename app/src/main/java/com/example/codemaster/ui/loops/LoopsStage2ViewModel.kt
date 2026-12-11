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
 * ViewModel managing Loops Stage 2 ("Shrink the Code!"): block workspace construction,
 * drag/drop & nesting, reordering/removal, step/run execution via [LoopProgramEngine],
 * star calculation, and one-time coin/badge/unlock persistence.
 */
class LoopsStage2ViewModel(
    private val progressStore: LoopsProgressStore? = null,
    private val stepDelayMs: Long = 440L,
    private val completionDelayMs: Long = 650L
) : ViewModel() {

    private var nextBlockId = 1
    private var runJob: Job? = null
    private var activeSession: MazeExecutionSession? = null

    private val initialProgress: LoopsProgressSnapshot =
        progressStore?.loadProgress() ?: LoopsProgressSnapshot(highestUnlockedStage = 2)

    private val _uiState = MutableStateFlow(
        LoopsStage2UiState(
            coins = initialProgress.coins,
            stage1Completed = initialProgress.stage1Completed,
            stage2Completed = initialProgress.stage2Completed,
            stage2Stars = initialProgress.stage2Stars,
            stage3Completed = initialProgress.stage3Completed,
            highestUnlockedStage = initialProgress.highestUnlockedStage.coerceAtLeast(2),
            unlockedBadges = initialProgress.unlockedBadges
        )
    )
    val uiState: StateFlow<LoopsStage2UiState> = _uiState.asStateFlow()

    fun refreshProgress() {
        val progress = progressStore?.loadProgress() ?: return
        _uiState.update { state ->
            state.copy(
                coins = progress.coins,
                stage1Completed = progress.stage1Completed,
                stage2Completed = progress.stage2Completed,
                stage2Stars = progress.stage2Stars,
                stage3Completed = progress.stage3Completed,
                highestUnlockedStage = progress.highestUnlockedStage,
                unlockedBadges = progress.unlockedBadges
            )
        }
    }

    fun setMode(mode: LoopMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setInsertTarget(target: Stage2InsertTarget) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(insertTarget = target) }
    }

    fun addBlockFromPalette(
        type: LoopPaletteBlockType,
        explicitTarget: Stage2InsertTarget? = null,
        insertIndex: Int? = null
    ) {
        if (_uiState.value.isRunning) return
        val newId = nextBlockId++
        val newBlock = LoopWorkspaceOps.createBlock(newId, type)

        _uiState.update { state ->
            val resolvedTarget = when {
                type == LoopPaletteBlockType.REPEAT -> Stage2InsertTarget.TopLevel
                explicitTarget != null -> explicitTarget
                else -> state.insertTarget
            }

            val updatedProgram = LoopWorkspaceOps.insertBlockAtTarget(
                state.program,
                newBlock,
                resolvedTarget,
                insertIndex
            )
            val nextTarget = if (newBlock is LoopProgramBlock.RepeatBlock) {
                Stage2InsertTarget.InsideRepeat(newBlock.id)
            } else {
                resolvedTarget
            }

            resetSimulationFields(state).copy(
                program = updatedProgram,
                insertTarget = LoopWorkspaceOps.sanitizeInsertTarget(updatedProgram, nextTarget)
            )
        }
        activeSession = null
    }

    fun moveExistingBlockTo(
        blockId: Int,
        target: Stage2InsertTarget,
        insertIndex: Int? = null
    ) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val extracted = LoopWorkspaceOps.findBlockById(state.program, blockId) ?: return@update state
            if (extracted is LoopProgramBlock.RepeatBlock && target is Stage2InsertTarget.InsideRepeat) {
                return@update state
            }
            val withoutBlock = LoopWorkspaceOps.removeBlockRecursive(state.program, blockId)
            val updated = LoopWorkspaceOps.insertBlockAtTarget(
                withoutBlock,
                extracted,
                target,
                insertIndex
            )
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = LoopWorkspaceOps.sanitizeInsertTarget(updated, target)
            )
        }
        activeSession = null
    }

    fun assignRepeatCount(count: Int, repeatBlockId: Int? = null) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val targetRepeatId = repeatBlockId
                ?: (state.insertTarget as? Stage2InsertTarget.InsideRepeat)?.repeatBlockId
                ?: state.program.filterIsInstance<LoopProgramBlock.RepeatBlock>().lastOrNull()?.id

            if (targetRepeatId == null) {
                return@update state.copy(
                    feedback = LoopFeedback(
                        tone = FeedbackTone.INFO,
                        title = "Add a repeat block first",
                        message = "Drag or tap repeat into SHORT CODE before setting its number."
                    )
                )
            }

            val updated = state.program.map { block ->
                if (block is LoopProgramBlock.RepeatBlock && block.id == targetRepeatId) {
                    block.copy(repeatCount = count)
                } else {
                    block
                }
            }
            resetSimulationFields(state).copy(program = updated)
        }
        activeSession = null
    }

    fun clearRepeatCount(repeatBlockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updated = state.program.map { block ->
                if (block is LoopProgramBlock.RepeatBlock && block.id == repeatBlockId) {
                    block.copy(repeatCount = null)
                } else {
                    block
                }
            }
            resetSimulationFields(state).copy(program = updated)
        }
        activeSession = null
    }

    fun removeBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updated = LoopWorkspaceOps.removeBlockRecursive(state.program, blockId)
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = LoopWorkspaceOps.sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
        activeSession = null
    }

    fun replaceBlock(targetBlockId: Int, replacementType: LoopPaletteBlockType) {
        if (_uiState.value.isRunning || replacementType == LoopPaletteBlockType.REPEAT) return
        _uiState.update { state ->
            val updated = LoopWorkspaceOps.replaceLeafBlockRecursive(
                state.program,
                targetBlockId,
                replacementType
            )
            resetSimulationFields(state).copy(program = updated)
        }
        activeSession = null
    }

    fun moveBlockUp(blockId: Int) {
        moveBlock(blockId, delta = -1)
    }

    fun moveBlockDown(blockId: Int) {
        moveBlock(blockId, delta = 1)
    }

    fun nestExistingBlock(blockId: Int, repeatBlockId: Int) {
        if (_uiState.value.isRunning || blockId == repeatBlockId) return
        _uiState.update { state ->
            val extracted = LoopWorkspaceOps.findBlockById(state.program, blockId) ?: return@update state
            if (extracted is LoopProgramBlock.RepeatBlock) return@update state

            val withoutBlock = LoopWorkspaceOps.removeBlockRecursive(state.program, blockId)
            val nested = LoopWorkspaceOps.insertBlockAtTarget(
                withoutBlock,
                extracted,
                Stage2InsertTarget.InsideRepeat(repeatBlockId)
            )
            resetSimulationFields(state).copy(
                program = nested,
                insertTarget = Stage2InsertTarget.InsideRepeat(repeatBlockId)
            )
        }
        activeSession = null
    }

    fun unnestExistingBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val extracted = LoopWorkspaceOps.findBlockById(state.program, blockId) ?: return@update state
            if (extracted is LoopProgramBlock.RepeatBlock) return@update state

            val withoutBlock = LoopWorkspaceOps.removeBlockRecursive(state.program, blockId)
            val updated = withoutBlock + extracted
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = LoopWorkspaceOps.sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
        activeSession = null
    }

    fun runProgram() {
        val current = _uiState.value
        if (current.isRunning) return

        val session = if (activeSession != null && activeSession?.isFinished == false) {
            activeSession!!
        } else {
            when (val compiled = LoopMazeEngine.compile(current.program, current.spec.toMazeSpec())) {
                is MazeCompilationResult.Invalid -> {
                    _uiState.update {
                        it.copy(
                            feedback = LoopFeedback(
                                tone = FeedbackTone.INFO,
                                title = compiled.title,
                                message = compiled.message
                            )
                        )
                    }
                    return
                }

                is MazeCompilationResult.Valid -> {
                    activeSession = compiled.session
                    _uiState.update { state -> resetSimulationFields(state) }
                    compiled.session
                }
            }
        }

        runJob?.cancel()
        runJob = viewModelScope.launch {
            _uiState.update { it.copy(isRunning = true, isStepping = false, feedback = null) }

            while (!session.isFinished) {
                if (stepDelayMs > 0L) {
                    delay(stepDelayMs)
                }
                val step = session.nextStep() ?: break
                applyStep(step, stepping = false)

                val outcome = step.outcomeIfFinished
                if (outcome != null) {
                    _uiState.update { it.copy(isRunning = false, activeBlockId = null) }
                    handleOutcome(outcome)
                    return@launch
                }
            }

            _uiState.update { it.copy(isRunning = false, activeBlockId = null) }
        }
    }

    fun stepProgram() {
        val current = _uiState.value
        if (current.isRunning) return

        val session = if (activeSession != null && activeSession?.isFinished == false) {
            activeSession!!
        } else {
            when (val compiled = LoopMazeEngine.compile(current.program, current.spec.toMazeSpec())) {
                is MazeCompilationResult.Invalid -> {
                    _uiState.update {
                        it.copy(
                            feedback = LoopFeedback(
                                tone = FeedbackTone.INFO,
                                title = compiled.title,
                                message = compiled.message
                            )
                        )
                    }
                    return
                }

                is MazeCompilationResult.Valid -> {
                    activeSession = compiled.session
                    _uiState.update { state -> resetSimulationFields(state) }
                    compiled.session
                }
            }
        }

        val step = session.nextStep() ?: return
        applyStep(step, stepping = !session.isFinished)

        val outcome = step.outcomeIfFinished
        if (outcome != null) {
            _uiState.update { it.copy(isStepping = false, activeBlockId = null) }
            runJob?.cancel()
            runJob = viewModelScope.launch {
                handleOutcome(outcome)
            }
        }
    }

    fun resetPuzzle() {
        runJob?.cancel()
        runJob = null
        activeSession = null
        nextBlockId = 1
        _uiState.update { state ->
            resetSimulationFields(state).copy(
                program = emptyList(),
                insertTarget = Stage2InsertTarget.TopLevel,
                showCompletionScreen = false
            )
        }
    }

    fun replayStage() {
        resetPuzzle()
        _uiState.update { it.copy(completionResult = null) }
    }

    fun setShowTipDialog(show: Boolean) {
        _uiState.update { it.copy(showTipDialog = show) }
    }

    fun onNextStageClicked() {
        _uiState.update { it.copy(showNextStageComingSoonDialog = true) }
    }

    fun dismissNextStageDialog() {
        _uiState.update { it.copy(showNextStageComingSoonDialog = false) }
    }

    private fun moveBlock(blockId: Int, delta: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updated = LoopWorkspaceOps.moveBlockRecursive(state.program, blockId, delta)
            resetSimulationFields(state).copy(program = updated)
        }
        activeSession = null
    }

    private fun applyStep(step: MazeStepResult, stepping: Boolean) {
        _uiState.update { state ->
            state.copy(
                robotCoord = step.toCoord,
                robotDirection = step.facingDirection,
                robotFacingDegrees = step.facingDirection.degrees,
                visitedTiles = state.visitedTiles + step.toCoord,
                executedStepsCount = step.executedStepNumber,
                totalCompiledSteps = step.totalCompiledSteps,
                currentIteration = step.compiledInstruction.iterationNumber,
                totalIterationsForActiveRepeat = step.compiledInstruction.totalIterations,
                activeBlockId = step.compiledInstruction.blockId,
                hitWallCoord = if (step.hitWall) step.attemptedWallCoord else null,
                isStepping = stepping
            )
        }
    }

    private suspend fun handleOutcome(outcome: MazeExecutionOutcome) {
        val spec = _uiState.value.spec
        when (outcome) {
            is MazeExecutionOutcome.Success -> {
                val rewardResult = progressStore?.recordStageCompletion(
                    stageNumber = spec.stageNumber,
                    stars = outcome.starsEarned,
                    coinsReward = spec.rewardCoins,
                    badgeName = spec.rewardBadgeName
                )
                val updatedProgress = progressStore?.loadProgress()

                _uiState.update { state ->
                    state.copy(
                        coins = updatedProgress?.coins ?: (state.coins + if (!state.stage2Completed) spec.rewardCoins else 0),
                        stage2Completed = true,
                        stage2Stars = updatedProgress?.stage2Stars ?: maxOf(state.stage2Stars, outcome.starsEarned),
                        highestUnlockedStage = updatedProgress?.highestUnlockedStage ?: maxOf(state.highestUnlockedStage, 3),
                        unlockedBadges = updatedProgress?.unlockedBadges ?: (state.unlockedBadges + spec.rewardBadgeName),
                        completionResult = rewardResult,
                        lastCompletedBlocksUsed = outcome.blocksUsed,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.SUCCESS,
                            title = if (outcome.starsEarned == 3) "Short and smart!" else "Goal reached!",
                            message = if (outcome.starsEarned == 3) {
                                "You guided the robot through the maze to the flag in ${outcome.blocksUsed} blocks for 3 stars!"
                            } else {
                                "You reached the flag using ${outcome.blocksUsed} blocks (${outcome.starsEarned} stars). Shrink to 5 blocks or fewer for 3 stars!"
                            }
                        )
                    )
                }

                if (completionDelayMs > 0L) {
                    delay(completionDelayMs)
                }
                _uiState.update { it.copy(showCompletionScreen = true) }
            }

            is MazeExecutionOutcome.HitWall -> {
                val message = if (outcome.stoppedCoord == spec.cornerCoord) {
                    "The robot hit a wall at the corner! Add turn right at the corner before walking to the flag."
                } else {
                    "Ouch! The robot hit a maze wall on step ${outcome.executedStepNumber}. Walk 3 steps, turn right at the corner, and walk 3 steps to the flag!"
                }
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "Hit a maze wall!",
                            message = message
                        )
                    )
                }
            }

            is MazeExecutionOutcome.StoppedShort -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Did not reach the flag",
                            message = "Robot stopped short of the flag at tile (${outcome.finalCoord.row}, ${outcome.finalCoord.col}). Make sure to walk 3 steps, turn right, and walk 3 steps to the flag!"
                        )
                    )
                }
            }

            is MazeExecutionOutcome.MissingCoins -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Did not reach the flag",
                            message = "Keep going to reach the green flag!"
                        )
                    )
                }
            }
        }
    }

    private fun resetSimulationFields(state: LoopsStage2UiState): LoopsStage2UiState {
        return state.copy(
            robotPosition = 0,
            robotCoord = state.spec.startCoord,
            robotDirection = state.spec.startDirection,
            robotFacingDegrees = state.spec.startDirection.degrees,
            visitedTiles = setOf(state.spec.startCoord),
            hitWallCoord = null,
            executedStepsCount = 0,
            totalCompiledSteps = 0,
            currentIteration = 0,
            totalIterationsForActiveRepeat = 0,
            activeBlockId = null,
            isStepping = false,
            isOvershot = false,
            isOffPath = false,
            feedback = null
        )
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoopsStage2ViewModel(
                        progressStore = SharedPrefsLoopsProgressStore(context)
                    ) as T
                }
            }
    }
}
