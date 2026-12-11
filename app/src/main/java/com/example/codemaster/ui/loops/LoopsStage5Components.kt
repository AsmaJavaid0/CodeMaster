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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HeroRepeatOptions = listOf(5, 10, 15, 20, 25, 30)

/**
 * Drag payload for Stage 5 ("Loop Control Hero") blocks.
 */
sealed interface HeroDragPayload {
    data class Palette(val type: HeroBlockType) : HeroDragPayload
    data class Workspace(val blockId: Int) : HeroDragPayload
}

private fun heroScratchBlockShape(cornerPx: Float = 22f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val notchStart = (w * 0.14f).coerceAtLeast(16f)
    val notchEnd = notchStart + (w * 0.16f).coerceIn(20f, 32f)
    val notchDepth = (h * 0.12f).coerceIn(3.5f, 6f)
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
 * Top bar + 5-stage indicator bar highlighting Stage 5 ("Loop Control Hero").
 */
@Composable
fun LoopControlTopHeader(
    coins: Int,
    highestUnlockedStage: Int,
    stage1Completed: Boolean,
    stage2Completed: Boolean,
    stage3Completed: Boolean,
    stage4Completed: Boolean,
    stage5Completed: Boolean,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onOpenInfoDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 1.dp)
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            for (stage in 1..5) {
                val isCurrent = stage == 5
                val isCompleted = when (stage) {
                    1 -> stage1Completed
                    2 -> stage2Completed
                    3 -> stage3Completed
                    4 -> stage4Completed
                    else -> stage5Completed
                }
                val isUnlocked = stage <= highestUnlockedStage

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .testTag("hero_stepper_stage_$stage")
                        .size(if (isCurrent) 30.dp else 23.dp)
                        .clickable {
                            if (isCurrent) {
                                onOpenInfoDialog()
                            } else if (isUnlocked && stage <= 4) {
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
                        if (!isCurrent && isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Stage $stage complete",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        } else {
                            Text(
                                text = stage.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCurrent) Color.White else LoopsSlateText
                            )
                        }
                    }
                }

                if (stage < 5) {
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                    ) {
                        drawLine(
                            color = LoopsGoalGreen.copy(alpha = 0.7f),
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
 * Stage 5 title banner card with PainterPaletteIcon, title/subtitle, and blue circular Info button.
 */
@Composable
fun LoopControlTitleCard(
    spec: LoopControlHeroSpec,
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
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            PainterPaletteIcon(modifier = Modifier.size(34.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Stage ${spec.stageNumber} of ${spec.totalStages}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoopsPrimaryBlue,
                    maxLines = 1
                )
                Text(
                    text = spec.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = LoopsNavyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spec.subtitle,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = LoopsSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("hero_info_button")
                    .clip(CircleShape)
                    .background(LoopsPrimaryBlue)
                    .clickable(onClick = onInfoClick)
            ) {
                Text(
                    text = "i",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

/**
 * Dark navy Stage 5 interactive puzzle card:
 * Goal pill (`Collect 5 stars`), animated 5x5 star grid on the left,
 * and Star Progress + control hint card on the right.
 */
@Composable
fun DarkLoopControlBoardCard(
    spec: LoopControlHeroSpec,
    robotCoord: MazeCoord,
    visitedCoords: Set<MazeCoord>,
    collectedStars: Set<MazeCoord>,
    statusText: String?,
    currentIteration: Int,
    totalIterations: Int,
    modifier: Modifier = Modifier
) {
    val animatedRow by animateFloatAsState(
        targetValue = robotCoord.row.toFloat(),
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "heroRobotRow"
    )
    val animatedCol by animateFloatAsState(
        targetValue = robotCoord.col.toFloat(),
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "heroRobotCol"
    )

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
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF0A1A3D),
                    border = BorderStroke(1.dp, Color(0xFF315DA8))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFACC15),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Goal: Collect ${spec.targetStars} stars",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                if (totalIterations > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0C4A6E),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8))
                    ) {
                        Text(
                            text = "Loop $currentIteration/$totalIterations",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE0F2FE),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // 5x5 interactive puzzle grid
                BoxWithConstraints(
                    contentAlignment = Alignment.Center
                ) {
                    val boardSize = maxWidth.coerceAtMost(156.dp)
                    val cellSize = boardSize / spec.gridCols
                    val cellGap = 3.dp
                    val innerCellSize = cellSize - cellGap

                    Box(
                        modifier = Modifier
                            .size(boardSize)
                            .testTag("hero_5x5_grid")
                            .padding(cellGap / 2)
                    ) {
                        for (r in 0 until spec.gridRows) {
                            for (c in 0 until spec.gridCols) {
                                val coord = MazeCoord(r, c)
                                val hasUncollectedStar = coord in spec.starCoords && coord !in collectedStars
                                val wasStarCollected = coord in spec.starCoords && coord in collectedStars
                                val isCurrent = coord == robotCoord
                                val isVisited = coord in visitedCoords

                                val tileBg by animateColorAsState(
                                    targetValue = when {
                                        isCurrent -> Color(0xFF1D4ED8)
                                        wasStarCollected -> Color(0xFF1E3A5F)
                                        isVisited -> Color(0xFF284B87)
                                        else -> Color(0xFF203C6E)
                                    },
                                    label = "heroTileBg_${r}_$c"
                                )
                                val tileBorder by animateColorAsState(
                                    targetValue = when {
                                        isCurrent -> Color(0xFF38BDF8)
                                        hasUncollectedStar -> Color(0xFFFACC15).copy(alpha = 0.55f)
                                        wasStarCollected -> Color(0xFF34D399).copy(alpha = 0.5f)
                                        isVisited -> Color(0xFF60A5FA).copy(alpha = 0.45f)
                                        else -> Color(0xFF33558F)
                                    },
                                    label = "heroTileBorder_${r}_$c"
                                )

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .testTag("hero_tile_${r}_$c")
                                        .offset(x = cellSize * c, y = cellSize * r)
                                        .size(innerCellSize)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(tileBg)
                                        .border(
                                            width = if (isCurrent) 1.6.dp else 0.9.dp,
                                            color = tileBorder,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                ) {
                                    val starScale by animateFloatAsState(
                                        targetValue = if (hasUncollectedStar) 1f else 0f,
                                        animationSpec = tween(durationMillis = 220),
                                        label = "heroStar_${r}_$c"
                                    )
                                    if (hasUncollectedStar || starScale > 0.05f) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Star at ($r,$c)",
                                            tint = Color(0xFFFACC15),
                                            modifier = Modifier
                                                .size(innerCellSize * 0.72f)
                                                .scale(starScale)
                                        )
                                    } else if (wasStarCollected && !isCurrent) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Collected",
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(innerCellSize * 0.46f)
                                        )
                                    }
                                }
                            }
                        }

                        // Animated Robot overlay
                        val robotSize = innerCellSize * 0.8f
                        val pad = (innerCellSize - robotSize) / 2f
                        val density = LocalDensity.current
                        val xDp = with(density) { (cellSize.toPx() * animatedCol + pad.toPx()).toDp() }
                        val yDp = with(density) { (cellSize.toPx() * animatedRow + pad.toPx()).toDp() }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = xDp, y = yDp)
                                .size(robotSize)
                        ) {
                            CuteRobotHead(
                                bodyColor = Color(0xFF38BDF8),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // Right column: White Progress counter card + break/continue prompt
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.2.dp, Color(0xFF93C5FD)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hero_star_counter")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(LoopsPrimaryBlue)
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Progress",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = Color.White
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFACC15),
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "${collectedStars.size} / ${spec.targetStars}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = LoopsNavyText
                                )
                            }
                        }
                    }

                    Text(
                        text = statusText ?: "Use break to stop at 5 stars, or continue to skip unwanted tiles.",
                        fontSize = 10.sp,
                        lineHeight = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE0F2FE),
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Left card displaying draggable/tappable Stage 5 blocks:
 * `repeat [5 ▾] times`, `break`, `continue`, `move forward`.
 */
