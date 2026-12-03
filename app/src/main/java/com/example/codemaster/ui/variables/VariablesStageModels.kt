package com.example.codemaster.ui.variables

import androidx.compose.ui.graphics.Color

/**
 * Semantic category of a draggable value card, used to validate variable storage boxes.
 */
enum class ValueCategory {
    NAME,
    AGE,
    SCORE
}

/**
 * Represents a single draggable value card in the Variables game.
 */
data class ValueCard(
    val id: Int,
    val label: String,
    val category: ValueCategory
)

/**
 * Defines the three target storage boxes in Stage 1.
 */
enum class StorageBoxType(
    val variableName: String,
    val expectedCategory: ValueCategory,
    val containerColor: Color,
    val accentColor: Color
) {
    NAME(
        variableName = "name",
        expectedCategory = ValueCategory.NAME,
        containerColor = Color(0xFFEAF3FF),
        accentColor = Color(0xFF4A90E2)
    ),
    AGE(
        variableName = "age",
        expectedCategory = ValueCategory.AGE,
        containerColor = Color(0xFFF3EDFE),
        accentColor = Color(0xFF9C7CE8)
    ),
    SCORE(
        variableName = "score",
        expectedCategory = ValueCategory.SCORE,
        containerColor = Color(0xFFFFF5D6),
        accentColor = Color(0xFFE0A82E)
    )
}

/**
 * Visual validation state of a storage box after pressing Run.
 */
enum class BoxValidationState {
    NEUTRAL,
    CORRECT,
    INCORRECT
}

/**
 * Returns the 11 draggable value cards for Stage 1.
 */
fun defaultValueCards(): List<ValueCard> = listOf(
    ValueCard(id = 1, label = "Ali", category = ValueCategory.NAME),
    ValueCard(id = 2, label = "Sara", category = ValueCategory.NAME),
    ValueCard(id = 3, label = "Hadi", category = ValueCategory.NAME),
    ValueCard(id = 4, label = "liza", category = ValueCategory.NAME),
    ValueCard(id = 5, label = "10", category = ValueCategory.AGE),
    ValueCard(id = 6, label = "7", category = ValueCategory.AGE),
    ValueCard(id = 7, label = "22", category = ValueCategory.AGE),
    ValueCard(id = 8, label = "9", category = ValueCategory.AGE),
    ValueCard(id = 9, label = "500", category = ValueCategory.SCORE),
    ValueCard(id = 10, label = "1000", category = ValueCategory.SCORE),
    ValueCard(id = 11, label = "500", category = ValueCategory.SCORE)
)
