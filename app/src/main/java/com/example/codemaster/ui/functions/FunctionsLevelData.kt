package com.example.codemaster.ui.functions

import com.example.codemaster.ui.conditionals.ActionType
import com.example.codemaster.ui.conditionals.CellType
import com.example.codemaster.ui.conditionals.Direction
import com.example.codemaster.ui.conditionals.GridPos
import com.example.codemaster.ui.conditionals.MazeExecutionStep
import com.example.codemaster.ui.conditionals.MazeGrid

/**
 * Category for blocks in the Functions toolbox.
 */
enum class FunctionBlockCategory {
    DEFINE_FUNCTION,
    CALL_FUNCTION,
    NESTED_CALL,
    PARAMETER,
    INPUT_VALUE,
    RETURN_STATEMENT,
    IF_RETURN_CHECK,
    ELSE_BRANCH,
    ACTION
}

/**
 * Toolbox block item shown in a Functions level.
 */
data class FunctionToolboxItem(
    val id: String,
    val label: String,
    val category: FunctionBlockCategory,
    val actionType: ActionType? = null,
    val inputValue: Int? = null
)

/**
 * Statement inside a defined function body or inside the main program.
 */
sealed interface FunctionStatement {
    val id: Int

    data class Action(
        override val id: Int,
        val action: ActionType,
        val usesParameter: Boolean = false
    ) : FunctionStatement

    data class CallFunction(
        override val id: Int,
        val functionName: String,
        val argument: Int? = null
    ) : FunctionStatement

    data class ReturnPathAhead(
        override val id: Int
    ) : FunctionStatement

    data class IfReturnedTrue(
        override val id: Int,
        val ifBody: List<Action> = emptyList(),
        val hasElse: Boolean = false,
        val elseBody: List<Action> = emptyList()
    ) : FunctionStatement
}

/**
 * User-defined reusable function block.
 */
data class DefinedFunction(
    val name: String,
    val parameterName: String? = null,
    val body: List<FunctionStatement> = emptyList()
)

/**
 * Overview metadata for the 5 progressive Functions levels.
 */
data class FunctionLevelOverview(
    val levelNumber: Int,
    val title: String,
    val difficulty: String,
    val isImplemented: Boolean = true
)

/**
 * Complete puzzle configuration for a Functions level.
 */
data class FunctionsLevelConfig(
    val levelNumber: Int,
    val totalLevels: Int,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val conceptExplanation: String,
    val defaultFunctionNames: List<String>,
    val instructions: List<String>,
    val hintText: String,
    val maze: MazeGrid,
    val toolboxBlocks: List<FunctionToolboxItem>,
    val maxDefinedFunctions: Int = 1,
    val minFunctionCalls: Int = 1,
    val requiresParameter: Boolean = false,
    val requiresDistinctArguments: Boolean = false,
    val requiresReturnValue: Boolean = false,
    val requiresNestedCall: Boolean = false
)

/**
 * Result of executing a Functions workspace program against a maze.
 */
sealed interface FunctionsRunOutcome {
    val steps: List<MazeExecutionStep>

    data class ValidationError(
        val message: String
    ) : FunctionsRunOutcome {
        override val steps: List<MazeExecutionStep> = emptyList()
    }