@Composable
fun LoopControlAvailableBlocksCard(
    enabled: Boolean,
    paletteRepeatCount: Int,
    activeDragPayload: HeroDragPayload?,
    onRepeatCountChange: (Int) -> Unit,
    onTapBlock: (HeroBlockType) -> Unit,
    onStartDrag: (HeroDragPayload, Offset, Size, Offset) -> Unit,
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
                .padding(8.dp)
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

            Spacer(modifier = Modifier.height(7.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HeroPaletteRepeatBlock(
                    repeatCount = paletteRepeatCount,
                    enabled = enabled,
                    isDragging = activeDragPayload is HeroDragPayload.Palette &&
                        activeDragPayload.type == HeroBlockType.REPEAT,
                    onRepeatCountChange = onRepeatCountChange,
                    onClick = { if (enabled) onTapBlock(HeroBlockType.REPEAT) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(HeroDragPayload.Palette(HeroBlockType.REPEAT), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )

                HeroPaletteSimpleBlock(
                    type = HeroBlockType.BREAK,
                    enabled = enabled,
                    isDragging = activeDragPayload is HeroDragPayload.Palette &&
                        activeDragPayload.type == HeroBlockType.BREAK,
                    onClick = { if (enabled) onTapBlock(HeroBlockType.BREAK) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(HeroDragPayload.Palette(HeroBlockType.BREAK), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )

                HeroPaletteSimpleBlock(
                    type = HeroBlockType.CONTINUE,
                    enabled = enabled,
                    isDragging = activeDragPayload is HeroDragPayload.Palette &&
                        activeDragPayload.type == HeroBlockType.CONTINUE,
                    onClick = { if (enabled) onTapBlock(HeroBlockType.CONTINUE) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(HeroDragPayload.Palette(HeroBlockType.CONTINUE), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )

                HeroPaletteSimpleBlock(
                    type = HeroBlockType.MOVE_FORWARD,
                    enabled = enabled,
                    isDragging = activeDragPayload is HeroDragPayload.Palette &&
                        activeDragPayload.type == HeroBlockType.MOVE_FORWARD,
                    onClick = { if (enabled) onTapBlock(HeroBlockType.MOVE_FORWARD) },
                    onStartDrag = { topLeft, sizePx, ptr ->
                        onStartDrag(HeroDragPayload.Palette(HeroBlockType.MOVE_FORWARD), topLeft, sizePx, ptr)
                    },
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }
        }
    }
}

@Composable
private fun HeroPaletteRepeatBlock(
    repeatCount: Int,
    enabled: Boolean,
    isDragging: Boolean,
    onRepeatCountChange: (Int) -> Unit,
    onClick: () -> Unit,
    onStartDrag: (Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }
    var menuExpanded by remember { mutableStateOf(false) }

    val blockShape = remember { heroScratchBlockShape() }

    Surface(
        shape = blockShape,
        color = PatternRepeatEmerald,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_palette_repeat")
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
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 9.dp)
        ) {
            Text(
                text = "repeat",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = Color.White,
                maxLines = 1
            )

            Box {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    modifier = Modifier
                        .testTag("hero_palette_repeat_picker")
                        .clickable(enabled = enabled) { menuExpanded = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = repeatCount.toString(),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = LoopsNavyText
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = "Choose repeat count",
                            tint = LoopsNavyText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    HeroRepeatOptions.forEach { count ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "$count times",
                                    fontWeight = if (count == repeatCount) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            },
                            onClick = {
                                onRepeatCountChange(count)
                                menuExpanded = false
                            }
                        )
                    }
                }
            }

            Text(
                text = "times",
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HeroPaletteSimpleBlock(
    type: HeroBlockType,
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
    val blockShape = remember { heroScratchBlockShape() }

    val bgColor = heroBlockColor(type)
    val tag = when (type) {
        HeroBlockType.REPEAT -> "hero_palette_repeat"
        HeroBlockType.BREAK -> "hero_palette_break"
        HeroBlockType.CONTINUE -> "hero_palette_continue"
        HeroBlockType.MOVE_FORWARD -> "hero_palette_move_forward"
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
        Text(
            text = type.label,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp,
            color = Color.White,
            modifier = Modifier.padding(start = 12.dp, end = 10.dp, top = 5.dp, bottom = 9.dp)
        )
    }
}

/**
 * Right card ("Your Code") supporting `repeat`, `break`, `continue`, `move forward`,
 * drag-and-drop nesting, active block highlight, and inline feedback.
 */
@Composable
fun LoopControlCodeWorkspace(
    program: List<HeroBlock>,
    blocksUsed: Int,
    insertTarget: Stage5InsertTarget,
    activeBlockId: Int?,
    isExecuting: Boolean,
    hoveredMainWorkspace: Boolean,
    hoveredRepeatBodyId: Int?,
    activeDragPayload: HeroDragPayload?,
    feedback: LoopFeedback?,
    onMainWorkspaceBounds: (Rect) -> Unit,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (Stage5InsertTarget) -> Unit,
    onUpdateBlockRepeatCount: (blockId: Int, newTimes: Int) -> Unit,
    onStartWorkspaceDrag: (HeroDragPayload.Workspace, Offset, Size, Offset) -> Unit,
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
                .padding(8.dp)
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
                        fontSize = 12.sp,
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
                        .size(24.dp)
                        .testTag("hero_clear_workspace")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear workspace",
                        tint = if (!isExecuting && program.isNotEmpty()) LoopsPrimaryBlue else LoopsSlateText.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            val isMainTarget = insertTarget == Stage5InsertTarget.TopLevel
            val boxBorderColor = when {
                hoveredMainWorkspace -> LoopsPrimaryBlue
                isMainTarget && program.isNotEmpty() -> LoopsPrimaryBlue.copy(alpha = 0.45f)
                else -> Color(0xFFD7E4FA)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("hero_workspace_drop_area")
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        onMainWorkspaceBounds(
                            Rect(pos, Size(coords.size.width.toFloat(), coords.size.height.toFloat()))
                        )
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hoveredMainWorkspace) LoopsLightBlue.copy(alpha = 0.45f) else Color(0xFFFAFBFD))
                    .clickable(enabled = !isExecuting) {
                        onSelectInsertTarget(Stage5InsertTarget.TopLevel)
                    }
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = boxBorderColor,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx()),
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
                            HeroProgramBlockNode(
                                block = block,
                                depth = 0,
                                indexInParent = idx,
                                siblingCount = program.size,
                                insertTarget = insertTarget,
                                activeBlockId = activeBlockId,
                                isExecuting = isExecuting,
                                hoveredRepeatBodyId = hoveredRepeatBodyId,
                                activeDragPayload = activeDragPayload,
                                onRepeatBodyBounds = onRepeatBodyBounds,
                                onSelectInsertTarget = onSelectInsertTarget,
                                onUpdateBlockRepeatCount = onUpdateBlockRepeatCount,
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
                        .testTag("hero_feedback_banner")
                ) {
                    Text(
                        text = "${feedback.title} ${feedback.message}",
                        fontSize = 10.sp,
                        lineHeight = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoopsNavyText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroProgramBlockNode(
    block: HeroBlock,
    depth: Int,
    indexInParent: Int,
    siblingCount: Int,
    insertTarget: Stage5InsertTarget,
    activeBlockId: Int?,
    isExecuting: Boolean,
    hoveredRepeatBodyId: Int?,
    activeDragPayload: HeroDragPayload?,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (Stage5InsertTarget) -> Unit,
    onUpdateBlockRepeatCount: (blockId: Int, newTimes: Int) -> Unit,
    onStartWorkspaceDrag: (HeroDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit
) {
    when (block) {
        is HeroBlock.RepeatBlock -> {
            HeroRepeatContainerCard(
                block = block,
                depth = depth,
                indexInParent = indexInParent,
                siblingCount = siblingCount,
                insertTarget = insertTarget,
                activeBlockId = activeBlockId,
                isExecuting = isExecuting,
                hoveredRepeatBodyId = hoveredRepeatBodyId,
                activeDragPayload = activeDragPayload,
                onRepeatBodyBounds = onRepeatBodyBounds,
                onSelectInsertTarget = onSelectInsertTarget,
                onUpdateBlockRepeatCount = onUpdateBlockRepeatCount,
                onStartWorkspaceDrag = onStartWorkspaceDrag,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onRemoveBlock = onRemoveBlock
            )
        }

        is HeroBlock.BreakBlock,
        is HeroBlock.ContinueBlock,
        is HeroBlock.MoveForwardBlock -> {
            HeroLeafBlockRow(
                block = block,
                indexInParent = indexInParent,
                siblingCount = siblingCount,
                isActive = activeBlockId == block.id,
                isExecuting = isExecuting,
                isBeingDragged = activeDragPayload is HeroDragPayload.Workspace &&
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
private fun HeroRepeatContainerCard(
    block: HeroBlock.RepeatBlock,
    depth: Int,
    indexInParent: Int,
    siblingCount: Int,
    insertTarget: Stage5InsertTarget,
    activeBlockId: Int?,
    isExecuting: Boolean,
    hoveredRepeatBodyId: Int?,
    activeDragPayload: HeroDragPayload?,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (Stage5InsertTarget) -> Unit,
    onUpdateBlockRepeatCount: (blockId: Int, newTimes: Int) -> Unit,
    onStartWorkspaceDrag: (HeroDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveBlock: (Int) -> Unit
) {
    val isTargeted = insertTarget == Stage5InsertTarget.InsideRepeat(block.id)
    val isHovered = hoveredRepeatBodyId == block.id
    val isActive = activeBlockId == block.id
    val isBeingDragged = activeDragPayload is HeroDragPayload.Workspace &&
        activeDragPayload.blockId == block.id

    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }
    var countMenuOpen by remember { mutableStateOf(false) }

    val headerColor = if (depth == 0) PatternRepeatDarkEmerald else PatternRepeatEmerald
    val spineColor = headerColor
    val containerBorderColor = when {
        isHovered -> LoopsPrimaryBlue
        isActive -> LoopsGoldAccent
        isTargeted -> headerColor
        else -> headerColor.copy(alpha = 0.55f)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (depth == 0) PatternRepeatMintBg else Color.White,
        border = BorderStroke(if (isHovered || isTargeted) 1.8.dp else 1.1.dp, containerBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_repeat_block_${block.id}")
            .alpha(if (isBeingDragged) 0.35f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                                    HeroDragPayload.Workspace(block.id),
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
                        onSelectInsertTarget(Stage5InsertTarget.InsideRepeat(block.id))
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "repeat",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp,
                        color = Color.White
                    )

                    Box {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White,
                            modifier = Modifier
                                .testTag("hero_block_count_${block.id}")
                                .clickable(enabled = !isExecuting) { countMenuOpen = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = block.times.toString(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    color = LoopsNavyText
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = "Edit repeat count",
                                    tint = LoopsNavyText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = countMenuOpen,
                            onDismissRequest = { countMenuOpen = false }
                        ) {
                            HeroRepeatOptions.forEach { count ->
                                DropdownMenuItem(
                                    text = { Text("$count times") },
                                    onClick = {
                                        onUpdateBlockRepeatCount(block.id, count)
                                        countMenuOpen = false
                                    }
                                )
                            }
                        }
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
                        .testTag("hero_repeat_body_${block.id}")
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
                            onSelectInsertTarget(Stage5InsertTarget.InsideRepeat(block.id))
                        }
                        .padding(5.dp)
                ) {
                    if (block.body.isEmpty()) {
                        Text(
                            text = if (isHovered) "Drop inside repeat!" else "Drop move forward / continue / break",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isHovered) LoopsPrimaryBlue else LoopsSlateText,
                            modifier = Modifier.padding(vertical = 4.dp, horizontal = 3.dp)
                        )
                    } else {
                        block.body.forEachIndexed { childIdx, child ->
                            HeroProgramBlockNode(
                                block = child,
                                depth = depth + 1,
                                indexInParent = childIdx,
                                siblingCount = block.body.size,
                                insertTarget = insertTarget,
                                activeBlockId = activeBlockId,
                                isExecuting = isExecuting,
                                hoveredRepeatBodyId = hoveredRepeatBodyId,
                                activeDragPayload = activeDragPayload,
                                onRepeatBodyBounds = onRepeatBodyBounds,
                                onSelectInsertTarget = onSelectInsertTarget,
                                onUpdateBlockRepeatCount = onUpdateBlockRepeatCount,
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
        }
    }
}

@Composable
private fun HeroLeafBlockRow(
    block: HeroBlock,
    indexInParent: Int,
    siblingCount: Int,
    isActive: Boolean,
    isExecuting: Boolean,
    isBeingDragged: Boolean,
    onStartWorkspaceDrag: (HeroDragPayload.Workspace, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    var topLeft by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(Size.Zero) }

    val type = when (block) {
        is HeroBlock.BreakBlock -> HeroBlockType.BREAK
        is HeroBlock.ContinueBlock -> HeroBlockType.CONTINUE
        is HeroBlock.MoveForwardBlock -> HeroBlockType.MOVE_FORWARD
        is HeroBlock.RepeatBlock -> HeroBlockType.REPEAT
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = heroBlockColor(type),
        border = if (isActive) BorderStroke(2.dp, LoopsGoldAccent) else null,
        shadowElevation = if (isActive) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_leaf_block_${block.id}")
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
                            HeroDragPayload.Workspace(block.id),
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
            Text(
                text = type.label,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = Color.White,
                maxLines = 1
            )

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
 * Floating drag preview rendered over the screen during block dragging.
 */
@Composable
fun HeroDraggedBlockPreview(
    type: HeroBlockType,
    repeatCount: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = heroBlockColor(type),
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Text(
            text = if (type == HeroBlockType.REPEAT) "repeat $repeatCount times" else type.label,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

/**
 * Bottom trophy + 3-star progress pill matching the Stage 5 reference screenshot (`🏆 Progress ☆☆☆`).
 */
@Composable
fun LoopControlProgressFooter(
    starsEarned: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White,
        border = BorderStroke(1.dp, LoopsCardBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_progress_footer")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = LoopsGoldAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Progress",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = LoopsPrimaryBlue
            )
            Spacer(modifier = Modifier.width(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (i in 1..3) {
                    val earned = i <= starsEarned
                    Icon(
                        imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = null,
                        tint = if (earned) LoopsGoldAccent else Color(0xFFCBD5E1),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun heroBlockColor(type: HeroBlockType): Color = when (type) {
    HeroBlockType.REPEAT -> PatternRepeatEmerald
    HeroBlockType.BREAK -> PatternPrintPurple
    HeroBlockType.CONTINUE -> Color(0xFF1D88E5)
    HeroBlockType.MOVE_FORWARD -> PatternActionBlue
}

internal fun findHeroBlockById(blocks: List<HeroBlock>, id: Int): HeroBlock? {
    for (block in blocks) {
        if (block.id == id) return block
        if (block is HeroBlock.RepeatBlock) {
            findHeroBlockById(block.body, id)?.let { return it }
        }
    }
    return null
}
