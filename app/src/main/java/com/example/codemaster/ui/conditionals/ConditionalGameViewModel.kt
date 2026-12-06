package com.example.codemaster.ui.conditionals

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Lightweight local persistence contract for Conditional Logic stage progress.
 */
interface ConditionalProgressStore {
    fun isStageCompleted(stageNumber: Int): Boolean
    fun markStageCompleted(stageNumber: Int)
}

/**
 * SharedPreferences-backed progress store requiring no backend modifications.
 */
class SharedPrefsConditionalProgressStore(context: Context) : ConditionalProgressStore {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun isStageCompleted(stageNumber: Int): Boolean {
        return prefs.getBoolean(keyForStage(stageNumber), false)
    }

    override fun markStageCompleted(stageNumber: Int) {
        prefs.edit().putBoolean(keyForStage(stageNumber), true).apply()
    }

    private fun keyForStage(stageNumber: Int): String = "conditional_stage_${stageNumber}_completed"

    private companion object {
        const val PREFS_NAME = "codemaster_conditionals_progress"
    }
}

/**
 * Where newly tapped toolbox blocks will be inserted in the workspace.
 */
sealed interface WorkspaceInsertTarget {
    data object MainProgram : WorkspaceInsertTarget
    data class InsideIf(val ifBlockId: Int) : WorkspaceInsertTarget
    data class InsideElse(val ifBlockId: Int) : WorkspaceInsertTarget
}

/**
 * Feedback shown after running a program.
 */
data class ConditionalFeedback(
    val isSuccess: Boolean,
    val title: String,
    val explanation: String
)

/**
 * Complete UI state for a Conditional Logic game stage.
 */
data class ConditionalGameUiState(
    val stageConfig: ConditionalStageConfig = GameLevelData.stage1Config(),
    val program: List<WorkspaceStatement> = emptyList(),
    val insertTarget: WorkspaceInsertTarget = WorkspaceInsertTarget.MainProgram,
    val robotPos: GridPos = GameLevelData.stage1Config().maze.startPos,
    val robotDir: Direction = GameLevelData.stage1Config().maze.startDir,
    val isRunning: Boolean = false,
    val activeBlockId: Int? = null,
    val executionStatus: String? = null,
    val isCrashed: Boolean = false,
    val feedback: ConditionalFeedback? = null,
    val completedStages: Set<Int> = emptySet(),
    val helperBannerMessage: String? = null,
    val showHintDialog: Boolean = false,
    val showInstructionsDialog: Boolean = false,
    val showNextStageDialog: Boolean = false,
    val showStagePickerDialog: Boolean = false
) {
    val isCurrentStageCompleted: Boolean
        get() = stageConfig.stageNumber in completedStages

    fun isStageUnlocked(stageNumber: Int): Boolean {
        if (stageNumber <= 1) return true
        return (stageNumber - 1) in completedStages
    }
}

/**
 * ViewModel managing multi-stage progression (Stages 1–5), nested IF/ELSE editing,
 * logical condition composition (AND/OR/NOT), maze simulation, and local persistence.
 */
