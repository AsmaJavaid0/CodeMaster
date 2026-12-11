package com.example.codemaster.ui.loops

import kotlin.random.Random

/**
 * Block AST nodes for Stage 3: The Treasure Collector.
 */
sealed interface TreasureBlock {
    val id: Int

    data class WhileCoinsBelow100(
        override val id: Int,
        val body: List<TreasureBlock> = emptyList()
    ) : TreasureBlock

    data class DigForCoins(override val id: Int) : TreasureBlock
    data class AddFoundCoinsToTotal(override val id: Int) : TreasureBlock
    data class FinishMission(override val id: Int) : TreasureBlock
}

/**
 * Draggable visual block types in the Stage 3 Available Blocks tray.
 */
enum class TreasureBlockType(val label: String) {
    WHILE_COINS_LT_100("while coins < 100"),
    DIG_FOR_COINS("Dig for coins"),
    ADD_FOUND_COINS("Add found coins to total"),
    FINISH_MISSION("Finish mission")
}

/**
 * Immutable specification for Stage 3 ("Treasure Collector").
 */
data class TreasureCollectorSpec(
    val stageNumber: Int = 3,
    val title: String = "Treasure Collector",
    val totalStages: Int = 5,
    val rows: Int = 5,
    val cols: Int = 5,
    val startCoord: MazeCoord = MazeCoord(0, 0),
    val digSites: List<MazeCoord> = listOf(
        MazeCoord(0, 2),
        MazeCoord(1, 4),
        MazeCoord(2, 1),
        MazeCoord(3, 3),
        MazeCoord(4, 1)
    ),
    val chestCoord: MazeCoord = MazeCoord(4, 4),
    val targetGold: Int = 100,
    val minDigReward: Int = 5,
    val maxDigReward: Int = 15,
    val maxWhileIterations: Int = 25,
    val targetMaxBlocks: Int = 4,
    val rewardCoins: Int = 30,
    val rewardBadgeName: String = "Treasure Collector"
)

/**
 * Describes what happened during a single executed step of [TreasureExecutionSession].
 */
sealed interface TreasureStepAction {
    data class ConditionChecked(val conditionMet: Boolean, val currentGold: Int) : TreasureStepAction
    data class DugGold(val foundAmount: Int, val digSite: MazeCoord, val totalDigs: Int) : TreasureStepAction
    data class AddedCoins(val addedAmount: Int, val newTotalGold: Int) : TreasureStepAction
    data class FinishedMission(val chestOpened: Boolean, val currentGold: Int) : TreasureStepAction
}

/**
 * Final outcome of running or stepping through a [TreasureBlock] program.
 */
sealed interface TreasureOutcome {
    data class Success(
        val finalGold: Int,
        val totalDigs: Int,
        val blocksUsed: Int,
        val starsEarned: Int
    ) : TreasureOutcome

    data class InfiniteLoopDetected(
        val totalDigs: Int,
        val currentGold: Int,
        val unaddedFoundGold: Int,
        val maxIterations: Int
    ) : TreasureOutcome

    data class NothingToAdd(
        val currentGold: Int,
        val totalDigs: Int
    ) : TreasureOutcome

    data class FinishedTooEarly(
        val currentGold: Int,
        val targetGold: Int
    ) : TreasureOutcome

    data class MissingFinishMission(
        val currentGold: Int,
        val totalDigs: Int
    ) : TreasureOutcome

    data class StoppedShort(
        val currentGold: Int,
        val targetGold: Int,
        val totalDigs: Int
    ) : TreasureOutcome
}

/**
 * Snapshot emitted after each single execution step.
 */
data class TreasureStepResult(
    val action: TreasureStepAction,
    val activeBlockId: Int,
    val robotCoord: MazeCoord,
    val gold: Int,
    val lastFoundGold: Int,
    val digsCount: Int,
    val whileIterations: Int,
    val visitedDigSites: Set<MazeCoord>,
    val chestOpened: Boolean,
    val conditionPassed: Boolean?,
    val outcomeIfFinished: TreasureOutcome?
)

/**
 * Validation result before executing a Stage 3 program.
 */
sealed interface TreasureCompilationResult {
    data class Valid(
        val session: TreasureExecutionSession,
        val blocksUsed: Int
    ) : TreasureCompilationResult

    data class Invalid(
        val title: String,
        val message: String
    ) : TreasureCompilationResult
}

/**
 * Stateful step-by-step execution session for Stage 3's `while` loop treasure collector.
 */
