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
import kotlin.random.Random

/**
 * ViewModel coordinating Stage 3 ("Treasure Collector"): broken starter code debugging,
 * draggable `while coins < 100` / `Dig for coins` / `Add found coins to total` / `Finish mission`
 * blocks, randomized 5..15 coin digs, automatic chest opening at >= 100 gold,
 * infinite-loop protection, and Stage 4 unlock persistence.
 */
class LoopsStage3ViewModel(
    private val progressStore: LoopsProgressStore? = null,
    private val stepDelayMs: Long = 220L,
    private val completionDelayMs: Long = 600L,
    private val rewardGenerator: () -> Int = { Random.nextInt(5, 16) }
) : ViewModel() {

    private var nextBlockId = 10
    private var runJob: Job? = null
    private var activeSession: TreasureExecutionSession? = null

    private val initialProgress: LoopsProgressSnapshot =
        progressStore?.loadProgress() ?: LoopsProgressSnapshot(highestUnlockedStage = 3)

    private val _uiState = MutableStateFlow(
        LoopsStage3UiState(
            coins = initialProgress.coins,
            stage1Completed = initialProgress.stage1Completed,
            stage2Completed = initialProgress.stage2Completed,
            stage3Completed = initialProgress.stage3Completed,
            stage3Stars = initialProgress.stage3Stars,
            highestUnlockedStage = initialProgress.highestUnlockedStage.coerceAtLeast(3),
            unlockedBadges = initialProgress.unlockedBadges
        )
    )
    val uiState: StateFlow<LoopsStage3UiState> = _uiState.asStateFlow()

    fun refreshProgress() {
        val progress = progressStore?.loadProgress() ?: return
        _uiState.update { state ->
            state.copy(
                coins = progress.coins,
                stage1Completed = progress.stage1Completed,
                stage2Completed = progress.stage2Completed,
                stage3Completed = progress.stage3Completed,
                stage3Stars = progress.stage3Stars,
                highestUnlockedStage = progress.highestUnlockedStage,
                unlockedBadges = progress.unlockedBadges
            )
        }
    }

    fun setMode(mode: LoopMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setInsertTarget(target: TreasureInsertTarget) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(insertTarget = target) }
    }

    fun addBlockFromPalette(
        type: TreasureBlockType,
        explicitTarget: TreasureInsertTarget? = null
    ) {
        if (_uiState.value.isRunning) return
        val newId = nextBlockId++
        val newBlock = when (type) {
            TreasureBlockType.WHILE_COINS_LT_100 -> TreasureBlock.WhileCoinsBelow100(id = newId)
            TreasureBlockType.DIG_FOR_COINS -> TreasureBlock.DigForCoins(id = newId)
            TreasureBlockType.ADD_FOUND_COINS -> TreasureBlock.AddFoundCoinsToTotal(id = newId)
            TreasureBlockType.FINISH_MISSION -> TreasureBlock.FinishMission(id = newId)
        }

        _uiState.update { state ->
            val resolvedTarget = when {
                type == TreasureBlockType.WHILE_COINS_LT_100 -> TreasureInsertTarget.TopLevel
                type == TreasureBlockType.FINISH_MISSION && explicitTarget == null -> TreasureInsertTarget.TopLevel
                explicitTarget != null -> explicitTarget
                else -> state.insertTarget
            }

            val updated = insertBlockAtTarget(state.program, newBlock, resolvedTarget)
            val nextTarget = if (newBlock is TreasureBlock.WhileCoinsBelow100) {
                TreasureInsertTarget.InsideWhile(newBlock.id)
            } else {
                sanitizeInsertTarget(updated, resolvedTarget)
            }
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = nextTarget
            )
        }
        activeSession = null
    }

    fun nestExistingBlock(blockId: Int, whileBlockId: Int) {
        if (_uiState.value.isRunning || blockId == whileBlockId) return
        _uiState.update { state ->
            val extracted = findBlockById(state.program, blockId) ?: return@update state
            if (extracted is TreasureBlock.WhileCoinsBelow100) return@update state

            val without = removeBlockRecursive(state.program, blockId)
            val updated = insertBlockAtTarget(
                without,
                extracted,
                TreasureInsertTarget.InsideWhile(whileBlockId)
            )
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = TreasureInsertTarget.InsideWhile(whileBlockId)
            )
        }
        activeSession = null
    }

    fun unnestExistingBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val extracted = findBlockById(state.program, blockId) ?: return@update state
            if (extracted is TreasureBlock.WhileCoinsBelow100) return@update state

            val without = removeBlockRecursive(state.program, blockId)
            val updated = without + extracted
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
        activeSession = null
    }

    fun removeBlock(blockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updated = removeBlockRecursive(state.program, blockId)
            resetSimulationFields(state).copy(
                program = updated,
                insertTarget = sanitizeInsertTarget(updated, state.insertTarget)
            )
        }
        activeSession = null
    }

    fun moveBlockUp(blockId: Int) {
        moveBlock(blockId, delta = -1)
    }

    fun moveBlockDown(blockId: Int) {
        moveBlock(blockId, delta = 1)
    }

    fun runProgram() {
        val current = _uiState.value
        if (current.isRunning) return

        val session = if (activeSession != null && activeSession?.isFinished == false) {
            activeSession!!
        } else {
            when (val compiled = TreasureCollectorEngine.compile(current.program, current.spec, rewardGenerator)) {
                is TreasureCompilationResult.Invalid -> {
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

                is TreasureCompilationResult.Valid -> {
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
            when (val compiled = TreasureCollectorEngine.compile(current.program, current.spec, rewardGenerator)) {
                is TreasureCompilationResult.Invalid -> {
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

                is TreasureCompilationResult.Valid -> {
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
        nextBlockId = 10
        val starter = TreasureCollectorEngine.brokenStarterProgram()
        _uiState.update { state ->
            resetSimulationFields(state).copy(
                program = starter,
                insertTarget = TreasureInsertTarget.InsideWhile(1),
                showCompletionScreen = false
            )
        }
    }

    fun replayStage() {
        resetPuzzle()
        _uiState.update { it.copy(completionResult = null) }
    }

    fun setShowMissionDialog(show: Boolean) {
        _uiState.update { it.copy(showMissionDialog = show) }
    }

    fun setShowHintDialog(show: Boolean) {
        _uiState.update { it.copy(showHintDialog = show) }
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

    private fun moveBlock(blockId: Int, delta: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updated = moveBlockRecursive(state.program, blockId, delta)
            resetSimulationFields(state).copy(program = updated)
        }
        activeSession = null
    }

    private fun applyStep(step: TreasureStepResult, stepping: Boolean) {
        val status = when (val act = step.action) {
            is TreasureStepAction.ConditionChecked ->
                if (act.conditionMet) "while: ${act.currentGold} < 100 (true)"
                else "Chest opened! (${act.currentGold} >= 100)"

            is TreasureStepAction.DugGold -> "Dug +${act.foundAmount} coins!"
            is TreasureStepAction.AddedCoins -> "Total: ${act.newTotalGold} coins"
            is TreasureStepAction.FinishedMission ->
                if (act.chestOpened) "Mission complete!" else "Need 100+ coins (${act.currentGold}/100)"
        }
        val digSite = (step.action as? TreasureStepAction.DugGold)?.digSite

        _uiState.update { state ->
            state.copy(
                robotCoord = step.robotCoord,
                gold = step.gold,
                lastFoundGold = step.lastFoundGold,
                digsCount = step.digsCount,
                whileIterations = step.whileIterations,
                visitedDigSites = step.visitedDigSites,
                activeDigSite = digSite,
                chestOpened = step.chestOpened,
                conditionPassed = step.conditionPassed,
                statusText = status,
                activeBlockId = step.activeBlockId,
                isStepping = stepping
            )
        }
    }

    private suspend fun handleOutcome(outcome: TreasureOutcome) {
        val spec = _uiState.value.spec
        when (outcome) {
            is TreasureOutcome.Success -> {
                val rewardResult = progressStore?.recordStageCompletion(
                    stageNumber = spec.stageNumber,
                    stars = outcome.starsEarned,
                    coinsReward = spec.rewardCoins,
                    badgeName = spec.rewardBadgeName
                )
                val updatedProgress = progressStore?.loadProgress()

                _uiState.update { state ->
                    state.copy(
                        coins = updatedProgress?.coins ?: (state.coins + if (!state.stage3Completed) spec.rewardCoins else 0),
                        stage3Completed = true,
                        stage3Stars = updatedProgress?.stage3Stars ?: maxOf(state.stage3Stars, outcome.starsEarned),
                        highestUnlockedStage = updatedProgress?.highestUnlockedStage ?: maxOf(state.highestUnlockedStage, 4),
                        unlockedBadges = updatedProgress?.unlockedBadges ?: (state.unlockedBadges + spec.rewardBadgeName),
                        completionResult = rewardResult,
                        feedback = LoopFeedback(
                            tone = FeedbackTone.SUCCESS,
                            title = "Treasure collected!",
                            message = "Collected ${outcome.finalGold} gold in ${outcome.totalDigs} digs and opened the chest!"
                        )
                    )
                }

                if (completionDelayMs > 0L) {
                    delay(completionDelayMs)
                }
                _uiState.update { it.copy(showCompletionScreen = true) }
            }

            is TreasureOutcome.InfiniteLoopDetected -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.ERROR,
                            title = "Infinite loop stopped!",
                            message = "Dug ${outcome.totalDigs} times, but Gold stayed ${outcome.currentGold}/100! Add 'Add found coins to total' inside the while loop."
                        )
                    )
                }
            }

            is TreasureOutcome.NothingToAdd -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "No coins found yet",
                            message = "Put 'Dig for coins' before 'Add found coins to total'!"
                        )
                    )
                }
            }

            is TreasureOutcome.FinishedTooEarly -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Chest is still locked!",
                            message = "You only have ${outcome.currentGold}/${outcome.targetGold} gold. Put 'Finish mission' after the while loop."
                        )
                    )
                }
            }

            is TreasureOutcome.MissingFinishMission -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Chest opened! Finish mission",
                            message = "You reached ${outcome.currentGold} gold and opened the chest! Add 'Finish mission' at the end."
                        )
                    )
                }
            }

            is TreasureOutcome.StoppedShort -> {
                _uiState.update {
                    it.copy(
                        feedback = LoopFeedback(
                            tone = FeedbackTone.WARNING,
                            title = "Not enough gold yet",
                            message = "Collected ${outcome.currentGold}/${outcome.targetGold} gold. Keep 'Dig for coins' and 'Add found coins to total' inside while coins < 100!"
                        )
                    )
                }
            }
        }
    }

    private fun resetSimulationFields(state: LoopsStage3UiState): LoopsStage3UiState {
        return state.copy(
            robotCoord = state.spec.startCoord,
            gold = 0,
            lastFoundGold = 0,
            digsCount = 0,
            whileIterations = 0,
            visitedDigSites = emptySet(),
            activeDigSite = null,
            chestOpened = false,
            conditionPassed = null,
            statusText = null,
            activeBlockId = null,
            isStepping = false,
            feedback = null
        )
    }

    private fun insertBlockAtTarget(
        program: List<TreasureBlock>,
        newBlock: TreasureBlock,
        target: TreasureInsertTarget
    ): List<TreasureBlock> {
        return when (target) {
            TreasureInsertTarget.TopLevel -> program + newBlock
            is TreasureInsertTarget.InsideWhile -> {
                val hasWhile = program.any {
                    it is TreasureBlock.WhileCoinsBelow100 && it.id == target.whileBlockId
                }
                if (!hasWhile || newBlock is TreasureBlock.WhileCoinsBelow100) {
                    program + newBlock
                } else {
                    program.map { block ->
                        if (block is TreasureBlock.WhileCoinsBelow100 && block.id == target.whileBlockId) {
                            block.copy(body = block.body + newBlock)
                        } else {
                            block
                        }
                    }
                }
            }
        }
    }

    private fun sanitizeInsertTarget(
        program: List<TreasureBlock>,
        target: TreasureInsertTarget
    ): TreasureInsertTarget {
        if (target is TreasureInsertTarget.InsideWhile) {
            val exists = program.any {
                it is TreasureBlock.WhileCoinsBelow100 && it.id == target.whileBlockId
            }
            if (!exists) return TreasureInsertTarget.TopLevel
        }
        return target
    }

    private fun findBlockById(program: List<TreasureBlock>, id: Int): TreasureBlock? {
        for (block in program) {
            if (block.id == id) return block
            if (block is TreasureBlock.WhileCoinsBelow100) {
                block.body.firstOrNull { it.id == id }?.let { return it }
            }
        }
        return null
    }

    private fun removeBlockRecursive(program: List<TreasureBlock>, blockId: Int): List<TreasureBlock> {
        return program.mapNotNull { block ->
            when {
                block.id == blockId -> null
                block is TreasureBlock.WhileCoinsBelow100 ->
                    block.copy(body = removeBlockRecursive(block.body, blockId))
                else -> block
            }
        }
    }

    private fun moveBlockRecursive(
        program: List<TreasureBlock>,
        blockId: Int,
        delta: Int
    ): List<TreasureBlock> {
        val index = program.indexOfFirst { it.id == blockId }
        if (index != -1) {
            val targetIdx = index + delta
            if (targetIdx !in program.indices) return program
            val mutable = program.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(targetIdx, item)
            return mutable
        }
        return program.map { block ->
            if (block is TreasureBlock.WhileCoinsBelow100) {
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
                    return LoopsStage3ViewModel(
                        progressStore = SharedPrefsLoopsProgressStore(context)
                    ) as T
                }
            }
    }
}
