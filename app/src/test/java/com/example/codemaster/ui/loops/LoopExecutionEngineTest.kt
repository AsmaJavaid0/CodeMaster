package com.example.codemaster.ui.loops

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoopExecutionEngineTest {

    private val engine = LoopExecutionEngine()
    private val stage1Spec = LoopStageSpec()

    @Test
    fun createSession_returnsNullWhenRepeatCountMissing() {
        val session = engine.createSession(RepeatLoopBlock(repeatCount = null), stage1Spec)
        assertNull(session)
    }

    @Test
    fun executeAll_withTwoRepetitions_stopsBeforeGoalFlag() {
        val result = engine.executeAll(RepeatLoopBlock(repeatCount = 2), stage1Spec)
        assertNotNull(result)
        val (steps, outcome) = result!!

        assertEquals(2, steps.size)
        assertEquals(1, steps[0].toPosition)
        assertEquals(2, steps[1].toPosition)
        assertTrue(outcome is LoopExecutionOutcome.StoppedShort)
        val stopped = outcome as LoopExecutionOutcome.StoppedShort
        assertEquals(2, stopped.finalPosition)
        assertEquals(3, stopped.goalPosition)
        assertEquals(2, stopped.executedIterations)
    }

    @Test
    fun executeAll_withThreeRepetitions_succeedsAtGoalFlag() {
        val result = engine.executeAll(RepeatLoopBlock(repeatCount = 3), stage1Spec)
        assertNotNull(result)
        val (steps, outcome) = result!!

        assertEquals(3, steps.size)
        assertEquals(listOf(1, 2, 3), steps.map { it.toPosition })
        assertTrue(steps.none { it.isOvershoot })
        assertTrue(outcome is LoopExecutionOutcome.Success)
        val success = outcome as LoopExecutionOutcome.Success
        assertEquals(3, success.finalPosition)
        assertEquals(3, success.executedIterations)
    }

    @Test
    fun executeAll_withFourAndFiveRepetitions_detectsExtraMovementAndStops() {
        listOf(4, 5).forEach { count ->
            val result = engine.executeAll(RepeatLoopBlock(repeatCount = count), stage1Spec)
            assertNotNull(result)
            val (steps, outcome) = result!!

            assertEquals(4, steps.size)
            assertTrue(steps.last().isOvershoot)
            assertEquals(4, steps.last().toPosition)
            assertTrue(outcome is LoopExecutionOutcome.Overshot)
            val overshot = outcome as LoopExecutionOutcome.Overshot
            assertEquals(count, overshot.requestedIterations)
            assertEquals(4, overshot.executedIterations)
            assertEquals(3, overshot.goalPosition)
        }
    }

    @Test
    fun stepByStepSession_advancesOneMovementPerCall() {
        val session = engine.createSession(RepeatLoopBlock(repeatCount = 3), stage1Spec)!!

        val step1 = session.nextStep()!!
        assertEquals(1, step1.iterationNumber)
        assertEquals(1, step1.toPosition)
        assertFalse(session.isFinished)

        val step2 = session.nextStep()!!
        assertEquals(2, step2.iterationNumber)
        assertEquals(2, step2.toPosition)
        assertFalse(session.isFinished)

        val step3 = session.nextStep()!!
        assertEquals(3, step3.iterationNumber)
        assertEquals(3, step3.toPosition)
        assertTrue(session.isFinished)
        assertTrue(step3.outcomeIfFinished is LoopExecutionOutcome.Success)
        assertNull(session.nextStep())
    }
}
