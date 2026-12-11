package com.example.codemaster.ui.loops

import com.example.codemaster.data.local.StageCompletionRewardResult

/**
 * Insertion target when tapping or dropping blocks in Stage 5 ("Loop Control Hero").
 */
sealed interface Stage5InsertTarget {
    data object TopLevel : Stage5InsertTarget
    data class InsideRepeat(val repeatBlockId: Int) : Stage5InsertTarget
}

/**
 * Immutable UI state for Stage 5 ("Loop Control Hero").
 */
data class LoopsStage5UiState(
    val spec: LoopControlHeroSpec = LoopControlHeroSpec(),
    val mode: LoopMode = LoopMode.LEARN,
    val paletteRepeatCount: Int = 5,
    val program: List<HeroBlock> = emptyList(),
    val insertTarget: Stage5InsertTarget = Stage5InsertTarget.TopLevel,
    val robotCoord: MazeCoord = spec.startCoord,
    val visitedCoords: Set<MazeCoord> = setOf(spec.startCoord),
    val collectedStars: Set<MazeCoord> = emptySet(),
    val currentIteration: Int = 0,
    val totalIterations: Int = 0,
    val stepsTaken: Int = 0,
    val statusText: String? = null,
    val activeBlockId: Int? = null,
    val isRunning: Boolean = false,
    val isStepping: Boolean = false,
    val feedback: LoopFeedback? = null,
    val showInfoDialog: Boolean = false,
    val showHintDialog: Boolean = false,
    val coins: Int = 0,
    val stage1Completed: Boolean = false,
    val stage2Completed: Boolean = false,
    val stage3Completed: Boolean = false,
    val stage4Completed: Boolean = false,
    val stage5Completed: Boolean = false,
    val stage5Stars: Int = 0,
    val highestUnlockedStage: Int = 5,
    val unlockedBadges: Set<String> = emptySet(),
    val completionResult: StageCompletionRewardResult? = null,
    val showCompletionScreen: Boolean = false
) {
    val blocksUsed: Int
        get() = LoopControlHeroEngine.countBlocks(program)

    val collectedStarsCount: Int
        get() = collectedStars.size

    val hasLoopControlHeroBadge: Boolean
        get() = spec.rewardBadgeName in unlockedBadges
}
