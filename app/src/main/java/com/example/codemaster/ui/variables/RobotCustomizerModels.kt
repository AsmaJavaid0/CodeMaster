package com.example.codemaster.ui.variables

import androidx.annotation.DrawableRes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.codemaster.R

/**
 * Available moods for the Stage 3 Robot Customizer.
 */
enum class RobotMood(
    val label: String,
    @param:DrawableRes val drawableRes: Int,
    val successMessage: String
) {
    HAPPY(
        label = "Happy",
        drawableRes = R.drawable.happy_robot,
        successMessage = "Great! Your robot is happy now!"
    ),
    SAD(
        label = "Sad",
        drawableRes = R.drawable.sad_robot,
        successMessage = "Your robot is feeling sad now."
    ),
    CRYING(
        label = "Crying",
        drawableRes = R.drawable.crying_robot,
        successMessage = "Oh no! Your robot is crying now!"
    )
}

/**
 * Size operators for the Stage 3 Robot Customizer.
 */
enum class SizeOperator(val label: String, val delta: Int) {
    INCREMENT("+1", 1),
    DECREMENT("-1", -1)
}

/**
 * Represents any draggable block in Stage 3 (either a mood value or a size operator).
 */
sealed interface CustomizerDragBlock {
    val label: String

    data class MoodBlock(val mood: RobotMood) : CustomizerDragBlock {
        override val label: String = mood.label
    }

    data class SizeBlock(val operator: SizeOperator) : CustomizerDragBlock {
        override val label: String = operator.label
    }
}

/**
 * Identifies the two variable drop targets in Stage 3.
 */
enum class CustomizerTarget {
    MOOD,
    SIZE
}

/**
 * Maps the integer size variable (1..5) to the robot's displayed dimension.
 */
fun robotDisplaySizeDp(size: Int): Dp = when (size.coerceIn(1, 5)) {
    1 -> 74.dp
    2 -> 102.dp
    3 -> 130.dp
    4 -> 158.dp
    else -> 186.dp
}
