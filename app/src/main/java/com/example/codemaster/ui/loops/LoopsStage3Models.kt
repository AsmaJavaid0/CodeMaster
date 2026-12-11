package com.example.codemaster.ui.loops

import com.example.codemaster.data.local.StageCompletionRewardResult

/**
 * Insertion target when tapping or dropping blocks in Stage 3 ("Treasure Collector").
 */
sealed interface TreasureInsertTarget {
    data object TopLevel : TreasureInsertTarget
    data class InsideWhile(val whileBlockId: Int) : TreasureInsertTarget
}

/**
 * Complete immutable UI state for Stage 3 ("The Treasure Collector").
 */
data class LoopsStage3UiState(
    val spec: TreasureCollectorSpec = TreasureCollectorSpec(),
    val mode: LoopMode = LoopMode.LEARN,
    val program: List<TreasureBlock> = TreasureCollectorEngine.brokenStarterProgram(),
    val insertTarget: TreasureInsertTarget = TreasureInsertTarget.InsideWhile(1),
    val robotCoord: MazeCoord = TreasureCollectorSpec().startCoord,
    val gold: Int = 0,
    val lastFoundGold: Int = 0,
    val digsCount: Int = 0,
    val whileIterations: Int = 0,
    val visitedDigSites: Set<MazeCoord> = emptySet(),
    val activeDigSite: MazeCoord? = null,
    val chestOpened: Boolean = false,
    val conditionPassed: Boolean? = null,
    val statusText: String? = null,
    val activeBlockId: Int? = null,
    val isRunning: Boolean = false,
    val isStepping: Boolean = false,
    val feedback: LoopFeedback? = null,
    val showMissionDialog: Boolean = false,
    val showHintDialog: Boolean = false,
    val coins: Int = 0,
    val stage1Completed: Boolean = false,
    val stage2Completed: Boolean = false,
    val stage3Completed: Boolean = false,
    val stage3Stars: Int = 0,
    val highestUnlockedStage: Int = 3,
    val unlockedBadges: Set<String> = emptySet(),
    val completionResult: StageCompletionRewardResult? = null,
    val showCompletionScreen: Boolean = false,
    val showNextStageComingSoonDialog: Boolean = false
) {
    val blocksUsed: Int
        get() = TreasureCollectorEngine.countBlocks(program)

    val hasTreasureCollectorBadge: Boolean
        get() = spec.rewardBadgeName in unlockedBadges

    val goldProgressFraction: Float
        get() = (gold.toFloat() / spec.targetGold.toFloat()).coerceIn(0f, 1f)
}
