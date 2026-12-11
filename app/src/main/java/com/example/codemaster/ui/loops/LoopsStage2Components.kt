package com.example.codemaster.ui.loops

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

private val BlocklyPurple = Color(0xFF9346B2)
private val BlocklyPurpleBorder = Color(0xFF6B2A85)
private val BlocklyPurpleActive = Color(0xFFAC5BCA)
private val BlocklyPurplePill = Color(0xFFB57BC9)
private val BlocklyTeal = Color(0xFF009B7D)
private val BlocklyTealDark = Color(0xFF00765E)

/**
 * Custom interlocking Blockly-style puzzle-piece shape with a top socket notch and
 * bottom connector tab so consecutive blocks snap cleanly together.
 */
fun puzzleBlockShape(
    hasTopNotch: Boolean = true,
    hasBottomTab: Boolean = true
): GenericShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val tabH = (h * 0.14f).coerceIn(8f, 16f)
    val bodyBottom = if (hasBottomTab) h - tabH else h
    val r = (h * 0.18f).coerceIn(10f, 22f)
    val tabX = (w * 0.14f).coerceIn(24f, 56f)
    val tabW = (w * 0.18f).coerceIn(32f, 52f)
    val inset = tabW * 0.18f

    moveTo(0f, r)
    quadraticTo(0f, 0f, r, 0f)

    if (hasTopNotch) {
        lineTo(tabX, 0f)
        lineTo(tabX + inset, tabH)
        lineTo(tabX + tabW - inset, tabH)
        lineTo(tabX + tabW, 0f)
    }

    lineTo(w - r, 0f)
    quadraticTo(w, 0f, w, r)
    lineTo(w, bodyBottom - r)
    quadraticTo(w, bodyBottom, w - r, bodyBottom)

    if (hasBottomTab) {
        lineTo(tabX + tabW, bodyBottom)
        lineTo(tabX + tabW - inset, h)
        lineTo(tabX + inset, h)
        lineTo(tabX, bodyBottom)
    }

    lineTo(r, bodyBottom)
    quadraticTo(0f, bodyBottom, 0f, bodyBottom - r)
    close()
}

/**
 * Payload dragged from the Stage 2 block palette or workspace.
 */
sealed interface Stage2DragPayload {
    data class PaletteBlock(val type: LoopPaletteBlockType) : Stage2DragPayload
    data class PaletteNumber(val value: Int) : Stage2DragPayload
    data class WorkspaceBlock(val blockId: Int) : Stage2DragPayload
}

/**
 * Stage 2 Mission card ("Make the robot walk 6 steps using as few blocks as possible.")
 * with visual target summary and optional Learn-mode explanation.
 */
