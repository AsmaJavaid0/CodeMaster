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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoopsStage2ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeStage2ProgressStore(
        initialCoins: Int = 10,
        initialStage1Done: Boolean = true
    ) : LoopsProgressStore {
        private var coins = initialCoins
        private var stage1Completed = initialStage1Done
        private var stage1Stars = if (initialStage1Done) 3 else 0
        private var stage2Completed = false
        private var stage2Stars = 0
        private var highestUnlocked = if (initialStage1Done) 2 else 1
        private val badges = if (initialStage1Done) mutableSetOf("Loop Starter") else mutableSetOf()
        private val claimedStages = if (initialStage1Done) mutableSetOf(1) else mutableSetOf()

        override fun loadProgress(): LoopsProgressSnapshot = LoopsProgressSnapshot(
            coins = coins,
            stage1Completed = stage1Completed,
            stage1Stars = stage1Stars,
            stage2Completed = stage2Completed,
            stage2Stars = stage2Stars,
            highestUnlockedStage = highestUnlocked,
            unlockedBadges = badges.toSet(),
            stage1RewardClaimed = 1 in claimedStages,
            stage2RewardClaimed = 2 in claimedStages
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
            if (stageNumber == 2) {
                stage2Completed = true
                stage2Stars = maxOf(stage2Stars, stars)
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

    private fun createVm(store: LoopsProgressStore = FakeStage2ProgressStore()): LoopsStage2ViewModel =
        LoopsStage2ViewModel(
            progressStore = store,
            stepDelayMs = 0L,
            completionDelayMs = 0L
        )

    @Test
    fun programEngine_validatesEmptyAndIncompletePrograms() {
        assertTrue(LoopProgramEngine.compile(emptyList()) is MazeCompilationResult.Invalid)

        val repeatMissingCount = listOf(
            LoopProgramBlock.RepeatBlock(
                id = 1,
                repeatCount = null,
                body = listOf(LoopProgramBlock.StepForwardBlock(2))
            )
        )
        assertTrue(LoopProgramEngine.compile(repeatMissingCount) is MazeCompilationResult.Invalid)

        val repeatEmptyBody = listOf(
            LoopProgramBlock.RepeatBlock(id = 1, repeatCount = 6, body = emptyList())
        )
        assertTrue(LoopProgramEngine.compile(repeatEmptyBody) is MazeCompilationResult.Invalid)
    }

    @Test
    fun programEngine_calculatesStarsAndDetectsHitWall() {
        assertEquals(3, LoopProgramEngine.calculateStars(4))
        assertEquals(3, LoopProgramEngine.calculateStars(5))
        assertEquals(2, LoopProgramEngine.calculateStars(6))
        assertEquals(2, LoopProgramEngine.calculateStars(7))
        assertEquals(1, LoopProgramEngine.calculateStars(8))

        val straightIntoWallProgram = listOf(
            LoopProgramBlock.RepeatBlock(1, repeatCount = 6, body = listOf(LoopProgramBlock.StepForwardBlock(2)))
        )
        val result = LoopProgramEngine.executeAll(straightIntoWallProgram)
        assertNotNull(result)
        assertTrue(result!!.second is MazeExecutionOutcome.HitWall)
    }

    @Test
    fun repeatThreeTurnRightRepeatThree_reachesMazeGoal_awardsThreeStarsTwentyCoinsBadgeAndUnlocksStage3() = runTest {
        val store = FakeStage2ProgressStore(initialCoins = 10, initialStage1Done = true)
        val vm = createVm(store)

        // repeat 3 [ step forward ]
        vm.addBlockFromPalette(LoopPaletteBlockType.REPEAT)
        vm.assignRepeatCount(3)
        vm.addBlockFromPalette(LoopPaletteBlockType.STEP_FORWARD)

        // turn right
        vm.setInsertTarget(Stage2InsertTarget.TopLevel)
        vm.addBlockFromPalette(LoopPaletteBlockType.TURN_RIGHT)

        // repeat 3 [ step forward ]
        vm.addBlockFromPalette(LoopPaletteBlockType.REPEAT)
        vm.assignRepeatCount(3)
        vm.addBlockFromPalette(LoopPaletteBlockType.STEP_FORWARD)

        assertEquals(5, vm.uiState.value.blocksUsed)

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(MazeCoord(3, 3), state.robotCoord)
        assertTrue(state.stage2Completed)
        assertTrue(state.showCompletionScreen)
        assertEquals(3, state.stage2Stars)
        assertEquals(30, state.coins)
        assertEquals(3, state.highestUnlockedStage)
        assertTrue("Code Shrinker" in state.unlockedBadges)
        assertEquals(20, state.completionResult?.newlyAwardedCoins)
        assertEquals("Code Shrinker", state.completionResult?.newlyUnlockedBadge)
    }

    @Test
    fun stepProgram_executesOneInstructionAtATimeAndHighlightsEachMovement() = runTest {
        val vm = createVm()
        vm.addBlockFromPalette(LoopPaletteBlockType.REPEAT)
        vm.assignRepeatCount(3)
        vm.addBlockFromPalette(LoopPaletteBlockType.STEP_FORWARD)

        vm.stepProgram()
        assertEquals(MazeCoord(0, 1), vm.uiState.value.robotCoord)
        assertEquals(1, vm.uiState.value.currentIteration)
        assertTrue(vm.uiState.value.isStepping)

        vm.stepProgram()
        assertEquals(MazeCoord(0, 2), vm.uiState.value.robotCoord)
        assertEquals(2, vm.uiState.value.currentIteration)

        vm.stepProgram()
        advanceUntilIdle()
        assertEquals(MazeCoord(0, 3), vm.uiState.value.robotCoord)
        assertFalse(vm.uiState.value.isStepping)
        assertFalse(vm.uiState.value.stage2Completed)
        assertEquals(FeedbackTone.WARNING, vm.uiState.value.feedback?.tone)
    }

    @Test
    fun nestUnnestReorderRemoveAndReset_workCorrectly() = runTest {
        val vm = createVm()

        vm.addBlockFromPalette(LoopPaletteBlockType.REPEAT)
        val repeatId = vm.uiState.value.program.first().id

        // Insert top-level step forward and turn right, then reorder and nest/unnest
        vm.setInsertTarget(Stage2InsertTarget.TopLevel)
        vm.addBlockFromPalette(LoopPaletteBlockType.STEP_FORWARD)
        vm.addBlockFromPalette(LoopPaletteBlockType.TURN_RIGHT)

        val stepId = vm.uiState.value.program[1].id
        val turnId = vm.uiState.value.program[2].id

        vm.moveBlockUp(turnId)
        assertEquals(turnId, vm.uiState.value.program[1].id)

        vm.nestExistingBlock(stepId, repeatId)
        val repeatAfterNest = vm.uiState.value.program.first() as LoopProgramBlock.RepeatBlock
        assertEquals(1, repeatAfterNest.body.size)
        assertEquals(stepId, repeatAfterNest.body.first().id)

        // Toggle turn direction via replaceBlock (Blockly dropdown)
        vm.replaceBlock(turnId, LoopPaletteBlockType.TURN_LEFT)
        assertTrue(vm.uiState.value.program[1] is LoopProgramBlock.TurnLeftBlock)

        // Move existing block back inside repeat at index 0
        vm.moveExistingBlockTo(turnId, Stage2InsertTarget.InsideRepeat(repeatId), insertIndex = 0)
        val repeatAfterMove = vm.uiState.value.program.first() as LoopProgramBlock.RepeatBlock
        assertEquals(listOf(turnId, stepId), repeatAfterMove.body.map { it.id })

        vm.unnestExistingBlock(stepId)
        val repeatAfterUnnest = vm.uiState.value.program.first() as LoopProgramBlock.RepeatBlock
        assertEquals(listOf(turnId), repeatAfterUnnest.body.map { it.id })

        vm.removeBlock(turnId)
        assertEquals(2, vm.uiState.value.program.size)

        vm.setMode(LoopMode.PRACTICE)
        assertEquals(LoopMode.PRACTICE, vm.uiState.value.mode)

        vm.resetPuzzle()
        assertTrue(vm.uiState.value.program.isEmpty())
        assertEquals(MazeCoord(0, 0), vm.uiState.value.robotCoord)
        assertEquals(0, vm.uiState.value.robotFacingDegrees)
    }
}