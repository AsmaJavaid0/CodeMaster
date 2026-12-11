package com.example.codemaster.ui.loops

import com.example.codemaster.data.local.StageCompletionRewardResult

/**
 * Insertion target when tapping blocks from the Stage 2 palette.
 */
sealed interface Stage2InsertTarget {
    data object TopLevel : Stage2InsertTarget
    data class InsideRepeat(val repeatBlockId: Int) : Stage2InsertTarget
}

/**
 * Complete immutable UI state for Loops Stage 2 ("Shrink the Code!").
 */
data class LoopsStage2UiState(
    val spec: LoopStage2Spec = LoopStage2Spec(),
    val mode: LoopMode = LoopMode.LEARN,
    val program: List<LoopProgramBlock> = emptyList(),
    val insertTarget: Stage2InsertTarget = Stage2InsertTarget.TopLevel,
    val robotPosition: Int = 0,
    val robotCoord: MazeCoord = spec.startCoord,
    val robotDirection: MazeDirection = spec.startDirection,
    val robotFacingDegrees: Int = spec.startDirection.degrees,
    val visitedTiles: Set<MazeCoord> = setOf(spec.startCoord),
    val hitWallCoord: MazeCoord? = null,
    val executedStepsCount: Int = 0,
    val totalCompiledSteps: Int = 0,
    val currentIteration: Int = 0,
    val totalIterationsForActiveRepeat: Int = 0,
    val activeBlockId: Int? = null,
    val isRunning: Boolean = false,
    val isStepping: Boolean = false,
    val isOvershot: Boolean = false,
    val isOffPath: Boolean = false,
    val feedback: LoopFeedback? = null,
    val showTipDialog: Boolean = false,
    val coins: Int = 0,
    val stage1Completed: Boolean = false,
    val stage2Completed: Boolean = false,
    val stage2Stars: Int = 0,
    val stage3Completed: Boolean = false,
    val highestUnlockedStage: Int = 2,
    val unlockedBadges: Set<String> = emptySet(),
    val completionResult: StageCompletionRewardResult? = null,
    val lastCompletedBlocksUsed: Int = 0,
    val showCompletionScreen: Boolean = false,
    val showNextStageComingSoonDialog: Boolean = false
) {
    val blocksUsed: Int
        get() = LoopProgramEngine.countBlocks(program)

    val hasCodeShrinkerBadge: Boolean
        get() = spec.rewardBadgeName in unlockedBadges
}
