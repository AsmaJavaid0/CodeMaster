package com.example.codemaster.ui.loops

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PatternRepeatEmerald = Color(0xFF10B981)
val PatternRepeatDarkEmerald = Color(0xFF059669)
val PatternRepeatMintBg = Color(0xFFECFDF5)
val PatternPrintPurple = Color(0xFF8B5CF6)
val PatternPrintDeepPurple = Color(0xFF7C3AED)
val PatternNewlineBlue = Color(0xFF2563EB)
val PatternNewlineDarkBlue = Color(0xFF1D4ED8)
val PatternCanvasDarkTop = Color(0xFF163876)
val PatternCanvasDarkBottom = Color(0xFF0A1D47)
val PatternActionBlue = Color(0xFF1B7BE2)

/**
 * Drag payload for Stage 4 palette blocks and already-placed workspace blocks.
 */
sealed interface PatternDragPayload {
    data class Palette(val type: PatternBlockType) : PatternDragPayload
    data class Number(val value: Int) : PatternDragPayload
    data class Workspace(val blockId: Int) : PatternDragPayload
}

/**
 * Scratch-style coding block shape with subtle top/bottom puzzle tab indentation.
 */
private fun patternScratchBlockShape(cornerPx: Float = 24f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val notchStart = (w * 0.14f).coerceAtLeast(18f)
    val notchEnd = notchStart + (w * 0.16f).coerceIn(22f, 34f)
    val notchDepth = (h * 0.13f).coerceIn(4f, 7f)
    val r = cornerPx.coerceAtMost(h * 0.35f)

    moveTo(r, 0f)
    lineTo(notchStart, 0f)
    lineTo(notchStart + 5f, notchDepth)
    lineTo(notchEnd - 5f, notchDepth)
    lineTo(notchEnd, 0f)
    lineTo(w - r, 0f)
    quadraticTo(w, 0f, w, r)
    lineTo(w, h - notchDepth - r)
    quadraticTo(w, h - notchDepth, w - r, h - notchDepth)
    lineTo(notchEnd, h - notchDepth)
    lineTo(notchEnd - 5f, h)
    lineTo(notchStart + 5f, h)
    lineTo(notchStart, h - notchDepth)
    lineTo(r, h - notchDepth)
    quadraticTo(0f, h - notchDepth, 0f, h - notchDepth - r)
    lineTo(0f, r)
    quadraticTo(0f, 0f, r, 0f)
    close()
}

/**
 * Top header matching the reference design:
 * Home button, "CodeMaster", live coin pill, and 5-stage progress stepper highlighting Stage 4.
 */
