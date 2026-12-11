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
class LoopsStage3ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeTreasureProgressStore : LoopsProgressStore {
        private var coins = 30
        private var stage1Completed = true
        private var stage2Completed = true
        private var stage3Completed = false
        private var stage3Stars = 0
        private var highestUnlocked = 3
        private val badges = mutableSetOf("Loop Starter", "Code Shrinker")
        private val claimedStages = mutableSetOf(1, 2)

        override fun loadProgress(): LoopsProgressSnapshot = LoopsProgressSnapshot(
            coins = coins,
            stage1Completed = stage1Completed,
            stage1Stars = 3,
            stage2Completed = stage2Completed,
            stage2Stars = 3,
            stage3Completed = stage3Completed,
            stage3Stars = stage3Stars,
            highestUnlockedStage = highestUnlocked,
            unlockedBadges = badges.toSet(),
            stage1RewardClaimed = true,
            stage2RewardClaimed = true,
            stage3RewardClaimed = 3 in claimedStages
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
            if (stageNumber == 3) {
                stage3Completed = true
                stage3Stars = maxOf(stage3Stars, stars)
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
        store: LoopsProgressStore = FakeTreasureProgressStore(),
        rewardGenerator: () -> Int = { 10 }
    ): LoopsStage3ViewModel = LoopsStage3ViewModel(
        progressStore = store,
        stepDelayMs = 0L,
        completionDelayMs = 0L,
        rewardGenerator = rewardGenerator
    )

    @Test
    fun brokenStarterProgram_hitsInfiniteLoopProtectionWithoutAwardingCompletion() = runTest {
        val store = FakeTreasureProgressStore()
        val vm = createVm(store = store, rewardGenerator = { 12 })

        // Starter program has while coins < 100 { Dig for coins } + Finish mission, missing Add found coins to total
        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(0, state.gold)
        assertEquals(25, state.digsCount)
        assertFalse(state.chestOpened)
        assertFalse(state.stage3Completed)
        assertFalse(state.showCompletionScreen)
        assertEquals(FeedbackTone.ERROR, state.feedback?.tone)
        assertTrue(state.feedback?.title?.contains("Infinite loop") == true)
    }

    @Test
    fun fixingBrokenStarterProgram_collectsAtLeast100GoldOpensChestAndUnlocksStage4() = runTest {
        val store = FakeTreasureProgressStore()
        val rolls = listOf(5, 15, 10, 12, 8, 14, 11, 9, 13, 7)
        var rollIdx = 0
        val vm = createVm(store = store) {
            val value = rolls[rollIdx % rolls.size]
            rollIdx++
            value
        }

        // Fix starter program by adding `coins += found` inside while loop (id = 1)
        vm.addBlockFromPalette(
            type = TreasureBlockType.ADD_FOUND_COINS,
            explicitTarget = TreasureInsertTarget.InsideWhile(1)
        )
        assertEquals(4, vm.uiState.value.blocksUsed)

        vm.runProgram()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.gold >= 100)
        assertEquals(104, state.gold)
        assertEquals(10, state.digsCount)
        assertTrue(state.chestOpened)
        assertEquals(state.spec.chestCoord, state.robotCoord)
        assertTrue(state.stage3Completed)
        assertTrue(state.showCompletionScreen)
        assertEquals(3, state.stage3Stars)
        assertEquals(60, state.coins)
        assertEquals(4, state.highestUnlockedStage)
        assertTrue("Treasure Collector" in state.unlockedBadges)
        assertEquals(30, state.completionResult?.newlyAwardedCoins)
        assertEquals("Treasure Collector", state.completionResult?.newlyUnlockedBadge)
    }

    @Test
    fun randomRewardsInRange5To15_alwaysTerminateWhileLoopAtOrAbove100() {
        val fixedProgram = listOf(
            TreasureBlock.WhileCoinsBelow100(
                id = 1,
                body = listOf(
                    TreasureBlock.DigForCoins(2),
                    TreasureBlock.AddFoundCoinsToTotal(3)
                )
            ),
            TreasureBlock.FinishMission(4)
        )

        repeat(20) {
            val (steps, outcome) = TreasureCollectorEngine.executeAll(fixedProgram)!!
            val digAmounts = steps
                .mapNotNull { (it.action as? TreasureStepAction.DugGold)?.foundAmount }
            assertTrue(digAmounts.isNotEmpty())
            assertTrue(digAmounts.all { it in 5..15 })
            assertTrue(outcome is TreasureOutcome.Success)
            val success = outcome as TreasureOutcome.Success
            assertTrue(success.finalGold >= 100)
        }
    }

