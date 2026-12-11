package com.example.codemaster.ui.loops

import com.example.codemaster.data.local.StageCompletionRewardResult

/**
 * Insertion target when tapping or dropping blocks in Stage 4 ("The Pattern Painter").
 */
sealed interface PatternInsertTarget {
    data object TopLevel : PatternInsertTarget
    data class InsideRepeat(val repeatBlockId: Int) : PatternInsertTarget
}

/**
 * Immutable UI state for Stage 4 ("The Pattern Painter").
 */
data class LoopsStage4UiState(
    val spec: PatternPainterSpec = PatternPainterSpec(),
    val mode: PatternPainterMode = PatternPainterMode.LEARN,
    val program: List<PatternBlock> = emptyList(),
    val insertTarget: PatternInsertTarget = PatternInsertTarget.TopLevel,
    val starredCells: Set<CanvasCoord> = emptySet(),
    val lastPaintedCell: CanvasCoord? = null,
    val cursorRow: Int = 0,
    val cursorCol: Int = 0,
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
    val stage4Stars: Int = 0,
    val highestUnlockedStage: Int = 4,
    val unlockedBadges: Set<String> = emptySet(),
    val completionResult: StageCompletionRewardResult? = null,
    val showCompletionScreen: Boolean = false,
    val showNextStageComingSoonDialog: Boolean = false
) {
    val blocksUsed: Int
        get() = PatternPainterEngine.countBlocks(program)

    val hasNestedLoopStructure: Boolean
        get() = PatternPainterEngine.hasNestedRepeat(program)

    val hasPatternPainterBadge: Boolean
        get() = spec.rewardBadgeName in unlockedBadges
}
