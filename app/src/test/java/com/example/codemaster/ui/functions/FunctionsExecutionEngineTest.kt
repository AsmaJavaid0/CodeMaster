package com.example.codemaster.ui.functions

import com.example.codemaster.ui.conditionals.ActionType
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FunctionsExecutionEngineTest {

    private val level1 = FunctionsLevelData.level1Config()
    private val level2 = FunctionsLevelData.level2Config()
    private val level3 = FunctionsLevelData.level3Config()
    private val level4 = FunctionsLevelData.level4Config()
    private val level5 = FunctionsLevelData.level5Config()

    @Test
    fun execute_emptyMainProgram_returnsValidationError() {
        val outcome = FunctionsExecutionEngine.execute(level1.maze, emptyList(), emptyList(), level1)
        assertTrue(outcome is FunctionsRunOutcome.ValidationError)
    }

    @Test
    fun execute_callWithoutDefinedFunction_returnsValidationError() {
        val main = listOf(FunctionStatement.CallFunction(1, "moveTwo"))
        val outcome = FunctionsExecutionEngine.execute(level1.maze, emptyList(), main, level1)
        assertTrue(outcome is FunctionsRunOutcome.ValidationError)
    }

    @Test
    fun execute_emptyFunctionBody_returnsValidationError() {
        val fn = DefinedFunction("moveTwo", body = emptyList())
        val main = listOf(FunctionStatement.CallFunction(1, "moveTwo"))
        val outcome = FunctionsExecutionEngine.execute(level1.maze, listOf(fn), main, level1)
        assertTrue(outcome is FunctionsRunOutcome.ValidationError)
    }

    @Test
    fun execute_level1WithDefinedFunctionAndCalls_succeeds() {
        val fn = DefinedFunction(
            name = "moveTwo",
            body = listOf(
                FunctionStatement.Action(1, ActionType.MOVE_FORWARD),
                FunctionStatement.Action(2, ActionType.MOVE_FORWARD)
            )
        )
        val main = listOf(
            FunctionStatement.CallFunction(3, "moveTwo"),
            FunctionStatement.Action(4, ActionType.TURN_RIGHT),
            FunctionStatement.CallFunction(5, "moveTwo")
        )

        val outcome = FunctionsExecutionEngine.execute(level1.maze, listOf(fn), main, level1)
        assertTrue(outcome is FunctionsRunOutcome.Success)
        assertEquals(level1.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_level2ReusableStaircaseFunction_succeeds() {
        val fn = DefinedFunction(
            name = "climbStep",
            body = listOf(
                FunctionStatement.Action(1, ActionType.MOVE_FORWARD),
                FunctionStatement.Action(2, ActionType.TURN_LEFT),
                FunctionStatement.Action(3, ActionType.MOVE_FORWARD),
                FunctionStatement.Action(4, ActionType.TURN_RIGHT)
            )
        )
        val main = listOf(
            FunctionStatement.CallFunction(5, "climbStep"),
            FunctionStatement.CallFunction(6, "climbStep"),
            FunctionStatement.CallFunction(7, "climbStep")
        )

        val outcome = FunctionsExecutionEngine.execute(level2.maze, listOf(fn), main, level2)
        assertTrue(outcome is FunctionsRunOutcome.Success)
        assertEquals(level2.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_level3ParameterizedFunction_succeeds() {
        val fn = DefinedFunction(
            name = "moveSteps",
            parameterName = "steps",
            body = listOf(
                FunctionStatement.Action(1, ActionType.MOVE_FORWARD, usesParameter = true)
            )
        )
        val main = listOf(
            FunctionStatement.CallFunction(2, "moveSteps", argument = 2),
            FunctionStatement.Action(3, ActionType.TURN_RIGHT),
            FunctionStatement.CallFunction(4, "moveSteps", argument = 3),
            FunctionStatement.Action(5, ActionType.TURN_RIGHT),
            FunctionStatement.CallFunction(6, "moveSteps", argument = 1)
        )

        val outcome = FunctionsExecutionEngine.execute(level3.maze, listOf(fn), main, level3)
        assertTrue(outcome is FunctionsRunOutcome.Success)
        assertEquals(level3.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_level3WithoutDistinctArguments_returnsEducationalPrompt() {
        val fn = DefinedFunction(
            name = "moveSteps",
            parameterName = "steps",
            body = listOf(
                FunctionStatement.Action(1, ActionType.MOVE_FORWARD, usesParameter = true)
            )
        )
        val main = listOf(
            FunctionStatement.CallFunction(2, "moveSteps", argument = 1),
            FunctionStatement.CallFunction(3, "moveSteps", argument = 1),
            FunctionStatement.Action(4, ActionType.TURN_RIGHT),
            FunctionStatement.CallFunction(5, "moveSteps", argument = 1),
            FunctionStatement.CallFunction(6, "moveSteps", argument = 1),
            FunctionStatement.CallFunction(7, "moveSteps", argument = 1),
            FunctionStatement.Action(8, ActionType.TURN_RIGHT),
            FunctionStatement.CallFunction(9, "moveSteps", argument = 1)
        )

        val outcome = FunctionsExecutionEngine.execute(level3.maze, listOf(fn), main, level3)
        assertTrue(outcome is FunctionsRunOutcome.ReachedGoalWithoutFunction)
    }

    @Test
    fun execute_level4ReturnValueWithIfElse_succeeds() {
        val fn = DefinedFunction(
            name = "checkAhead",
            body = listOf(FunctionStatement.ReturnPathAhead(1))
        )
        val main = listOf(
            FunctionStatement.CallFunction(2, "checkAhead"),
            FunctionStatement.IfReturnedTrue(
                id = 3,
                ifBody = listOf(
                    FunctionStatement.Action(4, ActionType.MOVE_FORWARD),
                    FunctionStatement.Action(5, ActionType.MOVE_FORWARD)
                )
            ),
            FunctionStatement.CallFunction(6, "checkAhead"),
            FunctionStatement.IfReturnedTrue(
                id = 7,
                ifBody = listOf(FunctionStatement.Action(8, ActionType.MOVE_FORWARD)),
                hasElse = true,
                elseBody = listOf(FunctionStatement.Action(9, ActionType.TURN_LEFT))
            ),
            FunctionStatement.CallFunction(10, "checkAhead"),
            FunctionStatement.IfReturnedTrue(
                id = 11,
                ifBody = listOf(
                    FunctionStatement.Action(12, ActionType.MOVE_FORWARD),
                    FunctionStatement.Action(13, ActionType.MOVE_FORWARD)
                )
            )
        )

        val outcome = FunctionsExecutionEngine.execute(level4.maze, listOf(fn), main, level4)
        assertTrue(outcome is FunctionsRunOutcome.Success)
        assertEquals(level4.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_level5NestedFunctionCalls_succeeds() {
        val goTwo = DefinedFunction(
            name = "goTwo",
            body = listOf(
                FunctionStatement.Action(1, ActionType.MOVE_FORWARD),
                FunctionStatement.Action(2, ActionType.MOVE_FORWARD)
            )
        )
        val turnAndGo = DefinedFunction(
            name = "turnAndGo",
            body = listOf(
                FunctionStatement.Action(3, ActionType.TURN_RIGHT),
                FunctionStatement.CallFunction(4, "goTwo")
            )
        )
        val main = listOf(
            FunctionStatement.CallFunction(5, "goTwo"),
            FunctionStatement.CallFunction(6, "turnAndGo"),
            FunctionStatement.CallFunction(7, "turnAndGo")
        )

        val outcome = FunctionsExecutionEngine.execute(
            maze = level5.maze,
            definedFunctions = listOf(goTwo, turnAndGo),
            mainProgram = main,
            config = level5
        )
        assertTrue(outcome is FunctionsRunOutcome.Success)
        assertEquals(level5.maze.goalPos, outcome.steps.last().pos)
    }

    @Test
    fun execute_infiniteRecursiveFunctions_returnsValidationError() {
        val fnA = DefinedFunction("a", body = listOf(FunctionStatement.CallFunction(1, "b")))
        val fnB = DefinedFunction("b", body = listOf(FunctionStatement.CallFunction(2, "a")))
        val main = listOf(FunctionStatement.CallFunction(3, "a"))

        val outcome = FunctionsExecutionEngine.execute(level5.maze, listOf(fnA, fnB), main, level5)
        assertTrue(outcome is FunctionsRunOutcome.ValidationError)
    }

    @Test
    fun execute_reachingGoalWithoutFunction_returnsEducationalPrompt() {
        val main = listOf(
            FunctionStatement.Action(1, ActionType.MOVE_FORWARD),
            FunctionStatement.Action(2, ActionType.MOVE_FORWARD),
            FunctionStatement.Action(3, ActionType.TURN_RIGHT),
            FunctionStatement.Action(4, ActionType.MOVE_FORWARD),
            FunctionStatement.Action(5, ActionType.MOVE_FORWARD)
        )

        val outcome = FunctionsExecutionEngine.execute(level1.maze, emptyList(), main, level1)
        assertTrue(outcome is FunctionsRunOutcome.ReachedGoalWithoutFunction)
    }

    @Test
    fun execute_walkingIntoWall_crashes() {
        val fn = DefinedFunction(
            name = "moveTwo",
            body = listOf(
                FunctionStatement.Action(1, ActionType.MOVE_FORWARD),
                FunctionStatement.Action(2, ActionType.MOVE_FORWARD)
            )
        )
        val main = listOf(
            FunctionStatement.CallFunction(3, "moveTwo"),
            FunctionStatement.CallFunction(4, "moveTwo")
        )

        val outcome = FunctionsExecutionEngine.execute(level1.maze, listOf(fn), main, level1)
        assertTrue(outcome is FunctionsRunOutcome.Crashed)
        assertTrue(outcome.steps.last().isCrash)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FunctionsGameViewModelTest {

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
    fun viewModel_progressesFromLevel1ToLevel5() = runTest {
        val fakeStore = FakeFunctionsProgressStore()
        val vm = FunctionsGameViewModel(progressStore = fakeStore, stepDelayMs = 0L)
        assertEquals(1, vm.uiState.value.levelConfig.levelNumber)
        assertFalse(vm.uiState.value.isLevelUnlocked(2))

        // Solve Level 1
        val tb1 = vm.uiState.value.levelConfig.toolboxBlocks.associateBy { it.id }
        vm.onToolboxBlockClick(tb1.getValue("fn_define"))
        vm.onToolboxBlockClick(tb1.getValue("act_forward"))
        vm.onToolboxBlockClick(tb1.getValue("act_forward"))
        vm.onToolboxBlockClick(tb1.getValue("fn_call"))
        vm.onToolboxBlockClick(tb1.getValue("act_right"))
        vm.onToolboxBlockClick(tb1.getValue("fn_call"))

        vm.runProgram()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.feedback?.isSuccess == true)
        assertTrue(vm.uiState.value.isLevelUnlocked(2))

        // Advance to Level 2
        vm.onNextLevelClick()
        assertEquals(2, vm.uiState.value.levelConfig.levelNumber)

        // Test Level 3 parameters via toolbox
        fakeStore.markLevelCompleted(2)
        val vm3 = FunctionsGameViewModel(progressStore = fakeStore, stepDelayMs = 0L, initialLevelNumber = 3)
        val tb3 = vm3.uiState.value.levelConfig.toolboxBlocks.associateBy { it.id }
        vm3.onToolboxBlockClick(tb3.getValue("fn_define"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_param"))
        vm3.onToolboxBlockClick(tb3.getValue("act_forward"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_call"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_input_2"))
        vm3.onToolboxBlockClick(tb3.getValue("act_right"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_call"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_input_3"))
        vm3.onToolboxBlockClick(tb3.getValue("act_right"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_call"))
        vm3.onToolboxBlockClick(tb3.getValue("fn_input_1"))

        vm3.runProgram()
        advanceUntilIdle()
        assertTrue(vm3.uiState.value.feedback?.isSuccess == true)

        // Test Level 5 nested function calls via toolbox
        fakeStore.markLevelCompleted(3)
        fakeStore.markLevelCompleted(4)
        val vm5 = FunctionsGameViewModel(progressStore = fakeStore, stepDelayMs = 0L, initialLevelNumber = 5)
        val tb5 = vm5.uiState.value.levelConfig.toolboxBlocks.associateBy { it.id }

        // Define goTwo()
        vm5.onToolboxBlockClick(tb5.getValue("fn_define"))
        vm5.onToolboxBlockClick(tb5.getValue("act_forward"))
        vm5.onToolboxBlockClick(tb5.getValue("act_forward"))

        // Define turnAndGo() with Turn Right + Nested Call goTwo()
        vm5.onToolboxBlockClick(tb5.getValue("fn_define"))
        vm5.onToolboxBlockClick(tb5.getValue("act_right"))
        vm5.onToolboxBlockClick(tb5.getValue("fn_nested_call"))

        // Main Program: Call goTwo(), Call turnAndGo(), Call turnAndGo()
        vm5.onToolboxBlockClick(tb5.getValue("fn_call")) // goTwo
        vm5.onToolboxBlockClick(tb5.getValue("fn_call")) // goTwo -> cycle to turnAndGo
        val secondCallId = vm5.uiState.value.mainProgram[1].id
        vm5.cycleCallTarget(secondCallId)
        vm5.onToolboxBlockClick(tb5.getValue("fn_call"))
        val thirdCallId = vm5.uiState.value.mainProgram[2].id
        vm5.cycleCallTarget(thirdCallId)

        vm5.runProgram()
        advanceUntilIdle()
        val after5 = vm5.uiState.value
        assertNotNull(after5.feedback)
        assertTrue(after5.feedback!!.isSuccess)
        assertTrue(fakeStore.isLevelCompleted(5))
    }

    private class FakeFunctionsProgressStore : FunctionsProgressStore {
        private val completed = mutableSetOf<Int>()
        override fun isLevelCompleted(levelNumber: Int): Boolean = levelNumber in completed
        override fun markLevelCompleted(levelNumber: Int) {
            completed += levelNumber
        }
    }
}