@Composable
fun Stage2MissionCard(
    blocksUsed: Int,
    mode: LoopMode,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LoopsMintBorder)
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        drawCircle(
                            color = Color.White,
                            radius = size.minDimension * 0.42f,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = size.minDimension * 0.16f
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mission: Guide the robot through the maze! Walk 3 steps, turn right at the corner, and walk 3 steps to reach the flag.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = LoopsNavyText
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LoopsLightBlue,
                            modifier = Modifier.border(1.dp, LoopsCardBorder, RoundedCornerShape(50))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = LoopsNavyText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "MAZE",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = LoopsNavyText
                                )
                            }
                        }

                        Text(text = "→", fontWeight = FontWeight.Bold, color = LoopsSlateText)

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LoopsLightBlue,
                            modifier = Modifier.border(1.dp, LoopsCardBorder, RoundedCornerShape(50))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = null,
                                    tint = LoopsPrimaryBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "≤ 5",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = LoopsNavyText
                                )
                            }
                        }

                        if (blocksUsed > 0) {
                            Text(
                                text = "Now: $blocksUsed",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (blocksUsed <= 5) LoopsGoalGreen else LoopsSlateText
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = mode == LoopMode.LEARN) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LoopsMintBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .border(1.dp, LoopsMintBorder.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = LoopsMintBorder,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Learn: Use repeat 3 to walk to the corner, turn right, and use repeat 3 to walk down to the green flag!",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = LoopsNavyText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive dark 5x5 grid maze board used by Stage 2 ("Shrink the Code!").
 */
@Composable
fun LoopsMazeGridBoard(
    spec: LoopMazeSpec,
    robotCoord: MazeCoord,
    robotDirection: MazeDirection,
    visitedTiles: Set<MazeCoord>,
    collectedCoins: Set<MazeCoord>,
    hitWallCoord: MazeCoord?,
    executedStepsCount: Int,
    totalCompiledSteps: Int,
    currentIteration: Int,
    totalIterationsForActiveRepeat: Int,
    modifier: Modifier = Modifier,
    maxBoardSize: Dp = 175.dp
) {
    val animatedRow by animateFloatAsState(
        targetValue = robotCoord.row.toFloat(),
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "stage2MazeRow"
    )
    val animatedCol by animateFloatAsState(
        targetValue = robotCoord.col.toFloat(),
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "stage2MazeCol"
    )
    val animatedRotation by animateFloatAsState(
        targetValue = robotDirection.degrees.toFloat(),
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "stage2MazeRot"
    )

    var inspectedTile by remember { mutableStateOf<MazeCoord?>(null) }

    val pulseTransition = rememberInfiniteTransition(label = "stage2CoinPulse")
    val coinPulse by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stage2CoinScale"
    )

    val mazeDarkCard = Color(0xFF0F172A)
    val mazeDarkBorder = Color(0xFF334155)
    val mazeArenaBg = Color(0xFF090F1E)
    val mazeWallBg = Color(0xFF1B2438)
    val mazeWallInner = Color(0xFF28354F)
    val mazeWallBorder = Color(0xFF111827)
    val mazePathBg = Color(0xFF172A46)
    val mazePathVisitedBg = Color(0xFF1A3A63)
    val mazePathActiveBg = Color(0xFF0C4A6E)
    val mazeCyanGlow = Color(0xFF38BDF8)
    val mazeEmeraldBg = Color(0xFF064E3B)
    val mazeEmeraldGlow = Color(0xFF34D399)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = mazeDarkCard,
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .border(1.5.dp, mazeDarkBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "LOOP MAZE (${spec.rows}×${spec.cols})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFF94A3B8)
                )

                val progressLabel = if (totalIterationsForActiveRepeat > 0) {
                    "Loop: $currentIteration/$totalIterationsForActiveRepeat"
                } else if (totalCompiledSteps > 0) {
                    "Step: $executedStepsCount/$totalCompiledSteps"
                } else {
                    "Step: 0"
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (executedStepsCount > 0) Color(0xFF0C4A6E) else Color(0xFF1E293B),
                    modifier = Modifier.border(
                        1.dp,
                        if (executedStepsCount > 0) mazeCyanGlow else mazeDarkBorder,
                        RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = progressLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (executedStepsCount > 0) Color(0xFFE0F2FE) else Color(0xFFCBD5E1),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val boardSize = maxWidth.coerceAtMost(maxBoardSize)
                val cellSize = boardSize / spec.cols
                val cellGap = 4.dp
                val innerCellSize = cellSize - cellGap

                Box(
                    modifier = Modifier
                        .size(boardSize)
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(16.dp))
                        .background(mazeArenaBg)
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
                        .padding(cellGap / 2)
                ) {
                    for (r in 0 until spec.rows) {
                        for (c in 0 until spec.cols) {
                            val coord = MazeCoord(r, c)
                            val isWalkable = coord in spec.walkableTiles
                            val isStart = coord == spec.startCoord
                            val isGoal = coord == spec.goalCoord
                            val isCorner = coord == spec.cornerCoord
                            val isCurrent = coord == robotCoord
                            val isVisited = coord in visitedTiles
                            val hasUncollectedCoin = coord in spec.coinTiles && coord !in collectedCoins
                            val isHitWall = hitWallCoord == coord
                            val isInspected = inspectedTile == coord

                            val tileBg by animateColorAsState(
                                targetValue = when {
                                    isHitWall -> Color(0xFF7F1D1D)
                                    !isWalkable -> mazeWallBg
                                    isGoal && isCurrent -> Color(0xFF065F46)
                                    isGoal -> mazeEmeraldBg
                                    isCurrent -> mazePathActiveBg
                                    isVisited -> mazePathVisitedBg
                                    else -> mazePathBg
                                },
                                label = "s2MazeTileBg_${r}_$c"
                            )
                            val tileBorder by animateColorAsState(
                                targetValue = when {
                                    isHitWall -> Color(0xFFEF4444)
                                    isInspected -> LoopsGoldAccent
                                    !isWalkable -> mazeWallBorder
                                    isGoal -> mazeEmeraldGlow
                                    isCurrent -> mazeCyanGlow
                                    isVisited -> mazeCyanGlow.copy(alpha = 0.65f)
                                    else -> Color(0xFF2B4670)
                                },
                                label = "s2MazeTileBorder_${r}_$c"
                            )

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .offset(x = cellSize * c, y = cellSize * r)
                                    .size(innerCellSize)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tileBg)
                                    .border(
                                        width = if (isCurrent || isGoal || isHitWall || isInspected) 2.dp else 1.2.dp,
                                        color = tileBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        inspectedTile = if (inspectedTile == coord) null else coord
                                    }
                            ) {
                                when {
                                    !isWalkable -> {
                                        Box(
                                            modifier = Modifier
                                                .size(innerCellSize * 0.42f)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(mazeWallInner)
                                                .border(1.dp, Color(0xFF364766), RoundedCornerShape(5.dp))
                                        )
                                    }

                                    isGoal -> {
                                        Icon(
                                            imageVector = Icons.Rounded.Flag,
                                            contentDescription = "Destination Flag",
                                            tint = mazeEmeraldGlow,
                                            modifier = Modifier.size(innerCellSize * 0.54f)
                                        )
                                    }

                                    hasUncollectedCoin -> {
                                        CoinBadgeIcon(
                                            size = innerCellSize * 0.48f,
                                            modifier = Modifier.scale(coinPulse)
                                        )
                                    }

                                    isCorner && !isCurrent -> {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDownward,
                                            contentDescription = "Turn Down",
                                            tint = mazeCyanGlow.copy(alpha = 0.75f),
                                            modifier = Modifier.size(innerCellSize * 0.38f)
                                        )
                                    }

                                    isStart && !isCurrent -> {
                                        Text(
                                            text = "S",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = mazeCyanGlow
                                        )
                                    }

                                    r == 0 && c in 1..3 && !isCurrent -> {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = mazeCyanGlow.copy(alpha = 0.45f),
                                            modifier = Modifier.size(innerCellSize * 0.34f)
                                        )
                                    }

                                    c == 4 && r in 1..3 && !isCurrent -> {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDownward,
                                            contentDescription = null,
                                            tint = mazeCyanGlow.copy(alpha = 0.45f),
                                            modifier = Modifier.size(innerCellSize * 0.34f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val robotSize = innerCellSize * 0.72f
                    val padOffset = (innerCellSize - robotSize) / 2f
                    val density = LocalDensity.current
                    val xOffsetDp = with(density) { (cellSize.toPx() * animatedCol + padOffset.toPx()).toDp() }
                    val yOffsetDp = with(density) { (cellSize.toPx() * animatedRow + padOffset.toPx()).toDp() }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = xOffsetDp, y = yOffsetDp)
                            .size(robotSize)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = animatedRotation }
                        ) {
                            CuteRobotHead(
                                isWarning = hitWallCoord != null,
                                bodyColor = mazeCyanGlow,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .graphicsLayer { rotationZ = animatedRotation }
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(x = robotSize * 0.38f)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(LoopsGoldAccent)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            val tileHint = when (val tapped = inspectedTile) {
                null -> "Tap any maze tile to inspect path or walls"
                spec.startCoord -> "Start (${tapped.row},${tapped.col}): Robot begins here"
                spec.cornerCoord -> "Corner (${tapped.row},${tapped.col}): Turn right here ↓"
                spec.goalCoord -> "Flag (${tapped.row},${tapped.col}): Destination goal!"
                in spec.walkableTiles -> "Path (${tapped.row},${tapped.col}): Walkable corridor"
                else -> "Wall (${tapped.row},${tapped.col}): Blocked!"
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF1E293B),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = tileHint,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (inspectedTile != null) Color(0xFFE2E8F0) else Color(0xFF94A3B8),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Blockly-style split editor for Stage 2:
 * - LONG CODE reference strip (6 individual step chips)
 * - Left grey toolbox containing free-standing draggable puzzle blocks & numbers
 * - Right white snapping canvas where blocks interlock vertically with puzzle notches/tabs
 * - Block count & 3-star efficiency progress bar
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage2BlocklyWorkspaceCard(
    program: List<LoopProgramBlock>,
    blocksUsed: Int,
    availableCounts: List<Int>,
    insertTarget: Stage2InsertTarget,
    activeBlockId: Int?,
    isRunning: Boolean,
    hoveredToolboxDelete: Boolean,
    hoveredMainWorkspace: Boolean,
    hoveredRepeatBodyId: Int?,
    hoveredRepeatCountId: Int?,
    hoveredReplaceBlockId: Int?,
    activeDragPayload: Stage2DragPayload?,
    onToolboxBounds: (Rect) -> Unit,
    onMainWorkspaceBounds: (Rect) -> Unit,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onRepeatCountBounds: (repeatId: Int, rect: Rect) -> Unit,
    onLeafBlockBounds: (blockId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (Stage2InsertTarget) -> Unit,
    onTapPaletteBlock: (LoopPaletteBlockType) -> Unit,
    onTapPaletteNumber: (Int) -> Unit,
    onClearRepeatCount: (repeatId: Int) -> Unit,
    onMoveUp: (blockId: Int) -> Unit,
    onMoveDown: (blockId: Int) -> Unit,
    onRemoveBlock: (blockId: Int) -> Unit,
    onToggleTurnDirection: (blockId: Int, replacementType: LoopPaletteBlockType) -> Unit,
    onStartDrag: (Stage2DragPayload, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val blockCountColor = when {
        blocksUsed == 0 -> Color(0xFFF1F5F9)
        blocksUsed <= 2 -> LoopsMintBorder
        blocksUsed <= 4 -> LoopsGoldAccent
        else -> LoopsResetRed
    }
    val blockCountTextColor = if (blocksUsed == 0) LoopsSlateText else Color.White

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "YOUR CODE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        color = LoopsSlateText
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = LoopsMintBorder,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = blockCountColor,
                    modifier = Modifier.testTag("stage2_blocks_badge")
                ) {
                    Text(
                        text = "$blocksUsed ${if (blocksUsed == 1) "block" else "blocks"} (Target: ≤ 5)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = blockCountTextColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // Side-by-side Blockly split layout: Grey Toolbox (left) + White Snapping Workspace (right)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 175.dp)
            ) {
                // Left Grey Blockly Toolbox
                val toolboxBg by animateColorAsState(
                    targetValue = if (hoveredToolboxDelete) Color(0xFFFEE2E2) else Color(0xFFE6E8EC),
                    label = "toolboxBg"
                )
                val toolboxBorder by animateColorAsState(
                    targetValue = if (hoveredToolboxDelete) LoopsResetRed else Color(0xFFD0D5DD),
                    label = "toolboxBorder"
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .width(124.dp)
                        .fillMaxHeight()
                        .testTag("stage2_toolbox_panel")
                        .onGloballyPositioned { coords ->
                            val topLeft = coords.positionInRoot()
                            onToolboxBounds(
                                Rect(
                                    left = topLeft.x,
                                    top = topLeft.y,
                                    right = topLeft.x + coords.size.width,
                                    bottom = topLeft.y + coords.size.height
                                )
                            )
                        }
                        .clip(RoundedCornerShape(12.dp))
                        .background(toolboxBg)
                        .border(1.2.dp, toolboxBorder, RoundedCornerShape(12.dp))
                        .padding(4.dp)
                ) {
                    if (hoveredToolboxDelete) {
                        Text(
                            text = "Drop to delete",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LoopsResetRed
                        )
                    }

                    PaletteActionChip(
                        label = "repeat",
                        bgColor = BlocklyTeal,
                        borderColor = BlocklyTealDark,
                        contentColor = Color.White,
                        usePuzzleShape = true,
                        compact = true,
                        payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.REPEAT),
                        testTag = "palette_repeat",
                        enabled = !isRunning,
                        isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.REPEAT),
                        onTap = { onTapPaletteBlock(LoopPaletteBlockType.REPEAT) },
                        onStartDrag = onStartDrag,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel
                    )

                    PaletteActionChip(
                        label = "step forward",
                        bgColor = BlocklyPurple,
                        borderColor = BlocklyPurpleBorder,
                        contentColor = Color.White,
                        usePuzzleShape = true,
                        compact = true,
                        payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.STEP_FORWARD),
                        testTag = "palette_step_forward",
                        enabled = !isRunning,
                        isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.STEP_FORWARD),
                        onTap = { onTapPaletteBlock(LoopPaletteBlockType.STEP_FORWARD) },
                        onStartDrag = onStartDrag,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel
                    )

                    PaletteActionChip(
                        label = "turn right",
                        bgColor = BlocklyPurple,
                        borderColor = BlocklyPurpleBorder,
                        contentColor = Color.White,
                        usePuzzleShape = true,
                        compact = true,
                        turnDirectionBadge = "right ↻",
                        payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_RIGHT),
                        testTag = "palette_turn_right",
                        enabled = !isRunning,
                        isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_RIGHT),
                        onTap = { onTapPaletteBlock(LoopPaletteBlockType.TURN_RIGHT) },
                        onStartDrag = onStartDrag,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel
                    )

                    PaletteActionChip(
                        label = "turn left",
                        bgColor = BlocklyPurple,
                        borderColor = BlocklyPurpleBorder,
                        contentColor = Color.White,
                        usePuzzleShape = true,
                        compact = true,
                        turnDirectionBadge = "left ↺",
                        payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_LEFT),
                        testTag = "palette_turn_left",
                        enabled = !isRunning,
                        isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_LEFT),
                        onTap = { onTapPaletteBlock(LoopPaletteBlockType.TURN_LEFT) },
                        onStartDrag = onStartDrag,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd,
                        onDragCancel = onDragCancel
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        availableCounts.forEach { count ->
                            var topLeft by remember(count) { mutableStateOf(Offset.Zero) }
                            var sizePx by remember(count) { mutableStateOf(Size.Zero) }
                            val payload = Stage2DragPayload.PaletteNumber(count)
                            val isDragging = activeDragPayload == payload

                            NumberBlockChip(
                                number = count,
                                modifier = Modifier
                                    .testTag("palette_number_$count")
                                    .weight(1f)
                                    .alpha(if (isDragging) 0.28f else 1f)
                                    .onGloballyPositioned { coords ->
                                        topLeft = coords.positionInRoot()
                                        sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                                    }
                                    .then(
                                        if (!isRunning) {
                                            Modifier
                                                .clickable { onTapPaletteNumber(count) }
                                                .pointerInput(count, isRunning) {
                                                    detectDragGestures(
                                                        onDragStart = { localOffset ->
                                                            onStartDrag(payload, topLeft, sizePx, topLeft + localOffset)
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            onDragMove(dragAmount)
                                                        },
                                                        onDragEnd = onDragEnd,
                                                        onDragCancel = onDragCancel
                                                    )
                                                }
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                }

                // Right White Snapping Workspace Canvas
                val canvasBorderColor by animateColorAsState(
                    targetValue = when {
                        hoveredMainWorkspace -> LoopsPrimaryBlue
                        else -> Color(0xFFD6E2F5)
                    },
                    label = "blocklyCanvasBorder"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("stage2_short_code_workspace")
                        .onGloballyPositioned { coords ->
                            val topLeft = coords.positionInRoot()
                            val margin = 12f
                            onMainWorkspaceBounds(
                                Rect(
                                    left = topLeft.x - margin,
                                    top = topLeft.y - margin,
                                    right = topLeft.x + coords.size.width + margin,
                                    bottom = topLeft.y + coords.size.height + margin
                                )
                            )
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (hoveredMainWorkspace) Color(0xFFF0F7FF) else Color(0xFFFCFDFF))
                        .border(
                            width = if (hoveredMainWorkspace) 2.dp else 1.2.dp,
                            color = canvasBorderColor,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(enabled = !isRunning && program.isNotEmpty()) {
                            onSelectInsertTarget(Stage2InsertTarget.TopLevel)
                        }
                        .padding(6.dp)
                ) {
                    if (program.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawRoundRect(
                                    color = if (hoveredMainWorkspace) LoopsPrimaryBlue else Color(0xFFAAC2EC),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
                                    )
                                )
                            }
                            Text(
                                text = if (hoveredMainWorkspace) {
                                    "Drop block to snap!"
                                } else {
                                    "Drag blocks from the toolbox here to snap together"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hoveredMainWorkspace) LoopsPrimaryBlue else LoopsSlateText,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            program.forEachIndexed { index, block ->
                                val itemZIndex = (program.size - index).toFloat()
                                when (block) {
                                    is LoopProgramBlock.RepeatBlock -> {
                                        Box(
                                            modifier = Modifier
                                                .widthIn(min = 178.dp)
                                                .zIndex(itemZIndex)
                                        ) {
                                            Stage2RepeatBlockCard(
                                                block = block,
                                                canMoveUp = index > 0,
                                                canMoveDown = index < program.lastIndex,
                                                isSelectedInsertTarget = insertTarget == Stage2InsertTarget.InsideRepeat(block.id),
                                                isHoveredBody = hoveredRepeatBodyId == block.id,
                                                isHoveredCount = hoveredRepeatCountId == block.id,
                                                hoveredReplaceBlockId = hoveredReplaceBlockId,
                                                activeBlockId = activeBlockId,
                                                activeDragBlockId = (activeDragPayload as? Stage2DragPayload.WorkspaceBlock)?.blockId,
                                                isRunning = isRunning,
                                                onBodyBounds = { rect -> onRepeatBodyBounds(block.id, rect) },
                                                onCountBounds = { rect -> onRepeatCountBounds(block.id, rect) },
                                                onLeafBounds = onLeafBlockBounds,
                                                onSelectInside = {
                                                    onSelectInsertTarget(Stage2InsertTarget.InsideRepeat(block.id))
                                                },
                                                onClearCount = { onClearRepeatCount(block.id) },
                                                onMoveUp = onMoveUp,
                                                onMoveDown = onMoveDown,
                                                onRemove = onRemoveBlock,
                                                onToggleTurnDirection = onToggleTurnDirection,
                                                onStartChildDrag = { childId, topLeft, sizePx, pointer ->
                                                    onStartDrag(
                                                        Stage2DragPayload.WorkspaceBlock(childId),
                                                        topLeft,
                                                        sizePx,
                                                        pointer
                                                    )
                                                },
                                                onDragMove = onDragMove,
                                                onDragEnd = onDragEnd,
                                                onDragCancel = onDragCancel
                                            )
                                        }
                                    }

                                    is LoopProgramBlock.StepForwardBlock,
                                    is LoopProgramBlock.TurnRightBlock,
                                    is LoopProgramBlock.TurnLeftBlock -> {
                                        Box(
                                            modifier = Modifier
                                                .widthIn(min = 156.dp)
                                                .zIndex(itemZIndex)
                                        ) {
                                            Stage2LeafBlockRow(
                                                block = block,
                                                canMoveUp = index > 0,
                                                canMoveDown = index < program.lastIndex,
                                                isActiveExecution = activeBlockId == block.id,
                                                isHoveredReplace = hoveredReplaceBlockId == block.id,
                                                isBeingDragged = (activeDragPayload as? Stage2DragPayload.WorkspaceBlock)?.blockId == block.id,
                                                isRunning = isRunning,
                                                onBoundsChanged = { rect -> onLeafBlockBounds(block.id, rect) },
                                                onMoveUp = { onMoveUp(block.id) },
                                                onMoveDown = { onMoveDown(block.id) },
                                                onRemove = { onRemoveBlock(block.id) },
                                                onToggleTurnDirection = onToggleTurnDirection,
                                                onStartDrag = { topLeft, sizePx, pointer ->
                                                    onStartDrag(
                                                        Stage2DragPayload.WorkspaceBlock(block.id),
                                                        topLeft,
                                                        sizePx,
                                                        pointer
                                                    )
                                                },
                                                onDragMove = onDragMove,
                                                onDragEnd = onDragEnd,
                                                onDragCancel = onDragCancel
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Blocks used & 3-star efficiency bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Blocks used: $blocksUsed",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoopsNavyText
                )
                Text(
                    text = "3 stars at 2 or fewer",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoopsSlateText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val barFraction by animateFloatAsState(
                targetValue = (blocksUsed.coerceAtMost(6) / 6f),
                label = "blocklyProgressFraction"
            )
            val barColor by animateColorAsState(
                targetValue = when {
                    blocksUsed == 0 -> Color(0xFFE2E8F0)
                    blocksUsed <= 2 -> LoopsGoalGreen
                    blocksUsed <= 4 -> LoopsGoldAccent
                    else -> LoopsResetRed
                },
                label = "blocklyProgressColor"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}

/**
 * Combined LONG CODE (6 individual step chips) + SHORT CODE interactive workspace
 * with real drag-and-drop nesting, block reordering, removal, and 3-star efficiency bar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage2WorkspaceCard(
    program: List<LoopProgramBlock>,
    blocksUsed: Int,
    insertTarget: Stage2InsertTarget,
    activeBlockId: Int?,
    isRunning: Boolean,
    hoveredMainWorkspace: Boolean,
    hoveredRepeatBodyId: Int?,
    hoveredRepeatCountId: Int?,
    activeDragPayload: Stage2DragPayload?,
    onMainWorkspaceBounds: (Rect) -> Unit,
    onRepeatBodyBounds: (repeatId: Int, rect: Rect) -> Unit,
    onRepeatCountBounds: (repeatId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (Stage2InsertTarget) -> Unit,
    onClearRepeatCount: (repeatId: Int) -> Unit,
    onMoveUp: (blockId: Int) -> Unit,
    onMoveDown: (blockId: Int) -> Unit,
    onRemoveBlock: (blockId: Int) -> Unit,
    onStartWorkspaceDrag: (blockId: Int, topLeftInRoot: Offset, sizePx: Size, pointerInRoot: Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    showLongCodeHeader: Boolean = true,
    workspaceTitle: String = "SHORT CODE",
    emptyHintText: String = "Drag or tap blocks here to shrink code",
    targetGoalLabel: String = "3 stars at 2 or fewer",
    maxProgressBlocks: Int = 6,
    threeStarMaxBlocks: Int = 2,
    twoStarMaxBlocks: Int = 4,
    hoveredReplaceBlockId: Int? = null,
    onLeafBlockBounds: (blockId: Int, rect: Rect) -> Unit = { _, _ -> },
    onToggleTurnBlockDirection: ((blockId: Int, replacementType: LoopPaletteBlockType) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val blockCountColor = when {
        blocksUsed == 0 -> Color(0xFFF1F5F9)
        blocksUsed <= threeStarMaxBlocks -> LoopsMintBorder
        blocksUsed <= twoStarMaxBlocks -> LoopsGoldAccent
        else -> LoopsResetRed
    }
    val blockCountTextColor = if (blocksUsed == 0) LoopsSlateText else Color.White

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            if (showLongCodeHeader) {
                // LONG CODE header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LONG CODE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        color = LoopsSlateText
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFEDED)
                    ) {
                        Text(
                            text = "6 blocks",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = LoopsResetRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Six individual step chips representing the un-shrunk code
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(6) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LoopsLightBlue,
                            modifier = Modifier.border(1.dp, Color(0xFF9EC5FA), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "step",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = LoopsNavyText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Down arrow + SHORT CODE header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = null,
                        tint = LoopsMintBorder,
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.Center)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = workspaceTitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        color = LoopsSlateText
                    )
                    if (insertTarget is Stage2InsertTarget.InsideRepeat && program.isNotEmpty()) {
                        Text(
                            text = "• inserting inside repeat",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LoopsMintBorder,
                            modifier = Modifier.clickable(enabled = !isRunning) {
                                onSelectInsertTarget(Stage2InsertTarget.TopLevel)
                            }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = blockCountColor,
                    modifier = Modifier.testTag("stage2_blocks_badge")
                ) {
                    Text(
                        text = "$blocksUsed ${if (blocksUsed == 1) "block" else "blocks"}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = blockCountTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main SHORT CODE drop container
            val mainBorderColor by animateColorAsState(
                targetValue = when {
                    hoveredMainWorkspace -> LoopsPrimaryBlue
                    insertTarget == Stage2InsertTarget.TopLevel && program.isNotEmpty() -> LoopsPrimaryBlue.copy(alpha = 0.55f)
                    else -> Color(0xFFD6E2F5)
                },
                label = "mainDropBorder"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("stage2_short_code_workspace")
                    .onGloballyPositioned { coords ->
                        val topLeft = coords.positionInRoot()
                        val margin = 16f
                        onMainWorkspaceBounds(
                            Rect(
                                left = topLeft.x - margin,
                                top = topLeft.y - margin,
                                right = topLeft.x + coords.size.width + margin,
                                bottom = topLeft.y + coords.size.height + margin
                            )
                        )
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (hoveredMainWorkspace) Color(0xFFEAF3FF) else Color(0xFFF9FBFF))
                    .border(
                        width = if (hoveredMainWorkspace) 2.dp else 1.2.dp,
                        color = mainBorderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = !isRunning && program.isNotEmpty()) {
                        onSelectInsertTarget(Stage2InsertTarget.TopLevel)
                    }
                    .padding(10.dp)
            ) {
                if (program.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRoundRect(
                                color = if (hoveredMainWorkspace) LoopsPrimaryBlue else Color(0xFFAAC2EC),
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                )
                            )
                        }
                        Text(
                            text = if (hoveredMainWorkspace) "Drop block here!" else emptyHintText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hoveredMainWorkspace) LoopsPrimaryBlue else LoopsSlateText,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy((-6).dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        program.forEachIndexed { index, block ->
                            val itemZIndex = (program.size - index).toFloat()
                            when (block) {
                                is LoopProgramBlock.RepeatBlock -> {
                                    Box(modifier = Modifier.zIndex(itemZIndex)) {
                                        Stage2RepeatBlockCard(
                                            block = block,
                                            canMoveUp = index > 0,
                                            canMoveDown = index < program.lastIndex,
                                            isSelectedInsertTarget = insertTarget == Stage2InsertTarget.InsideRepeat(block.id),
                                            isHoveredBody = hoveredRepeatBodyId == block.id,
                                            isHoveredCount = hoveredRepeatCountId == block.id,
                                            hoveredReplaceBlockId = hoveredReplaceBlockId,
                                            activeBlockId = activeBlockId,
                                            activeDragBlockId = (activeDragPayload as? Stage2DragPayload.WorkspaceBlock)?.blockId,
                                            isRunning = isRunning,
                                            onBodyBounds = { rect -> onRepeatBodyBounds(block.id, rect) },
                                            onCountBounds = { rect -> onRepeatCountBounds(block.id, rect) },
                                            onLeafBounds = onLeafBlockBounds,
                                            onSelectInside = {
                                                onSelectInsertTarget(Stage2InsertTarget.InsideRepeat(block.id))
                                            },
                                            onClearCount = { onClearRepeatCount(block.id) },
                                            onMoveUp = onMoveUp,
                                            onMoveDown = onMoveDown,
                                            onRemove = onRemoveBlock,
                                            onToggleTurnDirection = onToggleTurnBlockDirection,
                                            onStartChildDrag = onStartWorkspaceDrag,
                                            onDragMove = onDragMove,
                                            onDragEnd = onDragEnd,
                                            onDragCancel = onDragCancel
                                        )
                                    }
                                }

                                is LoopProgramBlock.StepForwardBlock,
                                is LoopProgramBlock.TurnRightBlock,
                                is LoopProgramBlock.TurnLeftBlock -> {
                                    Box(modifier = Modifier.zIndex(itemZIndex)) {
                                        Stage2LeafBlockRow(
                                            block = block,
                                            canMoveUp = index > 0,
                                            canMoveDown = index < program.lastIndex,
                                            isActiveExecution = activeBlockId == block.id,
                                            isHoveredReplace = hoveredReplaceBlockId == block.id,
                                            isBeingDragged = (activeDragPayload as? Stage2DragPayload.WorkspaceBlock)?.blockId == block.id,
                                            isRunning = isRunning,
                                            onBoundsChanged = { rect -> onLeafBlockBounds(block.id, rect) },
                                            onMoveUp = { onMoveUp(block.id) },
                                            onMoveDown = { onMoveDown(block.id) },
                                            onRemove = { onRemoveBlock(block.id) },
                                            onToggleTurnDirection = onToggleTurnBlockDirection,
                                            onStartDrag = { topLeft, sizePx, pointer ->
                                                onStartWorkspaceDrag(block.id, topLeft, sizePx, pointer)
                                            },
                                            onDragMove = onDragMove,
                                            onDragEnd = onDragEnd,
                                            onDragCancel = onDragCancel
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Blocks used & star progress bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Blocks used: $blocksUsed",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoopsNavyText
                )
                Text(
                    text = targetGoalLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoopsSlateText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val barFraction by animateFloatAsState(
                targetValue = (blocksUsed.coerceAtMost(maxProgressBlocks) / maxProgressBlocks.toFloat()),
                label = "blocksProgressFraction"
            )
            val barColor by animateColorAsState(
                targetValue = when {
                    blocksUsed == 0 -> Color(0xFFE2E8F0)
                    blocksUsed <= threeStarMaxBlocks -> LoopsGoalGreen
                    blocksUsed <= twoStarMaxBlocks -> LoopsGoldAccent
                    else -> LoopsResetRed
                },
                label = "blocksProgressColor"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun Stage2RepeatBlockCard(
    block: LoopProgramBlock.RepeatBlock,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isSelectedInsertTarget: Boolean,
    isHoveredBody: Boolean,
    isHoveredCount: Boolean,
    hoveredReplaceBlockId: Int?,
    activeBlockId: Int?,
    activeDragBlockId: Int?,
    isRunning: Boolean,
    onBodyBounds: (Rect) -> Unit,
    onCountBounds: (Rect) -> Unit,
    onLeafBounds: (Int, Rect) -> Unit,
    onSelectInside: () -> Unit,
    onClearCount: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onToggleTurnDirection: ((Int, LoopPaletteBlockType) -> Unit)?,
    onStartChildDrag: (Int, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val slotScale by animateFloatAsState(
        targetValue = if (isHoveredCount) 1.1f else 1f,
        label = "repeatSlotScale"
    )
    val topBarShape = remember { puzzleBlockShape(hasTopNotch = true, hasBottomTab = false) }
    val bottomBarShape = remember { puzzleBlockShape(hasTopNotch = false, hasBottomTab = true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        // C-block top header bar in Blockly Teal
        Surface(
            shape = topBarShape,
            color = BlocklyTeal,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isSelectedInsertTarget) 2.dp else 1.4.dp,
                    color = if (isSelectedInsertTarget) Color.White else BlocklyTealDark,
                    shape = topBarShape
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 6.dp, top = 10.dp, bottom = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "repeat",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )

                    // Number drop slot (3 or 6)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .testTag("stage2_repeat_count_slot_${block.id}")
                            .scale(slotScale)
                            .width(44.dp)
                            .height(30.dp)
                            .onGloballyPositioned { coords ->
                                val topLeft = coords.positionInRoot()
                                val margin = 18f
                                onCountBounds(
                                    Rect(
                                        left = topLeft.x - margin,
                                        top = topLeft.y - margin,
                                        right = topLeft.x + coords.size.width + margin,
                                        bottom = topLeft.y + coords.size.height + margin
                                    )
                                )
                            }
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isHoveredCount -> Color(0xFFD1FAF0)
                                    block.repeatCount != null -> LoopsLavenderBg
                                    else -> Color.White
                                }
                            )
                            .then(
                                if (block.repeatCount != null && !isRunning) {
                                    Modifier.clickable(onClick = onClearCount)
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        if (block.repeatCount == null) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawRoundRect(
                                    color = if (isHoveredCount) LoopsPrimaryBlue else BlocklyTealDark,
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
                                    )
                                )
                            }
                            Text(
                                text = "?",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = if (isHoveredCount) LoopsPrimaryBlue else LoopsSlateText
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .matchParentSize()
                                    .border(1.6.dp, LoopsLavenderBorder, RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = block.repeatCount.toString(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = LoopsNavyText
                                )
                            }
                        }
                    }

                    Text(
                        text = "times",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color.White
                    )
                }

                if (!isRunning) {
                    BlockReorderRemoveControls(
                        canMoveUp = canMoveUp,
                        canMoveDown = canMoveDown,
                        onMoveUp = { onMoveUp(block.id) },
                        onMoveDown = { onMoveDown(block.id) },
                        onRemove = { onRemove(block.id) },
                        tint = Color.White
                    )
                }
            }
        }

        // C-block left spine + open mouth body drop zone
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(14.dp)
                    .fillMaxHeight()
                    .background(BlocklyTeal)
                    .border(width = 1.dp, color = BlocklyTealDark)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .testTag("stage2_repeat_body_${block.id}")
                    .onGloballyPositioned { coords ->
                        val topLeft = coords.positionInRoot()
                        val margin = 12f
                        onBodyBounds(
                            Rect(
                                left = topLeft.x - margin,
                                top = topLeft.y - margin,
                                right = topLeft.x + coords.size.width + margin,
                                bottom = topLeft.y + coords.size.height + margin
                            )
                        )
                    }
                    .background(
                        when {
                            isHoveredBody -> Color(0xFFD6F7EE)
                            isSelectedInsertTarget -> Color(0xFFF6FFFC)
                            else -> Color(0xFFFAFAFC)
                        }
                    )
                    .clickable(enabled = !isRunning, onClick = onSelectInside)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            ) {
                if (block.body.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRoundRect(
                                color = if (isHoveredBody) LoopsPrimaryBlue else BlocklyTeal.copy(alpha = 0.6f),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                style = Stroke(
                                    width = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                )
                            )
                        }
                        Text(
                            text = if (isHoveredBody) "Snap inside!" else "Snap blocks here",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isHoveredBody) LoopsPrimaryBlue else LoopsSlateText
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        block.body.forEachIndexed { childIndex, child ->
                            Box(modifier = Modifier.zIndex((block.body.size - childIndex).toFloat())) {
                                Stage2LeafBlockRow(
                                    block = child,
                                    canMoveUp = childIndex > 0,
                                    canMoveDown = childIndex < block.body.lastIndex,
                                    isActiveExecution = activeBlockId == child.id,
                                    isHoveredReplace = hoveredReplaceBlockId == child.id,
                                    isBeingDragged = activeDragBlockId == child.id,
                                    isRunning = isRunning,
                                    onBoundsChanged = { rect -> onLeafBounds(child.id, rect) },
                                    onMoveUp = { onMoveUp(child.id) },
                                    onMoveDown = { onMoveDown(child.id) },
                                    onRemove = { onRemove(child.id) },
                                    onToggleTurnDirection = onToggleTurnDirection,
                                    onStartDrag = { topLeft, sizePx, pointer ->
                                        onStartChildDrag(child.id, topLeft, sizePx, pointer)
                                    },
                                    onDragMove = onDragMove,
                                    onDragEnd = onDragEnd,
                                    onDragCancel = onDragCancel
                                )
                            }
                        }
                    }
                }
            }
        }

        // C-block bottom closing bar with puzzle connector tab
        Surface(
            shape = bottomBarShape,
            color = BlocklyTeal,
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .border(1.2.dp, BlocklyTealDark, bottomBarShape)
        ) {}
    }
}

@Composable
private fun Stage2LeafBlockRow(
    block: LoopProgramBlock,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isActiveExecution: Boolean,
    isHoveredReplace: Boolean,
    isBeingDragged: Boolean,
    isRunning: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onToggleTurnDirection: ((Int, LoopPaletteBlockType) -> Unit)?,
    onStartDrag: (Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var topLeftInRoot by remember(block.id) { mutableStateOf(Offset.Zero) }
    var sizePx by remember(block.id) { mutableStateOf(Size.Zero) }

    val blockShape = remember { puzzleBlockShape(hasTopNotch = true, hasBottomTab = true) }

    val bg by animateColorAsState(
        targetValue = when {
            isHoveredReplace -> BlocklyTeal
            isActiveExecution -> BlocklyPurpleActive
            else -> BlocklyPurple
        },
        label = "leafBg${block.id}"
    )
    val border by animateColorAsState(
        targetValue = when {
            isHoveredReplace -> Color.White
            isActiveExecution -> LoopsGoldAccent
            else -> BlocklyPurpleBorder
        },
        label = "leafBorder${block.id}"
    )

    Surface(
        shape = blockShape,
        color = bg,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isBeingDragged) 0.3f else 1f)
            .onGloballyPositioned { coords ->
                topLeftInRoot = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                onBoundsChanged(
                    Rect(
                        left = topLeftInRoot.x,
                        top = topLeftInRoot.y,
                        right = topLeftInRoot.x + sizePx.width,
                        bottom = topLeftInRoot.y + sizePx.height
                    )
                )
            }
            .border(if (isActiveExecution || isHoveredReplace) 2.2.dp else 1.4.dp, border, blockShape)
            .then(
                if (!isRunning) {
                    Modifier.pointerInput(block.id, isRunning) {
                        detectDragGestures(
                            onDragStart = { localOffset ->
                                onStartDrag(topLeftInRoot, sizePx, topLeftInRoot + localOffset)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onDragMove(dragAmount)
                            },
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 6.dp)
        ) {
            when (block) {
                is LoopProgramBlock.TurnRightBlock,
                is LoopProgramBlock.TurnLeftBlock -> {
                    val isLeft = block is LoopProgramBlock.TurnLeftBlock
                    var showTurnMenu by remember(block.id) { mutableStateOf(false) }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "turn",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = Color.White
                        )
                        Box {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BlocklyPurplePill,
                                modifier = Modifier
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                    .then(
                                        if (!isRunning && onToggleTurnDirection != null) {
                                            Modifier.clickable { showTurnMenu = true }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (isLeft) "left ↺" else "right ↻",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = "Change turn direction",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showTurnMenu,
                                onDismissRequest = { showTurnMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("left ↺", fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        showTurnMenu = false
                                        onToggleTurnDirection?.invoke(block.id, LoopPaletteBlockType.TURN_LEFT)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("right ↻", fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        showTurnMenu = false
                                        onToggleTurnDirection?.invoke(block.id, LoopPaletteBlockType.TURN_RIGHT)
                                    }
                                )
                            }
                        }
                    }
                }

                is LoopProgramBlock.StepForwardBlock -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "step forward",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp,
                            color = Color.White
                        )
                    }
                }

                is LoopProgramBlock.RepeatBlock -> {
                    Text(
                        text = "repeat",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }

            if (!isRunning) {
                BlockReorderRemoveControls(
                    canMoveUp = canMoveUp,
                    canMoveDown = canMoveDown,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                    onRemove = onRemove,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun BlockReorderRemoveControls(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    tint: Color = LoopsSlateText
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (canMoveUp) {
            IconButton(onClick = onMoveUp, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Move up",
                    tint = tint.copy(alpha = 0.9f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (canMoveDown) {
            IconButton(onClick = onMoveDown, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = "Move down",
                    tint = tint.copy(alpha = 0.9f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove block",
                tint = if (tint == Color.White) Color(0xFFFFD6D6) else LoopsResetRed,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Draggable & tappable palette containing Repeat, Step Forward, Turn Right, 3, and 6.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage2BlockPalette(
    availableCounts: List<Int>,
    enabled: Boolean,
    activeDragPayload: Stage2DragPayload?,
    onTapBlock: (LoopPaletteBlockType) -> Unit,
    onTapNumber: (Int) -> Unit,
    onStartDrag: (Stage2DragPayload, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    includeTurnLeft: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(18.dp))
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            PaletteActionChip(
                label = "repeat",
                bgColor = BlocklyTeal,
                borderColor = BlocklyTealDark,
                contentColor = Color.White,
                usePuzzleShape = true,
                payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.REPEAT),
                testTag = "palette_repeat",
                enabled = enabled,
                isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.REPEAT),
                onTap = { onTapBlock(LoopPaletteBlockType.REPEAT) },
                onStartDrag = onStartDrag,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel
            )

            PaletteActionChip(
                label = "step forward",
                bgColor = BlocklyPurple,
                borderColor = BlocklyPurpleBorder,
                contentColor = Color.White,
                usePuzzleShape = true,
                payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.STEP_FORWARD),
                testTag = "palette_step_forward",
                enabled = enabled,
                isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.STEP_FORWARD),
                onTap = { onTapBlock(LoopPaletteBlockType.STEP_FORWARD) },
                onStartDrag = onStartDrag,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel
            )

            PaletteActionChip(
                label = "turn right",
                bgColor = BlocklyPurple,
                borderColor = BlocklyPurpleBorder,
                contentColor = Color.White,
                usePuzzleShape = true,
                turnDirectionBadge = "right ↻",
                payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_RIGHT),
                testTag = "palette_turn_right",
                enabled = enabled,
                isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_RIGHT),
                onTap = { onTapBlock(LoopPaletteBlockType.TURN_RIGHT) },
                onStartDrag = onStartDrag,
                onDragMove = onDragMove,
                onDragEnd = onDragEnd,
                onDragCancel = onDragCancel
            )

            if (includeTurnLeft) {
                PaletteActionChip(
                    label = "turn left",
                    bgColor = BlocklyPurple,
                    borderColor = BlocklyPurpleBorder,
                    contentColor = Color.White,
                    usePuzzleShape = true,
                    turnDirectionBadge = "left ↺",
                    payload = Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_LEFT),
                    testTag = "palette_turn_left",
                    enabled = enabled,
                    isBeingDragged = activeDragPayload == Stage2DragPayload.PaletteBlock(LoopPaletteBlockType.TURN_LEFT),
                    onTap = { onTapBlock(LoopPaletteBlockType.TURN_LEFT) },
                    onStartDrag = onStartDrag,
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragCancel
                )
            }

            availableCounts.forEach { count ->
                var topLeft by remember(count) { mutableStateOf(Offset.Zero) }
                var sizePx by remember(count) { mutableStateOf(Size.Zero) }
                val payload = Stage2DragPayload.PaletteNumber(count)
                val isDragging = activeDragPayload == payload

                NumberBlockChip(
                    number = count,
                    modifier = Modifier
                        .testTag("palette_number_$count")
                        .width(56.dp)
                        .alpha(if (isDragging) 0.28f else 1f)
                        .onGloballyPositioned { coords ->
                            topLeft = coords.positionInRoot()
                            sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                        }
                        .then(
                            if (enabled) {
                                Modifier
                                    .clickable { onTapNumber(count) }
                                    .pointerInput(count, enabled) {
                                        detectDragGestures(
                                            onDragStart = { localOffset ->
                                                onStartDrag(payload, topLeft, sizePx, topLeft + localOffset)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                onDragMove(dragAmount)
                                            },
                                            onDragEnd = onDragEnd,
                                            onDragCancel = onDragCancel
                                        )
                                    }
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }
    }
}

@Composable
fun PaletteActionChip(
    label: String,
    bgColor: Color,
    borderColor: Color,
    contentColor: Color = LoopsNavyText,
    usePuzzleShape: Boolean = false,
    turnDirectionBadge: String? = null,
    payload: Stage2DragPayload? = null,
    testTag: String = "",
    enabled: Boolean = true,
    isBeingDragged: Boolean = false,
    isDraggingOverlay: Boolean = false,
    compact: Boolean = false,
    onTap: () -> Unit = {},
    onStartDrag: (Stage2DragPayload, Offset, Size, Offset) -> Unit = { _, _, _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onDragCancel: () -> Unit = {}
) {
    var topLeft by remember(label) { mutableStateOf(Offset.Zero) }
    var sizePx by remember(label) { mutableStateOf(Size.Zero) }

    val chipShape = remember(usePuzzleShape) {
        if (usePuzzleShape) puzzleBlockShape(hasTopNotch = true, hasBottomTab = true)
        else RoundedCornerShape(14.dp)
    }

    Surface(
        shape = chipShape,
        color = bgColor,
        modifier = Modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .height(if (compact) 34.dp else if (usePuzzleShape) 52.dp else 48.dp)
            .alpha(if (isBeingDragged) 0.28f else 1f)
            .shadow(if (isDraggingOverlay) 12.dp else 2.dp, chipShape)
            .border(1.6.dp, borderColor, chipShape)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .then(
                if (enabled && payload != null && !isDraggingOverlay) {
                    Modifier
                        .clickable(onClick = onTap)
                        .pointerInput(payload, enabled) {
                            detectDragGestures(
                                onDragStart = { localOffset ->
                                    onStartDrag(payload, topLeft, sizePx, topLeft + localOffset)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragMove(dragAmount)
                                },
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragCancel
                            )
                        }
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(
                start = if (compact) 8.dp else 14.dp,
                end = if (compact) 8.dp else 14.dp,
                top = if (usePuzzleShape && !compact) 4.dp else 0.dp,
                bottom = if (usePuzzleShape && !compact) 6.dp else 0.dp
            )
        ) {
            if (turnDirectionBadge != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "turn",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = contentColor
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BlocklyPurplePill,
                        modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = turnDirectionBadge,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = label,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = contentColor
                )
            }
        }
    }
}
