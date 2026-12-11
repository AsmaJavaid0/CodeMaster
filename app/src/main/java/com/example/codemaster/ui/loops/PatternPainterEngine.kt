package com.example.codemaster.ui.loops

/**
 * Learning modes supported in Loops Stage 4 ("The Pattern Painter").
 */
enum class PatternPainterMode(val label: String) {
    LEARN("Learn"),
    PRACTICE("Practice"),
    MASTER("Master")
}

/**
 * Palette block types available in Stage 4.
 */
enum class PatternBlockType(val label: String) {
    REPEAT("repeat"),
    PRINT_STAR("print ⭐"),
    NEWLINE("newline")
}

/**
 * Structured AST blocks built by learners in Stage 4.
 * Supports nesting a [RepeatBlock] inside another [RepeatBlock] (outer + inner loops).
 */
sealed interface PatternBlock {
    val id: Int

    data class RepeatBlock(
        override val id: Int,
        val times: Int? = null,
        val body: List<PatternBlock> = emptyList()
    ) : PatternBlock

    data class PrintStarBlock(
        override val id: Int
    ) : PatternBlock

    data class NewlineBlock(
        override val id: Int
    ) : PatternBlock
}

/**
 * Coordinate inside the 3x3 pattern canvas.
 */
data class CanvasCoord(
    val row: Int,
    val col: Int
)

/**
 * Configuration and reward specification for Stage 4 ("The Pattern Painter").
 */
data class PatternPainterSpec(
    val stageNumber: Int = 4,
    val totalStages: Int = 5,
    val title: String = "The Pattern Painter",
    val subtitle: String = "Create your own repeating star pattern!",
    val canvasRows: Int = 3,
    val canvasCols: Int = 3,
    val rewardCoins: Int = 40,
    val rewardBadgeName: String = "Pattern Painter",
    val optimalMaxBlocks: Int = 4,
    val masterMaxBlocks: Int = 4
)

/**
 * Concrete step executed on the interactive 3x3 canvas.
 */
sealed interface PatternStepAction {
    data class PrintedStar(
        val coord: CanvasCoord,
        val totalStars: Int,
        val insideNestedRepeat: Boolean
    ) : PatternStepAction

    data class MovedToNewline(
        val newRow: Int
    ) : PatternStepAction
}

/**
 * Final outcome evaluated from executing the learner's nested-loop program.
 */
sealed interface PatternOutcome {
    data class Success(
        val mode: PatternPainterMode,
        val starredCells: Set<CanvasCoord>,
        val rowsUsed: Int,
        val maxColsUsed: Int,
        val blocksUsed: Int,
        val starsEarned: Int
    ) : PatternOutcome

    data object EmptyProgram : PatternOutcome

    data object NoStarsPrinted : PatternOutcome

    data class NoNestedLoop(
        val starsPainted: Int
    ) : PatternOutcome

    data class MissingRepeatCount(
        val repeatBlockId: Int
    ) : PatternOutcome

    data class RowOverflow(
        val row: Int,
        val maxCols: Int
    ) : PatternOutcome

    data class GridOverflow(
        val maxRows: Int
    ) : PatternOutcome

    data class LearnNeeds3By3(
        val starsPainted: Int,
        val rowsUsed: Int,
        val minRowCols: Int,
        val maxRowCols: Int
    ) : PatternOutcome

    data class PracticeNeedsMoreStars(
        val starsPainted: Int
    ) : PatternOutcome

    data class MasterTooManyBlocks(
        val blocksUsed: Int,
        val maxBlocks: Int,
        val starsPainted: Int,
        val rowsUsed: Int
    ) : PatternOutcome
}

/**
 * Snapshot emitted after each animated execution step (Run or Step).
 */
data class PatternStepResult(
    val action: PatternStepAction,
    val activeBlockId: Int,
    val cursorRow: Int,
    val cursorCol: Int,
    val starredCells: Set<CanvasCoord>,
    val lastPaintedCell: CanvasCoord?,
    val executedSteps: Int,
    val outcomeIfFinished: PatternOutcome? = null
)

private sealed interface CompiledPatternOp {
    val blockId: Int
    val repeatDepth: Int

    data class PrintStar(
        override val blockId: Int,
        override val repeatDepth: Int
    ) : CompiledPatternOp

    data class Newline(
        override val blockId: Int,
        override val repeatDepth: Int
    ) : CompiledPatternOp
}

/**
 * Incremental step-by-step interpreter driving the 3x3 pattern canvas
 * directly from the learner's block tree.
 */
