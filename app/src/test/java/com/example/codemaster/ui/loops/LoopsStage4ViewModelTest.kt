package com.example.codemaster.ui.loops

import com.example.codemaster.data.local.LoopsProgressSnapshot
import com.example.codemaster.data.local.LoopsProgressStore
import com.example.codemaster.data.local.StageCompletionRewardResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoopsStage4ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakePatternProgressStore : LoopsProgressStore {
        private var coins = 60
        private var stage4Completed = false
        private var stage4Stars = 0
        private var highestUnlocked = 4
        private val badges = mutableSetOf("Loop Starter", "Code Shrinker", "Treasure Collector")
        private val claimedStages = mutableSetOf(1, 2, 3)

        override fun loadProgress(): LoopsProgressSnapshot = LoopsProgressSnapshot(
            coins = coins,
            stage1Completed = true,
            stage1Stars = 3,
            stage2Completed = true,
            stage2Stars = 3,
            stage3Completed = true,
            stage3Stars = 3,
            stage4Completed = stage4Completed,
            stage4Stars = stage4Stars,
            highestUnlockedStage = highestUnlocked,
            unlockedBadges = badges.toSet(),
            stage1RewardClaimed = true,
            stage2RewardClaimed = true,
            stage3RewardClaimed = true,
            stage4RewardClaimed = 4 in claimedStages
        )

        override fun recordStageCompletion(
            stageNumber: Int,
            stars: Int,
            coinsReward: Int,
            badgeName: String
        ): StageCompletionRewardResult {
            val firstTime = stageNumber !in claimedStages
            val awardedCoins = if (firstTime) coinsReward else 0
            val newBadge = if (firstTime && badgeName !in badges) badgeName else null
            coins += awardedCoins
            badges.add(badgeName)
            claimedStages.add(stageNumber)
            if (stageNumber == 4) {
                stage4Completed = true
                stage4Stars = maxOf(stage4Stars, stars)
            }
            highestUnlocked = maxOf(highestUnlocked, stageNumber + 1)

            return StageCompletionRewardResult(
                newlyAwardedCoins = awardedCoins,
                newlyUnlockedBadge = newBadge,
                starsEarned = stars,
                totalCoins = coins,
                isFirstCompletion = firstTime,
                unlockedStage = highestUnlocked
            )
        }
    }

    private fun createVm(
        store: LoopsProgressStore = FakePatternProgressStore()
    ): LoopsStage4ViewModel = LoopsStage4ViewModel(
        progressStore = store,
        stepDelayMs = 0L,
        completionDelayMs = 0L
    )

    private fun buildNested3x3InViewModel(vm: LoopsStage4ViewModel) {
        // Add outer repeat (starts with times = null / Drop slot)
        vm.addBlockFromPalette(PatternBlockType.REPEAT)
        val outerId = (vm.uiState.value.program.first() as PatternBlock.RepeatBlock).id
        // Nest inner repeat inside outer repeat (starts with times = null / Drop slot)
        vm.addBlockFromPalette(PatternBlockType.REPEAT, PatternInsertTarget.InsideRepeat(outerId))
        val innerId = ((vm.uiState.value.program.first() as PatternBlock.RepeatBlock).body.first()
            as PatternBlock.RepeatBlock).id
        // Drag/assign 3 into outer repeat and 3 into inner repeat
        vm.assignNumberToRepeat(3, outerId)
        vm.assignNumberToRepeat(3, innerId)
        // Add print star inside inner repeat
        vm.addBlockFromPalette(PatternBlockType.PRINT_STAR, PatternInsertTarget.InsideRepeat(innerId))
        // Add newline inside outer repeat right after inner repeat
        vm.addBlockFromPalette(PatternBlockType.NEWLINE, PatternInsertTarget.InsideRepeat(outerId))
    }

    @Test
    fun missingRepeatCount_promptsUserInsteadOfHardcodingValue() = runTest {
        val vm = createVm()
        vm.addBlockFromPalette(PatternBlockType.REPEAT)
        val outer = vm.uiState.value.program.first() as PatternBlock.RepeatBlock
        assertNull(outer.times)

        vm.runProgram()
        advanceUntilIdle()

        assertEquals(FeedbackTone.WARNING, vm.uiState.value.feedback?.tone)
        assertTrue(vm.uiState.value.feedback?.title?.contains("repeat count") == true)
    }

    @Test
    fun learnMode_nested3x3Program_paints9StarsAwardsCoinsAndUnlocksStage5() = runTest {
        val store = FakePatternProgressStore()
        val vm = createVm(store)

        buildNested3x3InViewModel(vm)
        assertEquals(4, vm.uiState.value.blocksUsed)
        assertTrue(vm.uiState.value.hasNestedLoopStructure)

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(9, state.starredCells.size)
        for (r in 0..2) {
            for (c in 0..2) {
                assertTrue(CanvasCoord(r, c) in state.starredCells)
            }
        }
        assertTrue(state.stage4Completed)
        assertTrue(state.showCompletionScreen)
        assertEquals(3, state.stage4Stars)
        assertEquals(100, state.coins)
        assertEquals(5, state.highestUnlockedStage)
        assertTrue("Pattern Painter" in state.unlockedBadges)
        assertEquals(40, state.completionResult?.newlyAwardedCoins)
        assertEquals("Pattern Painter", state.completionResult?.newlyUnlockedBadge)
    }

    @Test
    fun learnMode_rejectsPartialNestedLoopPattern_withLearnGuidance() = runTest {
        val vm = createVm()
        buildNested3x3InViewModel(vm)
        val outer = vm.uiState.value.program.first() as PatternBlock.RepeatBlock
        vm.updateBlockRepeatCount(outer.id, 2) // 2x3 = 6 stars instead of 3x3

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(6, state.starredCells.size)
        assertFalse(state.stage4Completed)
        assertFalse(state.showCompletionScreen)
        assertEquals(FeedbackTone.WARNING, state.feedback?.tone)
        assertTrue(state.feedback?.title?.contains("Almost") == true)
    }

    @Test
    fun practiceMode_acceptsCustomRepeatCountsWithoutFixedTargetImage() = runTest {
        val store = FakePatternProgressStore()
        val vm = createVm(store)
        vm.setMode(PatternPainterMode.PRACTICE)

        // Drag repeat 2 times for rows and repeat 3 times for stars
        vm.addBlockFromPalette(PatternBlockType.REPEAT)
        val outerId = (vm.uiState.value.program.first() as PatternBlock.RepeatBlock).id
        vm.assignNumberToRepeat(2, outerId)

        vm.addBlockFromPalette(PatternBlockType.REPEAT, PatternInsertTarget.InsideRepeat(outerId))
        val innerId = ((vm.uiState.value.program.first() as PatternBlock.RepeatBlock).body.first()
            as PatternBlock.RepeatBlock).id
        vm.assignNumberToRepeat(3, innerId)

        vm.addBlockFromPalette(PatternBlockType.PRINT_STAR, PatternInsertTarget.InsideRepeat(innerId))
        vm.addBlockFromPalette(PatternBlockType.NEWLINE, PatternInsertTarget.InsideRepeat(outerId))

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(6, state.starredCells.size)
        assertTrue(state.stage4Completed)
        assertTrue(state.showCompletionScreen)
        assertEquals(100, state.coins)
        assertTrue(state.feedback?.message?.contains("2×3") == true)
    }

    @Test
    fun masterMode_requiresNestedLoopInFourBlocksOrFewer() = runTest {
        val vm = createVm()
        vm.setMode(PatternPainterMode.MASTER)

        // Build 5-block nested pattern (extra print star) -> should trigger block efficiency feedback
        buildNested3x3InViewModel(vm)
        val outer = vm.uiState.value.program.first() as PatternBlock.RepeatBlock
        val inner = outer.body.first() as PatternBlock.RepeatBlock
        vm.updateBlockRepeatCount(outer.id, 2)
        vm.updateBlockRepeatCount(inner.id, 2)
        // Add extra print star inside outer repeat making 5 blocks (2 rows of 2+1 = 3 stars)
        vm.addBlockFromPalette(PatternBlockType.PRINT_STAR, PatternInsertTarget.InsideRepeat(outer.id))
        // Reorder print star before newline so no row overflow
        val extraStarId = (vm.uiState.value.program.first() as PatternBlock.RepeatBlock).body.last().id
        vm.moveBlockUp(extraStarId)
        assertEquals(5, vm.uiState.value.blocksUsed)

        vm.runProgram()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.stage4Completed)
        assertEquals(FeedbackTone.WARNING, vm.uiState.value.feedback?.tone)
        assertTrue(vm.uiState.value.feedback?.title?.contains("fewer blocks") == true)

        // Remove the extra block back down to 4 blocks -> Master mode succeeds
        vm.removeBlock(extraStarId)
        assertEquals(4, vm.uiState.value.blocksUsed)
        vm.runProgram()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.stage4Completed)
        assertTrue(vm.uiState.value.showCompletionScreen)
        assertEquals(3, vm.uiState.value.stage4Stars)
    }

    @Test
    fun executionGuards_detectSingleLoopRowOverflowAndGridOverflow() {
        // Single loop (no nested repeat)
        val singleLoop = listOf(
            PatternBlock.RepeatBlock(
                id = 1,
                times = 3,
                body = listOf(
                    PatternBlock.PrintStarBlock(2),
                    PatternBlock.NewlineBlock(3)
                )
            )
        )
        val (_, singleOutcome) = PatternPainterEngine.executeAll(singleLoop, PatternPainterMode.LEARN)
        assertTrue(singleOutcome is PatternOutcome.NoNestedLoop)

        // Nested loop missing newline -> hits column overflow at col 3
        val missingNewline = listOf(
            PatternBlock.RepeatBlock(
                id = 1,
                times = 2,
                body = listOf(
                    PatternBlock.RepeatBlock(id = 2, times = 3, body = listOf(PatternBlock.PrintStarBlock(3)))
                )
            )
        )
        val (_, rowOverflow) = PatternPainterEngine.executeAll(missingNewline, PatternPainterMode.PRACTICE)
        assertTrue(rowOverflow is PatternOutcome.RowOverflow)

        // Nested loop with 4 rows -> hits grid overflow past row 3
        val fourRows = listOf(
            PatternBlock.RepeatBlock(
                id = 1,
                times = 4,
                body = listOf(
                    PatternBlock.RepeatBlock(id = 2, times = 2, body = listOf(PatternBlock.PrintStarBlock(3))),
                    PatternBlock.NewlineBlock(4)
                )
            )
        )
        val (_, gridOverflow) = PatternPainterEngine.executeAll(fourRows, PatternPainterMode.PRACTICE)
        assertTrue(gridOverflow is PatternOutcome.GridOverflow)
    }

    @Test
    fun stepProgramAndReset_andDragNestingAndDuplicateRewardGuard() = runTest {
        val store = FakePatternProgressStore()
        val vm = createVm(store)

        // Place outer repeat, inner repeat top-level, then nest inner into outer via nestExistingBlock
        vm.addBlockFromPalette(PatternBlockType.REPEAT, PatternInsertTarget.TopLevel)
        vm.addBlockFromPalette(PatternBlockType.REPEAT, PatternInsertTarget.TopLevel)
        val outerId = vm.uiState.value.program[0].id
        val innerId = vm.uiState.value.program[1].id
        vm.nestExistingBlock(blockId = innerId, targetRepeatId = outerId)
        assertTrue(vm.uiState.value.hasNestedLoopStructure)

        // Tap-assign fills outer Drop slot first, then inner Drop slot
        vm.assignNumberToRepeat(3)
        vm.assignNumberToRepeat(3)

        vm.addBlockFromPalette(PatternBlockType.PRINT_STAR, PatternInsertTarget.InsideRepeat(innerId))
        vm.addBlockFromPalette(PatternBlockType.NEWLINE, PatternInsertTarget.InsideRepeat(outerId))

        // Step executes 1 star at a time
        vm.stepProgram()
        assertEquals(setOf(CanvasCoord(0, 0)), vm.uiState.value.starredCells)
        assertTrue(vm.uiState.value.isStepping)

        vm.stepProgram()
        assertEquals(setOf(CanvasCoord(0, 0), CanvasCoord(0, 1)), vm.uiState.value.starredCells)

        // Reset clears stars while preserving constructed blocks
        vm.resetPuzzle()
        assertTrue(vm.uiState.value.starredCells.isEmpty())
        assertFalse(vm.uiState.value.isStepping)
        assertEquals(4, vm.uiState.value.blocksUsed)

        // Complete once
        vm.runProgram()
        advanceUntilIdle()
        assertEquals(100, vm.uiState.value.coins)

        // Replay after simulated restart prevents duplicate coin/badge awards
        val restarted = createVm(store)
        assertEquals(100, restarted.uiState.value.coins)
        assertTrue(restarted.uiState.value.stage4Completed)
        buildNested3x3InViewModel(restarted)
        restarted.runProgram()
        advanceUntilIdle()

        assertEquals(100, restarted.uiState.value.coins)
        assertEquals(false, restarted.uiState.value.completionResult?.isFirstCompletion)
        assertEquals(0, restarted.uiState.value.completionResult?.newlyAwardedCoins)
        assertNull(restarted.uiState.value.completionResult?.newlyUnlockedBadge)
    }
}
