package com.example.codemaster.ui.loops

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.codemaster.ui.variables.VariablesStageActivity
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoopsStageScreenTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun clearLoopsPrefs() {
        context.getSharedPreferences("codemaster_loops_progress", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun tapAndDragModesControlsAndAllAnswers_workEndToEndWithPersistence() {
        ActivityScenario.launch(LoopsStageActivity::class.java).use { scenario ->
            composeRule.waitForIdle()

            // Initial UI checks (info card hidden until icon is clicked)
            composeRule.onNodeWithText("Loops").assertIsDisplayed()
            composeRule.onNodeWithText("Stage 1 of 5 • Repeat It!").assertIsDisplayed()
            composeRule.onNodeWithTag("loops_coins_value").assertIsDisplayed()

            // Open attractive info card via icon button and verify all stage info
            composeRule.onNodeWithTag("loops_stage_info_button").performClick()
            composeRule.onNodeWithText("Mission: Help the robot reach the green flag.").assertIsDisplayed()
            composeRule.onNodeWithText("REWARD").assertIsDisplayed()
            composeRule.onNodeWithText("Got it, let's code!").performClick()

            // Switch Learn -> Practice -> Learn
            composeRule.onNodeWithText("Practice").performClick()
            composeRule.onNodeWithText("Learn").performClick()

            // Open and dismiss Hint
            composeRule.onNodeWithText("Hint").performScrollTo().performClick()
            composeRule.onNodeWithText("Robot Hint").assertIsDisplayed()
            composeRule.onNodeWithText("Got it!").performClick()

            // Test answer 2 via tap -> Run -> stopped before flag
            composeRule.onNodeWithTag("number_chip_2").performScrollTo().performClick()
            composeRule.onNodeWithText("Iteration: 0 / 2").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Run").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                composeRule.onAllNodesWithText("Stopped before the flag!").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("Iteration: 2 / 2").assertIsDisplayed()

            // Test answer 4 via tap -> Run -> extra movement detected
            composeRule.onNodeWithTag("number_chip_4").performScrollTo().performClick()
            composeRule.onNodeWithText("Run").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 6_000L) {
                composeRule.onAllNodesWithText("Extra movement detected!").fetchSemanticsNodes().isNotEmpty()
            }

            // Test answer 5 via tap -> Run -> extra movement detected
            composeRule.onNodeWithTag("number_chip_5").performScrollTo().performClick()
            composeRule.onNodeWithText("Run").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 6_000L) {
                composeRule.onAllNodesWithText("Extra movement detected!").fetchSemanticsNodes().isNotEmpty()
            }

            // Test Reset restores puzzle & robot state
            composeRule.onNodeWithText("Reset").performScrollTo().performClick()
            composeRule.onNodeWithText("Drop").assertIsDisplayed()
            composeRule.onNodeWithText("Iteration: 0 / ?").assertIsDisplayed()

            // Test real drag-and-drop of number 3 into the Drop slot
            val slotBounds = composeRule.onNodeWithTag("loop_drop_slot")
                .performScrollTo()
                .fetchSemanticsNode()
                .boundsInRoot
            val chipNode = composeRule.onNodeWithTag("number_chip_3").performScrollTo()
            val chipBounds = chipNode.fetchSemanticsNode().boundsInRoot

            chipNode.performTouchInput {
                swipe(
                    start = center,
                    end = center + (slotBounds.center - chipBounds.center),
                    durationMillis = 350L
                )
            }
            composeRule.waitForIdle()
            // Verify Stage 1 step/completion path
            composeRule.onNodeWithText("Iteration: 0 / 3").performScrollTo().assertIsDisplayed()

            // Test Step executes one movement at a time (3 steps -> completion)
            composeRule.onNodeWithText("Step").performScrollTo().performClick()
            composeRule.onNodeWithText("Iteration: 1 / 3").assertIsDisplayed()

            composeRule.onNodeWithText("Step").performScrollTo().performClick()
            composeRule.onNodeWithText("Iteration: 2 / 3").assertIsDisplayed()

            composeRule.onNodeWithText("Step").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                composeRule.onAllNodesWithText("STAGE 1 COMPLETE!").fetchSemanticsNodes().isNotEmpty()
            }

            // Verify Completion screen elements
            composeRule.onNodeWithText("You made a loop!").assertIsDisplayed()
            composeRule.onNodeWithText("+ 10").assertIsDisplayed()
            composeRule.onNodeWithText("Loop Starter").assertIsDisplayed()
            composeRule.onNodeWithText("Repeat 3 times beat writing the step 3 times.").assertIsDisplayed()
            composeRule.onNodeWithText("Next stage").assertIsDisplayed()
        }

        // Simulate app restart by launching a brand new ActivityScenario
        ActivityScenario.launch(LoopsStageActivity::class.java).use {
            composeRule.waitForIdle()
            // Coins should persist as 10 after restart
            composeRule.onNodeWithText("10").assertIsDisplayed()

            // Replay Stage 1 with 3 -> Run -> verify no duplicate coins awarded
            composeRule.onNodeWithTag("loops_stepper_stage_1").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("number_chip_3").performScrollTo().performClick()
            composeRule.onNodeWithText("Run").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 6_000L) {
                composeRule.onAllNodesWithText("STAGE 1 COMPLETE!").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("+ 0").assertIsDisplayed()
            composeRule.onNodeWithText("Already claimed").assertIsDisplayed()

            val prefs = context.getSharedPreferences("codemaster_loops_progress", Context.MODE_PRIVATE)
            assertEquals(10, prefs.getInt("default_coins", 0))
            assertEquals(2, prefs.getInt("default_highest_unlocked_stage", 1))
        }
    }

    @Test
    fun stage2ShrinkTheCode_dragDropNestingExecutionAndRewards_workEndToEnd() {
        // Pre-mark Stage 1 completed with 10 coins so Stage 2 opens directly
        context.getSharedPreferences("codemaster_loops_progress", Context.MODE_PRIVATE)
            .edit()
            .putInt("default_coins", 10)
            .putBoolean("default_stage_1_completed", true)
            .putInt("default_stage_1_stars", 3)
            .putBoolean("default_stage_1_reward_claimed", true)
            .putInt("default_highest_unlocked_stage", 2)
            .putStringSet("default_unlocked_badges", setOf("Loop Starter"))
            .commit()

        ActivityScenario.launch(LoopsStageActivity::class.java).use {
            composeRule.waitForIdle()

            // Verify Stage 2 header, info card popup, LONG CODE, and Learn/Practice modes
            composeRule.onNodeWithText("Stage 2 of 5 • Shrink the Code!").assertIsDisplayed()
            composeRule.onNodeWithTag("loops_stage_info_button").performClick()
            composeRule.onNodeWithText("Mission: Make the robot walk 6 steps using as few blocks as possible.").assertIsDisplayed()
            composeRule.onNodeWithText("Got it, let's code!").performClick()
            composeRule.onNodeWithText("LONG CODE").assertIsDisplayed()
            composeRule.onNodeWithText("SHORT CODE").assertIsDisplayed()
            composeRule.onNodeWithText("10").assertIsDisplayed()

            composeRule.onNodeWithText("Practice").performClick()
            composeRule.onNodeWithText("Learn").performClick()

            // Incorrect program: turn right -> step forward -> off-path feedback
            composeRule.onNodeWithTag("palette_turn_right").performScrollTo().performClick()
            composeRule.onNodeWithTag("palette_step_forward").performScrollTo().performClick()
            composeRule.onNodeWithText("Run").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                composeRule.onAllNodesWithText("Turned off the straight path!").fetchSemanticsNodes().isNotEmpty()
            }

            // Reset restores empty SHORT CODE and robot at 0
            composeRule.onNodeWithText("Reset").performScrollTo().performClick()
            composeRule.onNodeWithText("0 blocks").assertIsDisplayed()

            // Drag repeat block from palette into SHORT CODE workspace
            val repeatChip = composeRule.onNodeWithTag("palette_repeat").performScrollTo()
            composeRule.waitForIdle()
            val workspaceBounds = composeRule.onNodeWithTag("stage2_short_code_workspace", useUnmergedTree = true)
                .fetchSemanticsNode()
                .boundsInRoot
            val repeatBounds = repeatChip.fetchSemanticsNode().boundsInRoot
            repeatChip.performTouchInput {
                swipe(
                    start = center,
                    end = center + (workspaceBounds.center - repeatBounds.center),
                    durationMillis = 320L
                )
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithText("1 block").assertIsDisplayed()

            // Drag number 6 into repeat count slot
            val chip6 = composeRule.onNodeWithTag("palette_number_6").performScrollTo()
            composeRule.waitForIdle()
            val countSlotBounds = composeRule.onNodeWithTag("stage2_repeat_count_slot_1", useUnmergedTree = true)
                .fetchSemanticsNode()
                .boundsInRoot
            val chip6Bounds = chip6.fetchSemanticsNode().boundsInRoot
            chip6.performTouchInput {
                swipe(
                    start = center,
                    end = center + (countSlotBounds.center - chip6Bounds.center),
                    durationMillis = 320L
                )
            }
            composeRule.waitForIdle()

            // Drag step forward inside repeat body (block nesting)
            val stepChip = composeRule.onNodeWithTag("palette_step_forward").performScrollTo()
            composeRule.waitForIdle()
            val bodyBounds = composeRule.onNodeWithTag("stage2_repeat_body_1", useUnmergedTree = true)
                .fetchSemanticsNode()
                .boundsInRoot
            val stepChipBounds = stepChip.fetchSemanticsNode().boundsInRoot
            stepChip.performTouchInput {
                swipe(
                    start = center,
                    end = center + (bodyBounds.center - stepChipBounds.center),
                    durationMillis = 320L
                )
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithText("2 blocks").assertIsDisplayed()

            // Test Step once then Run remaining steps to completion
            composeRule.onNodeWithText("Step").performScrollTo().performClick()
            composeRule.onNodeWithText("Loop: 1 / 6").performScrollTo().assertIsDisplayed()

            composeRule.onNodeWithText("Run").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 8_000L) {
                composeRule.onAllNodesWithText("STAGE 2 COMPLETE!").fetchSemanticsNodes().isNotEmpty()
            }

            // Verify Stage 2 Completion screen
            composeRule.onNodeWithText("Short and smart!").assertIsDisplayed()
            composeRule.onNodeWithText("+ 20").assertIsDisplayed()
            composeRule.onNodeWithText("Code Shrinker").assertIsDisplayed()
            composeRule.onNodeWithText("6 blocks became 2. Fewer blocks means fewer mistakes.").assertIsDisplayed()
            composeRule.onNodeWithText("Next stage").performScrollTo().assertIsDisplayed()
        }

        // Verify persistence and Stage 3 unlock after restart, and no duplicate reward on replay
        ActivityScenario.launch(LoopsStageActivity::class.java).use {
            composeRule.waitForIdle()
            val prefs = context.getSharedPreferences("codemaster_loops_progress", Context.MODE_PRIVATE)
            assertEquals(30, prefs.getInt("default_coins", 0))
            assertEquals(3, prefs.getInt("default_highest_unlocked_stage", 1))
            assertEquals(3, prefs.getInt("default_stage_2_stars", 0))
        }
    }

    @Test
    fun variablesStageActivity_stillLaunchesAndDisplaysCorrectly() {
        ActivityScenario.launch(VariablesStageActivity::class.java).use {
            composeRule.waitForIdle()
            composeRule.onNodeWithText("The Storage Boxes!").assertIsDisplayed()
            composeRule.onNodeWithText("Variables").assertIsDisplayed()
        }
    }
}