@Composable
fun PatternTopHeader(
    coins: Int,
    highestUnlockedStage: Int,
    stage1Completed: Boolean,
    stage2Completed: Boolean,
    stage3Completed: Boolean,
    stage4Completed: Boolean,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onOpenInfoDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .size(34.dp)
                        .shadow(2.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .border(1.dp, LoopsCardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Back to Stage Selection",
                        tint = LoopsPrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "CodeMaster",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = LoopsPrimaryBlue,
                    maxLines = 1
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = LoopsGoldBg,
                modifier = Modifier
                    .shadow(1.dp, RoundedCornerShape(50))
                    .border(1.2.dp, LoopsGoldBorder, RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    CoinBadgeIcon(size = 15.dp)
                    Text(
                        text = coins.toString(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = LoopsNavyText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 5-stage stepper bar matching screenshot: 1..3 green check, 4 dashed active blue, 5 locked/next
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            for (stage in 1..5) {
                val isCurrent = stage == 4
                val isCompleted = when (stage) {
                    1 -> stage1Completed
                    2 -> stage2Completed
                    3 -> stage3Completed
                    4 -> stage4Completed
                    else -> false
                }
                val isUnlocked = stage <= highestUnlockedStage

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .testTag("pattern_stepper_stage_$stage")
                        .size(if (isCurrent) 30.dp else 23.dp)
                        .clickable {
                            if (isCurrent) {
                                onOpenInfoDialog()
                            } else if (isUnlocked && stage <= 3) {
                                onSelectStage(stage)
                            }
                        }
                ) {
                    if (isCurrent) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = LoopsPrimaryBlue,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                                )
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (isCurrent) 24.dp else 21.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isCurrent -> LoopsPrimaryBlue
                                    isCompleted -> LoopsGoalGreen
                                    else -> Color.White
                                }
                            )
                            .border(
                                width = 1.2.dp,
                                color = when {
                                    isCurrent -> LoopsPrimaryBlue
                                    isCompleted -> LoopsGoalGreen
                                    isUnlocked -> LoopsPrimaryBlue.copy(alpha = 0.5f)
                                    else -> Color(0xFFCBD5E1)
                                },
                                shape = CircleShape
                            )
                    ) {
                        when {
                            !isCurrent && isCompleted -> {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Stage $stage complete",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }

                            else -> {
                                Text(
                                    text = stage.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isCurrent) Color.White else LoopsSlateText
                                )
                            }
                        }
                    }
                }

                if (stage < 5) {
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                    ) {
                        val lineColor = if (stage <= 3) {
                            LoopsGoalGreen.copy(alpha = 0.7f)
                        } else {
                            Color(0xFFCBD5E1)
                        }
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Stage 4 title card with artist palette icon, stage title, and subtitle.
 * Tapping opens the hidden Stage 4 Info Card (mission, rewards, and modes).
 */
@Composable
fun PatternStageTitleCard(
    spec: PatternPainterSpec,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(15.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(15.dp))
            .clickable(onClick = onInfoClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .testTag("pattern_info_trigger"),
                contentAlignment = Alignment.Center
            ) {
                PainterPaletteIcon(modifier = Modifier.size(36.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp)
                        .background(LoopsPrimaryBlue, CircleShape)
                        .border(1.2.dp, Color.White, CircleShape)
                ) {
                    Text(
                        text = "i",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 9.sp
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Stage ${spec.stageNumber} of ${spec.totalStages}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoopsPrimaryBlue,
                    maxLines = 1
                )
                Text(
                    text = spec.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                    color = LoopsNavyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spec.subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = LoopsSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Custom Canvas artist palette + paintbrush icon matching the Stage 4 reference card.
 */
@Composable
fun PainterPaletteIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Wooden palette oval
        drawOval(
            color = Color(0xFFF6C453),
            topLeft = Offset(w * 0.08f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.68f)
        )
        drawOval(
            color = Color(0xFFD99426),
            topLeft = Offset(w * 0.08f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.68f),
            style = Stroke(width = w * 0.045f)
        )

        // Thumb hole
        drawCircle(
            color = Color.White,
            radius = w * 0.065f,
            center = Offset(w * 0.25f, h * 0.64f)
        )

        // Paint dots
        drawCircle(color = Color(0xFFEF4444), radius = w * 0.07f, center = Offset(w * 0.30f, h * 0.34f))
        drawCircle(color = Color(0xFF3B82F6), radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.30f))
        drawCircle(color = Color(0xFF10B981), radius = w * 0.07f, center = Offset(w * 0.62f, h * 0.50f))
        drawCircle(color = Color(0xFF8B5CF6), radius = w * 0.065f, center = Offset(w * 0.46f, h * 0.68f))

        // Diagonal paintbrush handle
        drawLine(
            color = Color(0xFF2563EB),
            start = Offset(w * 0.56f, h * 0.62f),
            end = Offset(w * 0.90f, h * 0.18f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.53f, h * 0.66f),
            end = Offset(w * 0.62f, h * 0.54f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFF9333EA),
            radius = w * 0.06f,
            center = Offset(w * 0.49f, h * 0.71f)
        )
    }
}

/**
 * Dark navy pattern card featuring the prompt banner pill, golden side sparkles,
 * and centered interactive 3x3 dashed pattern canvas.
 */
@Composable
fun DarkPatternCanvasCard(
    spec: PatternPainterSpec,
    mode: PatternPainterMode,
    starredCells: Set<CanvasCoord>,
    lastPaintedCell: CanvasCoord?,
    cursorRow: Int,
    cursorCol: Int,
    isExecuting: Boolean,
    modifier: Modifier = Modifier
) {
    val bannerText = when (mode) {
        PatternPainterMode.LEARN -> "Create a 3×3 pattern using nested loops!"
        PatternPainterMode.PRACTICE -> "Create your own repeating star pattern!"
        PatternPainterMode.MASTER -> "Master challenge: paint pattern in ≤ ${spec.masterMaxBlocks} blocks!"
    }

    var tappedCell by remember { mutableStateOf<CanvasCoord?>(null) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(PatternCanvasDarkTop, PatternCanvasDarkBottom)
                )
            )
            .border(1.5.dp, Color(0xFF2B56A3), RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF0A1A3D),
                border = BorderStroke(1.dp, Color(0xFF315DA8))
            ) {
                Text(
                    text = bannerText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                SparkleBurstCanvas(
                    flipHorizontal = true,
                    modifier = Modifier
                        .size(width = 30.dp, height = 36.dp)
                        .padding(end = 6.dp)
                )

                // Crisp white 3x3 canvas square
                BoxWithConstraints(
                    contentAlignment = Alignment.Center
                ) {
                    val gridSize = maxWidth.coerceAtMost(152.dp)
                    val cellGap = 4.dp
                    val innerGrid = gridSize - 16.dp
                    val cellSize = (innerGrid - cellGap * (spec.canvasCols - 1)) / spec.canvasCols

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.5.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier
                            .size(gridSize)
                            .testTag("pattern_canvas_grid")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(cellGap),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            for (r in 0 until spec.canvasRows) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(cellGap)
                                ) {
                                    for (c in 0 until spec.canvasCols) {
                                        val coord = CanvasCoord(r, c)
                                        val hasStar = coord in starredCells
                                        val isJustPainted = coord == lastPaintedCell
                                        val isCursor = isExecuting && r == cursorRow && c == cursorCol
                                        val isSelected = tappedCell == coord

                                        PatternGridCell(
                                            coord = coord,
                                            hasStar = hasStar,
                                            isJustPainted = isJustPainted,
                                            isCursor = isCursor,
                                            isHighlighted = isSelected,
                                            onClick = {
                                                tappedCell = if (tappedCell == coord) null else coord
                                            },
                                            modifier = Modifier.size(cellSize)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SparkleBurstCanvas(
                    flipHorizontal = false,
                    modifier = Modifier
                        .size(width = 30.dp, height = 36.dp)
                        .padding(start = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun PatternGridCell(
    coord: CanvasCoord,
    hasStar: Boolean,
    isJustPainted: Boolean,
    isCursor: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isJustPainted -> Color(0xFFFFF1BA)
            hasStar -> LoopsGoldBg
            isCursor -> Color(0xFFE0F2FE)
            isHighlighted -> Color(0xFFF1F5FF)
            else -> Color(0xFFFAFCFF)
        },
        animationSpec = tween(durationMillis = 220),
        label = "cellBg_${coord.row}_${coord.col}"
    )

    val starScale by animateFloatAsState(
        targetValue = if (hasStar) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "starScale_${coord.row}_${coord.col}"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("pattern_cell_${coord.row}_${coord.col}")
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val radius = 10.dp.toPx()
            when {
                isJustPainted || hasStar -> {
                    drawRoundRect(
                        color = LoopsGoldAccent,
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = if (isJustPainted) 2.2.dp.toPx() else 1.5.dp.toPx())
                    )
                }

                isCursor -> {
                    drawRoundRect(
                        color = Color(0xFF0284C7),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                else -> {
                    drawRoundRect(
                        color = if (isHighlighted) LoopsPrimaryBlue else Color(0xFFCBD9F0),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(
                            width = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                        )
                    )
                }
            }
        }

        if (hasStar || starScale > 0.05f) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Star at row ${coord.row + 1} col ${coord.col + 1}",
                tint = LoopsGoldAccent,
                modifier = Modifier
                    .fillMaxSize(0.64f)
                    .scale(starScale)
            )
        }
    }
}

@Composable
private fun SparkleBurstCanvas(
    flipHorizontal: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rayColor = Color(0xFFFACC15)

        fun px(normX: Float) = if (flipHorizontal) w * (1f - normX) else w * normX

        drawLine(
            color = rayColor,
            start = Offset(px(0.15f), h * 0.42f),
            end = Offset(px(0.65f), h * 0.22f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = rayColor,
            start = Offset(px(0.22f), h * 0.58f),
            end = Offset(px(0.88f), h * 0.56f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = rayColor,
            start = Offset(px(0.15f), h * 0.74f),
            end = Offset(px(0.60f), h * 0.90f),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Left card displaying draggable/tappable Stage 4 blocks:
 * `repeat [Drop] times`, `print ⭐`, `newline`, and draggable number chips (1..4).
 */
@Composable
fun PatternAvailableBlocksCard(
    enabled: Boolean,
    activeDragPayload: PatternDragPayload?,
    onTapBlock: (PatternBlockType) -> Unit,
    onTapNumber: (Int) -> Unit,
    onStartDrag: (PatternDragPayload, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Extension,
                    contentDescription = null,
                    tint = LoopsPrimaryBlue,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Available Blocks",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = LoopsNavyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PatternPaletteRepeatBlock(
                    enabled = enabled,
                    isDragging = activeDragPayload is PatternDragPayload.Palette &&
                        activeDragPayload.type == PatternBlockType.REPEAT,
                    onClick = { if (enabled) onTapBlock(PatternBlockType.REPEAT) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(PatternDragPayload.Palette(PatternBlockType.REPEAT), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )

                PatternPaletteSimpleBlock(
                    type = PatternBlockType.PRINT_STAR,
                    enabled = enabled,
                    isDragging = activeDragPayload is PatternDragPayload.Palette &&
                        activeDragPayload.type == PatternBlockType.PRINT_STAR,
                    onClick = { if (enabled) onTapBlock(PatternBlockType.PRINT_STAR) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(PatternDragPayload.Palette(PatternBlockType.PRINT_STAR), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )

                PatternPaletteSimpleBlock(
                    type = PatternBlockType.NEWLINE,
                    enabled = enabled,
                    isDragging = activeDragPayload is PatternDragPayload.Palette &&
                        activeDragPayload.type == PatternBlockType.NEWLINE,
                    onClick = { if (enabled) onTapBlock(PatternBlockType.NEWLINE) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(PatternDragPayload.Palette(PatternBlockType.NEWLINE), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )

                Text(
                    text = "Repeat Count",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoopsSlateText,
                    modifier = Modifier.padding(top = 1.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (num in 1..4) {
                        PatternPaletteNumberChip(
                            number = num,
                            enabled = enabled,
                            isDragging = activeDragPayload is PatternDragPayload.Number &&
                                activeDragPayload.value == num,
                            onClick = { if (enabled) onTapNumber(num) },
                            onStartDrag = { topLeft, sizePx, ptr ->
                                onStartDrag(PatternDragPayload.Number(num), topLeft, sizePx, ptr)
                            },
                            onDragMove = onDragMove,
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternPaletteNumberChip(
    number: Int,
    enabled: Boolean,
    isDragging: Boolean,
    onClick: () -> Unit,
    onStartDrag: (Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }

    Surface(
        shape = RoundedCornerShape(9.dp),
        color = LoopsLavenderBg,
        border = BorderStroke(1.3.dp, LoopsLavenderBorder),
        shadowElevation = 1.dp,
        modifier = modifier
            .testTag("pattern_palette_number_$number")
            .alpha(if (isDragging) 0.35f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        onStartDrag(topLeft, sizePx, topLeft + localOffset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragMove(dragAmount)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 5.dp)
        ) {
            Text(
                text = number.toString(),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = LoopsNavyText
            )
        }
    }
}

@Composable
private fun PatternPaletteRepeatBlock(
    enabled: Boolean,
    isDragging: Boolean,
    onClick: () -> Unit,
    onStartDrag: (Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }

    val blockShape = remember { patternScratchBlockShape() }

    Surface(
        shape = blockShape,
        color = PatternRepeatEmerald,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pattern_palette_repeat")
            .alpha(if (isDragging) 0.38f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        onStartDrag(topLeft, sizePx, topLeft + localOffset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragMove(dragAmount)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(start = 9.dp, end = 6.dp, top = 5.dp, bottom = 8.dp)
        ) {
            Text(
                text = "repeat",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = Color.White,
                maxLines = 1
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "Drop",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color.White
                )
            }

            Text(
                text = "times",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PatternPaletteSimpleBlock(
    type: PatternBlockType,
    enabled: Boolean,
    isDragging: Boolean,
    onClick: () -> Unit,
    onStartDrag: (Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }
    val blockShape = remember { patternScratchBlockShape() }

    val bgColor = when (type) {
        PatternBlockType.REPEAT -> PatternRepeatEmerald
        PatternBlockType.PRINT_STAR -> PatternPrintPurple
        PatternBlockType.NEWLINE -> PatternNewlineBlue
    }

    val tag = when (type) {
        PatternBlockType.REPEAT -> "pattern_palette_repeat"
        PatternBlockType.PRINT_STAR -> "pattern_palette_print_star"
        PatternBlockType.NEWLINE -> "pattern_palette_newline"
    }

    Surface(
        shape = blockShape,
        color = bgColor,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .alpha(if (isDragging) 0.38f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        onStartDrag(topLeft, sizePx, topLeft + localOffset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragMove(dragAmount)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(start = 11.dp, end = 8.dp, top = 5.dp, bottom = 8.dp)
        ) {
            if (type == PatternBlockType.PRINT_STAR) {
                Text(
                    text = "print",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "star",
                    tint = Color(0xFFFACC15),
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = "newline",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * Right card ("Your Code") supporting nested outer/inner Repeat containers,
 * drag-and-drop insertion, tap-to-target nesting, repeat-count editing, and inline feedback.
 */
@Composable
fun PatternCodeWorkspace(
    program: List<PatternBlock>,
    blocksUsed: Int,
    insertTarget: PatternInsertTarget,
    activeBlockId: Int?,
    isExecuting: Boolean,
    hoveredMainWorkspace: Boolean,
    hoveredRepeatBodyId: Int?,
    hoveredRepeatSlotId: Int?,
    activeDragPayload: PatternDragPayload?,
    feedback: LoopFeedback?,
    onMainWorkspaceBounds: (Rect) -> Unit,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onRepeatSlotBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (PatternInsertTarget) -> Unit,
    onClearRepeatCount: (blockId: Int) -> Unit,
    onStartWorkspaceDrag: (PatternDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Your Code",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = LoopsNavyText,
                        maxLines = 1
                    )
                    if (blocksUsed > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LoopsLightBlue,
                            border = BorderStroke(1.dp, LoopsCardBorder)
                        ) {
                            Text(
                                text = "${blocksUsed}b",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LoopsPrimaryBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onClearAll,
                    enabled = !isExecuting && program.isNotEmpty(),
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("pattern_clear_workspace")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear workspace",
                        tint = if (!isExecuting && program.isNotEmpty()) LoopsPrimaryBlue else LoopsSlateText.copy(alpha = 0.45f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val isMainTarget = insertTarget == PatternInsertTarget.TopLevel
            val boxBorderColor = when {
                hoveredMainWorkspace -> LoopsPrimaryBlue
                isMainTarget && program.isNotEmpty() -> LoopsPrimaryBlue.copy(alpha = 0.45f)
                else -> Color(0xFFD7E4FA)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("pattern_workspace_drop_area")
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        onMainWorkspaceBounds(
                            Rect(pos, Size(coords.size.width.toFloat(), coords.size.height.toFloat()))
                        )
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hoveredMainWorkspace) LoopsLightBlue.copy(alpha = 0.45f) else Color(0xFFFAFBFD))
                    .clickable(enabled = !isExecuting) {
                        onSelectInsertTarget(PatternInsertTarget.TopLevel)
                    }
            ) {
                // Dashed outline
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = boxBorderColor,
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        style = Stroke(
                            width = if (hoveredMainWorkspace) 2.dp.toPx() else 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f), 0f)
                        )
                    )
                }

                if (program.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Drag or tap blocks here\nto create your program",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = LoopsPrimaryBlue.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(6.dp)
                    ) {
                        program.forEachIndexed { idx, block ->
                            PatternProgramBlockNode(
                                block = block,
                                depth = 0,
                                indexInParent = idx,
                                siblingCount = program.size,
                                insertTarget = insertTarget,
                                activeBlockId = activeBlockId,
                                isExecuting = isExecuting,
                                hoveredRepeatBodyId = hoveredRepeatBodyId,
                                hoveredRepeatSlotId = hoveredRepeatSlotId,
                                activeDragPayload = activeDragPayload,
                                onRepeatBodyBounds = onRepeatBodyBounds,
                                onRepeatSlotBounds = onRepeatSlotBounds,
                                onSelectInsertTarget = onSelectInsertTarget,
                                onClearRepeatCount = onClearRepeatCount,
                                onStartWorkspaceDrag = onStartWorkspaceDrag,
                                onDragMove = onDragMove,
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragCancel,
                                onMoveUp = onMoveUp,
                                onMoveDown = onMoveDown,
                                onRemoveBlock = onRemoveBlock
                            )
                        }
                    }
                }
            }

            if (feedback != null) {
                Spacer(modifier = Modifier.height(5.dp))
                val (bgColor, accentColor) = when (feedback.tone) {
                    FeedbackTone.SUCCESS -> LoopsGoalGreenBg to LoopsGoalGreen
                    FeedbackTone.WARNING -> Color(0xFFFFF5E5) to Color(0xFFD97706)
                    FeedbackTone.ERROR -> Color(0xFFFFEFEF) to LoopsResetRed
                    FeedbackTone.INFO -> LoopsLightBlue to LoopsPrimaryBlue
                }
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pattern_feedback_banner")
                ) {
                    Text(
                        text = "${feedback.title} ${feedback.message}",
                        fontSize = 10.sp,
                        lineHeight = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoopsNavyText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PatternProgramBlockNode(
    block: PatternBlock,
    depth: Int,
    indexInParent: Int,
    siblingCount: Int,
    insertTarget: PatternInsertTarget,
    activeBlockId: Int?,
    isExecuting: Boolean,
    hoveredRepeatBodyId: Int?,
    hoveredRepeatSlotId: Int?,
    activeDragPayload: PatternDragPayload?,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onRepeatSlotBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (PatternInsertTarget) -> Unit,
    onClearRepeatCount: (blockId: Int) -> Unit,
    onStartWorkspaceDrag: (PatternDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit
) {
    when (block) {
        is PatternBlock.RepeatBlock -> {
            PatternRepeatContainerCard(
                block = block,
                depth = depth,
                indexInParent = indexInParent,
                siblingCount = siblingCount,
                insertTarget = insertTarget,
                activeBlockId = activeBlockId,
                isExecuting = isExecuting,
                hoveredRepeatBodyId = hoveredRepeatBodyId,
                hoveredRepeatSlotId = hoveredRepeatSlotId,
                activeDragPayload = activeDragPayload,
                onRepeatBodyBounds = onRepeatBodyBounds,
                onRepeatSlotBounds = onRepeatSlotBounds,
                onSelectInsertTarget = onSelectInsertTarget,
                onClearRepeatCount = onClearRepeatCount,
                onStartWorkspaceDrag = onStartWorkspaceDrag,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onRemoveBlock = onRemoveBlock
            )
        }

        is PatternBlock.PrintStarBlock,
        is PatternBlock.NewlineBlock -> {
            PatternLeafBlockRow(
                block = block,
                indexInParent = indexInParent,
                siblingCount = siblingCount,
                isActive = activeBlockId == block.id,
                isExecuting = isExecuting,
                isBeingDragged = activeDragPayload is PatternDragPayload.Workspace &&
                    activeDragPayload.blockId == block.id,
                onStartWorkspaceDrag = onStartWorkspaceDrag,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel,
                onMoveUp = { onMoveUp(block.id) },
                onMoveDown = { onMoveDown(block.id) },
                onRemove = { onRemoveBlock(block.id) }
            )
        }
    }
}

@Composable
private fun PatternRepeatContainerCard(
    block: PatternBlock.RepeatBlock,
    depth: Int,
    indexInParent: Int,
    siblingCount: Int,
    insertTarget: PatternInsertTarget,
    activeBlockId: Int?,
    isExecuting: Boolean,
    hoveredRepeatBodyId: Int?,
    hoveredRepeatSlotId: Int?,
    activeDragPayload: PatternDragPayload?,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onRepeatSlotBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (PatternInsertTarget) -> Unit,
    onClearRepeatCount: (blockId: Int) -> Unit,
    onStartWorkspaceDrag: (PatternDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit
) {
    val isTargeted = insertTarget == PatternInsertTarget.InsideRepeat(block.id)
    val isHovered = hoveredRepeatBodyId == block.id
    val isSlotHovered = hoveredRepeatSlotId == block.id
    val isActive = activeBlockId == block.id
    val isBeingDragged = activeDragPayload is PatternDragPayload.Workspace &&
        activeDragPayload.blockId == block.id

    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }

    val headerColor = if (depth == 0) PatternRepeatDarkEmerald else PatternRepeatEmerald
    val spineColor = if (depth == 0) PatternRepeatDarkEmerald else PatternRepeatEmerald
    val containerBorderColor = when {
        isHovered || isSlotHovered -> LoopsPrimaryBlue
        isActive -> LoopsGoldAccent
        isTargeted -> headerColor
        else -> headerColor.copy(alpha = 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (depth == 0) PatternRepeatMintBg else Color.White,
        border = BorderStroke(if (isHovered || isTargeted || isSlotHovered) 1.8.dp else 1.1.dp, containerBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pattern_repeat_block_${block.id}")
            .alpha(if (isBeingDragged) 0.35f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Green Repeat header row with Drop / Number slot
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .pointerInput(isExecuting) {
                        if (isExecuting) return@pointerInput
                        detectDragGestures(
                            onDragStart = { localOffset ->
                                onStartWorkspaceDrag(
                                    PatternDragPayload.Workspace(block.id),
                                    topLeft,
                                    sizePx,
                                    topLeft + localOffset
                                )
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onDragMove(dragAmount)
                            },
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel
                        )
                    }
                    .clickable(enabled = !isExecuting) {
                        onSelectInsertTarget(PatternInsertTarget.InsideRepeat(block.id))
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (depth == 0) "repeat" else "inner",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = Color.White
                    )

                    val slotBg = when {
                        isSlotHovered -> LoopsLightBlue
                        block.times != null -> Color.White
                        else -> Color.White.copy(alpha = 0.22f)
                    }
                    val slotBorder = when {
                        isSlotHovered -> LoopsPrimaryBlue
                        block.times != null -> LoopsLavenderBorder
                        else -> Color.White
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .testTag("pattern_repeat_slot_${block.id}")
                            .onGloballyPositioned { coords ->
                                val pos = coords.positionInRoot()
                                onRepeatSlotBounds(
                                    block.id,
                                    Rect(pos, Size(coords.size.width.toFloat(), coords.size.height.toFloat()))
                                )
                            }
                            .clip(RoundedCornerShape(6.dp))
                            .background(slotBg)
                            .border(
                                width = if (isSlotHovered) 1.6.dp else 1.dp,
                                color = slotBorder,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable(enabled = !isExecuting) {
                                onSelectInsertTarget(PatternInsertTarget.InsideRepeat(block.id))
                                if (block.times != null) {
                                    onClearRepeatCount(block.id)
                                }
                            }
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = block.times?.toString() ?: "Drop",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = if (block.times != null || isSlotHovered) LoopsNavyText else Color.White
                        )
                    }

                    Text(
                        text = "times",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Color.White
                    )
                }

                if (!isExecuting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (indexInParent > 0) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = "Move up",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onMoveUp(block.id) }
                            )
                        }
                        if (indexInParent < siblingCount - 1) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowDownward,
                                contentDescription = "Move down",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onMoveDown(block.id) }
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove repeat block",
                            tint = Color.White,
                            modifier = Modifier
                                .size(15.dp)
                                .clickable { onRemoveBlock(block.id) }
                        )
                    }
                }
            }

            // Nested C-block body drop zone
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(10.dp)
                        .background(spineColor)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pattern_repeat_body_${block.id}")
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            onRepeatBodyBounds(
                                block.id,
                                Rect(pos, Size(coords.size.width.toFloat(), coords.size.height.toFloat()))
                            )
                        }
                        .background(
                            when {
                                isHovered -> LoopsLightBlue.copy(alpha = 0.85f)
                                isTargeted -> Color.White.copy(alpha = 0.85f)
                                else -> Color.Transparent
                            }
                        )
                        .clickable(enabled = !isExecuting) {
                            onSelectInsertTarget(PatternInsertTarget.InsideRepeat(block.id))
                        }
                        .padding(5.dp)
                ) {
                    if (block.body.isEmpty()) {
                        Text(
                            text = if (isHovered) {
                                "Drop inside repeat!"
                            } else if (depth == 0) {
                                "Drop inner repeat / blocks here"
                            } else {
                                "Drop 'print ⭐' here"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isHovered) LoopsPrimaryBlue else LoopsSlateText,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 3.dp)
                        )
                    } else {
                        block.body.forEachIndexed { childIdx, child ->
                            PatternProgramBlockNode(
                                block = child,
                                depth = depth + 1,
                                indexInParent = childIdx,
                                siblingCount = block.body.size,
                                insertTarget = insertTarget,
                                activeBlockId = activeBlockId,
                                isExecuting = isExecuting,
                                hoveredRepeatBodyId = hoveredRepeatBodyId,
                                hoveredRepeatSlotId = hoveredRepeatSlotId,
                                activeDragPayload = activeDragPayload,
                                onRepeatBodyBounds = onRepeatBodyBounds,
                                onRepeatSlotBounds = onRepeatSlotBounds,
                                onSelectInsertTarget = onSelectInsertTarget,
                                onClearRepeatCount = onClearRepeatCount,
                                onStartWorkspaceDrag = onStartWorkspaceDrag,
                                onDragMove = onDragMove,
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragCancel,
                                onMoveUp = onMoveUp,
                                onMoveDown = onMoveDown,
                                onRemoveBlock = onRemoveBlock
                            )
                        }

                        if (!isExecuting) {
                            Text(
                                text = if (isTargeted) "● Adding here" else "Tap here to add after",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isTargeted) headerColor else LoopsSlateText.copy(alpha = 0.7f),
                                modifier = Modifier.padding(start = 2.dp, top = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatternLeafBlockRow(
    block: PatternBlock,
    indexInParent: Int,
    siblingCount: Int,
    isActive: Boolean,
    isExecuting: Boolean,
    isBeingDragged: Boolean,
    onStartWorkspaceDrag: (PatternDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }

    val (bgColor, isPrintStar) = when (block) {
        is PatternBlock.PrintStarBlock -> PatternPrintPurple to true
        is PatternBlock.NewlineBlock -> PatternNewlineBlue to false
        is PatternBlock.RepeatBlock -> PatternRepeatEmerald to false
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = if (isActive) BorderStroke(1.8.dp, LoopsGoldAccent) else null,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pattern_leaf_block_${block.id}")
            .alpha(if (isBeingDragged) 0.35f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .pointerInput(isExecuting) {
                if (isExecuting) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        onStartWorkspaceDrag(
                            PatternDragPayload.Workspace(block.id),
                            topLeft,
                            sizePx,
                            topLeft + localOffset
                        )
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragMove(dragAmount)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isPrintStar) {
                    Text(
                        text = "print",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFFACC15),
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Text(
                        text = "newline",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }

            if (!isExecuting) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (indexInParent > 0) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Move up",
                            tint = Color.White,
                            modifier = Modifier
                                .size(13.dp)
                                .clickable(onClick = onMoveUp)
                        )
                    }
                    if (indexInParent < siblingCount - 1) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowDownward,
                            contentDescription = "Move down",
                            tint = Color.White,
                            modifier = Modifier
                                .size(13.dp)
                                .clickable(onClick = onMoveDown)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove block",
                        tint = Color.White,
                        modifier = Modifier
                            .size(14.dp)
                            .clickable(onClick = onRemove)
                    )
                }
            }
        }
    }
}

/**
 * Floating drag preview chip rendered while dragging from Available Blocks or Your Code.
 */
@Composable
fun PatternDraggedBlockPreview(
    type: PatternBlockType?,
    numberValue: Int?,
    repeatCount: Int?,
    modifier: Modifier = Modifier
) {
    if (numberValue != null) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = LoopsLavenderBg,
            border = BorderStroke(1.5.dp, LoopsPrimaryBlue),
            shadowElevation = 8.dp,
            modifier = modifier
        ) {
            Text(
                text = numberValue.toString(),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = LoopsNavyText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }
        return
    }

    val resolvedType = type ?: PatternBlockType.REPEAT
    val bgColor = when (resolvedType) {
        PatternBlockType.REPEAT -> PatternRepeatEmerald
        PatternBlockType.PRINT_STAR -> PatternPrintPurple
        PatternBlockType.NEWLINE -> PatternNewlineBlue
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            when (resolvedType) {
                PatternBlockType.REPEAT -> {
                    Text(
                        text = "repeat ${repeatCount?.toString() ?: "Drop"} times",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }

                PatternBlockType.PRINT_STAR -> {
                    Text(
                        text = "print",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFFACC15),
                        modifier = Modifier.size(15.dp)
                    )
                }

                PatternBlockType.NEWLINE -> {
                    Text(
                        text = "newline",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Bottom 4-button execution controls: Run, Step, Reset, Hint.
 */
@Composable
fun PatternControlsRow(
    isRunning: Boolean,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit,
    onHintClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onRunClick,
            enabled = !isRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = PatternActionBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("pattern_run_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text("Run", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
        }

        Button(
            onClick = onStepClick,
            enabled = !isRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = PatternActionBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("pattern_step_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.FastForward,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text("Step", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
        }

        Button(
            onClick = onResetClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = PatternActionBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("pattern_reset_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text("Reset", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
        }

        Button(
            onClick = onHintClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFACC15),
                contentColor = LoopsNavyText
            ),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("pattern_hint_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = Color(0xFFB45309),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text("Hint", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1)
        }
    }
}

internal fun findPatternBlockById(blocks: List<PatternBlock>, id: Int): PatternBlock? {
    for (block in blocks) {
        if (block.id == id) return block
        if (block is PatternBlock.RepeatBlock) {
            findPatternBlockById(block.body, id)?.let { return it }
        }
    }
    return null
}
