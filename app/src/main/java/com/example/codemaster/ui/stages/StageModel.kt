package com.example.codemaster.ui.stages

import androidx.annotation.DrawableRes
import com.example.codemaster.R

/**
 * Represents a single learning stage on the Stage Selection map.
 *
 * @property id Unique numeric order of the stage (1-based).
 * @property title Display label shown beneath the stage node.
 * @property drawableRes Drawable resource ID for the stage illustration.
 * @property isCompleted Whether the player has completed this stage.
 * @property isUnlocked Whether the player can currently open this stage.
 */
data class Stage(
    val id: Int,
    val title: String,
    @param:DrawableRes val drawableRes: Int,
    val isCompleted: Boolean,
    val isUnlocked: Boolean
)

/**
 * Returns the default four stages for Code Master.
 */
fun defaultStages(): List<Stage> = listOf(
    Stage(
        id = 1,
        title = "Variables",
        drawableRes = R.drawable.robot,
        isCompleted = true,
        isUnlocked = true
    ),
    Stage(
        id = 2,
        title = "Conditionals",
        drawableRes = R.drawable.maze,
        isCompleted = true,
        isUnlocked = true
    ),
    Stage(
        id = 3,
        title = "Loops",
        drawableRes = R.drawable.loop,
        isCompleted = false,
        isUnlocked = false
    ),
    Stage(
        id = 4,
        title = "Functions",
        drawableRes = R.drawable.car,
        isCompleted = false,
        isUnlocked = false
    )
)
