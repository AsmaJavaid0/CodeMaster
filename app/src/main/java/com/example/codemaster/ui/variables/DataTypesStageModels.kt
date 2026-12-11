package com.example.codemaster.ui.variables

import androidx.compose.ui.graphics.Color

/**
 * The four data types taught in Stage 2 of the Variables level.
 */
enum class DataTypeBox(
    val typeName: String,
    val shortDescription: String,
    val explanation: String,
    val containerColor: Color,
    val accentColor: Color
) {
    INT(
        typeName = "int",
        shortDescription = "Whole numbers",
        explanation = "Stores whole numbers, e.g. 25, 100.",
        containerColor = Color(0xFFEAF3FF),
        accentColor = Color(0xFF4A90E2)
    ),
    FLOAT(
        typeName = "float",
        shortDescription = "Decimal numbers",
        explanation = "Stores decimal numbers, e.g. 3.5, 9.8.",
        containerColor = Color(0xFFFFF5D6),
        accentColor = Color(0xFFE69F22)
    ),
    BOOL(
        typeName = "bool",
        shortDescription = "True or False",
        explanation = "Stores True or False values.",
        containerColor = Color(0xFFEAF8EC),
        accentColor = Color(0xFF55B95F)
    ),
    STRING(
        typeName = "string",
        shortDescription = "Text",
        explanation = "Stores text, e.g. \"Ali\", \"Hello\".",
        containerColor = Color(0xFFF3EDFE),
        accentColor = Color(0xFF9C7CE8)
    )
}

/**
 * Visual variant for a draggable data value card.
 */
enum class DataValueKind {
    TEXT,
    BOOL_TRUE,
    BOOL_FALSE
}

/**
 * Represents one of the eight draggable value cards in Stage 2.
 */
data class DataValueCard(
    val id: Int,
    val label: String,
    val expectedType: DataTypeBox,
    val kind: DataValueKind = DataValueKind.TEXT
)

/**
 * Returns the eight draggable value cards for Stage 2.
 */
fun defaultDataValueCards(): List<DataValueCard> = listOf(
    DataValueCard(id = 1, label = "25", expectedType = DataTypeBox.INT),
    DataValueCard(id = 2, label = "100", expectedType = DataTypeBox.INT),
    DataValueCard(id = 3, label = "3.5", expectedType = DataTypeBox.FLOAT),
    DataValueCard(id = 4, label = "9.8", expectedType = DataTypeBox.FLOAT),
    DataValueCard(id = 5, label = "true", expectedType = DataTypeBox.BOOL, kind = DataValueKind.BOOL_TRUE),
    DataValueCard(id = 6, label = "false", expectedType = DataTypeBox.BOOL, kind = DataValueKind.BOOL_FALSE),
    DataValueCard(id = 7, label = "\"Ali\"", expectedType = DataTypeBox.STRING),
    DataValueCard(id = 8, label = "\"Hello\"", expectedType = DataTypeBox.STRING)
)