class ConditionalGameViewModel(
    private val progressStore: ConditionalProgressStore? = null,
    private val stepDelayMs: Long = 440L,
    initialStageNumber: Int? = null
) : ViewModel() {

    private var nextBlockId = 1
    private var runJob: Job? = null

    private val initialCompleted: Set<Int> = loadCompletedSet()
    private val startingStage: ConditionalStageConfig =
        resolveInitialStage(initialStageNumber, initialCompleted)

    private val _uiState = MutableStateFlow(
        ConditionalGameUiState(
            stageConfig = startingStage,
            robotPos = startingStage.maze.startPos,
            robotDir = startingStage.maze.startDir,
            completedStages = initialCompleted
        )
    )
    val uiState: StateFlow<ConditionalGameUiState> = _uiState.asStateFlow()

    private fun loadCompletedSet(): Set<Int> {
        if (progressStore == null) return emptySet()
        return (1..GameLevelData.TOTAL_STAGES)
            .filter { progressStore.isStageCompleted(it) }
            .toSet()
    }

    private fun resolveInitialStage(requestedStage: Int?, completed: Set<Int>): ConditionalStageConfig {
        if (requestedStage != null) {
            GameLevelData.stageForNumber(requestedStage)?.let { return it }
        }
        val firstPending = (1..GameLevelData.TOTAL_STAGES).firstOrNull { it !in completed }
        return GameLevelData.stageForNumber(firstPending ?: 1) ?: GameLevelData.stage1Config()
    }

    fun selectStage(stageNumber: Int) {
        val state = _uiState.value
        if (state.isRunning) return
        if (!state.isStageUnlocked(stageNumber)) return
        val nextConfig = GameLevelData.stageForNumber(stageNumber) ?: return

        runJob?.cancel()
        _uiState.update {
            it.copy(
                stageConfig = nextConfig,
                program = emptyList(),
                insertTarget = WorkspaceInsertTarget.MainProgram,
                robotPos = nextConfig.maze.startPos,
                robotDir = nextConfig.maze.startDir,
                isRunning = false,
                activeBlockId = null,
                executionStatus = null,
                isCrashed = false,
                feedback = null,
                helperBannerMessage = null,
                showStagePickerDialog = false,
                showNextStageDialog = false
            )
        }
    }

    fun onNextLevelClick() {
        val currentNumber = _uiState.value.stageConfig.stageNumber
        val nextConfig = GameLevelData.stageForNumber(currentNumber + 1)
        if (nextConfig != null && _uiState.value.isStageUnlocked(nextConfig.stageNumber)) {
            selectStage(nextConfig.stageNumber)
        } else {
            setShowNextStageDialog(true)
        }
    }

    fun onToolboxBlockClick(block: ToolboxBlockItem) {
        if (_uiState.value.isRunning) return

        when (block.category) {
            BlockCategory.CONDITIONAL_CONTAINER -> addIfBlock()
            BlockCategory.ELSE_BRANCH -> attachElseBranch()
            BlockCategory.LOGICAL_OPERATOR -> block.logicalOperator?.let { applyLogicalOperator(it) }
            BlockCategory.LOGICAL_NOT -> toggleNotModifier()
            BlockCategory.CONDITION_CHECK -> block.conditionType?.let { assignCondition(it) }
            BlockCategory.ACTION -> block.actionType?.let { addAction(it) }
        }
    }

    private fun addIfBlock() {
        val state = _uiState.value
        val newId = nextBlockId++
        val newIf = WorkspaceStatement.IfStatement(id = newId)

        val updatedProgram = if (state.stageConfig.allowNestedIf) {
            insertStatementAtTarget(state.program, state.insertTarget, newIf)
        } else {
            state.program + newIf
        }

        _uiState.update {
            resetSimulationState(it).copy(
                program = updatedProgram,
                insertTarget = WorkspaceInsertTarget.InsideIf(newId),
                helperBannerMessage = null
            )
        }
    }

    private fun resolveTargetIfId(state: ConditionalGameUiState): Int? {
        return when (val target = state.insertTarget) {
            is WorkspaceInsertTarget.InsideIf -> target.ifBlockId
            is WorkspaceInsertTarget.InsideElse -> target.ifBlockId
            WorkspaceInsertTarget.MainProgram -> findLastIfId(state.program)
        }
    }

    private fun attachElseBranch() {
        val state = _uiState.value
        val targetIfId = when (val target = state.insertTarget) {
            is WorkspaceInsertTarget.InsideIf -> target.ifBlockId
            is WorkspaceInsertTarget.InsideElse -> target.ifBlockId
            WorkspaceInsertTarget.MainProgram ->
                findLastIfId(state.program) { !it.hasElse } ?: findLastIfId(state.program)
        }

        if (targetIfId == null) {
            _uiState.update {
                it.copy(
                    helperBannerMessage = "Add an IF block first, then tap ELSE to attach an alternative branch."
                )
            }
            return
        }

        val updatedProgram = updateIfStatement(state.program, targetIfId) { stmt ->
            stmt.copy(hasElse = true)
        }

        _uiState.update {
            resetSimulationState(it).copy(
                program = updatedProgram,
                insertTarget = WorkspaceInsertTarget.InsideElse(targetIfId),
                helperBannerMessage = null
            )
        }
    }

    private fun toggleNotModifier() {
        val state = _uiState.value
        val targetIfId = resolveTargetIfId(state)
        if (targetIfId == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Add an IF block first, then tap NOT before a condition.")
            }
            return
        }

        val updatedProgram = updateIfStatement(state.program, targetIfId) { stmt ->
            when (val expr = stmt.conditionExpr) {
                null -> stmt.copy(pendingNot = !stmt.pendingNot)
                is ConditionExpr.Single -> stmt.copy(
                    conditionExpr = expr.copy(isNegated = !expr.isNegated)
                )

                is ConditionExpr.Combined -> {
                    if (expr.right == null) {
                        stmt.copy(pendingNot = !stmt.pendingNot)
                    } else {
                        stmt.copy(
                            conditionExpr = expr.copy(
                                right = expr.right.copy(isNegated = !expr.right.isNegated)
                            )
                        )
                    }
                }
            }
        }

        _uiState.update {
            resetSimulationState(it).copy(
                program = updatedProgram,
                insertTarget = WorkspaceInsertTarget.InsideIf(targetIfId),
                helperBannerMessage = null
            )
        }
    }

    private fun applyLogicalOperator(operator: LogicalOperator) {
        val state = _uiState.value
        val targetIfId = resolveTargetIfId(state)
        if (targetIfId == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Add an IF block and a first condition before tapping ${operator.label}.")
            }
            return
        }

        val targetStmt = findIfStatement(state.program, targetIfId)
        val currentExpr = targetStmt?.conditionExpr
        if (currentExpr == null) {
            _uiState.update {
                it.copy(helperBannerMessage = "Tap a condition first (e.g. Path Ahead Is Clear), then tap ${operator.label}.")
            }
            return
        }

        val updatedExpr = when (currentExpr) {
            is ConditionExpr.Single -> ConditionExpr.Combined(
                left = currentExpr,
                operator = operator,
                right = null
            )

            is ConditionExpr.Combined -> currentExpr.copy(operator = operator)
        }

        val updatedProgram = updateIfStatement(state.program, targetIfId) { stmt ->
            stmt.copy(conditionExpr = updatedExpr, pendingNot = false)
        }

        _uiState.update {
            resetSimulationState(it).copy(
                program = updatedProgram,
                insertTarget = WorkspaceInsertTarget.InsideIf(targetIfId),
                helperBannerMessage = null
            )
        }
    }

    private fun assignCondition(condition: ConditionType) {
        val state = _uiState.value
        val targetIfId = when (val target = state.insertTarget) {
            is WorkspaceInsertTarget.InsideIf -> target.ifBlockId
            is WorkspaceInsertTarget.InsideElse -> target.ifBlockId
            WorkspaceInsertTarget.MainProgram ->
                findLastIfId(state.program) { it.conditionExpr == null || !it.conditionExpr.isComplete() }
                    ?: findLastIfId(state.program)
        }

        if (targetIfId == null) {
            _uiState.update {
                it.copy(
                    helperBannerMessage = "Add an IF block first, then tap '${condition.label}' to place inside it."
                )
            }
            return
        }

        val updatedProgram = updateIfStatement(state.program, targetIfId) { stmt ->
            val newSingle = ConditionExpr.Single(condition = condition, isNegated = stmt.pendingNot)
            val nextExpr = when (val existing = stmt.conditionExpr) {
                is ConditionExpr.Combined -> {
                    if (existing.right == null) {
                        existing.copy(right = newSingle)
                    } else {
                        newSingle
                    }
                }

                else -> newSingle
            }
            stmt.copy(conditionExpr = nextExpr, pendingNot = false)
        }

        _uiState.update {
            resetSimulationState(it).copy(
                program = updatedProgram,
                insertTarget = WorkspaceInsertTarget.InsideIf(targetIfId),
                helperBannerMessage = null
            )
        }
    }

    private fun addAction(action: ActionType) {
        val newAction = WorkspaceStatement.ActionStatement(
            id = nextBlockId++,
            action = action
        )
        _uiState.update { state ->
            val updatedProgram = insertStatementAtTarget(state.program, state.insertTarget, newAction)
            resetSimulationState(state).copy(
                program = updatedProgram,
                helperBannerMessage = null
            )
        }
    }

    fun selectInsertTarget(target: WorkspaceInsertTarget) {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(insertTarget = target, helperBannerMessage = null) }
    }

    fun clearIfCondition(ifBlockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            resetSimulationState(state).copy(
                program = updateIfStatement(state.program, ifBlockId) {
                    it.copy(conditionExpr = null, pendingNot = false)
                },
                insertTarget = WorkspaceInsertTarget.InsideIf(ifBlockId),
                helperBannerMessage = null
            )
        }
    }

    fun removeElseBranch(ifBlockId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val nextTarget = when (val target = state.insertTarget) {
                is WorkspaceInsertTarget.InsideElse ->
                    if (target.ifBlockId == ifBlockId) WorkspaceInsertTarget.InsideIf(ifBlockId) else target
                else -> target
            }
            resetSimulationState(state).copy(
                program = updateIfStatement(state.program, ifBlockId) {
                    it.copy(hasElse = false, elseBody = emptyList())
                },
                insertTarget = nextTarget,
                helperBannerMessage = null
            )
        }
    }

    fun removeStatement(statementId: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val updated = removeStatementRecursive(state.program, statementId)
            val targetStillExists = when (val target = state.insertTarget) {
                WorkspaceInsertTarget.MainProgram -> true
                is WorkspaceInsertTarget.InsideIf -> findIfStatement(updated, target.ifBlockId) != null
                is WorkspaceInsertTarget.InsideElse ->
                    findIfStatement(updated, target.ifBlockId)?.hasElse == true
            }
            resetSimulationState(state).copy(
                program = updated,
                insertTarget = if (targetStillExists) state.insertTarget else WorkspaceInsertTarget.MainProgram,
                helperBannerMessage = null
            )
        }
    }

    fun moveTopLevelBlockUp(blockId: Int) {
        reorderTopLevelBlock(blockId, -1)
    }

    fun moveTopLevelBlockDown(blockId: Int) {
        reorderTopLevelBlock(blockId, +1)
    }

    private fun reorderTopLevelBlock(blockId: Int, delta: Int) {
        if (_uiState.value.isRunning) return
        _uiState.update { state ->
            val list = state.program.toMutableList()
            val index = list.indexOfFirst { it.id == blockId }
            val targetIndex = index + delta
            if (index == -1 || targetIndex !in list.indices) return@update state
            val item = list.removeAt(index)
            list.add(targetIndex, item)
            resetSimulationState(state).copy(program = list, helperBannerMessage = null)
        }
    }

    fun runProgram() {
        val snapshot = _uiState.value
        if (snapshot.isRunning) return

        val config = snapshot.stageConfig
        val outcome = MazeExecutionEngine.execute(
            maze = config.maze,
            program = snapshot.program,
            stageConfig = config
        )

        if (outcome is MazeRunOutcome.ValidationError) {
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

            val isSuccess = outcome is MazeRunOutcome.Success
            if (isSuccess) {
                progressStore?.markStageCompleted(config.stageNumber)
            }

            val feedback = when (outcome) {
                is MazeRunOutcome.Success -> ConditionalFeedback(
                    isSuccess = true,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is MazeRunOutcome.ReachedGoalWithoutCondition -> ConditionalFeedback(
                    isSuccess = false,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is MazeRunOutcome.Crashed -> ConditionalFeedback(
                    isSuccess = false,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is MazeRunOutcome.DidNotReachGoal -> ConditionalFeedback(
                    isSuccess = false,
                    title = outcome.message,
                    explanation = outcome.educationalNote
                )

                is MazeRunOutcome.ValidationError -> null
            }

            _uiState.update {
                it.copy(
                    isRunning = false,
                    activeBlockId = null,
                    feedback = feedback,
                    completedStages = if (isSuccess) {
                        it.completedStages + config.stageNumber
                    } else {
                        it.completedStages
                    }
                )
            }
        }
    }

    fun resetWorkspace() {
        runJob?.cancel()
        _uiState.update { state ->
            val maze = state.stageConfig.maze
            state.copy(
                program = emptyList(),
                insertTarget = WorkspaceInsertTarget.MainProgram,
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

    fun setShowNextStageDialog(show: Boolean) {
        _uiState.update { it.copy(showNextStageDialog = show) }
    }

    fun setShowStagePickerDialog(show: Boolean) {
        _uiState.update { it.copy(showStagePickerDialog = show) }
    }

    private fun resetSimulationState(state: ConditionalGameUiState): ConditionalGameUiState {
        val maze = state.stageConfig.maze
        return state.copy(
            robotPos = maze.startPos,
            robotDir = maze.startDir,
            activeBlockId = null,
            executionStatus = null,
            isCrashed = false,
            feedback = null
        )
    }

    private fun insertStatementAtTarget(
        statements: List<WorkspaceStatement>,
        target: WorkspaceInsertTarget,
        statementToAdd: WorkspaceStatement
    ): List<WorkspaceStatement> {
        return when (target) {
            WorkspaceInsertTarget.MainProgram -> statements + statementToAdd
            is WorkspaceInsertTarget.InsideIf -> {
                if (findIfStatement(statements, target.ifBlockId) == null) {
                    statements + statementToAdd
                } else {
                    updateIfStatement(statements, target.ifBlockId) {
                        it.copy(body = it.body + statementToAdd)
                    }
                }
            }

            is WorkspaceInsertTarget.InsideElse -> {
                val targetIf = findIfStatement(statements, target.ifBlockId)
                if (targetIf == null || !targetIf.hasElse) {
                    statements + statementToAdd
                } else {
                    updateIfStatement(statements, target.ifBlockId) {
                        it.copy(elseBody = it.elseBody + statementToAdd)
                    }
                }
            }
        }
    }

    private fun findIfStatement(
        statements: List<WorkspaceStatement>,
        targetId: Int
    ): WorkspaceStatement.IfStatement? {
        for (stmt in statements) {
            if (stmt is WorkspaceStatement.IfStatement) {
                if (stmt.id == targetId) return stmt
                findIfStatement(stmt.body, targetId)?.let { return it }
                findIfStatement(stmt.elseBody, targetId)?.let { return it }
            }
        }
        return null
    }

    private fun findLastIfId(
        statements: List<WorkspaceStatement>,
        predicate: (WorkspaceStatement.IfStatement) -> Boolean = { true }
    ): Int? {
        var found: Int? = null
        for (stmt in statements) {
            if (stmt is WorkspaceStatement.IfStatement) {
                if (predicate(stmt)) found = stmt.id
                findLastIfId(stmt.body, predicate)?.let { found = it }
                findLastIfId(stmt.elseBody, predicate)?.let { found = it }
            }
        }
        return found
    }

    private fun updateIfStatement(
        statements: List<WorkspaceStatement>,
        targetId: Int,
        transform: (WorkspaceStatement.IfStatement) -> WorkspaceStatement.IfStatement
    ): List<WorkspaceStatement> {
        return statements.map { stmt ->
            if (stmt is WorkspaceStatement.IfStatement) {
                val updatedSelf = if (stmt.id == targetId) transform(stmt) else stmt
                updatedSelf.copy(
                    body = updateIfStatement(updatedSelf.body, targetId, transform),
                    elseBody = updateIfStatement(updatedSelf.elseBody, targetId, transform)
                )
            } else {
                stmt
            }
        }
    }

    private fun removeStatementRecursive(
        statements: List<WorkspaceStatement>,
        targetId: Int
    ): List<WorkspaceStatement> {
        return statements.mapNotNull { stmt ->
            if (stmt.id == targetId) {
                null
            } else if (stmt is WorkspaceStatement.IfStatement) {
                stmt.copy(
                    body = removeStatementRecursive(stmt.body, targetId),
                    elseBody = removeStatementRecursive(stmt.elseBody, targetId)
                )
            } else {
                stmt
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ConditionalGameViewModel(
                        progressStore = SharedPrefsConditionalProgressStore(context)
                    ) as T
                }
            }
    }
}
