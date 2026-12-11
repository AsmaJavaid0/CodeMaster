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
class LoopsStageViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeLoopsProgressStore : LoopsProgressStore {
        private var coins = 0
        private var stage1Completed = false
        private var stage1Stars = 0
        private var highestUnlocked = 1
        private val badges = mutableSetOf<String>()
        private val claimedStages = mutableSetOf<Int>()

        override fun loadProgress(): LoopsProgressSnapshot = LoopsProgressSnapshot(
            coins = coins,
            stage1Completed = stage1Completed,
            stage1Stars = stage1Stars,
            highestUnlockedStage = highestUnlocked,
            unlockedBadges = badges.toSet(),
            stage1RewardClaimed = 1 in claimedStages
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
            if (stageNumber == 1) {
                stage1Completed = true
                stage1Stars = maxOf(stage1Stars, stars)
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

    private fun createViewModel(store: LoopsProgressStore = FakeLoopsProgressStore()): LoopsStageViewModel =
        LoopsStageViewModel(
            progressStore = store,
            stepDelayMs = 0L,
            completionDelayMs = 0L
        )

    @Test
    fun runWithoutSelection_promptsUserAndDoesNotMoveRobot() = runTest {
        val vm = createViewModel()
        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(0, state.robotPosition)
        assertFalse(state.stage1Completed)
        assertNotNull(state.feedback)
        assertEquals(FeedbackTone.INFO, state.feedback?.tone)
    }

    @Test
    fun runWithTwo_stopsBeforeFlagAndDoesNotAwardCompletion() = runTest {
        val store = FakeLoopsProgressStore()
        val vm = createViewModel(store)

        vm.selectRepeatCount(2)
        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(2, state.robotPosition)
        assertEquals(2, state.currentIteration)
        assertFalse(state.stage1Completed)
        assertFalse(state.showCompletionScreen)
        assertEquals(0, state.coins)
        assertEquals(FeedbackTone.WARNING, state.feedback?.tone)
    }

    @Test
    fun runWithFourAndFive_detectsExtraMovementAndShowsErrorFeedback() = runTest {
        listOf(4, 5).forEach { count ->
            val vm = createViewModel()
            vm.selectRepeatCount(count)
            vm.runProgram()
            advanceUntilIdle()

            val state = vm.uiState.value
            assertTrue(state.isOvershot)
            assertEquals(4, state.robotPosition)
            assertFalse(state.stage1Completed)
            assertFalse(state.showCompletionScreen)
            assertEquals(FeedbackTone.ERROR, state.feedback?.tone)
        }
    }

    @Test
    fun stepWithThree_executesOneMovementPerStepAndCompletesOnThirdStep() = runTest {
        val store = FakeLoopsProgressStore()
        val vm = createViewModel(store)

        vm.selectRepeatCount(3)

        vm.stepProgram()
        assertEquals(1, vm.uiState.value.robotPosition)
        assertEquals(1, vm.uiState.value.currentIteration)
        assertTrue(vm.uiState.value.isStepping)
        assertFalse(vm.uiState.value.stage1Completed)

        vm.stepProgram()
        assertEquals(2, vm.uiState.value.robotPosition)
        assertEquals(2, vm.uiState.value.currentIteration)
        assertTrue(vm.uiState.value.isStepping)
        assertFalse(vm.uiState.value.stage1Completed)

        vm.stepProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(3, state.robotPosition)
        assertEquals(3, state.currentIteration)
        assertFalse(state.isStepping)
        assertTrue(state.stage1Completed)
        assertTrue(state.showCompletionScreen)
        assertEquals(10, state.coins)
        assertEquals(2, state.highestUnlockedStage)
        assertTrue("Loop Starter" in state.unlockedBadges)
    }

    @Test
    fun replayAndRestart_preventsDuplicateCoinAndBadgeRewards() = runTest {
        val store = FakeLoopsProgressStore()
        val firstVm = createViewModel(store)

        firstVm.selectRepeatCount(3)
        firstVm.runProgram()
        advanceUntilIdle()

        assertEquals(10, firstVm.uiState.value.coins)
        assertEquals(true, firstVm.uiState.value.completionResult?.isFirstCompletion)
        assertEquals(10, firstVm.uiState.value.completionResult?.newlyAwardedCoins)
        assertEquals("Loop Starter", firstVm.uiState.value.completionResult?.newlyUnlockedBadge)

        // Simulate app restart by creating a new ViewModel backed by the same persisted store
        val restartedVm = createViewModel(store)
        assertEquals(10, restartedVm.uiState.value.coins)
        assertTrue(restartedVm.uiState.value.stage1Completed)
        assertEquals(3, restartedVm.uiState.value.stage1Stars)
        assertEquals(2, restartedVm.uiState.value.highestUnlockedStage)
        assertTrue("Loop Starter" in restartedVm.uiState.value.unlockedBadges)

        // Replay Stage 1 with 3 repetitions
        restartedVm.selectRepeatCount(3)
        restartedVm.runProgram()
        advanceUntilIdle()

        assertEquals(10, restartedVm.uiState.value.coins)
        assertEquals(false, restartedVm.uiState.value.completionResult?.isFirstCompletion)
        assertEquals(0, restartedVm.uiState.value.completionResult?.newlyAwardedCoins)
        assertNull(restartedVm.uiState.value.completionResult?.newlyUnlockedBadge)
    }

    @Test
    fun resetAndModeSwitching_restoreStateCleanly() = runTest {
        val vm = createViewModel()

        vm.setMode(LoopMode.PRACTICE)
        assertEquals(LoopMode.PRACTICE, vm.uiState.value.mode)

        vm.selectRepeatCount(4)
        vm.runProgram()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isOvershot)

        vm.resetPuzzle()
        val resetState = vm.uiState.value
        assertNull(resetState.selectedRepeatCount)
        assertEquals(0, resetState.robotPosition)
        assertEquals(setOf(0), resetState.visitedTiles)
        assertEquals(0, resetState.currentIteration)
        assertFalse(resetState.isOvershot)
        assertNull(resetState.feedback)
        assertFalse(resetState.showCompletionScreen)
    }
}
