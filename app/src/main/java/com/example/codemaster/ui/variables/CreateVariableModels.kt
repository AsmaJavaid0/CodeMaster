package com.example.codemaster.ui.variables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Supported variable data types in Stage 4 ("Variable Creator").
 */
enum class VariableDataType(
    val typeName: String,
    val shortHint: String,
    val valuePlaceholder: String,
    val containerColor: Color,
    val accentColor: Color
) {
    INT(
        typeName = "int",
        shortHint = "Whole numbers",
        valuePlaceholder = "e.g. 100",
        containerColor = Color(0xFFEAF3FF),
        accentColor = Color(0xFF4A90E2)
    ),
    FLOAT(
        typeName = "float",
        shortHint = "Decimal numbers",
        valuePlaceholder = "e.g. 2.5",
        containerColor = Color(0xFFFFF5D6),
        accentColor = Color(0xFFE69F22)
    ),
    STRING(
        typeName = "string",
        shortHint = "Text",
        valuePlaceholder = "e.g. Alex",
        containerColor = Color(0xFFF3EDFE),
        accentColor = Color(0xFF9C7CE8)
    ),
    BOOL(
        typeName = "bool",
        shortHint = "True or False",
        valuePlaceholder = "true or false",
        containerColor = Color(0xFFEAF8EC),
        accentColor = Color(0xFF55B95F)
    )
}

/**
 * Represents a single guided mission in Stage 4.
 */
data class VariableMission(
    val number: Int,
    val title: String,
    val description: String,
    val expectedType: VariableDataType,
    val isCompulsory: Boolean,
    val icon: ImageVector,
    val wrongTypeMessage: String
)

/**
 * Returns the 5 sequential missions for Stage 4 (3 compulsory, 2 optional bonus).
 */
fun defaultVariableMissions(): List<VariableMission> = listOf(
    VariableMission(
        number = 1,
        title = "Save the Player's Name",
        description = "Your game needs to remember the player's name. Create a variable to store it!",
        expectedType = VariableDataType.STRING,
        isCompulsory = true,
        icon = Icons.Rounded.Person,
        wrongTypeMessage = "Oops! A player's name is text. Try choosing string!"
    ),
    VariableMission(
        number = 2,
        title = "Store the Prize",
        description = "The player has earned prize points! Create a variable to remember how many points the player receives.",
        expectedType = VariableDataType.INT,
        isCompulsory = true,
        icon = Icons.Rounded.EmojiEvents,
        wrongTypeMessage = "Oops! Prize points are whole numbers. Try choosing int!"
    ),
    VariableMission(
        number = 3,
        title = "Check Robot Status",
        description = "Your robot can be active or inactive. Create a variable to remember whether the robot is currently active.",
        expectedType = VariableDataType.BOOL,
        isCompulsory = true,
        icon = Icons.Rounded.SmartToy,
        wrongTypeMessage = "Oops! Robot status can only be True or False. Try choosing bool!"
    ),
    VariableMission(
        number = 4,
        title = "Set Robot Speed",
        description = "Your robot needs a speed! Create a variable to store how fast it moves.",
        expectedType = VariableDataType.FLOAT,
        isCompulsory = false,
        icon = Icons.Rounded.Speed,
        wrongTypeMessage = "Oops! Robot speed can have decimal numbers. Try choosing float!"
    ),
    VariableMission(
        number = 5,
        title = "Save Remaining Lives",
        description = "The player has a limited number of lives. Create a variable to track how many lives are left.",
        expectedType = VariableDataType.INT,
        isCompulsory = false,
        icon = Icons.Rounded.Favorite,
        wrongTypeMessage = "Oops! Remaining lives is a whole number. Try choosing int!"
    )
)

/**
 * Represents a user-created variable displayed in the persistent "My Variables" section.
 */
data class CreatedVariable(
    val id: Int,
    val missionNumber: Int,
    val type: VariableDataType,
    val name: String,
    val value: String
) {
    /** Formatted code statement for the created variable. */
    val declaration: String
        get() = when (type) {
            VariableDataType.STRING -> "${type.typeName} $name = \"$value\";"
            else -> "${type.typeName} $name = $value;"
        }
}