    data class Success(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : FunctionsRunOutcome

    data class ReachedGoalWithoutFunction(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : FunctionsRunOutcome

    data class Crashed(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : FunctionsRunOutcome

    data class DidNotReachGoal(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : FunctionsRunOutcome
}

/**
 * Provides puzzle configurations for all five progressive Functions levels.
 */
object FunctionsLevelData {

    const val TOTAL_LEVELS = 5

    fun allLevelOverviews(): List<FunctionLevelOverview> = listOf(
        FunctionLevelOverview(1, "Introduction to Functions", "Easy"),
        FunctionLevelOverview(2, "Reusable Functions", "Easy to Medium"),
        FunctionLevelOverview(3, "Functions with Parameters", "Medium"),
        FunctionLevelOverview(4, "Return Values", "Medium to Hard"),
        FunctionLevelOverview(5, "Nested Function Calls", "Hard")
    )

    fun levelForNumber(levelNumber: Int): FunctionsLevelConfig? = when (levelNumber) {
        1 -> level1Config()
        2 -> level2Config()
        3 -> level3Config()
        4 -> level4Config()
        5 -> level5Config()
        else -> null
    }

    private fun actionBlocks(): List<FunctionToolboxItem> = listOf(
        FunctionToolboxItem(
            id = "act_forward",
            label = ActionType.MOVE_FORWARD.label,
            category = FunctionBlockCategory.ACTION,
            actionType = ActionType.MOVE_FORWARD
        ),
        FunctionToolboxItem(
            id = "act_left",
            label = ActionType.TURN_LEFT.label,
            category = FunctionBlockCategory.ACTION,
            actionType = ActionType.TURN_LEFT
        ),
        FunctionToolboxItem(
            id = "act_right",
            label = ActionType.TURN_RIGHT.label,
            category = FunctionBlockCategory.ACTION,
            actionType = ActionType.TURN_RIGHT
        )
    )

    private val defineFnBlock = FunctionToolboxItem(
        id = "fn_define",
        label = "Define Function",
        category = FunctionBlockCategory.DEFINE_FUNCTION
    )

    private val callFnBlock = FunctionToolboxItem(
        id = "fn_call",
        label = "Call Function",
        category = FunctionBlockCategory.CALL_FUNCTION
    )

    fun level1Config(): FunctionsLevelConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.GOAL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return FunctionsLevelConfig(
            levelNumber = 1,
            totalLevels = TOTAL_LEVELS,
            title = "Introduction to Functions",
            subtitle = "Define a reusable function and call it to guide the robot.",
            difficulty = "Easy",
            conceptExplanation = "A function groups instructions under one name so you can define it once and call it anytime.",
            defaultFunctionNames = listOf("moveTwo"),
            instructions = listOf(
                "Tap Define Function to create your function container.",
                "Add movement blocks inside your function (for example, two Move Forward blocks).",
                "Tap Main Program, then tap Call Function (and Turn Right where needed) to run your function.",
                "Press Run Code to watch your function execute step by step!"
            ),
            hintText = "Tap Define Function and add two Move Forward blocks inside moveTwo(). Then in Main Program, add Call Function, Turn Right, and Call Function to walk all the way to the flag!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 1, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 3, col = 3)
            ),
            toolboxBlocks = listOf(defineFnBlock, callFnBlock) + actionBlocks(),
            minFunctionCalls = 1
        )
    }

    fun level2Config(): FunctionsLevelConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.GOAL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.PATH, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return FunctionsLevelConfig(
            levelNumber = 2,
            totalLevels = TOTAL_LEVELS,
            title = "Reusable Functions",
            subtitle = "Write one staircase pattern and call it multiple times.",
            difficulty = "Easy-Med",
            conceptExplanation = "One function can be called many times to repeat a pattern without rewriting code.",
            defaultFunctionNames = listOf("climbStep"),
            instructions = listOf(
                "Tap Define Function to create climbStep().",
                "Put one staircase pattern inside climbStep(): Move Forward, Turn Left, Move Forward, Turn Right.",
                "In Main Program, tap Call Function multiple times to climb all the way to the flag!"
            ),
            hintText = "Define climbStep() = { Move Forward, Turn Left, Move Forward, Turn Right }. Then in Main Program, call climbStep() three times!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 4, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 4)
            ),
            toolboxBlocks = listOf(defineFnBlock, callFnBlock) + actionBlocks(),
            minFunctionCalls = 2
        )
    }

