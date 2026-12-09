package com.example.codemaster.ui.conditionals

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MazeExecutionEngineTest {

    private val stage1 = GameLevelData.stage1Config()
    private val stage2 = GameLevelData.stage2Config()
    private val stage3 = GameLevelData.stage3Config()
    private val stage4 = GameLevelData.stage4Config()
    private val stage5 = GameLevelData.stage5Config()

    @Test
    fun execute_emptyProgram_returnsValidationError() {
        val outcome = MazeExecutionEngine.execute(stage1.maze, emptyList(), stage1)
        assertTrue(outcome is MazeRunOutcome.ValidationError)
    }

    @Test
    fun execute_ifMissingCondition_returnsValidationError() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = null,
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD))
            )
        )
        val outcome = MazeExecutionEngine.execute(stage1.maze, program, stage1)
        assertTrue(outcome is MazeRunOutcome.ValidationError)
    }

    @Test
    fun execute_ifEmptyBody_returnsValidationError() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = emptyList()
            )
        )
        val outcome = MazeExecutionEngine.execute(stage1.maze, program, stage1)
        assertTrue(outcome is MazeRunOutcome.ValidationError)
    }

    @Test
    fun execute_elseEmptyBody_returnsValidationError() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD)),
                hasElse = true,
                elseBody = emptyList()
            )
        )
        val outcome = MazeExecutionEngine.execute(stage2.maze, program, stage2)
        assertTrue(outcome is MazeRunOutcome.ValidationError)
    }

    @Test
    fun execute_incompleteCombinedCondition_returnsValidationError() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Combined(
                    left = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                    operator = LogicalOperator.AND,
                    right = null
                ),
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD))
            )
        )
        val outcome = MazeExecutionEngine.execute(stage5.maze, program, stage5)
        assertTrue(outcome is MazeRunOutcome.ValidationError)
    }

    @Test
    fun execute_stage1WithIfBlocks_succeedsAndReachesGoal() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD))
            ),
            WorkspaceStatement.IfStatement(
                id = 3,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(4, ActionType.MOVE_FORWARD))
            ),
            WorkspaceStatement.ActionStatement(5, ActionType.TURN_LEFT),
            WorkspaceStatement.IfStatement(
                id = 6,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(7, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(8, ActionType.MOVE_FORWARD)
                )
            )
        )

        val outcome = MazeExecutionEngine.execute(stage1.maze, program, stage1)
        assertTrue(outcome is MazeRunOutcome.Success)
        assertEquals(stage1.maze.goalPos, outcome.steps.last().pos)
        assertEquals(false, outcome.steps.first { it.activeBlockId == 3 }.conditionResult)
    }

    @Test
    fun execute_stage2WithIfElseHandlingBothOutcomes_succeeds() {
        fun ifElseStep(idBase: Int) = WorkspaceStatement.IfStatement(
            id = idBase,
            conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
            body = listOf(WorkspaceStatement.ActionStatement(idBase + 1, ActionType.MOVE_FORWARD)),
            hasElse = true,
            elseBody = listOf(WorkspaceStatement.ActionStatement(idBase + 2, ActionType.TURN_LEFT))
        )

        val program = listOf(
            ifElseStep(10),
            ifElseStep(20),
            ifElseStep(30),
            ifElseStep(40)
        )

        val outcome = MazeExecutionEngine.execute(stage2.maze, program, stage2)
        assertTrue(outcome is MazeRunOutcome.Success)
        assertEquals(stage2.maze.goalPos, outcome.steps.last().pos)
        assertEquals(true, outcome.steps.first { it.activeBlockId == 10 }.conditionResult)
        assertEquals(false, outcome.steps.first { it.activeBlockId == 20 }.conditionResult)
    }

    @Test
    fun execute_stage3WithMultipleDirections_succeeds() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD))
            ),
            WorkspaceStatement.IfStatement(
                id = 3,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(4, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(5, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 6,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(7, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(8, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 9,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_RIGHT_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(10, ActionType.TURN_RIGHT),
                    WorkspaceStatement.ActionStatement(11, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(12, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 13,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_RIGHT_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(14, ActionType.TURN_RIGHT),
                    WorkspaceStatement.ActionStatement(15, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(16, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(17, ActionType.MOVE_FORWARD)
                )
            )
        )

        val outcome = MazeExecutionEngine.execute(stage3.maze, program, stage3)
        assertTrue(outcome is MazeRunOutcome.Success)
        assertEquals(stage3.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_stage4WithNestedIf_succeeds() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.IfStatement(
                        id = 3,
                        conditionExpr = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR),
                        body = listOf(
                            WorkspaceStatement.ActionStatement(4, ActionType.TURN_LEFT),
                            WorkspaceStatement.ActionStatement(5, ActionType.MOVE_FORWARD)
                        )
                    )
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 6,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(7, ActionType.MOVE_FORWARD)),
                hasElse = true,
                elseBody = listOf(
                    WorkspaceStatement.IfStatement(
                        id = 8,
                        conditionExpr = ConditionExpr.Single(ConditionType.PATH_RIGHT_CLEAR),
                        body = listOf(
                            WorkspaceStatement.ActionStatement(9, ActionType.TURN_RIGHT),
                            WorkspaceStatement.ActionStatement(10, ActionType.MOVE_FORWARD)
                        )
                    )
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 11,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(12, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(13, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(14, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 15,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(16, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(17, ActionType.MOVE_FORWARD)
                )
            )
        )

        val outcome = MazeExecutionEngine.execute(stage4.maze, program, stage4)
        assertTrue(outcome is MazeRunOutcome.Success)
        assertEquals(stage4.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_stage5WithLogicalOperatorsAndIfElse_succeeds() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Combined(
                    left = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                    operator = LogicalOperator.AND,
                    right = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR, isNegated = true)
                ),
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD))
            ),
            WorkspaceStatement.IfStatement(
                id = 3,
                conditionExpr = ConditionExpr.Combined(
                    left = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                    operator = LogicalOperator.AND,
                    right = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR)
                ),
                body = listOf(
                    WorkspaceStatement.ActionStatement(4, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(5, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 6,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(7, ActionType.MOVE_FORWARD)),
                hasElse = true,
                elseBody = listOf(WorkspaceStatement.ActionStatement(8, ActionType.TURN_LEFT))
            ),
            WorkspaceStatement.ActionStatement(9, ActionType.MOVE_FORWARD),
            WorkspaceStatement.ActionStatement(10, ActionType.MOVE_FORWARD),
            WorkspaceStatement.IfStatement(
                id = 11,
                conditionExpr = ConditionExpr.Combined(
                    left = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR, isNegated = true),
                    operator = LogicalOperator.AND,
                    right = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR)
                ),
                body = listOf(
                    WorkspaceStatement.ActionStatement(12, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(13, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 14,
                conditionExpr = ConditionExpr.Combined(
                    left = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR),
                    operator = LogicalOperator.OR,
                    right = ConditionExpr.Single(ConditionType.PATH_RIGHT_CLEAR)
                ),
                body = listOf(
                    WorkspaceStatement.ActionStatement(15, ActionType.TURN_RIGHT),
                    WorkspaceStatement.ActionStatement(16, ActionType.MOVE_FORWARD)
                )
            ),
            WorkspaceStatement.IfStatement(
                id = 17,
                conditionExpr = ConditionExpr.Combined(
                    left = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR, isNegated = true),
                    operator = LogicalOperator.AND,
                    right = ConditionExpr.Single(ConditionType.PATH_LEFT_CLEAR)
                ),
                body = listOf(
                    WorkspaceStatement.ActionStatement(18, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(19, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(20, ActionType.MOVE_FORWARD)
                )
            )
        )

        val outcome = MazeExecutionEngine.execute(stage5.maze, program, stage5)
        assertTrue(outcome is MazeRunOutcome.Success)
        assertEquals(stage5.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_stage5WithoutLogicalOperators_returnsEducationalPrompt() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(
                    WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(3, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(4, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(5, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(6, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(7, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(8, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(9, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(10, ActionType.TURN_RIGHT),
                    WorkspaceStatement.ActionStatement(11, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(12, ActionType.TURN_LEFT),
                    WorkspaceStatement.ActionStatement(13, ActionType.MOVE_FORWARD),
                    WorkspaceStatement.ActionStatement(14, ActionType.MOVE_FORWARD)
                )
            )
        )

        val outcome = MazeExecutionEngine.execute(stage5.maze, program, stage5)
        assertTrue(outcome is MazeRunOutcome.ReachedGoalWithoutCondition)
    }

    @Test
    fun execute_movingIntoObstacle_crashes() {
        val program = listOf(
            WorkspaceStatement.ActionStatement(1, ActionType.MOVE_FORWARD),
            WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD)
        )

        val outcome = MazeExecutionEngine.execute(stage1.maze, program, stage1)
        assertTrue(outcome is MazeRunOutcome.Crashed)
        assertTrue(outcome.steps.last().isCrash)
    }

    @Test
    fun execute_stoppingEarly_returnsDidNotReachGoal() {
        val program = listOf(
            WorkspaceStatement.IfStatement(
                id = 1,
                conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                body = listOf(WorkspaceStatement.ActionStatement(2, ActionType.MOVE_FORWARD))
            )
        )

        val outcome = MazeExecutionEngine.execute(stage1.maze, program, stage1)
        assertTrue(outcome is MazeRunOutcome.DidNotReachGoal)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ConditionalGameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun viewModel_supportsStageProgressionNestedIfAndLogicalOperators() = runTest {
        val fakeStore = FakeProgressStore()
        val vm = ConditionalGameViewModel(progressStore = fakeStore, stepDelayMs = 0L)
        assertEquals(1, vm.uiState.value.stageConfig.stageNumber)
        assertFalse(vm.uiState.value.isStageUnlocked(2))

        // Stage 1 completion unlocks Stage 2
        val s1 = vm.uiState.value.stageConfig.toolboxBlocks.associateBy { it.id }
        vm.onToolboxBlockClick(s1.getValue("if_block"))
        vm.onToolboxBlockClick(s1.getValue("cond_ahead"))
        vm.onToolboxBlockClick(s1.getValue("act_forward"))
        vm.selectInsertTarget(WorkspaceInsertTarget.MainProgram)
        vm.onToolboxBlockClick(s1.getValue("act_left"))
        vm.onToolboxBlockClick(s1.getValue("if_block"))
        vm.onToolboxBlockClick(s1.getValue("cond_ahead"))
        vm.onToolboxBlockClick(s1.getValue("act_forward"))
        vm.onToolboxBlockClick(s1.getValue("act_forward"))

        vm.runProgram()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.feedback?.isSuccess == true)
        assertTrue(vm.uiState.value.isStageUnlocked(2))

        // Advance to Stage 2
        vm.onNextLevelClick()
        assertEquals(2, vm.uiState.value.stageConfig.stageNumber)

        // Jump to Stage 4 directly (simulate Stages 1-3 completed) to test Nested IF editing
        fakeStore.markStageCompleted(2)
        fakeStore.markStageCompleted(3)
        val vmStage4 = ConditionalGameViewModel(
            progressStore = fakeStore,
            stepDelayMs = 0L,
            initialStageNumber = 4
        )
        val s4 = vmStage4.uiState.value.stageConfig.toolboxBlocks.associateBy { it.id }
        vmStage4.onToolboxBlockClick(s4.getValue("if_block"))
        vmStage4.onToolboxBlockClick(s4.getValue("cond_ahead"))
        vmStage4.onToolboxBlockClick(s4.getValue("act_forward"))
        // Adding IF while insertTarget is InsideIf creates a nested IF in Stage 4
        vmStage4.onToolboxBlockClick(s4.getValue("if_block"))
        vmStage4.onToolboxBlockClick(s4.getValue("cond_left"))
        vmStage4.onToolboxBlockClick(s4.getValue("act_left"))
        vmStage4.onToolboxBlockClick(s4.getValue("act_forward"))

        val outerIf = vmStage4.uiState.value.program.first() as WorkspaceStatement.IfStatement
        assertTrue(outerIf.body.any { it is WorkspaceStatement.IfStatement })

        // Test Stage 5 logical operators (NOT + AND) via toolbox taps
        fakeStore.markStageCompleted(4)
        val vmStage5 = ConditionalGameViewModel(
            progressStore = fakeStore,
            stepDelayMs = 0L,
            initialStageNumber = 5
        )
        val s5 = vmStage5.uiState.value.stageConfig.toolboxBlocks.associateBy { it.id }
        vmStage5.onToolboxBlockClick(s5.getValue("if_block"))
        vmStage5.onToolboxBlockClick(s5.getValue("cond_ahead"))
        vmStage5.onToolboxBlockClick(s5.getValue("op_and"))
        vmStage5.onToolboxBlockClick(s5.getValue("op_not"))
        vmStage5.onToolboxBlockClick(s5.getValue("cond_left"))
        vmStage5.onToolboxBlockClick(s5.getValue("act_forward"))

        val s5If = vmStage5.uiState.value.program.first() as WorkspaceStatement.IfStatement
        val expr = s5If.conditionExpr as ConditionExpr.Combined
        assertEquals(LogicalOperator.AND, expr.operator)
        assertEquals(ConditionType.PATH_AHEAD_CLEAR, expr.left.condition)
        assertFalse(expr.left.isNegated)
        assertEquals(ConditionType.PATH_LEFT_CLEAR, expr.right?.condition)
        assertTrue(expr.right?.isNegated == true)

        vmStage5.resetWorkspace()
        assertTrue(vmStage5.uiState.value.program.isEmpty())
        assertNull(vmStage5.uiState.value.feedback)
    }

    private class FakeProgressStore : ConditionalProgressStore {
        private val completed = mutableSetOf<Int>()
        override fun isStageCompleted(stageNumber: Int): Boolean = stageNumber in completed
        override fun markStageCompleted(stageNumber: Int) {
            completed += stageNumber
        }
    }
}
