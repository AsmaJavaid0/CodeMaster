package com.example.codemaster.ui.loops

/**
 * Instructions supported inside a reusable loop block.
 */
sealed interface LoopInstruction {
    data object StepForward : LoopInstruction
    data object TurnRight : LoopInstruction
    data object TurnLeft : LoopInstruction
}

/**
 * Visual AST node representing `repeat [repeatCount] times { body }`.
 */
data class RepeatLoopBlock(
    val repeatCount: Int?,
    val body: List<LoopInstruction> = listOf(LoopInstruction.StepForward)
)

/**
 * Immutable specification for a Loops stage puzzle.
 */
data class LoopStageSpec(
    val stageNumber: Int = 1,
    val title: String = "Repeat It!",
    val totalStages: Int = 5,
    val startPosition: Int = 0,
    val goalPosition: Int = 3,
    val availableCounts: List<Int> = listOf(2, 3, 4, 5),
    val expectedCount: Int = 3,
    val rewardCoins: Int = 10,
    val rewardBadgeName: String = "Loop Starter"
)

/**
 * Outcome of executing a [RepeatLoopBlock] against a [LoopStageSpec].
 */
sealed interface LoopExecutionOutcome {
    data class Success(
        val finalPosition: Int,
        val executedIterations: Int
    ) : LoopExecutionOutcome

    data class StoppedShort(
        val finalPosition: Int,
        val goalPosition: Int,
        val executedIterations: Int
    ) : LoopExecutionOutcome

    data class Overshot(
        val finalPosition: Int,
        val goalPosition: Int,
        val requestedIterations: Int,
        val executedIterations: Int
    ) : LoopExecutionOutcome
}

/**
 * Single executed step produced by [LoopExecutionEngine].
 */
data class LoopStepResult(
    val iterationNumber: Int,
    val totalIterations: Int,
    val instruction: LoopInstruction,
    val fromPosition: Int,
    val toPosition: Int,
    val isOvershoot: Boolean,
    val outcomeIfFinished: LoopExecutionOutcome?
)

/**
 * Mutable execution session for step-by-step or animated full execution of a [RepeatLoopBlock].
 */
class LoopExecutionSession internal constructor(
    private val spec: LoopStageSpec,
    val totalIterations: Int,
    private val body: List<LoopInstruction>
) {
    var currentPosition: Int = spec.startPosition
        private set
    var currentIteration: Int = 0
        private set
    private var bodyIndex: Int = 0
    var outcome: LoopExecutionOutcome? = null
        private set

    val isFinished: Boolean
        get() = outcome != null

    /**
     * Executes exactly one instruction inside the loop and returns the resulting step,
     * or null if execution has already finished.
     */
    fun nextStep(): LoopStepResult? {
        if (isFinished || totalIterations <= 0 || body.isEmpty()) return null

        val nextIteration = currentIteration + 1
        val instruction = body[bodyIndex]
        val fromPos = currentPosition
        val nextPos = when (instruction) {
            LoopInstruction.StepForward -> fromPos + 1
            LoopInstruction.TurnRight, LoopInstruction.TurnLeft -> fromPos
        }

        currentPosition = nextPos
        val isOvershoot = nextPos > spec.goalPosition

        // Advance body pointer or iteration counter
        if (bodyIndex + 1 < body.size) {
            bodyIndex += 1
        } else {
            bodyIndex = 0
            currentIteration = nextIteration
        }

        val resolvedOutcome: LoopExecutionOutcome? = when {
            isOvershoot -> LoopExecutionOutcome.Overshot(
                finalPosition = nextPos,
                goalPosition = spec.goalPosition,
                requestedIterations = totalIterations,
                executedIterations = nextIteration
            )

            currentIteration >= totalIterations && bodyIndex == 0 -> {
                if (nextPos == spec.goalPosition) {
                    LoopExecutionOutcome.Success(
                        finalPosition = nextPos,
                        executedIterations = totalIterations
                    )
                } else {
                    LoopExecutionOutcome.StoppedShort(
                        finalPosition = nextPos,
                        goalPosition = spec.goalPosition,
                        executedIterations = totalIterations
                    )
                }
            }

            else -> null
        }

        outcome = resolvedOutcome
        return LoopStepResult(
            iterationNumber = nextIteration,
            totalIterations = totalIterations,
            instruction = instruction,
            fromPosition = fromPos,
            toPosition = nextPos,
            isOvershoot = isOvershoot,
            outcomeIfFinished = resolvedOutcome
        )
    }
}