    fun level3Config(): FunctionsLevelConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.GOAL, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return FunctionsLevelConfig(
            levelNumber = 3,
            totalLevels = TOTAL_LEVELS,
            title = "Functions with Parameters",
            subtitle = "Pass a step count into your function to control distance.",
            difficulty = "Medium",
            conceptExplanation = "Parameters let you pass input values into a function so it behaves differently each call.",
            defaultFunctionNames = listOf("moveSteps"),
            instructions = listOf(
                "Tap Define Function, then tap Parameter (steps) and Move Forward inside the function.",
                "Tap Call Function in Main Program to call moveSteps(steps).",
                "Tap Number/Input chips (1, 2, 3) to set how many steps each Call Function moves, and Turn Right at corners."
            ),
            hintText = "Define moveSteps(steps) = { Move Forward (steps) }. Then in Main Program: Call moveSteps(2), Turn Right, Call moveSteps(3), Turn Right, Call moveSteps(1)!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 1, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 4, col = 2)
            ),
            toolboxBlocks = listOf(
                defineFnBlock,
                FunctionToolboxItem(
                    id = "fn_param",
                    label = "Parameter (steps)",
                    category = FunctionBlockCategory.PARAMETER
                ),
                callFnBlock,
                FunctionToolboxItem(
                    id = "fn_input_1",
                    label = "Input: 1",
                    category = FunctionBlockCategory.INPUT_VALUE,
                    inputValue = 1
                ),
                FunctionToolboxItem(
                    id = "fn_input_2",
                    label = "Input: 2",
                    category = FunctionBlockCategory.INPUT_VALUE,
                    inputValue = 2
                ),
                FunctionToolboxItem(
                    id = "fn_input_3",
                    label = "Input: 3",
                    category = FunctionBlockCategory.INPUT_VALUE,
                    inputValue = 3
                )
            ) + actionBlocks(),
            minFunctionCalls = 2,
            requiresParameter = true,
            requiresDistinctArguments = true
        )
    }

    fun level4Config(): FunctionsLevelConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.GOAL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return FunctionsLevelConfig(
            levelNumber = 4,
            totalLevels = TOTAL_LEVELS,
            title = "Return Values",
            subtitle = "Return true or false from a function and decide with IF/ELSE.",
            difficulty = "Med-Hard",
            conceptExplanation = "A function can return a result value that your program checks before choosing an action.",
            defaultFunctionNames = listOf("checkAhead"),
            instructions = listOf(
                "Tap Define Function to create checkAhead(), then tap Return (Path Ahead) inside it.",
                "In Main Program, tap Call Function to run checkAhead() and get its returned value.",
                "Tap IF Returned == TRUE (and ELSE) to act based on what checkAhead() returned!"
            ),
            hintText = "Define checkAhead() = { Return Path Ahead Is Clear }. In Main Program: Call checkAhead(), IF (Returned == TRUE) { Move Forward, Move Forward }, Call checkAhead(), IF (Returned == TRUE) { Move Forward } ELSE { Turn Left }, Call checkAhead(), IF (Returned == TRUE) { Move Forward, Move Forward }!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 3, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 3)
            ),
            toolboxBlocks = listOf(
                defineFnBlock,
                FunctionToolboxItem(
                    id = "fn_return",
                    label = "Return (Path Ahead)",
                    category = FunctionBlockCategory.RETURN_STATEMENT
                ),
                callFnBlock,
                FunctionToolboxItem(
                    id = "fn_if_return",
                    label = "IF Returned == TRUE",
                    category = FunctionBlockCategory.IF_RETURN_CHECK
                ),
                FunctionToolboxItem(
                    id = "fn_else",
                    label = "ELSE",
                    category = FunctionBlockCategory.ELSE_BRANCH
                )
            ) + actionBlocks(),
            minFunctionCalls = 2,
            requiresReturnValue = true
        )
    }

    fun level5Config(): FunctionsLevelConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.OBSTACLE, CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.GOAL, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return FunctionsLevelConfig(
            levelNumber = 5,
            totalLevels = TOTAL_LEVELS,
            title = "Nested Function Calls",
            subtitle = "Break the U-turn maze into two functions where one calls the other.",
            difficulty = "Hard",
            conceptExplanation = "Functions can call other functions inside them to organize complex tasks cleanly.",
            defaultFunctionNames = listOf("goTwo", "turnAndGo"),
            instructions = listOf(
                "Tap Define Function once to create goTwo() and put two Move Forward blocks inside it.",
                "Tap Define Function a second time to create turnAndGo(), add Turn Right, then tap Nested Call to call goTwo() inside turnAndGo().",
                "In Main Program, call goTwo() and turnAndGo() to reach the goal flag!"
            ),
            hintText = "Define goTwo() = { Move Forward, Move Forward }. Define turnAndGo() = { Turn Right, Call goTwo() }. In Main Program: Call goTwo(), Call turnAndGo(), Call turnAndGo()!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 1, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 3, col = 1)
            ),
            toolboxBlocks = listOf(
                defineFnBlock,
                callFnBlock,
                FunctionToolboxItem(
                    id = "fn_nested_call",
                    label = "Nested Call",
                    category = FunctionBlockCategory.NESTED_CALL
                )
            ) + actionBlocks(),
            maxDefinedFunctions = 2,
            minFunctionCalls = 2,
            requiresNestedCall = true
        )
    }
}