class PatternPainterExecutionSession(
    private val program: List<PatternBlock>,
    private val mode: PatternPainterMode,
    private val spec: PatternPainterSpec = PatternPainterSpec()
) {
    private val ops: List<CompiledPatternOp> = compileProgram(program)
    private var opIndex = 0
    private var cursorRow = 0
    private var cursorCol = 0
    private val starredCells = linkedSetOf<CanvasCoord>()
    private var nestedStarPrinted = false
    private var terminalOutcome: PatternOutcome? = validateBeforeStart()

    val isFinished: Boolean
        get() = terminalOutcome != null

    val initialOutcomeIfEmpty: PatternOutcome?
        get() = terminalOutcome

    val totalCompiledOps: Int
        get() = ops.size

    fun nextStep(): PatternStepResult? {
        if (terminalOutcome != null) return null
        if (opIndex >= ops.size) {
            terminalOutcome = evaluateCompletion()
            return null
        }

        val op = ops[opIndex++]
        return when (op) {
            is CompiledPatternOp.PrintStar -> {
                if (cursorRow >= spec.canvasRows) {
                    terminalOutcome = PatternOutcome.GridOverflow(spec.canvasRows)
                    PatternStepResult(
                        action = PatternStepAction.PrintedStar(
                            coord = CanvasCoord(cursorRow, cursorCol),
                            totalStars = starredCells.size,
                            insideNestedRepeat = op.repeatDepth >= 2
                        ),
                        activeBlockId = op.blockId,
                        cursorRow = cursorRow,
                        cursorCol = cursorCol,
                        starredCells = starredCells.toSet(),
                        lastPaintedCell = null,
                        executedSteps = opIndex,
                        outcomeIfFinished = terminalOutcome
                    )
                } else if (cursorCol >= spec.canvasCols) {
                    terminalOutcome = PatternOutcome.RowOverflow(
                        row = cursorRow,
                        maxCols = spec.canvasCols
                    )
                    PatternStepResult(
                        action = PatternStepAction.PrintedStar(
                            coord = CanvasCoord(cursorRow, cursorCol),
                            totalStars = starredCells.size,
                            insideNestedRepeat = op.repeatDepth >= 2
                        ),
                        activeBlockId = op.blockId,
                        cursorRow = cursorRow,
                        cursorCol = cursorCol,
                        starredCells = starredCells.toSet(),
                        lastPaintedCell = null,
                        executedSteps = opIndex,
                        outcomeIfFinished = terminalOutcome
                    )
                } else {
                    val cell = CanvasCoord(cursorRow, cursorCol)
                    starredCells.add(cell)
                    if (op.repeatDepth >= 2) {
                        nestedStarPrinted = true
                    }
                    cursorCol += 1
                    val finished = if (opIndex >= ops.size) evaluateCompletion() else null
                    terminalOutcome = finished
                    PatternStepResult(
                        action = PatternStepAction.PrintedStar(
                            coord = cell,
                            totalStars = starredCells.size,
                            insideNestedRepeat = op.repeatDepth >= 2
                        ),
                        activeBlockId = op.blockId,
                        cursorRow = cursorRow,
                        cursorCol = cursorCol,
                        starredCells = starredCells.toSet(),
                        lastPaintedCell = cell,
                        executedSteps = opIndex,
                        outcomeIfFinished = finished
                    )
                }
            }

            is CompiledPatternOp.Newline -> {
                cursorRow += 1
                cursorCol = 0
                val finished = if (opIndex >= ops.size) evaluateCompletion() else null
                terminalOutcome = finished
                PatternStepResult(
                    action = PatternStepAction.MovedToNewline(cursorRow),
                    activeBlockId = op.blockId,
                    cursorRow = cursorRow,
                    cursorCol = cursorCol,
                    starredCells = starredCells.toSet(),
                    lastPaintedCell = null,
                    executedSteps = opIndex,
                    outcomeIfFinished = finished
                )
            }
        }
    }

    private fun validateBeforeStart(): PatternOutcome? {
        if (program.isEmpty()) return PatternOutcome.EmptyProgram
        PatternPainterEngine.findFirstMissingRepeatCount(program)?.let { missingId ->
            return PatternOutcome.MissingRepeatCount(missingId)
        }
        if (ops.isEmpty()) return PatternOutcome.NoStarsPrinted
        if (ops.none { it is CompiledPatternOp.PrintStar }) return PatternOutcome.NoStarsPrinted
        return null
    }

    private fun evaluateCompletion(): PatternOutcome {
        val cells = starredCells.toSet()
        if (cells.isEmpty()) {
            return PatternOutcome.NoStarsPrinted
        }
        val hasNestedRepeat = PatternPainterEngine.hasNestedRepeat(program) && nestedStarPrinted
        if (!hasNestedRepeat) {
            return PatternOutcome.NoNestedLoop(starsPainted = cells.size)
        }

        val rowCounts = cells.groupBy { it.row }.mapValues { it.value.size }
        val rowsUsed = rowCounts.keys.size
        val maxColsUsed = rowCounts.values.maxOrNull() ?: 0
        val minColsUsed = rowCounts.values.minOrNull() ?: 0
        val blocksUsed = PatternPainterEngine.countBlocks(program)
        val starsEarned = PatternPainterEngine.calculateStars(blocksUsed, spec)

        return when (mode) {
            PatternPainterMode.LEARN -> {
                val is3x3 = rowsUsed == spec.canvasRows &&
                    (0 until spec.canvasRows).all { row -> rowCounts[row] == spec.canvasCols }
                if (is3x3) {
                    PatternOutcome.Success(
                        mode = mode,
                        starredCells = cells,
                        rowsUsed = rowsUsed,
                        maxColsUsed = maxColsUsed,
                        blocksUsed = blocksUsed,
                        starsEarned = starsEarned
                    )
                } else {
                    PatternOutcome.LearnNeeds3By3(
                        starsPainted = cells.size,
                        rowsUsed = rowsUsed,
                        minRowCols = minColsUsed,
                        maxRowCols = maxColsUsed
                    )
                }
            }

            PatternPainterMode.PRACTICE -> {
                if (cells.size < 2) {
                    PatternOutcome.PracticeNeedsMoreStars(cells.size)
                } else {
                    PatternOutcome.Success(
                        mode = mode,
                        starredCells = cells,
                        rowsUsed = rowsUsed,
                        maxColsUsed = maxColsUsed,
                        blocksUsed = blocksUsed,
                        starsEarned = starsEarned
                    )
                }
            }

            PatternPainterMode.MASTER -> {
                when {
                    cells.size < 4 || rowsUsed < 2 -> {
                        PatternOutcome.PracticeNeedsMoreStars(cells.size)
                    }

                    blocksUsed > spec.masterMaxBlocks -> {
                        PatternOutcome.MasterTooManyBlocks(
                            blocksUsed = blocksUsed,
                            maxBlocks = spec.masterMaxBlocks,
                            starsPainted = cells.size,
                            rowsUsed = rowsUsed
                        )
                    }

                    else -> {
                        PatternOutcome.Success(
                            mode = mode,
                            starredCells = cells,
                            rowsUsed = rowsUsed,
                            maxColsUsed = maxColsUsed,
                            blocksUsed = blocksUsed,
                            starsEarned = starsEarned
                        )
                    }
                }
            }
        }
    }

    private fun compileProgram(blocks: List<PatternBlock>): List<CompiledPatternOp> {
        val result = mutableListOf<CompiledPatternOp>()

        fun emit(list: List<PatternBlock>, depth: Int) {
            for (block in list) {
                if (result.size >= MAX_COMPILED_OPS) return
                when (block) {
                    is PatternBlock.RepeatBlock -> {
                        val count = (block.times ?: 0).coerceIn(0, 6)
                        repeat(count) {
                            emit(block.body, depth + 1)
                            if (result.size >= MAX_COMPILED_OPS) return
                        }
                    }

                    is PatternBlock.PrintStarBlock -> {
                        result += CompiledPatternOp.PrintStar(
                            blockId = block.id,
                            repeatDepth = depth
                        )
                    }

                    is PatternBlock.NewlineBlock -> {
                        result += CompiledPatternOp.Newline(
                            blockId = block.id,
                            repeatDepth = depth
                        )
                    }
                }
            }
        }

        emit(blocks, depth = 0)
        return result
    }

    companion object {
        private const val MAX_COMPILED_OPS = 200
    }
}

