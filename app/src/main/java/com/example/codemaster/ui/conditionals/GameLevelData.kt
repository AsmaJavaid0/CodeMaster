package com.example.codemaster.ui.conditionals

import androidx.compose.ui.graphics.Color

/**
 * Shared CodeMaster palette tokens aligned with the existing app theme and Variables stage.
 */
object ConditionalsColors {
    val PrimaryBlue = Color(0xFF4A90E2)
    val AccentBlue = Color(0xFF5B8DEF)
    val LightBlueBg = Color(0xFFF3F7FF)
    val LightBlueBorder = Color(0xFFDCE8FF)
    val Lavender = Color(0xFF9EA8F8)
    val LavenderBg = Color(0xFFF3EDFE)
    val LavenderBorder = Color(0xFFCCB8F6)
    val ElsePurple = Color(0xFF7B61FF)
    val ElseBg = Color(0xFFEDE8FF)
    val OperatorTeal = Color(0xFF0E9F8B)
    val OperatorBg = Color(0xFFE6FAF7)
    val Green = Color(0xFF55B95F)
    val GreenBg = Color(0xFFEAF8EC)
    val Yellow = Color(0xFFE0A82E)
    val YellowBg = Color(0xFFFFF5D6)
    val Coral = Color(0xFFFF6868)
    val CoralBg = Color(0xFFFFEFEF)
    val NavyText = Color(0xFF1A2744)
    val MutedText = Color(0xFF64748B)
    val WallFill = Color(0xFF283A5E)
    val WallBorder = Color(0xFF1A2744)
    val PathFill = Color(0xFFFFFFFF)
    val PathBorder = Color(0xFFDCE8FF)
}

/**
 * Coordinate on the maze grid (0-indexed row from top, col from left).
 */
data class GridPos(
    val row: Int,
    val col: Int
) {
    fun step(direction: Direction): GridPos = when (direction) {
        Direction.NORTH -> GridPos(row - 1, col)
        Direction.EAST -> GridPos(row, col + 1)
        Direction.SOUTH -> GridPos(row + 1, col)
        Direction.WEST -> GridPos(row, col - 1)
    }
}

/**
 * Cardinal direction the player character is facing.
 */
enum class Direction(val degrees: Float, val label: String) {
    NORTH(0f, "Up"),
    EAST(90f, "Right"),
    SOUTH(180f, "Down"),
    WEST(270f, "Left");

    fun turnLeft(): Direction = when (this) {
        NORTH -> WEST
        WEST -> SOUTH
        SOUTH -> EAST
        EAST -> NORTH
    }

    fun turnRight(): Direction = when (this) {
        NORTH -> EAST
        EAST -> SOUTH
        SOUTH -> WEST
        WEST -> NORTH
    }
}

/**
 * Visual and collision type of a maze cell.
 */
enum class CellType {
    WALL,
    OBSTACLE,
    PATH,
    START,
    GOAL
}

/**
 * Immutable maze grid definition separated from UI rendering.
 */
data class MazeGrid(
    val rows: List<List<CellType>>,
    val startPos: GridPos,
    val startDir: Direction,
    val goalPos: GridPos
) {
    val rowCount: Int get() = rows.size
    val colCount: Int get() = rows.firstOrNull()?.size ?: 0

    fun cellAt(pos: GridPos): CellType {
        if (pos.row !in 0 until rowCount || pos.col !in 0 until colCount) {
            return CellType.WALL
        }
        return rows[pos.row][pos.col]
    }

    fun isWalkable(pos: GridPos): Boolean {
        return when (cellAt(pos)) {
            CellType.PATH, CellType.START, CellType.GOAL -> true
            CellType.WALL, CellType.OBSTACLE -> false
        }
    }
}

/**
 * Directional sensor conditions available across Conditional Logic stages.
 */
enum class ConditionType(val label: String, val shortLabel: String) {
    PATH_AHEAD_CLEAR("Path Ahead Is Clear", "Ahead Clear"),
    PATH_LEFT_CLEAR("Path Left Is Clear", "Left Clear"),
    PATH_RIGHT_CLEAR("Path Right Is Clear", "Right Clear")
}

/**
 * Binary logical operators for combining conditions in Stage 5.
 */
