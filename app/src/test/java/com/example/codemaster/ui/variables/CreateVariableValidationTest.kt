package com.example.codemaster.ui.variables

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CreateVariableValidationTest {

    @Test
    fun `valid variable names pass`() {
        assertNull(validateVariableName("score", emptyList()))
        assertNull(validateVariableName("robotName", listOf("score")))
        assertNull(validateVariableName("_speed_1", listOf("score")))
    }

    @Test
    fun `invalid variable names are rejected`() {
        assertNotNull(validateVariableName("", emptyList()))
        assertNotNull(validateVariableName("1score", emptyList()))
        assertNotNull(validateVariableName("my score", emptyList()))
        assertNotNull(validateVariableName("score!", emptyList()))
        assertNotNull(validateVariableName("int", emptyList()))
        assertNotNull(validateVariableName("true", emptyList()))
        assertNotNull(validateVariableName("score", listOf("score")))
    }

    @Test
    fun `int validation accepts whole numbers and rejects decimals or letters`() {
        assertEquals("10" to null, validateVariableValue(VariableDataType.INT, "10"))
        assertEquals("-5" to null, validateVariableValue(VariableDataType.INT, " -5 "))
        assertNotNull(validateVariableValue(VariableDataType.INT, "2.5").second)
        assertNotNull(validateVariableValue(VariableDataType.INT, "abc").second)
        assertNotNull(validateVariableValue(VariableDataType.INT, "").second)
    }

    @Test
    fun `float validation accepts decimals and numbers and rejects letters`() {
        assertEquals("2.5" to null, validateVariableValue(VariableDataType.FLOAT, "2.5"))
        assertEquals("5" to null, validateVariableValue(VariableDataType.FLOAT, "5"))
        assertNotNull(validateVariableValue(VariableDataType.FLOAT, "2.5f").second)
        assertNotNull(validateVariableValue(VariableDataType.FLOAT, "hello").second)
    }

    @Test
    fun `string validation accepts text and rejects blank`() {
        assertEquals("Bolt" to null, validateVariableValue(VariableDataType.STRING, "Bolt"))
        assertEquals("Hello World" to null, validateVariableValue(VariableDataType.STRING, "\"Hello World\""))
        assertNotNull(validateVariableValue(VariableDataType.STRING, "   ").second)
    }

    @Test
    fun `bool validation normalizes case and rejects other values`() {
        assertEquals("true" to null, validateVariableValue(VariableDataType.BOOL, "TRUE"))
        assertEquals("false" to null, validateVariableValue(VariableDataType.BOOL, " False "))
        assertNotNull(validateVariableValue(VariableDataType.BOOL, "yes").second)
        assertNotNull(validateVariableValue(VariableDataType.BOOL, "1").second)
    }

    @Test
    fun `mission validation enforces expected data type`() {
        val missions = defaultVariableMissions()
        val mission1 = missions[0] // string
        val mission2 = missions[1] // int

        assertNotNull(validateMissionVariable(mission1, null, "playerName", "Alex", emptyList()).second)
        assertNotNull(validateMissionVariable(mission1, VariableDataType.INT, "playerName", "10", emptyList()).second)
        assertEquals("Alex" to null, validateMissionVariable(mission1, VariableDataType.STRING, "playerName", "Alex", emptyList()))

        assertNotNull(validateMissionVariable(mission2, VariableDataType.FLOAT, "prize", "10.5", emptyList()).second)
        assertEquals("100" to null, validateMissionVariable(mission2, VariableDataType.INT, "prize", "100", listOf("playerName")))
    }
}
