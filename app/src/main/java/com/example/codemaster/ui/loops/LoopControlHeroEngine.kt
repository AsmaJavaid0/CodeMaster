package com.example.codemaster.ui.loops

/**
 * Draggable block types for Stage 5 ("Loop Control Hero").
 */
enum class HeroBlockType(val label: String) {
    REPEAT("repeat"),
    BREAK("break"),
    CONTINUE("continue"),
    MOVE_FORWARD("move forward")
}

/**
 * Structured blocks constructed by learners in Stage 5.
 */
sealed interface HeroBlock {
    val id: Int

    data class RepeatBlock(
        override val id: Int,
        val times: Int = 5,
        val body: List<HeroBlock> = emptyList()
    ) : HeroBlock

    data class BreakBlock(
        override val id: Int
    ) : HeroBlock

    data class ContinueBlock(
        override val id: Int
    ) : HeroBlock

    data class MoveForwardBlock(
        override val id: Int
    ) : HeroBlock
}

/**
 * Configuration, 5x5 star layout, and Stage 5 reward specification.
 */
data class LoopControlHeroSpec(
    val stageNumber: Int = 5,
    val totalStages: Int = 5,
    val title: String = "Loop Control Hero",
    val subtitle: String = "Use break and continue to control loops!",
    val gridRows: Int = 5,
    val gridCols: Int = 5,
    val startCoord: MazeCoord = MazeCoord(0, 0),
    val starCoords: Set<MazeCoord> = setOf(
        MazeCoord(0, 2),
        MazeCoord(0, 4),
        MazeCoord(2, 2),
        MazeCoord(4, 0),
        MazeCoord(4, 4)
    ),
    val targetStars: Int = 5,
    val rewardCoins: Int = 50,
    val rewardBadgeName: String = "Loop Control Hero",
    val threeStarMaxBlocks: Int = 5
)

/**
 * Concrete step executed on the 5x5 grid by the loop control interpreter.
 */
sealed interface HeroStepAction {
    data class MovedForward(
        val toCoord: MazeCoord,
        val collectedStar: Boolean,
        val totalStarsCollected: Int
    ) : HeroStepAction

    data class ContinuedLoop(
        val reason: String,
        val iteration: Int,
        val totalIterations: Int
    ) : HeroStepAction

    data class BrokeLoop(
        val starsAtBreak: Int,
        val goalReached: Boolean
    ) : HeroStepAction
}

/**
 * Final outcome evaluated from executing the learner's Stage 5 block program.
 */
sealed interface HeroOutcome {
    data class Success(
        val collectedStarsCount: Int,
        val stepsTaken: Int,
        val blocksUsed: Int,
        val starsEarned: Int,
        val continueTriggers: Int,
        val breakTriggers: Int
    ) : HeroOutcome

    data object EmptyProgram : HeroOutcome

    data class ControlOutsideLoop(
        val isBreak: Boolean
    ) : HeroOutcome

    data class OutOfBounds(
        val collectedStarsCount: Int,
        val targetStars: Int
    ) : HeroOutcome

    data class BrokeTooEarly(
        val collectedStarsCount: Int,
        val targetStars: Int,
        val stepsTaken: Int
    ) : HeroOutcome

    data object ContinueSkippedMoves : HeroOutcome

    data class NotEnoughStars(
        val collectedStarsCount: Int,
        val targetStars: Int,
        val stepsTaken: Int
    ) : HeroOutcome

    data class MissingBreakOrContinue(
        val collectedStarsCount: Int,
        val missingBreak: Boolean,
        val missingContinue: Boolean
    ) : HeroOutcome
}

/**
 * Snapshot emitted after each step of Run or Step in Stage 5.
 */
data class HeroStepResult(
    val action: HeroStepAction,
    val activeBlockId: Int,
    val robotCoord: MazeCoord,
    val visitedCoords: Set<MazeCoord>,
    val collectedStars: Set<MazeCoord>,
    val currentIteration: Int,
    val totalIterations: Int,
    val stepsTaken: Int,
    val statusText: String,
    val outcomeIfFinished: HeroOutcome? = null
)

private sealed interface ExecFrame {
    val blockList: List<HeroBlock>
    var nextIndex: Int

    data class TopFrame(
        override val blockList: List<HeroBlock>,
        override var nextIndex: Int = 0
    ) : ExecFrame

    data class RepeatFrame(
        val repeatBlock: HeroBlock.RepeatBlock,
        var currentIteration: Int = 1,
        override val blockList: List<HeroBlock> = repeatBlock.body,
        override var nextIndex: Int = 0
    ) : ExecFrame
}

/**
 * Step-by-step interpreter executing Stage 5 programs with real `repeat`, `move forward`,
 * `continue`, and `break` control-flow semantics on the 5x5 robot board.
 */