enum class LogicalOperator(val label: String) {
    AND("AND"),
    OR("OR")
}

/**
 * Boolean condition expression attached to an IF block.
 */
sealed interface ConditionExpr {
    data class Single(
        val condition: ConditionType,
        val isNegated: Boolean = false
    ) : ConditionExpr

    data class Combined(
        val left: Single,
        val operator: LogicalOperator,
        val right: Single? = null
    ) : ConditionExpr

    fun isComplete(): Boolean = when (this) {
        is Single -> true
        is Combined -> right != null
    }

    fun displayText(): String = when (this) {
        is Single -> if (isNegated) "NOT ${condition.shortLabel}" else condition.label
        is Combined -> {
            val leftText = if (left.isNegated) "NOT ${left.condition.shortLabel}" else left.condition.shortLabel
            val rightText = right?.let {
                if (it.isNegated) "NOT ${it.condition.shortLabel}" else it.condition.shortLabel
            } ?: "..."
            "$leftText ${operator.label} $rightText"
        }
    }

    fun usedConditions(): Set<ConditionType> = when (this) {
        is Single -> setOf(condition)
        is Combined -> buildSet {
            add(left.condition)
            right?.let { add(it.condition) }
        }
    }

    fun usesLogicalOperator(): Boolean = when (this) {
        is Single -> isNegated
        is Combined -> true
    }
}

/**
 * Robot movement actions available in the toolbox.
 */
enum class ActionType(val label: String) {
    MOVE_FORWARD("Move Forward"),
    TURN_LEFT("Turn Left"),
    TURN_RIGHT("Turn Right")
}

/**
 * Visual category for toolbox blocks so conditions, operators, and actions are clearly distinguished.
 */
enum class BlockCategory {
    CONDITIONAL_CONTAINER,
    ELSE_BRANCH,
    LOGICAL_OPERATOR,
    LOGICAL_NOT,
    CONDITION_CHECK,
    ACTION
}

/**
 * Descriptor for a block shown in the Code Toolbox.
 */
data class ToolboxBlockItem(
    val id: String,
    val label: String,
    val category: BlockCategory,
    val actionType: ActionType? = null,
    val conditionType: ConditionType? = null,
    val logicalOperator: LogicalOperator? = null,
    val isIfContainer: Boolean = false
)

/**
 * Statement arranged in the programming workspace (supports recursive nesting in Stages 4–5).
 */
sealed interface WorkspaceStatement {
    val id: Int

    data class ActionStatement(
        override val id: Int,
        val action: ActionType
    ) : WorkspaceStatement

    data class IfStatement(
        override val id: Int,
        val conditionExpr: ConditionExpr? = null,
        val pendingNot: Boolean = false,
        val body: List<WorkspaceStatement> = emptyList(),
        val hasElse: Boolean = false,
        val elseBody: List<WorkspaceStatement> = emptyList()
    ) : WorkspaceStatement
}

/**
 * Metadata and puzzle configuration for a Conditional Logic stage.
 */
data class ConditionalStageConfig(
    val stageNumber: Int,
    val totalStages: Int,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val conceptExplanation: String,
    val instructions: List<String>,
    val hintText: String,
    val maze: MazeGrid,
    val toolboxBlocks: List<ToolboxBlockItem>,
    val allowNestedIf: Boolean = false,
    val requiresBothIfAndElseOutcomes: Boolean = false,
    val minDistinctConditions: Int = 1,
    val requiresNestedIf: Boolean = false,
    val requiresLogicalOperator: Boolean = false
)

/**
 * Summary metadata for the Conditional stage selector (Stages 1–5).
 */
data class ConditionalStageOverview(
    val stageNumber: Int,
    val title: String,
    val difficulty: String,
    val isImplemented: Boolean = true
)

/**
 * Provides puzzle configurations for all five Conditional Logic stages.
 */
object GameLevelData {

    const val TOTAL_STAGES = 5

    fun allStageOverviews(): List<ConditionalStageOverview> = listOf(
        ConditionalStageOverview(1, "Basic IF Condition", "Easy"),
        ConditionalStageOverview(2, "IF-ELSE Condition", "Easy to Medium"),
        ConditionalStageOverview(3, "Multiple IF Conditions", "Medium"),
        ConditionalStageOverview(4, "Nested IF Conditions", "Medium to Hard"),
        ConditionalStageOverview(5, "Combined Logical Conditions", "Hard")
    )