/**
 * Pure AST utilities, validation helpers, and star calculation for Stage 4.
 */
object PatternPainterEngine {

    fun countBlocks(program: List<PatternBlock>): Int {
        var total = 0
        for (block in program) {
            total += 1
            if (block is PatternBlock.RepeatBlock) {
                total += countBlocks(block.body)
            }
        }
        return total
    }

    fun hasNestedRepeat(program: List<PatternBlock>): Boolean {
        return program.any { block ->
            block is PatternBlock.RepeatBlock && containsRepeat(block.body)
        }
    }

    fun findFirstMissingRepeatCount(blocks: List<PatternBlock>): Int? {
        for (block in blocks) {
            if (block is PatternBlock.RepeatBlock) {
                if (block.times == null) return block.id
                findFirstMissingRepeatCount(block.body)?.let { return it }
            }
        }
        return null
    }

    private fun containsRepeat(blocks: List<PatternBlock>): Boolean {
        return blocks.any { child ->
            child is PatternBlock.RepeatBlock
        }
    }

    fun calculateStars(
        blocksUsed: Int,
        spec: PatternPainterSpec = PatternPainterSpec()
    ): Int {
        return when {
            blocksUsed <= spec.optimalMaxBlocks -> 3
            blocksUsed == spec.optimalMaxBlocks + 1 -> 2
            else -> 1
        }
    }

    fun executeAll(
        program: List<PatternBlock>,
        mode: PatternPainterMode = PatternPainterMode.LEARN,
        spec: PatternPainterSpec = PatternPainterSpec()
    ): Pair<List<PatternStepResult>, PatternOutcome> {
        val session = PatternPainterExecutionSession(
            program = program,
            mode = mode,
            spec = spec
        )
        session.initialOutcomeIfEmpty?.let { outcome ->
            return emptyList<PatternStepResult>() to outcome
        }
        val steps = mutableListOf<PatternStepResult>()
        while (!session.isFinished) {
            val step = session.nextStep() ?: break
            steps += step
            step.outcomeIfFinished?.let { outcome ->
                return steps to outcome
            }
        }
        return steps to (session.initialOutcomeIfEmpty ?: PatternOutcome.NoStarsPrinted)
    }
}
