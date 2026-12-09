package com.example.codemaster.ui.conditionals

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compact side-by-side Maze Arena card displaying the grid on the left and
 * legend, live execution status, and quick Hint/Rules buttons on the right
 * so the maze and coding workspace fit comfortably together on screen.
 */
@Composable
fun MazeBoard(
    maze: MazeGrid,
    robotPos: GridPos,
    robotDir: Direction,
    isCrashed: Boolean,
    executionStatus: String?,
    onHintClick: () -> Unit,
    onInstructionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridWidth = if (maze.colCount >= 6) 186.dp else 166.dp

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ConditionalsColors.LightBlueBg,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = Color(0x1A4A90E2),
                spotColor = Color(0x1A4A90E2)
            )
            .border(1.dp, ConditionalsColors.LightBlueBorder, RoundedCornerShape(18.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Left: Compact Maze Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .width(gridWidth)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE4EEFC))
                    .padding(5.dp)
            ) {
                for (r in 0 until maze.rowCount) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (c in 0 until maze.colCount) {
                            val cellPos = GridPos(r, c)
                            val cellType = maze.cellAt(cellPos)
                            val hasRobot = robotPos == cellPos
                            MazeGridCell(
                                cellType = cellType,
                                hasRobot = hasRobot,
                                robotDir = robotDir,
                                isCrashed = isCrashed && hasRobot,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }

            // Right: Arena Info, Live Status & Quick Help
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Maze Arena",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = ConditionalsColors.NavyText
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LegendDot(color = ConditionalsColors.Green, label = "Goal")
                    LegendDot(color = ConditionalsColors.Coral, label = "Wall")
                }

                // Live execution / facing status box
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isCrashed) ConditionalsColors.CoralBg else Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (isCrashed) ConditionalsColors.Coral else ConditionalsColors.LightBlueBorder,
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    Text(
                        text = executionStatus ?: "Facing ${robotDir.label}. Build blocks below!",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCrashed) ConditionalsColors.Coral else ConditionalsColors.NavyText,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                    )
                }

                // Compact Hint & Rules buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onHintClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ConditionalsColors.Yellow.copy(alpha = 0.85f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ConditionalsColors.YellowBg.copy(alpha = 0.7f),
                            contentColor = ConditionalsColors.NavyText
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "Hint",
                            tint = ConditionalsColors.Yellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Hint",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onInstructionsClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ConditionalsColors.LightBlueBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = ConditionalsColors.NavyText
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Instructions",
                            tint = ConditionalsColors.PrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Rules",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = ConditionalsColors.MutedText,
                fontSize = 10.5.sp
            )
        )
    }
}

/**
 * Single maze tile rendering wall, obstacle, start, goal, or walkable path plus optional robot.
 */
@Composable
fun MazeGridCell(
    cellType: CellType,
    hasRobot: Boolean,
    robotDir: Direction,
    isCrashed: Boolean,
    modifier: Modifier = Modifier
) {
    val targetBg = when {
        isCrashed -> ConditionalsColors.CoralBg
        cellType == CellType.WALL -> ConditionalsColors.WallFill
        cellType == CellType.OBSTACLE -> Color(0xFFFFE4E4)
        cellType == CellType.GOAL -> ConditionalsColors.GreenBg
        cellType == CellType.START -> Color(0xFFE6F0FF)
        else -> ConditionalsColors.PathFill
    }
    val cellBg by animateColorAsState(targetValue = targetBg, label = "mazeCellBg")

    val borderColor = when {
        isCrashed -> ConditionalsColors.Coral
        cellType == CellType.WALL -> ConditionalsColors.WallBorder
        cellType == CellType.OBSTACLE -> ConditionalsColors.Coral.copy(alpha = 0.7f)
        cellType == CellType.GOAL -> ConditionalsColors.Green
        cellType == CellType.START -> ConditionalsColors.PrimaryBlue.copy(alpha = 0.6f)
        else -> ConditionalsColors.PathBorder
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(cellBg)
            .border(
                width = if (cellType == CellType.GOAL || isCrashed) 1.5.dp else 0.8.dp,
                color = borderColor,
                shape = RoundedCornerShape(7.dp)
            )
    ) {
        when (cellType) {
            CellType.WALL -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.42f)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF364E7A))
                )
            }

            CellType.OBSTACLE -> {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = "Obstacle",
                    tint = ConditionalsColors.Coral,
                    modifier = Modifier.fillMaxSize(0.58f)
                )
            }

            CellType.GOAL -> {
                if (!hasRobot) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = "Destination",
                        tint = ConditionalsColors.Green,
                        modifier = Modifier.fillMaxSize(0.65f)
                    )
                }
            }

            CellType.START -> {
                if (!hasRobot) {
                    Text(
                        text = "S",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ConditionalsColors.PrimaryBlue
                    )
                }
            }

            CellType.PATH -> {
                if (!hasRobot) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC8DCFA))
                    )
                }
            }
        }

        if (hasRobot) {
            MazeRobotCharacter(
                direction = robotDir,
                isCrashed = isCrashed,
                modifier = Modifier.fillMaxSize(0.80f)
            )
        }
    }
}

/**
 * Flat-2D CodeMaster robot character rotated toward its current facing direction.
 */
@Composable
fun MazeRobotCharacter(
    direction: Direction,
    isCrashed: Boolean,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = direction.degrees,
        animationSpec = tween(durationMillis = 220),
        label = "robotDirection"
    )
    val bodyColor = if (isCrashed) ConditionalsColors.Coral else ConditionalsColors.PrimaryBlue

    Canvas(
        modifier = modifier.rotate(rotation)
    ) {
        val w = size.width
        val h = size.height

        val nose = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            lineTo(w * 0.34f, h * 0.24f)
            lineTo(w * 0.66f, h * 0.24f)
            close()
        }
        drawPath(nose, color = ConditionalsColors.Yellow)

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.68f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
        )
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.68f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
            style = Stroke(width = w * 0.08f)
        )

        drawRoundRect(
            color = ConditionalsColors.NavyText,
            topLeft = Offset(w * 0.26f, h * 0.36f),
            size = Size(w * 0.48f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )

        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.06f,
            center = Offset(w * 0.40f, h * 0.50f)
        )
        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.06f,
            center = Offset(w * 0.60f, h * 0.50f)
        )
    }
}