/**
 * Pure Kotlin reusable loop execution engine responsible for compiling/validating a
 * [RepeatLoopBlock] and stepping through instructions deterministically.
 */
class LoopExecutionEngine {

    /**
     * Creates a steppable [LoopExecutionSession] for [program] against [spec],
     * or returns null if the repeat count has not been chosen yet.
     */
    fun createSession(
        program: RepeatLoopBlock,
        spec: LoopStageSpec
    ): LoopExecutionSession? {
        val count = program.repeatCount ?: return null
        if (count <= 0 || program.body.isEmpty()) return null
        return LoopExecutionSession(
            spec = spec,
            totalIterations = count,
            body = program.body
        )
    }

    /**
     * Executes the entire program synchronously and returns all executed steps plus final outcome.
     */
    fun executeAll(
        program: RepeatLoopBlock,
        spec: LoopStageSpec
    ): Pair<List<LoopStepResult>, LoopExecutionOutcome>? {
        val session = createSession(program, spec) ?: return null
        val steps = mutableListOf<LoopStepResult>()
        while (!session.isFinished) {
            val step = session.nextStep() ?: break
            steps.add(step)
        }
        val finalOutcome = session.outcome ?: return null
        return steps to finalOutcome
    }
}

/**
 * Structured block AST used in multi-block loop puzzles such as Stage 2 ("Shrink the Code!").
 */
sealed interface LoopProgramBlock {
    val id: Int

    data class StepForwardBlock(override val id: Int) : LoopProgramBlock
    data class TurnRightBlock(override val id: Int) : LoopProgramBlock
    data class TurnLeftBlock(override val id: Int) : LoopProgramBlock
    data class RepeatBlock(
        override val id: Int,
        val repeatCount: Int? = null,
        val body: List<LoopProgramBlock> = emptyList()
    ) : LoopProgramBlock
}

/**
 * Palette block types available in Stage 2 and Stage 3.
 */
enum class LoopPaletteBlockType {
    REPEAT,
    STEP_FORWARD,
    TURN_RIGHT,
    TURN_LEFT
}

/**
 * Immutable specification for Stage 2 ("Shrink the Code!").
 */
data class LoopStage2Spec(
    val stageNumber: Int = 2,
    val title: String = "Shrink the Code!",
    val totalStages: Int = 5,
    val rows: Int = 4,
    val cols: Int = 4,
    val startCoord: MazeCoord = MazeCoord(0, 0),
    val startDirection: MazeDirection = MazeDirection.EAST,
    val cornerCoord: MazeCoord = MazeCoord(0, 3),
    val goalCoord: MazeCoord = MazeCoord(3, 3),
    val walkableTiles: Set<MazeCoord> = setOf(
        MazeCoord(0, 0), MazeCoord(0, 1), MazeCoord(0, 2), MazeCoord(0, 3),
        MazeCoord(1, 3), MazeCoord(2, 3), MazeCoord(3, 3)
    ),
    val startPosition: Int = 0,
    val goalPosition: Int = 6,
    val longCodeBlockCount: Int = 8,
    val threeStarMaxBlocks: Int = 5,
    val twoStarMaxBlocks: Int = 7,
    val availableCounts: List<Int> = listOf(2, 3, 4, 6),
    val rewardCoins: Int = 20,
    val rewardBadgeName: String = "Code Shrinker"
) {
    fun toMazeSpec(): LoopMazeSpec = LoopMazeSpec(
        stageNumber = stageNumber,
        title = title,
        totalStages = totalStages,
        rows = rows,
        cols = cols,
        startCoord = startCoord,
        startDirection = startDirection,
        cornerCoord = cornerCoord,
        goalCoord = goalCoord,
        walkableTiles = walkableTiles,
        coinTiles = emptyList(),
        availableCounts = availableCounts,
        targetMaxBlocks = twoStarMaxBlocks,
        threeStarMaxBlocks = threeStarMaxBlocks,
        rewardCoins = rewardCoins,
        rewardBadgeName = rewardBadgeName
    )
}

