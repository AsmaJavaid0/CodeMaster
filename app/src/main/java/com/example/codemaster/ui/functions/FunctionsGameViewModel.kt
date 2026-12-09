package com.example.codemaster.ui.functions

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.codemaster.ui.conditionals.ActionType
import com.example.codemaster.ui.conditionals.ConditionalFeedback
import com.example.codemaster.ui.conditionals.Direction
import com.example.codemaster.ui.conditionals.GridPos
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Local persistence contract for Functions level completion.
 */
interface FunctionsProgressStore {
    fun isLevelCompleted(levelNumber: Int): Boolean
    fun markLevelCompleted(levelNumber: Int)
}

/**
 * SharedPreferences-backed progress store for Functions levels.
 */
class SharedPrefsFunctionsProgressStore(context: Context) : FunctionsProgressStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun isLevelCompleted(levelNumber: Int): Boolean {
        return prefs.getBoolean("functions_level_${levelNumber}_completed", false)
    }

    override fun markLevelCompleted(levelNumber: Int) {
        prefs.edit().putBoolean("functions_level_${levelNumber}_completed", true).apply()
    }

    private companion object {
        const val PREFS_NAME = "codemaster_functions_progress"
    }
}

/**
 * Insertion focus inside the Functions programming workspace.
 */
sealed interface FunctionInsertTarget {
    data class InsideFunction(val functionName: String) : FunctionInsertTarget
    data object MainProgram : FunctionInsertTarget
    data class InsideIfReturn(val ifBlockId: Int) : FunctionInsertTarget
    data class InsideElseReturn(val ifBlockId: Int) : FunctionInsertTarget
}

/**
 * UI state for the Functions game screen across Levels 1–5.
 */
data class FunctionsGameUiState(
    val levelConfig: FunctionsLevelConfig = FunctionsLevelData.level1Config(),
    val definedFunctions: List<DefinedFunction> = emptyList(),
    val mainProgram: List<FunctionStatement> = emptyList(),
    val insertTarget: FunctionInsertTarget = FunctionInsertTarget.MainProgram,
    val robotPos: GridPos = FunctionsLevelData.level1Config().maze.startPos,
    val robotDir: Direction = FunctionsLevelData.level1Config().maze.startDir,
    val isRunning: Boolean = false,
    val activeBlockId: Int? = null,
    val executionStatus: String? = null,
    val isCrashed: Boolean = false,
    val feedback: ConditionalFeedback? = null,
    val completedLevels: Set<Int> = emptySet(),
    val helperBannerMessage: String? = null,
    val showHintDialog: Boolean = false,
    val showInstructionsDialog: Boolean = false,
    val showNextLevelDialog: Boolean = false,
    val showLevelPickerDialog: Boolean = false
) {
    val isCurrentLevelCompleted: Boolean
        get() = levelConfig.levelNumber in completedLevels

    fun isLevelUnlocked(levelNumber: Int): Boolean {
        if (levelNumber <= 1) return true
        return (levelNumber - 1) in completedLevels
    }
}

/**
 * ViewModel managing multi-level progression (Levels 1–5), function definitions,
 * parameters, return values, nested function calls, and local progress persistence.
 */