class TreasureExecutionSession internal constructor(
    private val spec: TreasureCollectorSpec,
    private val program: List<TreasureBlock>,
    val blocksUsed: Int,
    private val rewardGenerator: () -> Int
) {
    var robotCoord: MazeCoord = spec.startCoord
        private set
    var gold: Int = 0
        private set
    var lastFoundGold: Int = 0
        private set
    var digsCount: Int = 0
        private set
    var whileIterations: Int = 0
        private set
    var visitedDigSites: Set<MazeCoord> = emptySet()
        private set
    var chestOpened: Boolean = false
        private set
    var lastConditionPassed: Boolean? = null
        private set
    var outcome: TreasureOutcome? = null
        private set

    private var topIndex: Int = 0
    private var whileBodyIndex: Int = -1 // -1 means evaluate while condition

    val isFinished: Boolean
        get() = outcome != null

    /**
     * Executes exactly one instruction or condition evaluation and advances the cursor.
     */
    fun nextStep(): TreasureStepResult? {
        if (isFinished) return null

        if (topIndex >= program.size) {
            val resolved = resolveProgramEndOutcome()
            outcome = resolved
            return TreasureStepResult(
                action = TreasureStepAction.ConditionChecked(false, gold),
                activeBlockId = program.lastOrNull()?.id ?: -1,
                robotCoord = robotCoord,
                gold = gold,
                lastFoundGold = lastFoundGold,
                digsCount = digsCount,
                whileIterations = whileIterations,
                visitedDigSites = visitedDigSites,
                chestOpened = chestOpened,
                conditionPassed = lastConditionPassed,
                outcomeIfFinished = resolved
            )
        }

        val currentTopBlock = program[topIndex]
        if (currentTopBlock is TreasureBlock.WhileCoinsBelow100) {
            if (whileBodyIndex == -1) {
                val conditionMet = gold < spec.targetGold
                lastConditionPassed = conditionMet

                if (conditionMet) {
                    if (currentTopBlock.body.isEmpty() || whileIterations >= spec.maxWhileIterations) {
                        val loopOutcome = TreasureOutcome.InfiniteLoopDetected(
                            totalDigs = digsCount,
                            currentGold = gold,
                            unaddedFoundGold = lastFoundGold,
                            maxIterations = spec.maxWhileIterations
                        )
                        outcome = loopOutcome
                        return emitResult(
                            action = TreasureStepAction.ConditionChecked(true, gold),
                            activeBlockId = currentTopBlock.id,
                            resolvedOutcome = loopOutcome
                        )
                    }
                    whileIterations += 1
                    whileBodyIndex = 0
                    return emitResult(
                        action = TreasureStepAction.ConditionChecked(true, gold),
                        activeBlockId = currentTopBlock.id,
                        resolvedOutcome = null
                    )
                } else {
                    // Coins reached 100 or more -> automatically open the treasure chest!
                    chestOpened = true
                    topIndex += 1
                    whileBodyIndex = -1
                    val resolved = if (topIndex >= program.size) resolveProgramEndOutcome() else null
                    outcome = resolved
                    return emitResult(
                        action = TreasureStepAction.ConditionChecked(false, gold),
                        activeBlockId = currentTopBlock.id,
                        resolvedOutcome = resolved
                    )
                }
            } else {
                val bodyBlock = currentTopBlock.body[whileBodyIndex]
                val (action, earlyOutcome) = executeLeafBlock(bodyBlock)
                if (earlyOutcome != null) {
                    outcome = earlyOutcome
                    return emitResult(action, bodyBlock.id, earlyOutcome)
                }
                whileBodyIndex += 1
                if (whileBodyIndex >= currentTopBlock.body.size) {
                    whileBodyIndex = -1
                }
                return emitResult(action, bodyBlock.id, null)
            }
        } else {
            val (action, earlyOutcome) = executeLeafBlock(currentTopBlock)
            if (earlyOutcome != null) {
                outcome = earlyOutcome
                return emitResult(action, currentTopBlock.id, earlyOutcome)
            }
            topIndex += 1
            val resolved = if (topIndex >= program.size) resolveProgramEndOutcome() else null
            outcome = resolved
            return emitResult(action, currentTopBlock.id, resolved)
        }
    }

    private fun executeLeafBlock(block: TreasureBlock): Pair<TreasureStepAction, TreasureOutcome?> {
        return when (block) {
            is TreasureBlock.DigForCoins -> {
                val site = spec.digSites[digsCount % spec.digSites.size]
                val found = rewardGenerator().coerceIn(spec.minDigReward, spec.maxDigReward)
                robotCoord = site
                lastFoundGold = found
                digsCount += 1
                visitedDigSites = visitedDigSites + site
                TreasureStepAction.DugGold(found, site, digsCount) to null
            }

            is TreasureBlock.AddFoundCoinsToTotal -> {
                if (lastFoundGold <= 0) {
                    TreasureStepAction.AddedCoins(0, gold) to TreasureOutcome.NothingToAdd(
                        currentGold = gold,
                        totalDigs = digsCount
                    )
                } else {
                    val added = lastFoundGold
                    gold += added
                    lastFoundGold = 0
                    if (gold >= spec.targetGold) {
                        chestOpened = true
                    }
                    TreasureStepAction.AddedCoins(added, gold) to null
                }
            }

            is TreasureBlock.FinishMission -> {
                robotCoord = spec.chestCoord
                if (gold < spec.targetGold) {
                    TreasureStepAction.FinishedMission(false, gold) to
                        TreasureOutcome.FinishedTooEarly(
                            currentGold = gold,
                            targetGold = spec.targetGold
                        )
                } else {
                    chestOpened = true
                    TreasureStepAction.FinishedMission(true, gold) to
                        TreasureOutcome.Success(
                            finalGold = gold,
                            totalDigs = digsCount,
                            blocksUsed = blocksUsed,
                            starsEarned = TreasureCollectorEngine.calculateStars(blocksUsed, spec)
                        )
                }
            }

            is TreasureBlock.WhileCoinsBelow100 -> {
                TreasureStepAction.ConditionChecked(gold < spec.targetGold, gold) to
                    TreasureOutcome.InfiniteLoopDetected(
                        totalDigs = digsCount,
                        currentGold = gold,
                        unaddedFoundGold = lastFoundGold,
                        maxIterations = spec.maxWhileIterations
                    )
            }
        }
    }

    private fun resolveProgramEndOutcome(): TreasureOutcome {
        return if (gold >= spec.targetGold) {
            chestOpened = true
            TreasureOutcome.MissingFinishMission(gold, digsCount)
        } else {
            TreasureOutcome.StoppedShort(gold, spec.targetGold, digsCount)
        }
    }

    private fun emitResult(
        action: TreasureStepAction,
        activeBlockId: Int,
        resolvedOutcome: TreasureOutcome?
    ): TreasureStepResult = TreasureStepResult(
        action = action,
        activeBlockId = activeBlockId,
        robotCoord = robotCoord,
        gold = gold,
        lastFoundGold = lastFoundGold,
        digsCount = digsCount,
        whileIterations = whileIterations,
        visitedDigSites = visitedDigSites,
        chestOpened = chestOpened,
        conditionPassed = lastConditionPassed,
        outcomeIfFinished = resolvedOutcome
    )
}