    fun stageForNumber(stageNumber: Int): ConditionalStageConfig? = when (stageNumber) {
        1 -> stage1Config()
        2 -> stage2Config()
        3 -> stage3Config()
        4 -> stage4Config()
        5 -> stage5Config()
        else -> null
    }

    private fun actionToolboxBlocks(): List<ToolboxBlockItem> = listOf(
        ToolboxBlockItem(
            id = "act_forward",
            label = ActionType.MOVE_FORWARD.label,
            category = BlockCategory.ACTION,
            actionType = ActionType.MOVE_FORWARD
        ),
        ToolboxBlockItem(
            id = "act_left",
            label = ActionType.TURN_LEFT.label,
            category = BlockCategory.ACTION,
            actionType = ActionType.TURN_LEFT
        ),
        ToolboxBlockItem(
            id = "act_right",
            label = ActionType.TURN_RIGHT.label,
            category = BlockCategory.ACTION,
            actionType = ActionType.TURN_RIGHT
        )
    )

    private val ifBlock = ToolboxBlockItem(
        id = "if_block",
        label = "IF",
        category = BlockCategory.CONDITIONAL_CONTAINER,
        isIfContainer = true
    )

    private val elseBlock = ToolboxBlockItem(
        id = "else_block",
        label = "ELSE",
        category = BlockCategory.ELSE_BRANCH
    )

    private val condAhead = ToolboxBlockItem(
        id = "cond_ahead",
        label = ConditionType.PATH_AHEAD_CLEAR.label,
        category = BlockCategory.CONDITION_CHECK,
        conditionType = ConditionType.PATH_AHEAD_CLEAR
    )

    private val condLeft = ToolboxBlockItem(
        id = "cond_left",
        label = ConditionType.PATH_LEFT_CLEAR.label,
        category = BlockCategory.CONDITION_CHECK,
        conditionType = ConditionType.PATH_LEFT_CLEAR
    )

    private val condRight = ToolboxBlockItem(
        id = "cond_right",
        label = ConditionType.PATH_RIGHT_CLEAR.label,
        category = BlockCategory.CONDITION_CHECK,
        conditionType = ConditionType.PATH_RIGHT_CLEAR
    )