/**
 * A single compiled instruction ready for step-by-step execution, linked back to the
 * source workspace [blockId] and optional [parentRepeatId] / iteration metadata.
 */
data class CompiledLoopInstruction(
    val blockId: Int,
    val parentRepeatId: Int?,
    val iterationNumber: Int,
    val totalIterations: Int,
    val instruction: LoopInstruction
)

/**
 * Outcome of running a structured [LoopProgramBlock] list in Stage 2.
 */
sealed interface LoopProgramOutcome {
    data class Success(
        val finalPosition: Int,
        val blocksUsed: Int,
        val starsEarned: Int,
        val totalExecutedSteps: Int
    ) : LoopProgramOutcome

    data class StoppedShort(
        val finalPosition: Int,
        val goalPosition: Int,
        val blocksUsed: Int,
        val turnedInPlaceOnly: Boolean
    ) : LoopProgramOutcome

    data class Overshot(
        val finalPosition: Int,
        val goalPosition: Int,
        val executedStepNumber: Int
    ) : LoopProgramOutcome

    data class OffPath(
        val position: Int,
        val facingDegrees: Int,
        val executedStepNumber: Int
    ) : LoopProgramOutcome
}

/**
 * Result of executing one instruction in [LoopProgramSession].
 */
data class LoopProgramStepResult(
    val executedStepNumber: Int,
    val totalCompiledSteps: Int,
    val compiledInstruction: CompiledLoopInstruction,
    val fromPosition: Int,
    val toPosition: Int,
    val facingDegrees: Int,
    val isOvershoot: Boolean,
    val isOffPath: Boolean,
    val outcomeIfFinished: LoopProgramOutcome?
)

/**
 * Validation result before compiling a Stage 2 program.
 */
sealed interface ProgramCompilationResult {
    data class Valid(
        val session: LoopProgramSession,
        val blocksUsed: Int
    ) : ProgramCompilationResult

    data class Invalid(
        val title: String,
        val message: String
    ) : ProgramCompilationResult
}

/**
 * Step-by-step execution session for a compiled Stage 2 block program.
 */
class LoopProgramSession internal constructor(
    private val spec: LoopStage2Spec,
    private val instructions: List<CompiledLoopInstruction>,
    val blocksUsed: Int
) {
    var currentPosition: Int = spec.startPosition
        private set
    var facingDegrees: Int = 0
        private set
    var executedSteps: Int = 0
        private set
    var outcome: LoopProgramOutcome? = null
        private set

    private var turnedAtAll: Boolean = false
    private var walkedForwardAtAll: Boolean = false

    val totalCompiledSteps: Int
        get() = instructions.size

    val isFinished: Boolean
        get() = outcome != null

    fun nextStep(): LoopProgramStepResult? {
        if (isFinished || executedSteps >= instructions.size) return null

        val cmd = instructions[executedSteps]
        val stepNumber = executedSteps + 1
        val fromPos = currentPosition
        var offPath = false
        var overshoot = false

        when (cmd.instruction) {
            LoopInstruction.TurnRight -> {
                turnedAtAll = true
                facingDegrees = (facingDegrees + 90) % 360
            }

            LoopInstruction.TurnLeft -> {
                turnedAtAll = true
                facingDegrees = (facingDegrees + 270) % 360
            }

            LoopInstruction.StepForward -> {
                walkedForwardAtAll = true
                if (facingDegrees != 0) {
                    offPath = true
                } else {
                    currentPosition += 1
                    if (currentPosition > spec.goalPosition) {
                        overshoot = true
                    }
                }
            }
        }

        executedSteps = stepNumber

        val resolvedOutcome: LoopProgramOutcome? = when {
            offPath -> LoopProgramOutcome.OffPath(
                position = currentPosition,
                facingDegrees = facingDegrees,
                executedStepNumber = stepNumber
            )

            overshoot -> LoopProgramOutcome.Overshot(
                finalPosition = currentPosition,
                goalPosition = spec.goalPosition,
                executedStepNumber = stepNumber
            )

            executedSteps >= instructions.size -> {
                if (currentPosition == spec.goalPosition) {
                    LoopProgramOutcome.Success(
                        finalPosition = currentPosition,
                        blocksUsed = blocksUsed,
                        starsEarned = LoopProgramEngine.calculateStars(blocksUsed, spec),
                        totalExecutedSteps = stepNumber
                    )
                } else {
                    LoopProgramOutcome.StoppedShort(
                        finalPosition = currentPosition,
                        goalPosition = spec.goalPosition,
                        blocksUsed = blocksUsed,
                        turnedInPlaceOnly = turnedAtAll && !walkedForwardAtAll
                    )
                }
            }

            else -> null
        }

        outcome = resolvedOutcome
        return LoopProgramStepResult(
            executedStepNumber = stepNumber,
            totalCompiledSteps = instructions.size,
            compiledInstruction = cmd,
            fromPosition = fromPos,
            toPosition = currentPosition,
            facingDegrees = facingDegrees,
            isOvershoot = overshoot,
            isOffPath = offPath,
            outcomeIfFinished = resolvedOutcome
        )
    }
}