/**
 * Compiler, validator, and block utilities for Stage 3 ("Treasure Collector").
 */
object TreasureCollectorEngine {

    /**
     * Broken starter program missing "Add found coins to total" inside the `while` loop.
     */
    fun brokenStarterProgram(): List<TreasureBlock> = listOf(
        TreasureBlock.WhileCoinsBelow100(
            id = 1,
            body = listOf(TreasureBlock.DigForCoins(id = 2))
        ),
        TreasureBlock.FinishMission(id = 3)
    )

    fun countBlocks(program: List<TreasureBlock>): Int {
        return program.sumOf { block ->
            when (block) {
                is TreasureBlock.WhileCoinsBelow100 -> 1 + countBlocks(block.body)
                is TreasureBlock.DigForCoins,
                is TreasureBlock.AddFoundCoinsToTotal,
                is TreasureBlock.FinishMission -> 1
            }
        }
    }

    fun calculateStars(
        blocksUsed: Int,
        spec: TreasureCollectorSpec = TreasureCollectorSpec()
    ): Int {
        return when {
            blocksUsed <= spec.targetMaxBlocks -> 3
            blocksUsed <= spec.targetMaxBlocks + 2 -> 2
            else -> 1
        }
    }

    fun compile(
        program: List<TreasureBlock>,
        spec: TreasureCollectorSpec = TreasureCollectorSpec(),
        rewardGenerator: () -> Int = { Random.nextInt(spec.minDigReward, spec.maxDigReward + 1) }
    ): TreasureCompilationResult {
        if (program.isEmpty()) {
            return TreasureCompilationResult.Invalid(
                title = "Code is empty",
                message = "Drag or tap blocks into Your Code to collect 100 gold coins!"
            )
        }

        val hasNestedWhile = program.any { block ->
            block is TreasureBlock.WhileCoinsBelow100 &&
                block.body.any { it is TreasureBlock.WhileCoinsBelow100 }
        }
        if (hasNestedWhile) {
            return TreasureCompilationResult.Invalid(
                title = "Nested while not needed",
                message = "Use one while coins < 100 loop with Dig for coins and Add found coins to total inside."
            )
        }

        return TreasureCompilationResult.Valid(
            session = TreasureExecutionSession(
                spec = spec,
                program = program,
                blocksUsed = countBlocks(program),
                rewardGenerator = rewardGenerator
            ),
            blocksUsed = countBlocks(program)
        )
    }

    fun executeAll(
        program: List<TreasureBlock>,
        spec: TreasureCollectorSpec = TreasureCollectorSpec(),
        rewardGenerator: () -> Int = { Random.nextInt(spec.minDigReward, spec.maxDigReward + 1) }
    ): Pair<List<TreasureStepResult>, TreasureOutcome>? {
        val compilation = compile(program, spec, rewardGenerator)
        if (compilation !is TreasureCompilationResult.Valid) return null
        val session = compilation.session
        val steps = mutableListOf<TreasureStepResult>()
        while (!session.isFinished) {
            val step = session.nextStep() ?: break
            steps.add(step)
        }
        val finalOutcome = session.outcome ?: return null
        return steps to finalOutcome
    }
}