class LoopControlExecutionSession(
    private val program: List<HeroBlock>,
    private val spec: LoopControlHeroSpec = LoopControlHeroSpec()
) {
    private val frames = ArrayDeque<ExecFrame>()
    private var linearIndex = spec.startCoord.row * spec.gridCols + spec.startCoord.col
    private var robotCoord = spec.startCoord
    private val visitedCoords = linkedSetOf(spec.startCoord)
    private val collectedStars = linkedSetOf<MazeCoord>()
    private var stepsTaken = 0
    private var continueTriggers = 0
    private var breakTriggers = 0
    private var terminalOutcome: HeroOutcome? = null

    init {
        if (program.isEmpty()) {
            terminalOutcome = HeroOutcome.EmptyProgram
        } else {
            frames.addLast(ExecFrame.TopFrame(program))
        }
    }

    val isFinished: Boolean
        get() = terminalOutcome != null

    val initialOutcomeIfEmpty: HeroOutcome?
        get() = terminalOutcome

    fun nextStep(): HeroStepResult? {
        if (terminalOutcome != null) return null

        while (frames.isNotEmpty()) {
            val top = frames.last()
            if (top.nextIndex >= top.blockList.size) {
                if (top is ExecFrame.RepeatFrame) {
                    if (top.currentIteration < top.repeatBlock.times.coerceIn(1, MAX_REPEAT_TIMES)) {
                        top.currentIteration += 1
                        top.nextIndex = 0
                        continue
                    }
                }
                frames.removeLast()
                continue
            }

            val block = top.blockList[top.nextIndex++]
            if (block is HeroBlock.RepeatBlock) {
                val count = block.times.coerceIn(1, MAX_REPEAT_TIMES)
                if (block.body.isNotEmpty() && count > 0) {
                    frames.addLast(ExecFrame.RepeatFrame(repeatBlock = block))
                }
                continue
            }

            val activeRepeat = frames.lastOrNull { it is ExecFrame.RepeatFrame } as? ExecFrame.RepeatFrame
            val currentIter = activeRepeat?.currentIteration ?: 0
            val totalIters = activeRepeat?.repeatBlock?.times?.coerceIn(1, MAX_REPEAT_TIMES) ?: 0

            return when (block) {
                is HeroBlock.MoveForwardBlock -> executeMoveForward(
                    block = block,
                    currentIter = currentIter,
                    totalIters = totalIters
                )

                is HeroBlock.ContinueBlock -> executeContinue(
                    block = block,
                    enclosingRepeat = activeRepeat
                )

                is HeroBlock.BreakBlock -> executeBreak(
                    block = block,
                    enclosingRepeat = activeRepeat,
                    currentIter = currentIter,
                    totalIters = totalIters
                )

                is HeroBlock.RepeatBlock -> null
            }
        }

        terminalOutcome = resolveNaturalEndOutcome()
        return null
    }

    private fun executeMoveForward(
        block: HeroBlock.MoveForwardBlock,
        currentIter: Int,
        totalIters: Int
    ): HeroStepResult {
        val nextLinear = linearIndex + 1
        val totalCells = spec.gridRows * spec.gridCols
        if (nextLinear >= totalCells) {
            terminalOutcome = HeroOutcome.OutOfBounds(
                collectedStarsCount = collectedStars.size,
                targetStars = spec.targetStars
            )
            return HeroStepResult(
                action = HeroStepAction.MovedForward(
                    toCoord = robotCoord,
                    collectedStar = false,
                    totalStarsCollected = collectedStars.size
                ),
                activeBlockId = block.id,
                robotCoord = robotCoord,
                visitedCoords = visitedCoords.toSet(),
                collectedStars = collectedStars.toSet(),
                currentIteration = currentIter,
                totalIterations = totalIters,
                stepsTaken = stepsTaken,
                statusText = "Reached end of 5×5 grid!",
                outcomeIfFinished = terminalOutcome
            )
        }

        linearIndex = nextLinear
        robotCoord = MazeCoord(nextLinear / spec.gridCols, nextLinear % spec.gridCols)
        visitedCoords.add(robotCoord)
        stepsTaken += 1

        val collectedNewStar = robotCoord in spec.starCoords && collectedStars.add(robotCoord)
        val status = if (collectedNewStar) {
            "Collected star ${collectedStars.size}/${spec.targetStars}!"
        } else {
            "Stepped to (${robotCoord.row + 1}, ${robotCoord.col + 1})"
        }
        val finished = if (!hasRemainingWork()) resolveNaturalEndOutcome() else null
        terminalOutcome = finished

        return HeroStepResult(
            action = HeroStepAction.MovedForward(
                toCoord = robotCoord,
                collectedStar = collectedNewStar,
                totalStarsCollected = collectedStars.size
            ),
            activeBlockId = block.id,
            robotCoord = robotCoord,
            visitedCoords = visitedCoords.toSet(),
            collectedStars = collectedStars.toSet(),
            currentIteration = currentIter,
            totalIterations = totalIters,
            stepsTaken = stepsTaken,
            statusText = status,
            outcomeIfFinished = finished
        )
    }

    private fun executeContinue(
        block: HeroBlock.ContinueBlock,
        enclosingRepeat: ExecFrame.RepeatFrame?
    ): HeroStepResult {
        if (enclosingRepeat == null) {
            terminalOutcome = HeroOutcome.ControlOutsideLoop(isBreak = false)
            return HeroStepResult(
                action = HeroStepAction.ContinuedLoop(
                    reason = "Outside loop",
                    iteration = 0,
                    totalIterations = 0
                ),
                activeBlockId = block.id,
                robotCoord = robotCoord,
                visitedCoords = visitedCoords.toSet(),
                collectedStars = collectedStars.toSet(),
                currentIteration = 0,
                totalIterations = 0,
                stepsTaken = stepsTaken,
                statusText = "continue needs a repeat loop!",
                outcomeIfFinished = terminalOutcome
            )
        }

        val totalIters = enclosingRepeat.repeatBlock.times.coerceIn(1, MAX_REPEAT_TIMES)
        val iterBefore = enclosingRepeat.currentIteration
        val trailingBlocks = enclosingRepeat.blockList.drop(enclosingRepeat.nextIndex)
        val hasMoveAfter = trailingBlocks.any { it is HeroBlock.MoveForwardBlock }
        val hasBreakAfter = trailingBlocks.any { it is HeroBlock.BreakBlock }

        // If `break` follows `continue` (no MoveForward after), skip `break` while goal < 5 stars;
        // once 5 stars are reached, pass control cleanly to `break`.
        // Otherwise standard `continue` skips any remaining blocks in this iteration.
        val shouldSkipRest = when {
            hasMoveAfter -> true
            hasBreakAfter -> collectedStars.size < spec.targetStars
            else -> true
        }

        val status: String
        if (shouldSkipRest) {
            continueTriggers += 1
            enclosingRepeat.nextIndex = enclosingRepeat.blockList.size
            status = if (robotCoord in spec.starCoords) {
                "Need ${spec.targetStars} stars (${collectedStars.size}/${spec.targetStars}) — continue"
            } else {
                "Skipped empty tile — continue"
            }
        } else {
            status = "Goal ${collectedStars.size}/${spec.targetStars} reached — ready to break!"
        }

        val finished = if (!hasRemainingWork()) resolveNaturalEndOutcome() else null
        terminalOutcome = finished

        return HeroStepResult(
            action = HeroStepAction.ContinuedLoop(
                reason = status,
                iteration = iterBefore,
                totalIterations = totalIters
            ),
            activeBlockId = block.id,
            robotCoord = robotCoord,
            visitedCoords = visitedCoords.toSet(),
            collectedStars = collectedStars.toSet(),
            currentIteration = iterBefore,
            totalIterations = totalIters,
            stepsTaken = stepsTaken,
            statusText = status,
            outcomeIfFinished = finished
        )
    }

    private fun executeBreak(
        block: HeroBlock.BreakBlock,
        enclosingRepeat: ExecFrame.RepeatFrame?,
        currentIter: Int,
        totalIters: Int
    ): HeroStepResult {
        if (enclosingRepeat == null) {
            terminalOutcome = HeroOutcome.ControlOutsideLoop(isBreak = true)
            return HeroStepResult(
                action = HeroStepAction.BrokeLoop(
                    starsAtBreak = collectedStars.size,
                    goalReached = collectedStars.size >= spec.targetStars
                ),
                activeBlockId = block.id,
                robotCoord = robotCoord,
                visitedCoords = visitedCoords.toSet(),
                collectedStars = collectedStars.toSet(),
                currentIteration = 0,
                totalIterations = 0,
                stepsTaken = stepsTaken,
                statusText = "break needs a repeat loop!",
                outcomeIfFinished = terminalOutcome
            )
        }

        breakTriggers += 1
        // Exit immediately from the innermost enclosing RepeatFrame
        while (frames.isNotEmpty()) {
            val popped = frames.removeLast()
            if (popped === enclosingRepeat) break
        }

        val goalReached = collectedStars.size >= spec.targetStars
        val status = if (goalReached) {
            "break! Stopped loop at ${collectedStars.size}/${spec.targetStars} stars"
        } else {
            "break! Exited early with ${collectedStars.size}/${spec.targetStars} stars"
        }
        val finished = if (!hasRemainingWork()) {
            if (goalReached && breakTriggers > 0) {
                HeroOutcome.Success(
                    collectedStarsCount = collectedStars.size,
                    stepsTaken = stepsTaken,
                    blocksUsed = LoopControlHeroEngine.countBlocks(program),
                    starsEarned = LoopControlHeroEngine.calculateStars(
                        LoopControlHeroEngine.countBlocks(program),
                        spec
                    ),
                    continueTriggers = continueTriggers,
                    breakTriggers = breakTriggers
                )
            } else {
                HeroOutcome.BrokeTooEarly(
                    collectedStarsCount = collectedStars.size,
                    targetStars = spec.targetStars,
                    stepsTaken = stepsTaken
                )
            }
        } else null
        terminalOutcome = finished

        return HeroStepResult(
            action = HeroStepAction.BrokeLoop(
                starsAtBreak = collectedStars.size,
                goalReached = goalReached
            ),
            activeBlockId = block.id,
            robotCoord = robotCoord,
            visitedCoords = visitedCoords.toSet(),
            collectedStars = collectedStars.toSet(),
            currentIteration = currentIter,
            totalIterations = totalIters,
            stepsTaken = stepsTaken,
            statusText = status,
            outcomeIfFinished = finished
        )
    }

    private fun hasRemainingWork(): Boolean {
        for (i in frames.indices.reversed()) {
            val frame = frames[i]
            val remainingInFrame = frame.blockList.drop(frame.nextIndex)
            if (hasExecutableNonEmpty(remainingInFrame)) return true
            if (frame is ExecFrame.RepeatFrame) {
                val maxIters = frame.repeatBlock.times.coerceIn(1, MAX_REPEAT_TIMES)
                if (frame.currentIteration < maxIters && hasExecutableNonEmpty(frame.blockList)) {
                    return true
                }
            }
        }
        return false
    }

    private fun hasExecutableNonEmpty(blocks: List<HeroBlock>): Boolean {
        for (block in blocks) {
            when (block) {
                is HeroBlock.RepeatBlock -> {
                    if (block.times > 0 && hasExecutableNonEmpty(block.body)) return true
                }

                is HeroBlock.MoveForwardBlock,
                is HeroBlock.BreakBlock,
                is HeroBlock.ContinueBlock -> return true
            }
        }
        return false
    }

    private fun resolveNaturalEndOutcome(): HeroOutcome {
        val count = collectedStars.size
        if (count < spec.targetStars) {
            if (stepsTaken == 0 && continueTriggers > 0) {
                return HeroOutcome.ContinueSkippedMoves
            }
            return HeroOutcome.NotEnoughStars(
                collectedStarsCount = count,
                targetStars = spec.targetStars,
                stepsTaken = stepsTaken
            )
        }

        val usedBreak = breakTriggers > 0
        val usedContinue = continueTriggers > 0
        if (!usedBreak || !usedContinue) {
            return HeroOutcome.MissingBreakOrContinue(
                collectedStarsCount = count,
                missingBreak = !usedBreak,
                missingContinue = !usedContinue
            )
        }

        val blocksUsed = LoopControlHeroEngine.countBlocks(program)
        return HeroOutcome.Success(
            collectedStarsCount = count,
            stepsTaken = stepsTaken,
            blocksUsed = blocksUsed,
            starsEarned = LoopControlHeroEngine.calculateStars(blocksUsed, spec),
            continueTriggers = continueTriggers,
            breakTriggers = breakTriggers
        )
    }

    companion object {
        private const val MAX_REPEAT_TIMES = 35
    }
}