/**
 * Reusable compiler and evaluator for structured block programs containing Repeat,
 * Step Forward, and Turn Right blocks.
 */
object LoopProgramEngine {

    fun countBlocks(program: List<LoopProgramBlock>): Int {
        return program.sumOf { block ->
            when (block) {
                is LoopProgramBlock.StepForwardBlock -> 1
                is LoopProgramBlock.TurnRightBlock -> 1
                is LoopProgramBlock.TurnLeftBlock -> 1
                is LoopProgramBlock.RepeatBlock -> 1 + countBlocks(block.body)
            }
        }
    }

    fun calculateStars(blocksUsed: Int, spec: LoopStage2Spec = LoopStage2Spec()): Int {
        return when {
            blocksUsed <= spec.threeStarMaxBlocks -> 3
            blocksUsed <= spec.twoStarMaxBlocks -> 2
            else -> 1
        }
    }

    internal sealed interface InstructionCompileResult {
        data class Success(
            val instructions: List<CompiledLoopInstruction>,
            val blocksUsed: Int
        ) : InstructionCompileResult

        data class Failure(
            val title: String,
            val message: String
        ) : InstructionCompileResult
    }

    internal fun compileInstructions(
        program: List<LoopProgramBlock>,
        emptyWorkspaceMessage: String = "Drag or tap blocks into SHORT CODE first, then press Run."
    ): InstructionCompileResult {
        if (program.isEmpty()) {
            return InstructionCompileResult.Failure(
                title = "Workspace is empty",
                message = emptyWorkspaceMessage
            )
        }

        val compiled = mutableListOf<CompiledLoopInstruction>()
        for (block in program) {
            when (block) {
                is LoopProgramBlock.StepForwardBlock -> {
                    compiled.add(
                        CompiledLoopInstruction(
                            blockId = block.id,
                            parentRepeatId = null,
                            iterationNumber = 0,
                            totalIterations = 0,
                            instruction = LoopInstruction.StepForward
                        )
                    )
                }

                is LoopProgramBlock.TurnRightBlock -> {
                    compiled.add(
                        CompiledLoopInstruction(
                            blockId = block.id,
                            parentRepeatId = null,
                            iterationNumber = 0,
                            totalIterations = 0,
                            instruction = LoopInstruction.TurnRight
                        )
                    )
                }

                is LoopProgramBlock.TurnLeftBlock -> {
                    compiled.add(
                        CompiledLoopInstruction(
                            blockId = block.id,
                            parentRepeatId = null,
                            iterationNumber = 0,
                            totalIterations = 0,
                            instruction = LoopInstruction.TurnLeft
                        )
                    )
                }

                is LoopProgramBlock.RepeatBlock -> {
                    val count = block.repeatCount
                    if (count == null || count <= 0) {
                        return InstructionCompileResult.Failure(
                            title = "Set the repeat number",
                            message = "Drag or tap a number into the repeat block's number slot first."
                        )
                    }
                    if (block.body.isEmpty()) {
                        return InstructionCompileResult.Failure(
                            title = "Repeat block is empty",
                            message = "Put at least one instruction inside the repeat block so the robot knows what to repeat!"
                        )
                    }
                    for (iter in 1..count) {
                        for (child in block.body) {
                            when (child) {
                                is LoopProgramBlock.StepForwardBlock -> compiled.add(
                                    CompiledLoopInstruction(
                                        blockId = child.id,
                                        parentRepeatId = block.id,
                                        iterationNumber = iter,
                                        totalIterations = count,
                                        instruction = LoopInstruction.StepForward
                                    )
                                )

                                is LoopProgramBlock.TurnRightBlock -> compiled.add(
                                    CompiledLoopInstruction(
                                        blockId = child.id,
                                        parentRepeatId = block.id,
                                        iterationNumber = iter,
                                        totalIterations = count,
                                        instruction = LoopInstruction.TurnRight
                                    )
                                )

                                is LoopProgramBlock.TurnLeftBlock -> compiled.add(
                                    CompiledLoopInstruction(
                                        blockId = child.id,
                                        parentRepeatId = block.id,
                                        iterationNumber = iter,
                                        totalIterations = count,
                                        instruction = LoopInstruction.TurnLeft
                                    )
                                )

                                is LoopProgramBlock.RepeatBlock -> {
                                    return InstructionCompileResult.Failure(
                                        title = "Nested repeat not supported",
                                        message = "Place movement or turn blocks inside Repeat."
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        return InstructionCompileResult.Success(
            instructions = compiled,
            blocksUsed = countBlocks(program)
        )
    }

    fun compile(
        program: List<LoopProgramBlock>,
        spec: LoopStage2Spec = LoopStage2Spec()
    ): MazeCompilationResult {
        return LoopMazeEngine.compile(program, spec.toMazeSpec())
    }

    fun executeAll(
        program: List<LoopProgramBlock>,
        spec: LoopStage2Spec = LoopStage2Spec()
    ): Pair<List<MazeStepResult>, MazeExecutionOutcome>? {
        return LoopMazeEngine.executeAll(program, spec.toMazeSpec())
    }
}

/**
 * 2D grid coordinate inside the Stage 3 maze.
 */
data class MazeCoord(
    val row: Int,
    val col: Int
)

/**
 * Cardinal direction on the 2D maze grid, mapped to clockwise degrees (0 = East).
 */
enum class MazeDirection(val degrees: Int, val dRow: Int, val dCol: Int) {
    EAST(degrees = 0, dRow = 0, dCol = 1),
    SOUTH(degrees = 90, dRow = 1, dCol = 0),
    WEST(degrees = 180, dRow = 0, dCol = -1),
    NORTH(degrees = 270, dRow = -1, dCol = 0);

    fun turnRight(): MazeDirection = when (this) {
        EAST -> SOUTH
        SOUTH -> WEST
        WEST -> NORTH
        NORTH -> EAST
    }

    fun turnLeft(): MazeDirection = when (this) {
        EAST -> NORTH
        NORTH -> WEST
        WEST -> SOUTH
        SOUTH -> EAST
    }
}

/**
 * Immutable specification for Stage 3 ("Loop Maze!").
 */
data class LoopMazeSpec(
    val stageNumber: Int = 3,
    val title: String = "Loop Maze!",
    val totalStages: Int = 5,
    val rows: Int = 5,
    val cols: Int = 5,
    val startCoord: MazeCoord = MazeCoord(0, 0),
    val startDirection: MazeDirection = MazeDirection.EAST,
    val cornerCoord: MazeCoord = MazeCoord(0, 4),
    val goalCoord: MazeCoord = MazeCoord(4, 4),
    val walkableTiles: Set<MazeCoord> = setOf(
        MazeCoord(0, 0), MazeCoord(0, 1), MazeCoord(0, 2), MazeCoord(0, 3), MazeCoord(0, 4),
        MazeCoord(1, 4), MazeCoord(2, 4), MazeCoord(3, 4), MazeCoord(4, 4)
    ),
    val coinTiles: List<MazeCoord> = listOf(
        MazeCoord(0, 2),
        MazeCoord(2, 4)
    ),
    val availableCounts: List<Int> = listOf(2, 3, 4, 5),
    val targetMaxBlocks: Int = 5,
    val threeStarMaxBlocks: Int = 4,
    val rewardCoins: Int = 30,
    val rewardBadgeName: String = "Maze Walker"
)

/**
 * Execution outcome of a [MazeExecutionSession].
 */
sealed interface MazeExecutionOutcome {
    data class Success(
        val finalCoord: MazeCoord,
        val collectedCoins: Set<MazeCoord>,
        val blocksUsed: Int,
        val starsEarned: Int,
        val totalExecutedSteps: Int
    ) : MazeExecutionOutcome

    data class HitWall(
        val stoppedCoord: MazeCoord,
        val attemptedCoord: MazeCoord,
        val facingDirection: MazeDirection,
        val executedStepNumber: Int
    ) : MazeExecutionOutcome

    data class MissingCoins(
        val finalCoord: MazeCoord,
        val collectedCoins: Set<MazeCoord>,
        val requiredCoinsCount: Int
    ) : MazeExecutionOutcome

    data class StoppedShort(
        val finalCoord: MazeCoord,
        val goalCoord: MazeCoord,
        val collectedCoins: Set<MazeCoord>,
        val requiredCoinsCount: Int
    ) : MazeExecutionOutcome
}

/**
 * Single executed step produced by [MazeExecutionSession].
 */
data class MazeStepResult(
    val executedStepNumber: Int,
    val totalCompiledSteps: Int,
    val compiledInstruction: CompiledLoopInstruction,
    val fromCoord: MazeCoord,
    val toCoord: MazeCoord,
    val facingDirection: MazeDirection,
    val collectedCoins: Set<MazeCoord>,
    val hitWall: Boolean,
    val attemptedWallCoord: MazeCoord?,
    val outcomeIfFinished: MazeExecutionOutcome?
)

/**
 * Validation result before compiling a Stage 3 maze program.
 */
sealed interface MazeCompilationResult {
    data class Valid(
        val session: MazeExecutionSession,
        val blocksUsed: Int
    ) : MazeCompilationResult

    data class Invalid(
        val title: String,
        val message: String
    ) : MazeCompilationResult
}

/**
 * Step-by-step 2D grid maze execution session reusing [CompiledLoopInstruction].
 */
class MazeExecutionSession internal constructor(
    private val spec: LoopMazeSpec,
    private val instructions: List<CompiledLoopInstruction>,
    val blocksUsed: Int
) {
    var currentCoord: MazeCoord = spec.startCoord
        private set
    var currentDirection: MazeDirection = spec.startDirection
        private set
    var collectedCoins: Set<MazeCoord> = emptySet()
        private set
    var executedSteps: Int = 0
        private set
    var outcome: MazeExecutionOutcome? = null
        private set

    val totalCompiledSteps: Int
        get() = instructions.size

    val isFinished: Boolean
        get() = outcome != null

    fun nextStep(): MazeStepResult? {
        if (isFinished || executedSteps >= instructions.size) return null

        val cmd = instructions[executedSteps]
        val stepNumber = executedSteps + 1
        val fromCoord = currentCoord
        var hitWall = false
        var attemptedWall: MazeCoord? = null

        when (cmd.instruction) {
            LoopInstruction.TurnRight -> {
                currentDirection = currentDirection.turnRight()
            }

            LoopInstruction.TurnLeft -> {
                currentDirection = currentDirection.turnLeft()
            }

            LoopInstruction.StepForward -> {
                val candidate = MazeCoord(
                    row = currentCoord.row + currentDirection.dRow,
                    col = currentCoord.col + currentDirection.dCol
                )
                val inBounds = candidate.row in 0 until spec.rows && candidate.col in 0 until spec.cols
                val isWalkable = inBounds && candidate in spec.walkableTiles
                if (!isWalkable) {
                    hitWall = true
                    attemptedWall = candidate
                } else {
                    currentCoord = candidate
                    if (candidate in spec.coinTiles) {
                        collectedCoins = collectedCoins + candidate
                    }
                }
            }
        }

        executedSteps = stepNumber

        val resolvedOutcome: MazeExecutionOutcome? = when {
            hitWall -> MazeExecutionOutcome.HitWall(
                stoppedCoord = currentCoord,
                attemptedCoord = attemptedWall ?: currentCoord,
                facingDirection = currentDirection,
                executedStepNumber = stepNumber
            )

            executedSteps >= instructions.size -> {
                val atGoal = currentCoord == spec.goalCoord
                val allCoins = collectedCoins.size >= spec.coinTiles.size
                when {
                    atGoal && allCoins -> MazeExecutionOutcome.Success(
                        finalCoord = currentCoord,
                        collectedCoins = collectedCoins,
                        blocksUsed = blocksUsed,
                        starsEarned = LoopMazeEngine.calculateStars(blocksUsed, spec),
                        totalExecutedSteps = stepNumber
                    )

                    atGoal -> MazeExecutionOutcome.MissingCoins(
                        finalCoord = currentCoord,
                        collectedCoins = collectedCoins,
                        requiredCoinsCount = spec.coinTiles.size
                    )

                    else -> MazeExecutionOutcome.StoppedShort(
                        finalCoord = currentCoord,
                        goalCoord = spec.goalCoord,
                        collectedCoins = collectedCoins,
                        requiredCoinsCount = spec.coinTiles.size
                    )
                }
            }

            else -> null
        }

        outcome = resolvedOutcome
        return MazeStepResult(
            executedStepNumber = stepNumber,
            totalCompiledSteps = instructions.size,
            compiledInstruction = cmd,
            fromCoord = fromCoord,
            toCoord = currentCoord,
            facingDirection = currentDirection,
            collectedCoins = collectedCoins,
            hitWall = hitWall,
            attemptedWallCoord = attemptedWall,
            outcomeIfFinished = resolvedOutcome
        )
    }
}

/**
 * Reusable maze execution engine compiling [LoopProgramBlock] programs onto [LoopMazeSpec].
 */
object LoopMazeEngine {

    fun calculateStars(blocksUsed: Int, spec: LoopMazeSpec = LoopMazeSpec()): Int {
        return when {
            blocksUsed <= spec.threeStarMaxBlocks -> 3
            blocksUsed <= spec.targetMaxBlocks -> 2
            else -> 1
        }
    }

    fun compile(
        program: List<LoopProgramBlock>,
        spec: LoopMazeSpec = LoopMazeSpec()
    ): MazeCompilationResult {
        return when (
            val result = LoopProgramEngine.compileInstructions(
                program = program,
                emptyWorkspaceMessage = "Drag or tap blocks into YOUR CODE first, then press Run."
            )
        ) {
            is LoopProgramEngine.InstructionCompileResult.Failure -> MazeCompilationResult.Invalid(
                title = result.title,
                message = result.message
            )

            is LoopProgramEngine.InstructionCompileResult.Success -> MazeCompilationResult.Valid(
                session = MazeExecutionSession(
                    spec = spec,
                    instructions = result.instructions,
                    blocksUsed = result.blocksUsed
                ),
                blocksUsed = result.blocksUsed
            )
        }
    }

    fun executeAll(
        program: List<LoopProgramBlock>,
        spec: LoopMazeSpec = LoopMazeSpec()
    ): Pair<List<MazeStepResult>, MazeExecutionOutcome>? {
        val compilation = compile(program, spec)
        if (compilation !is MazeCompilationResult.Valid) return null
        val session = compilation.session
        val steps = mutableListOf<MazeStepResult>()
        while (!session.isFinished) {
            val step = session.nextStep() ?: break
            steps.add(step)
        }
        val finalOutcome = session.outcome ?: return null
        return steps to finalOutcome
    }
}