    @Test
    fun stepProgram_executesConditionDigAddCoinsAndAutoOpensChestAt100StepByStep() = runTest {
        val vm = createVm(rewardGenerator = { 50 }) // coerced to maxDigReward = 15
        vm.addBlockFromPalette(TreasureBlockType.ADD_FOUND_COINS, TreasureInsertTarget.InsideWhile(1))

        // Step 1: check while 0 < 100 -> true
        vm.stepProgram()
        assertEquals(true, vm.uiState.value.conditionPassed)
        assertEquals(0, vm.uiState.value.gold)

        // Step 2: Dig for coins -> +15 found (coerced to 15)
        vm.stepProgram()
        assertEquals(15, vm.uiState.value.lastFoundGold)
        assertEquals(1, vm.uiState.value.digsCount)
        assertEquals(0, vm.uiState.value.gold)

        // Step 3: Add found coins to total -> gold becomes 15
        vm.stepProgram()
        assertEquals(0, vm.uiState.value.lastFoundGold)
        assertEquals(15, vm.uiState.value.gold)
        assertTrue(vm.uiState.value.isStepping)

        // Reset restores starter broken program & zeroed counters
        vm.resetPuzzle()
        val resetState = vm.uiState.value
        assertEquals(0, resetState.gold)
        assertEquals(0, resetState.digsCount)
        assertFalse(resetState.chestOpened)
        assertEquals(3, resetState.blocksUsed)
        assertEquals(resetState.spec.startCoord, resetState.robotCoord)
    }

    @Test
    fun debuggingEdgeCases_detectMissingFinishMissionAndEarlyFinishAndNothingToAdd() {
        // Add found coins to total before Dig for coins
        val addBeforeDig = listOf(
            TreasureBlock.WhileCoinsBelow100(
                id = 1,
                body = listOf(TreasureBlock.AddFoundCoinsToTotal(2), TreasureBlock.DigForCoins(3))
            )
        )
        assertTrue(TreasureCollectorEngine.executeAll(addBeforeDig) { 10 }!!.second is TreasureOutcome.NothingToAdd)

        // Finish mission inside while before reaching 100
        val earlyFinish = listOf(
            TreasureBlock.WhileCoinsBelow100(
                id = 1,
                body = listOf(
                    TreasureBlock.DigForCoins(2),
                    TreasureBlock.AddFoundCoinsToTotal(3),
                    TreasureBlock.FinishMission(4)
                )
            )
        )
        assertTrue(TreasureCollectorEngine.executeAll(earlyFinish) { 10 }!!.second is TreasureOutcome.FinishedTooEarly)

        // Missing Finish mission after collecting 100+ gold still opens chest automatically
        val missingFinish = listOf(
            TreasureBlock.WhileCoinsBelow100(
                id = 1,
                body = listOf(TreasureBlock.DigForCoins(2), TreasureBlock.AddFoundCoinsToTotal(3))
            )
        )
        val (steps, outcome) = TreasureCollectorEngine.executeAll(missingFinish) { 10 }!!
        assertTrue(outcome is TreasureOutcome.MissingFinishMission)
        assertTrue(steps.last().chestOpened)
    }

    @Test
    fun replayAndRestart_preventsDuplicateRewardsAndPreservesModes() = runTest {
        val store = FakeTreasureProgressStore()
        val firstVm = createVm(store = store, rewardGenerator = { 10 })

        firstVm.addBlockFromPalette(TreasureBlockType.ADD_FOUND_COINS, TreasureInsertTarget.InsideWhile(1))
        firstVm.runProgram()
        advanceUntilIdle()
        assertEquals(60, firstVm.uiState.value.coins)

        // Restart simulation
        val restartedVm = createVm(store = store, rewardGenerator = { 10 })
        assertEquals(60, restartedVm.uiState.value.coins)
        assertTrue(restartedVm.uiState.value.stage3Completed)
        assertEquals(4, restartedVm.uiState.value.highestUnlockedStage)
        assertTrue("Treasure Collector" in restartedVm.uiState.value.unlockedBadges)

        restartedVm.setMode(LoopMode.PRACTICE)
        assertEquals(LoopMode.PRACTICE, restartedVm.uiState.value.mode)

        restartedVm.addBlockFromPalette(TreasureBlockType.ADD_FOUND_COINS, TreasureInsertTarget.InsideWhile(1))
        restartedVm.runProgram()
        advanceUntilIdle()

        assertEquals(60, restartedVm.uiState.value.coins)
        assertEquals(false, restartedVm.uiState.value.completionResult?.isFirstCompletion)
        assertEquals(0, restartedVm.uiState.value.completionResult?.newlyAwardedCoins)
        assertNull(restartedVm.uiState.value.completionResult?.newlyUnlockedBadge)
    }
}