    fun stage1Config(): ConditionalStageConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.GOAL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return ConditionalStageConfig(
            stageNumber = 1,
            totalStages = TOTAL_STAGES,
            title = "Basic IF Condition",
            subtitle = "Guide your robot around the barrier to the goal flag.",
            difficulty = "Easy",
            conceptExplanation = "An IF statement executes an instruction when a condition is true.",
            instructions = listOf(
                "Tap IF in the toolbox to add a conditional block to your workspace.",
                "Tap Path Ahead Is Clear to place the condition inside your IF block.",
                "Select inside the IF block (or Main Program) and tap Move Forward, Turn Left, or Turn Right.",
                "Use at least one IF block to check the path before reaching the green flag, then press Run Code."
            ),
            hintText = "Check IF (Path Ahead Is Clear) { Move Forward } to step right. Next, Turn Left toward the open path, then use IF (Path Ahead Is Clear) with two Move Forward blocks to reach the flag!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 3, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 2)
            ),
            toolboxBlocks = listOf(ifBlock, condAhead) + actionToolboxBlocks()
        )
    }

    fun stage2Config(): ConditionalStageConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.GOAL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.OBSTACLE, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return ConditionalStageConfig(
            stageNumber = 2,
            totalStages = TOTAL_STAGES,
            title = "IF-ELSE Condition",
            subtitle = "Use IF when clear and ELSE when blocked at the fork.",
            difficulty = "Easy-Med",
            conceptExplanation = "IF checks a condition. ELSE provides an alternative action when that condition is false.",
            instructions = listOf(
                "Tap IF, then Path Ahead Is Clear, and add an action inside the IF branch.",
                "Tap ELSE in the toolbox to attach an alternative branch to your IF block.",
                "Add an action (such as Turn Left) inside ELSE for when the path ahead is blocked.",
                "Make sure both IF (true) and ELSE (false) run as you guide the robot to the green flag."
            ),
            hintText = "Repeat the IF (Path Ahead Is Clear) { Move Forward } ELSE { Turn Left } pattern! Block 1 steps right, Block 2 sees the obstacle and runs ELSE (Turn Left), and Blocks 3 & 4 walk straight to the flag.",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 3, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 2)
            ),
            toolboxBlocks = listOf(ifBlock, elseBlock, condAhead) + actionToolboxBlocks(),
            requiresBothIfAndElseOutcomes = true
        )
    }

    fun stage3Config(): ConditionalStageConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.GOAL, CellType.WALL),
            listOf(CellType.WALL, CellType.PATH, CellType.OBSTACLE, CellType.OBSTACLE, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.OBSTACLE, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return ConditionalStageConfig(
            stageNumber = 3,
            totalStages = TOTAL_STAGES,
            title = "Multiple IF Conditions",
            subtitle = "Check ahead, left, and right to navigate every turn.",
            difficulty = "Medium",
            conceptExplanation = "A program can check multiple conditions and make different decisions.",
            instructions = listOf(
                "Use multiple independent IF blocks in sequence to test different directions.",
                "Try Path Ahead Is Clear, Path Left Is Clear, and Path Right Is Clear.",
                "Check at least two different directions before reaching the flag."
            ),
            hintText = "Step 1: IF (Path Ahead Is Clear) { Move Forward }. Step 2: IF (Path Left Is Clear) { Turn Left, Move Forward }. Step 3: IF (Path Left Is Clear) { Turn Left, Move Forward }. Step 4: IF (Path Right Is Clear) { Turn Right, Move Forward, Move Forward }. Step 5: IF (Path Right Is Clear) { Turn Right, Move Forward x3 }!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 4, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 4)
            ),
            toolboxBlocks = listOf(ifBlock, condAhead, condLeft, condRight) + actionToolboxBlocks(),
            minDistinctConditions = 2
        )
    }

    fun stage4Config(): ConditionalStageConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.OBSTACLE, CellType.GOAL, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.PATH, CellType.OBSTACLE, CellType.PATH, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.OBSTACLE, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return ConditionalStageConfig(
            stageNumber = 4,
            totalStages = TOTAL_STAGES,
            title = "Nested IF Conditions",
            subtitle = "Place an IF inside another IF or ELSE to make detailed turns.",
            difficulty = "Med-Hard",
            conceptExplanation = "A nested IF is a condition placed inside another condition. It helps a program make more detailed decisions.",
            instructions = listOf(
                "Select inside an IF or ELSE branch, then tap IF in the toolbox to nest a condition inside it.",
                "Watch the indented inner container—its condition runs only when the outer branch runs.",
                "Use at least one nested IF on your path to the green flag."
            ),
            hintText = "Start with IF (Path Ahead Is Clear) { Move Forward; nested IF (Path Left Is Clear) { Turn Left; Move Forward } }. At the obstacle above, use IF (Path Ahead Is Clear) { Move Forward } ELSE { nested IF (Path Right Is Clear) { Turn Right; Move Forward } }, then turn Left up to row 1 and Left to the flag!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 4, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 2)
            ),
            toolboxBlocks = listOf(ifBlock, elseBlock, condAhead, condLeft, condRight) + actionToolboxBlocks(),
            allowNestedIf = true,
            requiresNestedIf = true
        )
    }

    fun stage5Config(): ConditionalStageConfig {
        val gridRows = listOf(
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL),
            listOf(CellType.WALL, CellType.GOAL, CellType.PATH, CellType.PATH, CellType.OBSTACLE, CellType.WALL),
            listOf(CellType.WALL, CellType.OBSTACLE, CellType.OBSTACLE, CellType.PATH, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.OBSTACLE, CellType.PATH, CellType.OBSTACLE, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.START, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL),
            listOf(CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL)
        )

        return ConditionalStageConfig(
            stageNumber = 5,
            totalStages = TOTAL_STAGES,
            title = "Combined Logical Conditions",
            subtitle = "Combine AND, OR, and NOT with IF-ELSE to master the final maze.",
            difficulty = "Hard",
            conceptExplanation = "Logical operators allow a program to combine or modify conditions to make more advanced decisions.",
            instructions = listOf(
                "Tap NOT before a condition chip to negate it (true becomes false, false becomes true).",
                "After placing a condition inside IF, tap AND or OR, then tap a second condition.",
                "Use logical operators (AND, OR, or NOT) with IF-ELSE to navigate around traps to the flag."
            ),
            hintText = "Walk East past the decoy: IF (Path Ahead Is Clear AND NOT Path Left Is Clear) { Move Forward }, then IF (Path Ahead Is Clear AND Path Left Is Clear) { Move Forward, Move Forward }. At the wall, use IF (Path Ahead Is Clear) { Move Forward } ELSE { Turn Left }, move up 2, then use NOT Path Ahead Is Clear AND Path Left/Right Is Clear to turn West, North, and West to the flag!",
            maze = MazeGrid(
                rows = gridRows,
                startPos = GridPos(row = 4, col = 1),
                startDir = Direction.EAST,
                goalPos = GridPos(row = 1, col = 1)
            ),
            toolboxBlocks = listOf(
                ifBlock,
                elseBlock,
                ToolboxBlockItem(
                    id = "op_and",
                    label = LogicalOperator.AND.label,
                    category = BlockCategory.LOGICAL_OPERATOR,
                    logicalOperator = LogicalOperator.AND
                ),
                ToolboxBlockItem(
                    id = "op_or",
                    label = LogicalOperator.OR.label,
                    category = BlockCategory.LOGICAL_OPERATOR,
                    logicalOperator = LogicalOperator.OR
                ),
                ToolboxBlockItem(
                    id = "op_not",
                    label = "NOT",
                    category = BlockCategory.LOGICAL_NOT
                ),
                condAhead,
                condLeft,
                condRight
            ) + actionToolboxBlocks(),
            allowNestedIf = true,
            requiresLogicalOperator = true
        )
    }
}