class FunctionsGameViewModel(
    private val progressStore: FunctionsProgressStore? = null,
    private val stepDelayMs: Long = 420L,
    initialLevelNumber: Int? = null
) : ViewModel() {

    private var nextBlockId = 1
    private var runJob: Job? = null

    private val initialCompleted: Set<Int> = loadCompletedSet()
    private val startingLevel: FunctionsLevelConfig =
        resolveInitialLevel(initialLevelNumber, initialCompleted)

    private val _uiState = MutableStateFlow(
        FunctionsGameUiState(
            levelConfig = startingLevel,
            robotPos = startingLevel.maze.startPos,
            robotDir = startingLevel.maze.startDir,
            completedLevels = initialCompleted
        )
    )
    val uiState: StateFlow<FunctionsGameUiState> = _uiState.asStateFlow()

    private fun loadCompletedSet(): Set<Int> {
        if (progressStore == null) return emptySet()
        return (1..FunctionsLevelData.TOTAL_LEVELS)
            .filter { progressStore.isLevelCompleted(it) }
            .toSet()
    }

    private fun resolveInitialLevel(requestedLevel: Int?, completed: Set<Int>): FunctionsLevelConfig {
        if (requestedLevel != null) {
            FunctionsLevelData.levelForNumber(requestedLevel)?.let { return it }
        }
        val firstPending = (1..FunctionsLevelData.TOTAL_LEVELS).firstOrNull { it !in completed }
        return FunctionsLevelData.levelForNumber(firstPending ?: 1) ?: FunctionsLevelData.level1Config()
    }

    fun selectLevel(levelNumber: Int) {
        val state = _uiState.value
        if (state.isRunning) return
        if (!state.isLevelUnlocked(levelNumber)) return
        val nextConfig = FunctionsLevelData.levelForNumber(levelNumber) ?: return

        runJob?.cancel()
        _uiState.update {
            it.copy(
                levelConfig = nextConfig,
                definedFunctions = emptyList(),
                mainProgram = emptyList(),
                insertTarget = FunctionInsertTarget.MainProgram,
                robotPos = nextConfig.maze.startPos,
                robotDir = nextConfig.maze.startDir,
                isRunning = false,
                activeBlockId = null,
                executionStatus = null,
                isCrashed = false,
                feedback = null,
                helperBannerMessage = null,
                showLevelPickerDialog = false,
                showNextLevelDialog = false
            )
        }
    }

    fun onNextLevelClick() {
        val currentNumber = _uiState.value.levelConfig.levelNumber
        val nextConfig = FunctionsLevelData.levelForNumber(currentNumber + 1)
        if (nextConfig != null && _uiState.value.isLevelUnlocked(nextConfig.levelNumber)) {
            selectLevel(nextConfig.levelNumber)
        } else {
            setShowNextLevelDialog(true)
        }
    }

    fun onToolboxBlockClick(item: FunctionToolboxItem) {
        if (_uiState.value.isRunning) return

        when (item.category) {
            FunctionBlockCategory.DEFINE_FUNCTION -> defineOrFocusFunction()
            FunctionBlockCategory.CALL_FUNCTION -> addFunctionCall()
            FunctionBlockCategory.NESTED_CALL -> addNestedFunctionCall()
            FunctionBlockCategory.PARAMETER -> attachParameter()
            FunctionBlockCategory.INPUT_VALUE -> item.inputValue?.let { assignInputValue(it) }
            FunctionBlockCategory.RETURN_STATEMENT -> addReturnStatement()
            FunctionBlockCategory.IF_RETURN_CHECK -> addIfReturnedBlock()
            FunctionBlockCategory.ELSE_BRANCH -> attachElseBranch()
            FunctionBlockCategory.ACTION -> item.actionType?.let { addAction(it) }
        }
    }

    private fun defineOrFocusFunction() {
        _uiState.update { state ->
            val maxFns = state.levelConfig.maxDefinedFunctions
            val existing = state.definedFunctions
            if (existing.size < maxFns) {
                val nextName = state.levelConfig.defaultFunctionNames.getOrElse(existing.size) {
                    "fn${existing.size + 1}"
                }
                val newFn = DefinedFunction(name = nextName)
                resetSimulationState(state).copy(
                    definedFunctions = existing + newFn,
                    insertTarget = FunctionInsertTarget.InsideFunction(nextName),
                    helperBannerMessage = null
                )
            } else {
                val targetName = existing.last().name
                resetSimulationState(state).copy(
                    insertTarget = FunctionInsertTarget.InsideFunction(targetName),
                    helperBannerMessage = null
                )
            }
        }
    }

    private fun attachParameter() {
        val state = _uiState.value
        val targetFnName = when (val target = state.insertTarget) {
            is FunctionInsertTarget.InsideFunction -> target.functionName
            else -> state.definedFunctions.lastOrNull()?.name
        }

        if (targetFnName == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Tap 'Define Function' first, then tap Parameter (steps).")
            }
            return
        }

        val updatedFunctions = state.definedFunctions.map { fn ->
            if (fn.name == targetFnName) {
                val updatedBody = fn.body.map { stmt ->
                    if (stmt is FunctionStatement.Action && stmt.action == ActionType.MOVE_FORWARD) {
                        stmt.copy(usesParameter = true)
                    } else {
                        stmt
                    }
                }
                fn.copy(parameterName = "steps", body = updatedBody)
            } else {
                fn
            }
        }

        _uiState.update {
            resetSimulationState(it).copy(
                definedFunctions = updatedFunctions,
                insertTarget = FunctionInsertTarget.InsideFunction(targetFnName),
                helperBannerMessage = null
            )
        }
    }

    private fun assignInputValue(value: Int) {
        val state = _uiState.value
        val lastCall = state.mainProgram.lastOrNull {
            it is FunctionStatement.CallFunction
        } as? FunctionStatement.CallFunction

        if (lastCall == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Add a Call Function block in Main Program first, then tap Input: $value.")
            }
            return
        }

        val updatedMain = state.mainProgram.map { stmt ->
            if (stmt is FunctionStatement.CallFunction && stmt.id == lastCall.id) {
                stmt.copy(argument = value)
            } else {
                stmt
            }
        }
        _uiState.update {
            resetSimulationState(it).copy(
                mainProgram = updatedMain,
                helperBannerMessage = null
            )
        }
    }

    fun setCallArgument(statementId: Int, value: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            resetSimulationState(state).copy(
                mainProgram = state.mainProgram.map { stmt ->
                    if (stmt is FunctionStatement.CallFunction && stmt.id == statementId) {
                        stmt.copy(argument = value)
                    } else {
                        stmt
                    }
                },
                helperBannerMessage = null
            )
        }
    }

    private fun addReturnStatement() {
        val state = _uiState.value
        val targetFnName = when (val target = state.insertTarget) {
            is FunctionInsertTarget.InsideFunction -> target.functionName
            else -> state.definedFunctions.lastOrNull()?.name
        }

        if (targetFnName == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Tap 'Define Function' first, then add Return inside it.")
            }
            return
        }

        val returnStmt = FunctionStatement.ReturnPathAhead(id = nextBlockId++)
        val updatedFunctions = state.definedFunctions.map { fn ->
            if (fn.name == targetFnName) {
                val filtered = fn.body.filterNot { it is FunctionStatement.ReturnPathAhead }
                fn.copy(body = filtered + returnStmt)
            } else {
                fn
            }
        }

        _uiState.update {
            resetSimulationState(it).copy(
                definedFunctions = updatedFunctions,
                insertTarget = FunctionInsertTarget.InsideFunction(targetFnName),
                helperBannerMessage = null
            )
        }
    }

    private fun addIfReturnedBlock() {
        val newIf = FunctionStatement.IfReturnedTrue(id = nextBlockId++)
        _uiState.update { state ->
            resetSimulationState(state).copy(
                mainProgram = state.mainProgram + newIf,
                insertTarget = FunctionInsertTarget.InsideIfReturn(newIf.id),
                helperBannerMessage = null
            )
        }
    }

    private fun attachElseBranch() {
        val state = _uiState.value
        val targetIfId = when (val target = state.insertTarget) {
            is FunctionInsertTarget.InsideIfReturn -> target.ifBlockId
            is FunctionInsertTarget.InsideElseReturn -> target.ifBlockId
            else -> {
                val withoutElse = state.mainProgram.lastOrNull {
                    it is FunctionStatement.IfReturnedTrue && !it.hasElse
                } as? FunctionStatement.IfReturnedTrue
                val anyIf = state.mainProgram.lastOrNull {
                    it is FunctionStatement.IfReturnedTrue
                } as? FunctionStatement.IfReturnedTrue
                (withoutElse ?: anyIf)?.id
            }
        }

        if (targetIfId == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Add an IF Returned == TRUE block first, then tap ELSE.")
            }
            return
        }

        val updatedMain = state.mainProgram.map { stmt ->
            if (stmt is FunctionStatement.IfReturnedTrue && stmt.id == targetIfId) {
                stmt.copy(hasElse = true)
            } else {
                stmt
            }
        }

        _uiState.update {
            resetSimulationState(it).copy(
                mainProgram = updatedMain,
                insertTarget = FunctionInsertTarget.InsideElseReturn(targetIfId),
                helperBannerMessage = null
            )
        }
    }

    private fun addFunctionCall() {
        val state = _uiState.value
        val fns = state.definedFunctions
        if (fns.isEmpty()) {
            _uiState.update {
                it.copy(
                    helperBannerMessage = "Tap 'Define Function' first to create your function before calling it."
                )
            }
            return
        }

        val targetFn = fns.first()
        val defaultArg = if (targetFn.parameterName != null) 1 else null
        val callStmt = FunctionStatement.CallFunction(
            id = nextBlockId++,
            functionName = targetFn.name,
            argument = defaultArg
        )
        _uiState.update {
            resetSimulationState(it).copy(
                mainProgram = it.mainProgram + callStmt,
                insertTarget = FunctionInsertTarget.MainProgram,
                helperBannerMessage = null
            )
        }
    }

    private fun addNestedFunctionCall() {
        val state = _uiState.value
        val fns = state.definedFunctions
        if (fns.size < 2) {
            _uiState.update {
                it.copy(
                    helperBannerMessage = "Define two functions first (e.g., goTwo and turnAndGo), then call one inside the other."
                )
            }
            return
        }

        val hostName = when (val target = state.insertTarget) {
            is FunctionInsertTarget.InsideFunction -> target.functionName
            else -> fns.last().name
        }
        val callee = fns.firstOrNull { it.name != hostName } ?: fns.first()
        val callStmt = FunctionStatement.CallFunction(
            id = nextBlockId++,
            functionName = callee.name
        )

        val updatedFunctions = state.definedFunctions.map { fn ->
            if (fn.name == hostName) {
                fn.copy(body = fn.body + callStmt)
            } else {
                fn
            }
        }
        _uiState.update {
            resetSimulationState(it).copy(
                definedFunctions = updatedFunctions,
                insertTarget = FunctionInsertTarget.InsideFunction(hostName),
                helperBannerMessage = null
            )
        }
    }

    fun cycleCallTarget(statementId: Int) {
        val state = _uiState.value
        if (state.isRunning || state.definedFunctions.size < 2) return
        val names = state.definedFunctions.map { it.name }

        val updatedMain = state.mainProgram.map { stmt ->
            if (stmt is FunctionStatement.CallFunction && stmt.id == statementId) {
                val idx = names.indexOf(stmt.functionName)
                val nextName = names[(idx + 1) % names.size]
                stmt.copy(functionName = nextName)
            } else {
                stmt
            }
        }
        _uiState.update {
            resetSimulationState(it).copy(mainProgram = updatedMain, helperBannerMessage = null)
        }
    }

    private fun addAction(action: ActionType) {
        _uiState.update { state ->
            when (val target = state.insertTarget) {
                is FunctionInsertTarget.InsideFunction -> {
                    val fn = state.definedFunctions.firstOrNull { it.name == target.functionName }
                    if (fn == null) {
                        val newAction = FunctionStatement.Action(id = nextBlockId++, action = action)
                        resetSimulationState(state).copy(
                            mainProgram = state.mainProgram + newAction,
                            insertTarget = FunctionInsertTarget.MainProgram,
                            helperBannerMessage = null
                        )
                    } else {
                        val useParam = fn.parameterName != null && action == ActionType.MOVE_FORWARD
                        val newAction = FunctionStatement.Action(
                            id = nextBlockId++,
                            action = action,
                            usesParameter = useParam
                        )
                        resetSimulationState(state).copy(
                            definedFunctions = state.definedFunctions.map {
                                if (it.name == fn.name) it.copy(body = it.body + newAction) else it
                            },
                            helperBannerMessage = null
                        )
                    }
                }

                is FunctionInsertTarget.InsideIfReturn -> {
                    val newAction = FunctionStatement.Action(id = nextBlockId++, action = action)
                    val updatedMain = state.mainProgram.map { stmt ->
                        if (stmt is FunctionStatement.IfReturnedTrue && stmt.id == target.ifBlockId) {
                            stmt.copy(ifBody = stmt.ifBody + newAction)
                        } else {
                            stmt
                        }
                    }
                    resetSimulationState(state).copy(mainProgram = updatedMain, helperBannerMessage = null)
                }

                is FunctionInsertTarget.InsideElseReturn -> {
                    val newAction = FunctionStatement.Action(id = nextBlockId++, action = action)
                    val updatedMain = state.mainProgram.map { stmt ->
                        if (stmt is FunctionStatement.IfReturnedTrue && stmt.id == target.ifBlockId) {
                            stmt.copy(elseBody = stmt.elseBody + newAction)
                        } else {
                            stmt
                        }
                    }
                    resetSimulationState(state).copy(mainProgram = updatedMain, helperBannerMessage = null)
                }

                FunctionInsertTarget.MainProgram -> {
                    val newAction = FunctionStatement.Action(id = nextBlockId++, action = action)
                    resetSimulationState(state).copy(
                        mainProgram = state.mainProgram + newAction,
                        helperBannerMessage = null
                    )
                }
            }
        }
    }

    fun selectInsertTarget(target: FunctionInsertTarget) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(insertTarget = target, helperBannerMessage = null) }
    }

    fun removeDefinedFunction(functionName: String) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val remainingFns = state.definedFunctions.filterNot { it.name == functionName }
                .map { fn ->
                    fn.copy(body = fn.body.filterNot {
                        it is FunctionStatement.CallFunction && it.functionName == functionName
                    })
                }
            val updatedMain = state.mainProgram.filterNot {
                it is FunctionStatement.CallFunction && it.functionName == functionName
            }
            val nextTarget = when (val target = state.insertTarget) {
                is FunctionInsertTarget.InsideFunction ->
                    if (target.functionName == functionName) FunctionInsertTarget.MainProgram else target
                else -> target
            }
            resetSimulationState(state).copy(
                definedFunctions = remainingFns,
                mainProgram = updatedMain,
                insertTarget = nextTarget,
                helperBannerMessage = null
            )
        }
    }

    fun removeFunctionStatement(functionName: String, statementId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            resetSimulationState(state).copy(
                definedFunctions = state.definedFunctions.map { fn ->
                    if (fn.name == functionName) {
                        fn.copy(body = fn.body.filterNot { it.id == statementId })
                    } else {
                        fn
                    }
                },
                helperBannerMessage = null
            )
        }
    }

    fun removeElseFromIf(ifBlockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val nextTarget = when (val target = state.insertTarget) {
                is FunctionInsertTarget.InsideElseReturn ->
                    if (target.ifBlockId == ifBlockId) FunctionInsertTarget.InsideIfReturn(ifBlockId) else target
                else -> target
            }
            resetSimulationState(state).copy(
                mainProgram = state.mainProgram.map { stmt ->
                    if (stmt is FunctionStatement.IfReturnedTrue && stmt.id == ifBlockId) {
                        stmt.copy(hasElse = false, elseBody = emptyList())
                    } else {
                        stmt
                    }
                },
                insertTarget = nextTarget,
                helperBannerMessage = null
            )
        }
    }

    fun removeIfBranchAction(ifBlockId: Int, actionId: Int, fromElse: Boolean) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            resetSimulationState(state).copy(
                mainProgram = state.mainProgram.map { stmt ->
                    if (stmt is FunctionStatement.IfReturnedTrue && stmt.id == ifBlockId) {
                        if (fromElse) {
                            stmt.copy(elseBody = stmt.elseBody.filterNot { it.id == actionId })
                        } else {
                            stmt.copy(ifBody = stmt.ifBody.filterNot { it.id == actionId })
                        }
                    } else {
                        stmt
                    }
                },
                helperBannerMessage = null
            )
        }
    }

    fun removeMainStatement(statementId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updatedMain = state.mainProgram.filterNot { it.id == statementId }
            val nextTarget = when (val target = state.insertTarget) {
                is FunctionInsertTarget.InsideIfReturn ->
                    if (target.ifBlockId == statementId) FunctionInsertTarget.MainProgram else target
                is FunctionInsertTarget.InsideElseReturn ->
                    if (target.ifBlockId == statementId) FunctionInsertTarget.MainProgram else target
                else -> target
            }
            resetSimulationState(state).copy(
                mainProgram = updatedMain,
                insertTarget = nextTarget,
                helperBannerMessage = null
            )
        }
    }

    fun moveMainStatementUp(statementId: Int) = reorderMainStatement(statementId, -1)

    fun moveMainStatementDown(statementId: Int) = reorderMainStatement(statementId, +1)

    private fun reorderMainStatement(statementId: Int, delta: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val list = state.mainProgram.toMutableList()
            val index = list.indexOfFirst { it.id == statementId }
            val targetIndex = index + delta
            if (index == -1 || targetIndex !in list.indices) return@update state
            val item = list.removeAt(index)
            list.add(targetIndex, item)
            resetSimulationState(state).copy(mainProgram = list, helperBannerMessage = null)
        }
    }

    fun runProgram() {
        val snapshot = _uiState.value
        if (snapshot.isRunning) return

        val config = snapshot.levelConfig
        val outcome = FunctionsExecutionEngine.execute(
            maze = config.maze,
            definedFunctions = snapshot.definedFunctions,
            mainProgram = snapshot.mainProgram,
            config = config
        )

        if (outcome is FunctionsRunOutcome.ValidationError) {
            _uiState.update {
                resetSimulationState(it).copy(
                    feedback = ConditionalFeedback(
                        isSuccess = false,
                        title = "Check Your Blocks",
                        explanation = outcome.message
                    ),
                    helperBannerMessage = null
                )
            }
            return
        }

        runJob?.cancel()
        runJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    robotPos = config.maze.startPos,
                    robotDir = config.maze.startDir,
                    isRunning = true,
                    activeBlockId = null,
                    executionStatus = "Starting...",
                    isCrashed = false,
                    feedback = null,
                    helperBannerMessage = null
                )
            }

            if (stepDelayMs > 0L) {
                delay(180L)
            }

            for (step in outcome.steps) {
                _uiState.update {
                    it.copy(
                        robotPos = step.pos,
                        robotDir = step.dir,
                        activeBlockId = step.activeBlockId,
                        executionStatus = step.statusMessage,
                        isCrashed = step.isCrash
                    )
                }
                if (stepDelayMs > 0L) {
                    delay(stepDelayMs)
                }
            }

            val isSuccess = outcome is FunctionsRunOutcome.Success
            if (isSuccess) {
                progressStore?.markLevelCompleted(config.levelNumber)
            }

            val feedback = when (outcome) {
                is FunctionsRunOutcome.Success -> ConditionalFeedback(
                    isSuccess = true,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is FunctionsRunOutcome.ReachedGoalWithoutFunction -> ConditionalFeedback(
                    isSuccess = false,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is FunctionsRunOutcome.Crashed -> ConditionalFeedback(
                    isSuccess = false,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is FunctionsRunOutcome.DidNotReachGoal -> ConditionalFeedback(
                    isSuccess = false,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is FunctionsRunOutcome.ValidationError -> null
            }

            _uiState.update {
                it.copy(
                    isRunning = false,
                    activeBlockId = null,
                    feedback = feedback,
                    completedLevels = if (isSuccess) {
                        it.completedLevels + config.levelNumber
                    } else {
                        it.completedLevels
                    }
                )
            }
        }
    }

    fun resetWorkspace() {
        runJob?.cancel()
        _uiState.update { state ->
            val maze = state.levelConfig.maze
            state.copy(
                definedFunctions = emptyList(),
                mainProgram = emptyList(),
                insertTarget = FunctionInsertTarget.MainProgram,
                robotPos = maze.startPos,
                robotDir = maze.startDir,
                isRunning = false,
                activeBlockId = null,
                executionStatus = null,
                isCrashed = false,
                feedback = null,
                helperBannerMessage = null
            )
        }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedback = null) }
    }

    fun setShowHintDialog(show: Boolean) {
        _uiState.update { it.copy(showHintDialog = show) }
    }

    fun setShowInstructionsDialog(show: Boolean) {
        _uiState.update { it.copy(showInstructionsDialog = show) }
    }

    fun setShowNextLevelDialog(show: Boolean) {
        _uiState.update { it.copy(showNextLevelDialog = show) }
    }

    fun setShowLevelPickerDialog(show: Boolean) {
        _uiState.update { it.copy(showLevelPickerDialog = show) }
    }

    private fun resetSimulationState(state: FunctionsGameUiState): FunctionsGameUiState {
        val maze = state.levelConfig.maze
        return state.copy(
            robotPos = maze.startPos,
            robotDir = maze.startDir,
            activeBlockId = null,
            executionStatus = null,
            isCrashed = false,
            feedback = null
        )
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FunctionsGameViewModel(
                        progressStore = SharedPrefsFunctionsProgressStore(context)
                    ) as T
                }
            }
    }
}