/**
 * Pure block utilities and test helper execution for Stage 5 ("Loop Control Hero").
 */
object LoopControlHeroEngine {

    fun countBlocks(program: List<HeroBlock>): Int {
        var total = 0
        for (block in program) {
            total += 1
            if (block is HeroBlock.RepeatBlock) {
                total += countBlocks(block.body)
            }
        }
        return total
    }

    fun calculateStars(
        blocksUsed: Int,
        spec: LoopControlHeroSpec = LoopControlHeroSpec()
    ): Int {
        return when {
            blocksUsed <= spec.threeStarMaxBlocks -> 3
            blocksUsed == spec.threeStarMaxBlocks + 1 -> 2
            else -> 1
        }
    }

    fun executeAll(
        program: List<HeroBlock>,
        spec: LoopControlHeroSpec = LoopControlHeroSpec()
    ): Pair<List<HeroStepResult>, HeroOutcome> {
        val session = LoopControlExecutionSession(program, spec)
        session.initialOutcomeIfEmpty?.let { emptyOutcome ->
            return emptyList<HeroStepResult>() to emptyOutcome
        }
        val steps = mutableListOf<HeroStepResult>()
        while (!session.isFinished) {
            val step = session.nextStep() ?: break
            steps += step
            step.outcomeIfFinished?.let { outcome ->
                return steps to outcome
            }
        }
        return steps to (session.initialOutcomeIfEmpty ?: HeroOutcome.NotEnoughStars(0, spec.targetStars, 0))
    }
}
