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
 * ViewModel coordinating Loops Stage 1 ("Repeat It!") puzzle state, execution through
 * [LoopExecutionEngine], and reward/progress persistence via [LoopsProgressStore].
 */
class LoopsStageViewModel(
    private val progressStore: LoopsProgressStore? = null,
    private val executionEngine: LoopExecutionEngine = LoopExecutionEngine(),
    private val stepDelayMs: Long = 520L,
    private val completionDelayMs: Long = 650L
) : ViewModel() {

    private var runJob: Job? = null
    private var activeSession: LoopExecutionSession? = null

    private val initialProgress: LoopsProgressSnapshot =
        progressStore?.loadProgress() ?: LoopsProgressSnapshot()

    private val _uiState = MutableStateFlow(
        LoopsStageUiState(
            coins = initialProgress.coins,
            stage1Completed = initialProgress.stage1Completed,
            stage1Stars = initialProgress.stage1Stars,
            stage2Completed = initialProgress.stage2Completed,
            stage3Completed = initialProgress.stage3Completed,
            highestUnlockedStage = initialProgress.highestUnlockedStage,
            unlockedBadges = initialProgress.unlockedBadges
        )
    )
    val uiState: StateFlow<LoopsStageUiState> = _uiState.asStateFlow()

    fun refreshProgress() {
        val progress = progressStore?.loadProgress() ?: return
        _uiState.update { state ->
            state.copy(
                coins = progress.coins,
                stage1Completed = progress.stage1Completed,
                stage1Stars = progress.stage1Stars,
                stage2Completed = progress.stage2Completed,
                stage3Completed = progress.stage3Completed,
                highestUnlockedStage = progress.highestUnlockedStage,
                unlockedBadges = progress.unlockedBadges
            )
        }
    }

    fun setMode(mode: LoopMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun selectRepeatCount(count: Int) {
        if (_uiState.value.isRunning) return
        activeSession = null
        _uiState.update { state ->
            state.copy(
                selectedRepeatCount = count,
                robotPosition = state.spec.startPosition,
                visitedTiles = setOf(state.spec.startPosition),
                currentIteration = 0,
                activeBodyStep = false,
                isStepping = false,
                isOvershot = false,
                feedback = null
            )
        }
    }

    fun clearRepeatCount() {
        if (_uiState.value.isRunning) return
        activeSession = null
        _uiState.update { state ->
            state.copy(
                selectedRepeatCount = null,
                robotPosition = state.spec.startPosition,
                visitedTiles = setOf(state.spec.startPosition),
                currentIteration = 0,
                activeBodyStep = false,
                isStepping = false,
                isOvershot = false,
                feedback = null
            )
        }
    }

    fun runProgram() {
        val current = _uiState.value
        if (current.isRunning) return

        val count = current.selectedRepeatCount
        if (count == null) {
            _uiState.update {
                it.copy(
                    feedback = LoopFeedback(
                        tone = FeedbackTone.INFO,
                        title = "Choose a repeat count",
                        message = "Drag or tap 2, 3, 4, or 5 into the repeat Drop slot first."
                    )
                )
            }
            return
        }

        val session = if (activeSession != null && activeSession?.isFinished == false) {
            activeSession!!
        } else {
            val freshSession = executionEngine.createSession(
                program = RepeatLoopBlock(repeatCount = count),
                spec = current.spec
            ) ?: return
            activeSession = freshSession
            _uiState.update { state ->
                state.copy(
                    robotPosition = state.spec.startPosition,
                    visitedTiles = setOf(state.spec.startPosition),
                    currentIteration = 0,
                    activeBodyStep = false,
                    isStepping = false,
                    isOvershot = false,
                    feedback = null
                )
            }
            freshSession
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
                    _uiState.update { it.copy(isRunning = false, activeBodyStep = false) }
                    handleOutcome(outcome)
                    return@launch
                }
            }

            _uiState.update { it.copy(isRunning = false, activeBodyStep = false) }
        }
    }

    fun stepProgram() {
        val current = _uiState.value
        if (current.isRunning) return

        val count = current.selectedRepeatCount
        if (count == null) {
            _uiState.update {
                it.copy(
                    feedback = LoopFeedback(
                        tone = FeedbackTone.INFO,
                        title = "Choose a repeat count",
                        message = "Drag or tap 2, 3, 4, or 5 into the repeat Drop slot before stepping."
                    )
                )
            }
            return
        }

        val session = if (activeSession != null && activeSession?.isFinished == false) {
            activeSession!!
        } else {
            val freshSession = executionEngine.createSession(
                program = RepeatLoopBlock(repeatCount = count),
                spec = current.spec
            ) ?: return
            activeSession = freshSession
            _uiState.update { state ->
                state.copy(
                    robotPosition = state.spec.startPosition,
                    visitedTiles = setOf(state.spec.startPosition),
                    currentIteration = 0,
                    activeBodyStep = false,
                    isOvershot = false,
                    feedback = null
                )
            }
            freshSession
        }

        val step = session.nextStep() ?: return
        applyStep(step, stepping = !session.isFinished)

        val outcome = step.outcomeIfFinished
        if (outcome != null) {
            _uiState.update { it.copy(isStepping = false, activeBodyStep = false) }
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
        _uiState.update { state ->
            state.copy(
                selectedRepeatCount = null,
                robotPosition = state.spec.startPosition,
                visitedTiles = setOf(state.spec.startPosition),
                currentIteration = 0,
                activeBodyStep = false,
                isRunning = false,
                isStepping = false,
                isOvershot = false,
                feedback = null,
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

    fun dismissFeedback() {
        _uiState.update { it.copy(feedback = null) }
    }

    fun onNextStageClicked() {
        _uiState.update { it.copy(showNextStageComingSoonDialog = true) }
    }

    fun dismissNextStageDialog() {
        _uiState.update { it.copy(showNextStageComingSoonDialog = false) }
    }

    private fun applyStep(step: LoopStepResult, stepping: Boolean) {
        _uiState.update { state ->
            state.copy(
                robotPosition = step.toPosition,
                visitedTiles = state.visitedTiles + step.toPosition,
                currentIteration = step.iterationNumber,
                activeBodyStep = true,
                isStepping = stepping,
                isOvershot = step.isOvershoot
            )
        }
    }

    private suspend fun handleOutcome(outcome: LoopExecutionOutcome) {
        val spec = _uiState.value.spec
        when (outcome) {
            is LoopExecutionOutcome.Success -> {
                val rewardResult = progressStore?.recordStageCompletion(
                    stageNumber = spec.stageNumber,
                    stars = 3,
                    coinsReward = spec.rewardCoins,
                    badgeName = spec.rewardBadgeName
                )
                val updatedProgress = progressStore?.loadProgress()

                _uiState.update { state ->
                    state.copy(
                        coins = updatedProgress?.coins ?: (state.coins + if (!state.stage1Completed) spec.rewardCoins else 0),
                        stage1Completed = true,
                        stage1Stars = 3,
                        highestUnlockedStage = updatedProgress?.highestUnlockedStage ?: maxOf(state.highestUnlockedStage, 2),
                        unlockedBadges = updatedProgress?.unlockedBadges ?: (state.unlockedBadges + spec.rewardBadgeName),
                        completionResult = rewardResult,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.SUCCESS,
                            title = "You reached the green flag!",
                            message = "Repeat ${outcome.executedIterations} times moved the robot all the way to the goal."
                        )
                    )
                }

                if (completionDelayMs > 0L) {
                    delay(completionDelayMs)
                }
                _uiState.update { it.copy(showCompletionScreen = true) }
            }

            is LoopExecutionOutcome.StoppedShort -> {
                val remaining = outcome.goalPosition - outcome.finalPosition
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Stopped before the flag!",
                            message = "With ${outcome.executedIterations} repetitions, the robot stopped $remaining step short of the green flag. Try 3!"
                        )
                    )
                }
            }

            is LoopExecutionOutcome.Overshot -> {
                _uiState.update {
                    it.copy(
                        isOvershot = true,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "Extra movement detected!",
                            message = "The green flag is ${outcome.goalPosition} steps away, so ${outcome.requestedIterations} repetitions moves past the goal on step ${outcome.executedIterations}. Try 3!"
                        )
                    )
                }
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoopsStageViewModel(
                        progressStore = SharedPrefsLoopsProgressStore(context)
                    ) as T
                }
            }
    }
}