/**
 * A single animated snapshot produced when running the workspace program.
 */
data class MazeExecutionStep(
    val pos: GridPos,
    val dir: Direction,
    val activeBlockId: Int? = null,
    val statusMessage: String,
    val conditionResult: Boolean? = null,
    val isCrash: Boolean = false
)

/**
 * Result of simulating the user's program on the stage maze.
 */
sealed interface MazeRunOutcome {
    val steps: List<MazeExecutionStep>

    data class ValidationError(
        val message: String
    ) : MazeRunOutcome {
        override val steps: List<MazeExecutionStep> = emptyList()
    }

    data class Success(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : MazeRunOutcome

    data class ReachedGoalWithoutCondition(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : MazeRunOutcome

    data class Crashed(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : MazeRunOutcome

    data class DidNotReachGoal(
        override val steps: List<MazeExecutionStep>,
        val message: String,
        val educationalNote: String
    ) : MazeRunOutcome
}

/**
 * Pure Kotlin execution engine that validates and simulates Conditional workspace programs
 * across Stages 1–5 (basic IF, IF-ELSE, multiple IFs, nested IFs, and logical operators).
 */
object MazeExecutionEngine {

    fun execute(
        maze: MazeGrid,
        program: List<WorkspaceStatement>,
        stageConfig: ConditionalStageConfig? = null,
        requireBothIfAndElseOutcomes: Boolean = stageConfig?.requiresBothIfAndElseOutcomes ?: false
    ): MazeRunOutcome {
        if (program.isEmpty()) {
            return MazeRunOutcome.ValidationError(
                "Your workspace is empty! Tap blocks in the toolbox to build your program."
            )
        }

        val validationError = validateStatements(program)
        if (validationError != null) {
            return MazeRunOutcome.ValidationError(validationError)
        }

        var currentPos = maze.startPos
        var currentDir = maze.startDir
        var usedIfCondition = false
        var sawTrueIfBranch = false
        var sawFalseElseBranch = false
        var executedNestedIf = false
        var usedLogicalOperator = false
        val distinctConditionsUsed = mutableSetOf<ConditionType>()
        val steps = mutableListOf<MazeExecutionStep>()

        fun evaluateSingle(single: ConditionExpr.Single): Boolean {
            val targetPos = when (single.condition) {
                ConditionType.PATH_AHEAD_CLEAR -> currentPos.step(currentDir)
                ConditionType.PATH_LEFT_CLEAR -> currentPos.step(currentDir.turnLeft())
                ConditionType.PATH_RIGHT_CLEAR -> currentPos.step(currentDir.turnRight())
            }
            val raw = maze.isWalkable(targetPos)
            return if (single.isNegated) !raw else raw
        }

        fun evaluateExpr(expr: ConditionExpr): Boolean = when (expr) {
            is ConditionExpr.Single -> evaluateSingle(expr)
            is ConditionExpr.Combined -> {
                val leftVal = evaluateSingle(expr.left)
                val rightVal = evaluateSingle(expr.right!!)
                when (expr.operator) {
                    LogicalOperator.AND -> leftVal && rightVal
                    LogicalOperator.OR -> leftVal || rightVal
                }
            }
        }

        fun runAction(actionStatement: WorkspaceStatement.ActionStatement): MazeRunOutcome? {
            when (actionStatement.action) {
                ActionType.MOVE_FORWARD -> {
                    val nextPos = currentPos.step(currentDir)
                    if (!maze.isWalkable(nextPos)) {
                        steps += MazeExecutionStep(
                            pos = currentPos,
                            dir = currentDir,
                            activeBlockId = actionStatement.id,
                            statusMessage = "Blocked! Obstacle or wall ahead.",
                            isCrash = true
                        )
                        return MazeRunOutcome.Crashed(
                            steps = steps,
                            message = "Oops! Your robot bumped into an obstacle.",
                            educationalNote = "Check the path with a condition before moving forward."
                        )
                    }
                    currentPos = nextPos
                    steps += MazeExecutionStep(
                        pos = currentPos,
                        dir = currentDir,
                        activeBlockId = actionStatement.id,
                        statusMessage = if (currentPos == maze.goalPos) {
                            "Reached the destination flag!"
                        } else {
                            "Moved forward"
                        }
                    )
                }

                ActionType.TURN_LEFT -> {
                    currentDir = currentDir.turnLeft()
                    steps += MazeExecutionStep(
                        pos = currentPos,
                        dir = currentDir,
                        activeBlockId = actionStatement.id,
                        statusMessage = "Turned left (facing ${currentDir.label})"
                    )
                }

                ActionType.TURN_RIGHT -> {
                    currentDir = currentDir.turnRight()
                    steps += MazeExecutionStep(
                        pos = currentPos,
                        dir = currentDir,
                        activeBlockId = actionStatement.id,
                        statusMessage = "Turned right (facing ${currentDir.label})"
                    )
                }
            }
            return null
        }

        fun runStatements(
            statements: List<WorkspaceStatement>,
            depth: Int
        ): MazeRunOutcome? {
            for (statement in statements) {
                when (statement) {
                    is WorkspaceStatement.ActionStatement -> {
                        val crash = runAction(statement)
                        if (crash != null) return crash
                    }

                    is WorkspaceStatement.IfStatement -> {
                        usedIfCondition = true
                        if (depth > 0) executedNestedIf = true

                        val expr = statement.conditionExpr!!
                        distinctConditionsUsed += expr.usedConditions()
                        if (expr.usesLogicalOperator()) {
                            usedLogicalOperator = true
                        }

                        val isTrue = evaluateExpr(expr)
                        steps += MazeExecutionStep(
                            pos = currentPos,
                            dir = currentDir,
                            activeBlockId = statement.id,
                            conditionResult = isTrue,
                            statusMessage = when {
                                isTrue -> "IF ${expr.displayText()} → TRUE! Running IF."
                                statement.hasElse -> "IF ${expr.displayText()} → FALSE! Running ELSE."
                                else -> "IF ${expr.displayText()} → FALSE. Skipping IF."
                            }
                        )
                        if (isTrue) {
                            sawTrueIfBranch = true
                            val crash = runStatements(statement.body, depth + 1)
                            if (crash != null) return crash
                        } else if (statement.hasElse) {
                            sawFalseElseBranch = true
                            val crash = runStatements(statement.elseBody, depth + 1)
                            if (crash != null) return crash
                        }
                    }
                }
                if (currentPos == maze.goalPos) break
            }
            return null
        }

        val crashOutcome = runStatements(program, depth = 0)
        if (crashOutcome != null) return crashOutcome

        if (currentPos != maze.goalPos) {
            return MazeRunOutcome.DidNotReachGoal(
                steps = steps,
                message = "Not quite there yet! Try again.",
                educationalNote = "Your robot stopped before reaching the flag. Add or adjust blocks to guide it all the way to the goal."
            )
        }

        val stageNumber = stageConfig?.stageNumber ?: 1
        val minDistinct = stageConfig?.minDistinctConditions ?: 1
        val requiresNested = stageConfig?.requiresNestedIf ?: false
        val requiresLogical = stageConfig?.requiresLogicalOperator ?: false

        return when {
            requireBothIfAndElseOutcomes && !(sawTrueIfBranch && sawFalseElseBranch) -> {
                MazeRunOutcome.ReachedGoalWithoutCondition(
                    steps = steps,
                    message = "Use both IF and ELSE outcomes!",
                    educationalNote = "You reached the flag, but Stage 2 requires both a TRUE (IF) check and a FALSE (ELSE) turn."
                )
            }

            requiresNested && !executedNestedIf -> {
                MazeRunOutcome.ReachedGoalWithoutCondition(
                    steps = steps,
                    message = "Add a Nested IF block!",
                    educationalNote = "You reached the flag, but Stage 4 teaches nested conditions. Place an IF block inside another IF or ELSE branch and make sure it runs."
                )
            }

            requiresLogical && !usedLogicalOperator -> {
                MazeRunOutcome.ReachedGoalWithoutCondition(
                    steps = steps,
                    message = "Combine conditions with AND, OR, or NOT!",
                    educationalNote = "You reached the flag, but Stage 5 is about logical operators. Use AND, OR, or NOT inside an IF block."
                )
            }

            distinctConditionsUsed.size < minDistinct -> {
                MazeRunOutcome.ReachedGoalWithoutCondition(
                    steps = steps,
                    message = "Check multiple directions!",
                    educationalNote = "You reached the flag, but Stage 3 requires checking at least $minDistinct different directions (Ahead, Left, or Right)."
                )
            }

            !usedIfCondition -> {
                MazeRunOutcome.ReachedGoalWithoutCondition(
                    steps = steps,
                    message = "Almost! Try using an IF block.",
                    educationalNote = "You reached the flag, but this stage requires making a decision with an IF condition."
                )
            }

            else -> {
                val (successMsg, note) = successCopyForStage(stageNumber)
                MazeRunOutcome.Success(
                    steps = steps,
                    message = successMsg,
                    educationalNote = note
                )
            }
        }
    }

    private fun validateStatements(statements: List<WorkspaceStatement>): String? {
        for (statement in statements) {
            if (statement is WorkspaceStatement.IfStatement) {
                val expr = statement.conditionExpr
                if (expr == null || !expr.isComplete()) {
                    return "An IF block needs a complete condition. Tap a condition block (like Path Ahead Is Clear) to finish it."
                }
                if (statement.body.isEmpty()) {
                    return "An IF block has no actions inside. Select inside IF and add a block."
                }
                val bodyErr = validateStatements(statement.body)
                if (bodyErr != null) return bodyErr

                if (statement.hasElse) {
                    if (statement.elseBody.isEmpty()) {
                        return "An ELSE branch has no actions inside. Select inside ELSE and add a block."
                    }
                    val elseErr = validateStatements(statement.elseBody)
                    if (elseErr != null) return elseErr
                }
            }
        }
        return null
    }

    private fun successCopyForStage(stageNumber: Int): Pair<String, String> = when (stageNumber) {
        1 -> "Excellent! You solved Stage 1!" to
            "Your IF statement checked the path and executed instructions only when the condition was true."
        2 -> "Awesome! You mastered IF-ELSE!" to
            "Your program handled both outcomes: IF ran when the path was clear, and ELSE ran when blocked."
        3 -> "Great job! Multiple IFs mastered!" to
            "Your program checked multiple directional conditions to navigate every turn safely."
        4 -> "Brilliant! Nested IFs mastered!" to
            "Evaluating an IF inside another IF/ELSE let your robot make multi-step decisions."
        else -> "Master of Conditional Logic!" to
            "You combined AND, OR, and NOT with IF-ELSE to conquer the hardest maze!"
    }
}