/**
 * Pure Kotlin execution engine that validates function definitions and executes function calls,
 * parameters, return values, and nested function calls step-by-step on the maze grid.
 */
object FunctionsExecutionEngine {

    private const val MAX_CALL_DEPTH = 8

    fun execute(
        maze: MazeGrid,
        definedFunctions: List<DefinedFunction>,
        mainProgram: List<FunctionStatement>,
        config: FunctionsLevelConfig = FunctionsLevelData.level1Config()
    ): FunctionsRunOutcome {
        if (mainProgram.isEmpty()) {
            return FunctionsRunOutcome.ValidationError(
                "Your Main Program is empty! Add Call Function or movement blocks to run."
            )
        }

        val fnMap = definedFunctions.associateBy { it.name }
        for (fn in definedFunctions) {
            if (fn.body.isEmpty()) {
                return FunctionsRunOutcome.ValidationError(
                    "Your function ${fn.name}() is empty! Add blocks inside it or remove it."
                )
            }
        }

        val validationError = validateStatements(mainProgram, fnMap)
            ?: definedFunctions.firstNotNullOfOrNull { validateStatements(it.body, fnMap) }
        if (validationError != null) {
            return FunctionsRunOutcome.ValidationError(validationError)
        }

        var currentPos = maze.startPos
        var currentDir = maze.startDir
        var lastReturnedValue: Boolean? = null
        var callCount = 0
        var executedParameterizedCall = false
        val distinctArgumentsUsed = mutableSetOf<Int>()
        var executedReturnStatement = false
        var checkedReturnValue = false
        var executedNestedCall = false
        val steps = mutableListOf<MazeExecutionStep>()

        fun runSingleAction(
            action: ActionType,
            blockId: Int,
            prefix: String
        ): FunctionsRunOutcome? {
            when (action) {
                ActionType.MOVE_FORWARD -> {
                    val nextPos = currentPos.step(currentDir)
                    if (!maze.isWalkable(nextPos)) {
                        steps += MazeExecutionStep(
                            pos = currentPos,
                            dir = currentDir,
                            activeBlockId = blockId,
                            statusMessage = "${prefix}Blocked! Wall or obstacle ahead.",
                            isCrash = true
                        )
                        return FunctionsRunOutcome.Crashed(
                            steps = steps,
                            message = "Oops! Your robot bumped into an obstacle.",
                            educationalNote = "Adjust the steps inside your function or Main Program so the robot stays on the path."
                        )
                    }
                    currentPos = nextPos
                    steps += MazeExecutionStep(
                        pos = currentPos,
                        dir = currentDir,
                        activeBlockId = blockId,
                        statusMessage = if (currentPos == maze.goalPos) {
                            "Reached the destination flag!"
                        } else {
                            "${prefix}Moved forward"
                        }
                    )
                }

                ActionType.TURN_LEFT -> {
                    currentDir = currentDir.turnLeft()
                    steps += MazeExecutionStep(
                        pos = currentPos,
                        dir = currentDir,
                        activeBlockId = blockId,
                        statusMessage = "${prefix}Turned left (facing ${currentDir.label})"
                    )
                }

                ActionType.TURN_RIGHT -> {
                    currentDir = currentDir.turnRight()
                    steps += MazeExecutionStep(
                        pos = currentPos,
                        dir = currentDir,
                        activeBlockId = blockId,
                        statusMessage = "${prefix}Turned right (facing ${currentDir.label})"
                    )
                }
            }
            return null
        }

        fun runStatementList(
            statements: List<FunctionStatement>,
            activeArg: Int?,
            depth: Int,
            prefix: String
        ): FunctionsRunOutcome? {
            for (stmt in statements) {
                when (stmt) {
                    is FunctionStatement.Action -> {
                        val repeatCount = if (stmt.usesParameter) (activeArg ?: 1) else 1
                        if (stmt.usesParameter && activeArg != null) {
                            executedParameterizedCall = true
                        }
                        repeat(repeatCount) {
                            val crash = runSingleAction(stmt.action, stmt.id, prefix)
                            if (crash != null) return crash
                            if (currentPos == maze.goalPos) return null
                        }
                    }

                    is FunctionStatement.ReturnPathAhead -> {
                        val isClear = maze.isWalkable(currentPos.step(currentDir))
                        lastReturnedValue = isClear
                        executedReturnStatement = true
                        steps += MazeExecutionStep(
                            pos = currentPos,
                            dir = currentDir,
                            activeBlockId = stmt.id,
                            conditionResult = isClear,
                            statusMessage = "${prefix}Returning ${if (isClear) "TRUE" else "FALSE"} (Path Ahead)"
                        )
                        return null
                    }

                    is FunctionStatement.IfReturnedTrue -> {
                        val ret = lastReturnedValue
                            ?: return FunctionsRunOutcome.ValidationError(
                                "Call your returning function first before checking IF Returned == TRUE."
                            )
                        checkedReturnValue = true
                        steps += MazeExecutionStep(
                            pos = currentPos,
                            dir = currentDir,
                            activeBlockId = stmt.id,
                            conditionResult = ret,
                            statusMessage = when {
                                ret -> "Returned == TRUE → Running IF branch"
                                stmt.hasElse -> "Returned == FALSE → Running ELSE branch"
                                else -> "Returned == FALSE → Skipping IF"
                            }
                        )
                        val branch = if (ret) stmt.ifBody else if (stmt.hasElse) stmt.elseBody else emptyList()
                        for (child in branch) {
                            val crash = runSingleAction(child.action, child.id, prefix)
                            if (crash != null) return crash
                            if (currentPos == maze.goalPos) return null
                        }
                    }

                    is FunctionStatement.CallFunction -> {
                        if (depth >= MAX_CALL_DEPTH) {
                            return FunctionsRunOutcome.ValidationError(
                                "Too many nested calls! Check that your functions don't call each other in an endless loop."
                            )
                        }
                        callCount++
                        if (depth > 0) executedNestedCall = true
                        val targetFn = fnMap[stmt.functionName]
                            ?: return FunctionsRunOutcome.ValidationError(
                                "Function ${stmt.functionName}() is not defined."
                            )
                        val argToPass = stmt.argument
                        if (targetFn.parameterName != null && argToPass != null) {
                            distinctArgumentsUsed += argToPass
                        }
                        val argLabel = argToPass?.toString() ?: ""
                        steps += MazeExecutionStep(
                            pos = currentPos,
                            dir = currentDir,
                            activeBlockId = stmt.id,
                            statusMessage = "${prefix}Calling ${targetFn.name}($argLabel)..."
                        )
                        val err = runStatementList(
                            statements = targetFn.body,
                            activeArg = argToPass,
                            depth = depth + 1,
                            prefix = "${targetFn.name}(): "
                        )
                        if (err != null) return err
                    }
                }
                if (currentPos == maze.goalPos) break
            }
            return null
        }

        val outcomeError = runStatementList(mainProgram, activeArg = null, depth = 0, prefix = "")
        if (outcomeError != null) return outcomeError

        if (currentPos != maze.goalPos) {
            return FunctionsRunOutcome.DidNotReachGoal(
                steps = steps,
                message = "Not quite there yet! Try again.",
                educationalNote = "Your robot stopped before reaching the flag. Adjust your function or Main Program steps."
            )
        }

        return when {
            callCount < config.minFunctionCalls -> FunctionsRunOutcome.ReachedGoalWithoutFunction(
                steps = steps,
                message = if (config.minFunctionCalls > 1) "Reuse your function multiple times!" else "Now try using a Function!",
                educationalNote = "You reached the flag, but Level ${config.levelNumber} requires calling a function at least ${config.minFunctionCalls} time(s)."
            )

            config.requiresParameter && !executedParameterizedCall -> FunctionsRunOutcome.ReachedGoalWithoutFunction(
                steps = steps,
                message = "Use the Parameter inside your function!",
                educationalNote = "Tap Parameter (steps) inside your function so Move Forward repeats based on the number argument passed in."
            )

            config.requiresDistinctArguments && distinctArgumentsUsed.size < 2 -> FunctionsRunOutcome.ReachedGoalWithoutFunction(
                steps = steps,
                message = "Pass different inputs to your function!",
                educationalNote = "Try calling moveSteps() with different numbers (like 2, 3, and 1) to see how parameters reuse one function for different distances."
            )

            config.requiresReturnValue && (!executedReturnStatement || !checkedReturnValue) -> FunctionsRunOutcome.ReachedGoalWithoutFunction(
                steps = steps,
                message = "Use Return + IF Returned == TRUE!",
                educationalNote = "Define a function with Return (Path Ahead), call it, and check the returned result using IF Returned == TRUE / ELSE."
            )

            config.requiresNestedCall && !executedNestedCall -> FunctionsRunOutcome.ReachedGoalWithoutFunction(
                steps = steps,
                message = "Call one function inside another!",
                educationalNote = "Level 5 teaches nested function calls: define goTwo() and call it inside turnAndGo() using Nested Call."
            )

            else -> {
                val (msg, note) = successCopy(config.levelNumber, callCount)
                FunctionsRunOutcome.Success(
                    steps = steps,
                    message = msg,
                    educationalNote = note
                )
            }
        }
    }