private val RESERVED_KEYWORDS = setOf(
    "int", "float", "double", "string", "bool", "boolean", "char", "void",
    "true", "false", "null", "if", "else", "for", "while", "do", "switch",
    "case", "break", "continue", "return", "fun", "val", "var", "class",
    "object", "interface", "public", "private", "protected", "new", "try",
    "catch", "finally", "import", "package", "when", "is", "in", "as"
)

private val VALID_IDENTIFIER_REGEX = Regex("^[A-Za-z_][A-Za-z0-9_]*$")

/**
 * Validates a variable name against identifier, keyword, and duplicate rules.
 * Returns null if valid, or a child-friendly error message if invalid.
 */
fun validateVariableName(
    rawName: String,
    existingNames: Collection<String>
): String? {
    if (rawName.isBlank()) {
        return "Oops! Please type a variable name first, like playerName or prize."
    }
    if (rawName.any { it.isWhitespace() }) {
        return "Oops! Variable names cannot have spaces. Try playerName or my_prize!"
    }
    if (!rawName[0].isLetter() && rawName[0] != '_') {
        return "Oops! A variable name must start with a letter or underscore (_)."
    }
    if (!VALID_IDENTIFIER_REGEX.matches(rawName)) {
        return "Oops! Use only letters, numbers, and underscores (_) in your variable name."
    }
    if (rawName.lowercase() in RESERVED_KEYWORDS) {
        return "Oops! \"$rawName\" is a reserved coding keyword. Pick a different name!"
    }
    if (existingNames.any { it == rawName }) {
        return "You already created a variable named \"$rawName\". Try a new name!"
    }
    return null
}

/**
 * Validates and normalizes a variable value for the given [type].
 * Returns a [Pair] of `(normalizedValue, errorMessage)` where `errorMessage` is null on success.
 */
fun validateVariableValue(
    type: VariableDataType,
    rawValue: String
): Pair<String?, String?> {
    val trimmed = rawValue.trim()
    return when (type) {
        VariableDataType.INT -> {
            if (trimmed.isEmpty() || trimmed.toIntOrNull() == null) {
                null to "Oops! An int needs a whole number like 100 or -5. Try again!"
            } else {
                trimmed to null
            }
        }

        VariableDataType.FLOAT -> {
            val hasLetterSuffix = trimmed.any { it.isLetter() }
            val parsed = trimmed.toDoubleOrNull()
            if (trimmed.isEmpty() || hasLetterSuffix || parsed == null || !parsed.isFinite()) {
                null to "Oops! A float needs a number like 2.5 or 10.75. Try again!"
            } else {
                trimmed to null
            }
        }

        VariableDataType.STRING -> {
            if (trimmed.isEmpty()) {
                null to "Oops! A string needs some text, like Alex or Bolt. Try again!"
            } else {
                val unquoted = if (trimmed.length >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                    trimmed.substring(1, trimmed.length - 1)
                } else {
                    trimmed
                }
                if (unquoted.isBlank()) {
                    null to "Oops! A string cannot be empty. Type some text like Alex!"
                } else {
                    unquoted to null
                }
            }
        }

        VariableDataType.BOOL -> {
            val lower = trimmed.lowercase()
            if (lower == "true" || lower == "false") {
                lower to null
            } else {
                null to "Oops! A bool can only be true or false. Try again!"
            }
        }
    }
}

/**
 * Validates all inputs for a specific [mission] before creating a variable.
 */
fun validateMissionVariable(
    mission: VariableMission,
    selectedType: VariableDataType?,
    rawName: String,
    rawValue: String,
    existingNames: Collection<String>
): Pair<String?, String?> {
    if (selectedType == null) {
        return null to "Please pick a data type first!"
    }
    if (selectedType != mission.expectedType) {
        return null to mission.wrongTypeMessage
    }
    val nameError = validateVariableName(rawName, existingNames)
    if (nameError != null) {
        return null to nameError
    }
    return validateVariableValue(selectedType, rawValue)
}
