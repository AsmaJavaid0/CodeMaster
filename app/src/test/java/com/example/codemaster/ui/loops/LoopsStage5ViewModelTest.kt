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
class LoopsStage5ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeHeroProgressStore : LoopsProgressStore {
        private var coins = 100
        private var stage5Completed = false
        private var stage5Stars = 0
        private var highestUnlocked = 5
        private val badges = mutableSetOf("Loop Starter", "Code Shrinker", "Treasure Collector", "Pattern Painter")
        private val claimedStages = mutableSetOf(1, 2, 3, 4)

        override fun loadProgress(): LoopsProgressSnapshot = LoopsProgressSnapshot(
            coins = coins,
            stage1Completed = true,
            stage1Stars = 3,
            stage2Completed = true,
            stage2Stars = 3,
            stage3Completed = true,
            stage3Stars = 3,
            stage4Completed = true,
            stage4Stars = 3,
            stage5Completed = stage5Completed,
            stage5Stars = stage5Stars,
            highestUnlockedStage = highestUnlocked,
            unlockedBadges = badges.toSet(),
            stage1RewardClaimed = true,
            stage2RewardClaimed = true,
            stage3RewardClaimed = true,
            stage4RewardClaimed = true,
            stage5RewardClaimed = 5 in claimedStages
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
            if (stageNumber == 5) {
                stage5Completed = true
                stage5Stars = maxOf(stage5Stars, stars)
            }
            highestUnlocked = maxOf(highestUnlocked, stageNumber)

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

    private fun createVm(store: LoopsProgressStore = FakeHeroProgressStore()): LoopsStage5ViewModel =
        LoopsStage5ViewModel(
            progressStore = store,
            stepDelayMs = 0L,
            completionDelayMs = 0L
        )

    private fun buildValidBreakContinueSolution(vm: LoopsStage5ViewModel, repeatTimes: Int = 30) {
        vm.setPaletteRepeatCount(repeatTimes)
        vm.addBlockFromPalette(HeroBlockType.REPEAT)
        val repeatId = (vm.uiState.value.program.first() as HeroBlock.RepeatBlock).id
        vm.addBlockFromPalette(HeroBlockType.MOVE_FORWARD, Stage5InsertTarget.InsideRepeat(repeatId))
        vm.addBlockFromPalette(HeroBlockType.CONTINUE, Stage5InsertTarget.InsideRepeat(repeatId))
        vm.addBlockFromPalette(HeroBlockType.BREAK, Stage5InsertTarget.InsideRepeat(repeatId))
    }

    @Test
    fun repeat30WithMoveContinueBreak_stopsAt5StarsWithoutOverflowAndAwardsStage5Rewards() = runTest {
        val store = FakeHeroProgressStore()
        val vm = createVm(store)

        buildValidBreakContinueSolution(vm, repeatTimes = 30)
        assertEquals(4, vm.uiState.value.blocksUsed)

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(5, state.collectedStarsCount)
        assertEquals(MazeCoord(4, 4), state.robotCoord)
        assertEquals(24, state.stepsTaken)
        assertTrue(state.stage5Completed)
        assertTrue(state.showCompletionScreen)
        assertEquals(3, state.stage5Stars)
        assertEquals(150, state.coins)
        assertTrue("Loop Control Hero" in state.unlockedBadges)
        assertEquals(50, state.completionResult?.newlyAwardedCoins)
        assertEquals("Loop Control Hero", state.completionResult?.newlyUnlockedBadge)
    }

    @Test
    fun nestedRepeat5InsideRepeat5_collectsAll5StarsAndBreaksAtGoal() = runTest {
        val vm = createVm()
        vm.addBlockFromPalette(HeroBlockType.REPEAT) // outer 5
        val outerId = vm.uiState.value.program.first().id
        vm.addBlockFromPalette(HeroBlockType.REPEAT, Stage5InsertTarget.InsideRepeat(outerId)) // inner 5
        val innerId = ((vm.uiState.value.program.first() as HeroBlock.RepeatBlock).body.first()
            as HeroBlock.RepeatBlock).id
        vm.addBlockFromPalette(HeroBlockType.MOVE_FORWARD, Stage5InsertTarget.InsideRepeat(innerId))
        vm.addBlockFromPalette(HeroBlockType.CONTINUE, Stage5InsertTarget.InsideRepeat(innerId))
        vm.addBlockFromPalette(HeroBlockType.BREAK, Stage5InsertTarget.InsideRepeat(innerId))

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(5, state.collectedStarsCount)
        assertEquals(24, state.stepsTaken)
        assertTrue(state.stage5Completed)
        assertEquals(3, state.stage5Stars)
    }

    @Test
    fun breakAndContinueSemantics_detectOutsideLoopEarlyBreakSkippedMovesAndMissingControls() {
        // Control outside loop
        val breakOutside = listOf(HeroBlock.BreakBlock(1))
        assertTrue(LoopControlHeroEngine.executeAll(breakOutside).second is HeroOutcome.ControlOutsideLoop)

        // Break without continue exits on iteration 1
        val earlyBreak = listOf(
            HeroBlock.RepeatBlock(
                id = 1,
                times = 25,
                body = listOf(HeroBlock.MoveForwardBlock(2), HeroBlock.BreakBlock(3))
            )
        )
        val (earlySteps, earlyOutcome) = LoopControlHeroEngine.executeAll(earlyBreak)
        assertEquals(2, earlySteps.size) // 1 move + 1 break
        assertTrue(earlyOutcome is HeroOutcome.BrokeTooEarly)

        // Continue placed before move forward skips movement
        val continueBeforeMove = listOf(
            HeroBlock.RepeatBlock(
                id = 1,
                times = 5,
                body = listOf(HeroBlock.ContinueBlock(2), HeroBlock.MoveForwardBlock(3))
            )
        )
        assertTrue(
            LoopControlHeroEngine.executeAll(continueBeforeMove).second is HeroOutcome.ContinueSkippedMoves
        )

        // Walking 25 times without break goes out of bounds
        val walkPastGrid = listOf(
            HeroBlock.RepeatBlock(
                id = 1,
                times = 25,
                body = listOf(HeroBlock.MoveForwardBlock(2))
            )
        )
        assertTrue(LoopControlHeroEngine.executeAll(walkPastGrid).second is HeroOutcome.OutOfBounds)
    }

    @Test
    fun stepProgramAndReset_advancesStarCollectionAndRestoresState() = runTest {
        val vm = createVm()
        buildValidBreakContinueSolution(vm, repeatTimes = 25)

        // Step 1: move forward -> (0,1) empty
        vm.stepProgram()
        assertEquals(MazeCoord(0, 1), vm.uiState.value.robotCoord)
        assertEquals(0, vm.uiState.value.collectedStarsCount)
        assertTrue(vm.uiState.value.isStepping)

        // Step 2: continue -> skips break, stays on iteration 1
        vm.stepProgram()

        // Step 3: move forward -> (0,2) Star #1 collected!
        vm.stepProgram()
        assertEquals(MazeCoord(0, 2), vm.uiState.value.robotCoord)
        assertEquals(1, vm.uiState.value.collectedStarsCount)

        // Reset restores robot to (0,0) and clears stars while keeping blocks
        vm.resetPuzzle()
        val resetState = vm.uiState.value
        assertEquals(MazeCoord(0, 0), resetState.robotCoord)
        assertEquals(0, resetState.collectedStarsCount)
        assertFalse(resetState.isStepping)
        assertEquals(4, resetState.blocksUsed)
    }

    @Test
    fun replayAfterRestart_preventsDuplicateCoinsAndBadgeRewards() = runTest {
        val store = FakeHeroProgressStore()
        val vm = createVm(store)
        buildValidBreakContinueSolution(vm)
        vm.runProgram()
        advanceUntilIdle()
        assertEquals(150, vm.uiState.value.coins)

        val restarted = createVm(store)
        assertEquals(150, restarted.uiState.value.coins)
        assertTrue(restarted.uiState.value.stage5Completed)

        buildValidBreakContinueSolution(restarted)
        restarted.runProgram()
        advanceUntilIdle()

        assertEquals(150, restarted.uiState.value.coins)
        assertEquals(false, restarted.uiState.value.completionResult?.isFirstCompletion)
        assertEquals(0, restarted.uiState.value.completionResult?.newlyAwardedCoins)
        assertNull(restarted.uiState.value.completionResult?.newlyUnlockedBadge)
    }
}