    private fun validateStatements(
        statements: List<FunctionStatement>,
        fnMap: Map<String, DefinedFunction>
    ): String? {
        for (stmt in statements) {
            when (stmt) {
                is FunctionStatement.CallFunction -> {
                    val fn = fnMap[stmt.functionName]
                        ?: return "You called ${stmt.functionName}(), which hasn't been defined yet!"
                    if (fn.body.isEmpty()) {
                        return "Your function ${fn.name}() is empty! Add blocks inside it."
                    }
                    if (fn.parameterName != null && stmt.argument == null) {
                        return "Call ${fn.name}(...) needs a number input! Tap Input: 1, 2, or 3."
                    }
                }

                is FunctionStatement.IfReturnedTrue -> {
                    if (stmt.ifBody.isEmpty()) {
                        return "An IF Returned == TRUE block has no actions inside."
                    }
                    if (stmt.hasElse && stmt.elseBody.isEmpty()) {
                        return "An ELSE branch has no actions inside."
                    }
                }

                is FunctionStatement.Action,
                is FunctionStatement.ReturnPathAhead -> Unit
            }
        }
        return null
    }

    private fun successCopy(levelNumber: Int, calls: Int): Pair<String, String> = when (levelNumber) {
        1 -> "Awesome! You solved Level 1!" to
            "You defined a function once and called it ($calls ${if (calls == 1) "time" else "times"}) in your program!"
        2 -> "Great job! Reusability mastered!" to
            "You reused one staircase function $calls times to climb straight to the goal!"
        3 -> "Brilliant! Parameters mastered!" to
            "Passing different numbers into moveSteps(steps) controlled how far the robot moved on each call!"
        4 -> "Impressive! Return values mastered!" to
            "Your function returned true/false results that guided your IF/ELSE decisions!"
        else -> "Master of Functions!" to
            "You decomposed the final maze into reusable functions with nested function calls!"
    }
}
