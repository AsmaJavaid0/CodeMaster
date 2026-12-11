package com.example.codemaster.ui.loops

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Drag payload for Stage 3's Treasure Collector blocks.
 */
sealed interface TreasureDragPayload {
    data class Palette(val type: TreasureBlockType) : TreasureDragPayload
    data class Workspace(val blockId: Int) : TreasureDragPayload
}

/**
 * Compact top header for Stage 3: Home, "CodeMaster", Coins pill, and 5 stage indicators
 * highlighting Stage 3 with the robot/active indicator. Tapping the Stage 3 header or active
 * Stage 3 indicator opens the hidden Mission & Hint instructions.
 */
@Composable
fun TreasureTopHeader(
    coins: Int,
    highestUnlockedStage: Int,
    stage1Completed: Boolean,
    stage2Completed: Boolean,
    stage3Completed: Boolean,
    onHomeClick: () -> Unit,
    onSelectStage: (Int) -> Unit,
    onOpenMissionDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenMissionDialog)
            ) {
                IconButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(2.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .border(1.dp, LoopsCardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Back to Stage Selection",
                        tint = LoopsNavyText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = "CodeMaster",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = LoopsNavyText,
                        maxLines = 1
                    )
                    Text(
                        text = "Stage 3 of 5 • Treasure Collector",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = LoopsPrimaryBlue,
                        maxLines = 1
                    )
                }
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

        Spacer(modifier = Modifier.height(6.dp))

        // 5-stage indicator bar with active robot highlight on Stage 3
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        ) {
            for (stage in 1..5) {
                val isCurrent = stage == 3
                val isCompleted = (stage == 1 && stage1Completed) ||
                    (stage == 2 && stage2Completed) ||
                    (stage == 3 && stage3Completed)
                val isUnlocked = stage <= highestUnlockedStage

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .testTag("treasure_stepper_stage_$stage")
                        .size(if (isCurrent) 34.dp else 28.dp)
                        .clickable {
                            if (isCurrent) {
                                onOpenMissionDialog()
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
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f), 0f)
                                )
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (isCurrent) 27.dp else 23.dp)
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
                            isCurrent -> {
                                CuteRobotHead(
                                    bodyColor = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            stage == 5 -> {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Final Stage",
                                    tint = LoopsSlateText,
                                    modifier = Modifier.size(13.dp)
                                )
                            }

                            isCompleted -> {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }

                            else -> {
                                Text(
                                    text = stage.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LoopsSlateText
                                )
                            }
                        }
                    }
                }

                if (stage < 5) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (stage < highestUnlockedStage) LoopsPrimaryBlue.copy(alpha = 0.45f)
                                else Color(0xFFDCE4F2)
                            )
                    )
                }
            }
        }
    }
}

/**
 * Compact Stage 3 title row with progress stars and Learn / Practice toggle.
 */
@Composable
fun TreasureStageCompactTitleRow(
    title: String,
    starsEarned: Int,
    onOpenInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .testTag("treasure_info_icon_button")
                .clickable(onClick = onOpenInfoClick),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LoopsMintBg,
                border = androidx.compose.foundation.BorderStroke(1.8.dp, LoopsMintBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CuteRobotHead(
                        bodyColor = LoopsMintBorder,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .background(LoopsMintBorder, CircleShape)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "i",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 10.sp
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onOpenInfoClick)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.5.sp,
                color = LoopsNavyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                for (i in 1..3) {
                    val earned = i <= starsEarned
                    Icon(
                        imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = null,
                        tint = LoopsGoldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact 5x5 Treasure Collector grid paired beside live Gold (0/100), Digs, and while-condition status
 * so the entire Stage 3 screen fits inside one mobile viewport with zero vertical scrolling.
 */
@Composable
fun CompactTreasureMazeCard(
    spec: TreasureCollectorSpec,
    robotCoord: MazeCoord,
    gold: Int,
    lastFoundGold: Int,
    digsCount: Int,
    visitedDigSites: Set<MazeCoord>,
    activeDigSite: MazeCoord?,
    chestOpened: Boolean,
    conditionPassed: Boolean?,
    statusText: String?,
    goldProgressFraction: Float,
    modifier: Modifier = Modifier
) {
    val animatedRow by animateFloatAsState(
        targetValue = robotCoord.row.toFloat(),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "treasureRobotRow"
    )
    val animatedCol by animateFloatAsState(
        targetValue = robotCoord.col.toFloat(),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "treasureRobotCol"
    )

    val pulseTransition = rememberInfiniteTransition(label = "digGoldPulse")
    val digPulse by pulseTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "digScale"
    )

    val mazeDarkCard = Color(0xFF0F172A)
    val mazeDarkBorder = Color(0xFF334155)
    val mazeArenaBg = Color(0xFF090F1E)
    val mazeTileBg = Color(0xFF172A46)
    val mazeTileVisitedBg = Color(0xFF1A3A63)
    val mazeTileActiveBg = Color(0xFF0C4A6E)
    val mazeCyanGlow = Color(0xFF38BDF8)
    val mazeDigTileBg = Color(0xFF2B2110)
    val mazeDigActiveBg = Color(0xFF78350F)
    val mazeGoldGlow = Color(0xFFFBBF24)
    val mazeChestClosedBg = Color(0xFF3A280D)
    val mazeChestOpenedBg = Color(0xFF064E3B)
    val mazeEmeraldGlow = Color(0xFF34D399)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = mazeDarkCard,
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .border(1.5.dp, mazeDarkBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            // Compact 5x5 dark maze grid (136.dp square)
            val boardSize = 136.dp
            val cellSize = boardSize / spec.cols
            val cellGap = 2.dp
            val innerSize = cellSize - cellGap

            Box(
                modifier = Modifier
                    .size(boardSize)
                    .clip(RoundedCornerShape(12.dp))
                    .background(mazeArenaBg)
                    .border(1.dp, mazeDarkBorder, RoundedCornerShape(12.dp))
                    .padding(cellGap / 2)
            ) {
                for (r in 0 until spec.rows) {
                    for (c in 0 until spec.cols) {
                        val coord = MazeCoord(r, c)
                        val isStart = coord == spec.startCoord
                        val isChest = coord == spec.chestCoord
                        val isDigSite = coord in spec.digSites
                        val isActiveDig = coord == activeDigSite
                        val isVisitedDig = coord in visitedDigSites
                        val isCurrent = coord == robotCoord

                        val tileBg by animateColorAsState(
                            targetValue = when {
                                isChest && chestOpened -> mazeChestOpenedBg
                                isChest -> mazeChestClosedBg
                                isActiveDig -> mazeDigActiveBg
                                isCurrent -> mazeTileActiveBg
                                isDigSite -> mazeDigTileBg
                                isVisitedDig -> mazeTileVisitedBg
                                else -> mazeTileBg
                            },
                            label = "cellBg_${r}_$c"
                        )
                        val tileBorder by animateColorAsState(
                            targetValue = when {
                                isChest && chestOpened -> mazeEmeraldGlow
                                isChest -> mazeGoldGlow
                                isActiveDig -> mazeGoldGlow
                                isCurrent -> mazeCyanGlow
                                isDigSite -> mazeGoldGlow.copy(alpha = 0.55f)
                                isVisitedDig -> mazeCyanGlow.copy(alpha = 0.4f)
                                else -> Color(0xFF253755)
                            },
                            label = "cellBorder_${r}_$c"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = cellSize * c, y = cellSize * r)
                                .size(innerSize)
                                .clip(RoundedCornerShape(6.dp))
                                .background(tileBg)
                                .border(
                                    width = if (isCurrent || isChest || isActiveDig) 1.4.dp else 0.8.dp,
                                    color = tileBorder,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        ) {
                            when {
                                isChest -> {
                                    TreasureChestIcon(
                                        isOpened = chestOpened,
                                        modifier = Modifier.size(innerSize * 0.72f)
                                    )
                                }

                                isDigSite && !isCurrent -> {
                                    CoinBadgeIcon(
                                        size = innerSize * 0.52f,
                                        modifier = Modifier.scale(if (isVisitedDig) 0.85f else digPulse)
                                    )
                                }

                                isStart && !isCurrent -> {
                                    Text(
                                        text = "S",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = mazeCyanGlow.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Animated robot overlay
                val robotSize = innerSize * 0.78f
                val pad = (innerSize - robotSize) / 2f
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
                        bodyColor = mazeCyanGlow,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Live Gold, Digs, Progress Bar & Condition readout beside the 5x5 grid
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF292011),
                        modifier = Modifier
                            .testTag("treasure_gold_counter")
                            .border(1.dp, mazeGoldGlow.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            CoinBadgeIcon(size = 13.dp)
                            Text(
                                text = "Gold: $gold/100",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1E293B),
                        modifier = Modifier
                            .testTag("treasure_digs_counter")
                            .border(1.dp, mazeCyanGlow.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "Digs: $digsCount",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = Color(0xFFE0F2FE),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }

                // Gold progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1E293B))
                ) {
                    val barFrac by animateFloatAsState(
                        targetValue = goldProgressFraction,
                        label = "goldBarFrac"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barFrac)
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (gold >= spec.targetGold) mazeEmeraldGlow else mazeGoldGlow)
                    )
                }

                // Live while-condition & found pill
                val condText = when (conditionPassed) {
                    true -> "while: $gold < 100 (true)"
                    false -> "while: $gold < 100 (false)"
                    null -> "while coins < 100"
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (conditionPassed == false) mazeChestOpenedBg else Color(0xFF132A3E),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (conditionPassed == false) mazeEmeraldGlow.copy(alpha = 0.7f)
                            else mazeCyanGlow.copy(alpha = 0.55f),
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Text(
                        text = condText,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (conditionPassed == false) Color(0xFFA7F3D0) else Color(0xFFE0F2FE),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                val liveDetail = statusText ?: if (lastFoundGold > 0) {
                    "Found: +$lastFoundGold (not added!)"
                } else {
                    "Each dig gives 5–15 gold"
                }
                Text(
                    text = liveDetail,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (lastFoundGold > 0) Color(0xFFFCA5A5) else Color(0xFFCBD5E1),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Simple Canvas treasure chest icon supporting closed and opened states.
 */
@Composable
fun TreasureChestIcon(
    isOpened: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val woodDark = Color(0xFF8B4513)
        val woodLight = Color(0xFFB86B2B)
        val goldColor = LoopsGoldAccent

        // Base box
        drawRoundRect(
            color = woodDark,
            topLeft = Offset(w * 0.12f, h * 0.44f),
            size = Size(w * 0.76f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        if (isOpened) {
            // Golden glow spilling out
            drawOval(
                color = goldColor,
                topLeft = Offset(w * 0.18f, h * 0.30f),
                size = Size(w * 0.64f, h * 0.24f)
            )
            // Tilted open lid
            drawRoundRect(
                color = woodLight,
                topLeft = Offset(w * 0.12f, h * 0.12f),
                size = Size(w * 0.76f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
        } else {
            // Closed lid
            drawRoundRect(
                color = woodLight,
                topLeft = Offset(w * 0.10f, h * 0.24f),
                size = Size(w * 0.80f, h * 0.24f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
        }

        // Center gold lock clasp
        drawRoundRect(
            color = goldColor,
            topLeft = Offset(w * 0.42f, h * 0.40f),
            size = Size(w * 0.16f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

/**
 * Compact Available Blocks tray with `while coins < 100`, `dig()`, `coins += found`, and `open_treasure()`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TreasureAvailableBlocksTray(
    enabled: Boolean,
    activeDragPayload: TreasureDragPayload?,
    onTapBlock: (TreasureBlockType) -> Unit,
    onStartDrag: (TreasureDragPayload, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(14.dp))
            .border(1.dp, LoopsCardBorder, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = "AVAILABLE BLOCKS",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                color = LoopsSlateText
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TreasureBlockType.entries.forEach { type ->
                    val payload = TreasureDragPayload.Palette(type)
                    TreasureBlockChip(
                        type = type,
                        tag = "treasure_palette_${type.name.lowercase()}",
                        enabled = enabled,
                        isBeingDragged = activeDragPayload == payload,
                        onTap = { onTapBlock(type) },
                        onStartDrag = { topLeft, sizePx, pointer ->
                            onStartDrag(payload, topLeft, sizePx, pointer)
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

@Composable
fun TreasureBlockChip(
    type: TreasureBlockType,
    tag: String = "",
    enabled: Boolean = true,
    isBeingDragged: Boolean = false,
    isDraggingOverlay: Boolean = false,
    onTap: () -> Unit = {},
    onStartDrag: (Offset, Size, Offset) -> Unit = { _, _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onDragCancel: () -> Unit = {}
) {
    var topLeft by remember(type) { mutableStateOf(Offset.Zero) }
    var sizePx by remember(type) { mutableStateOf(Size.Zero) }

    val (bg, border) = treasureBlockColors(type)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = Modifier
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .alpha(if (isBeingDragged) 0.28f else 1f)
            .shadow(if (isDraggingOverlay) 10.dp else 1.dp, RoundedCornerShape(10.dp))
            .border(1.4.dp, border, RoundedCornerShape(10.dp))
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .then(
                if (enabled && !isDraggingOverlay) {
                    Modifier
                        .clickable(onClick = onTap)
                        .pointerInput(type, enabled) {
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
                } else {
                    Modifier
                }
            )
    ) {
        Text(
            text = type.label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = LoopsNavyText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

/**
 * Compact Your Code workspace rendering the broken starter `while coins < 100` program,
 * supporting drag-and-drop nesting, tap insertion, reordering, removal, and inline error feedback.
 */
@Composable
fun TreasureCodeWorkspace(
    program: List<TreasureBlock>,
    blocksUsed: Int,
    mode: LoopMode,
    insertTarget: TreasureInsertTarget,
    activeBlockId: Int?,
    isRunning: Boolean,
    hoveredMainWorkspace: Boolean,
    hoveredWhileBodyId: Int?,
    activeDragPayload: TreasureDragPayload?,
    feedback: LoopFeedback?,
    onMainWorkspaceBounds: (Rect) -> Unit,
    onWhileBodyBounds: (whileId: Int, rect: Rect) -> Unit,
    onSelectInsertTarget: (TreasureInsertTarget) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onStartWorkspaceDrag: (Int, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "YOUR CODE",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        color = LoopsSlateText
                    )
                    if (mode == LoopMode.LEARN) {
                        Text(
                            text = "• Debug: update coins inside while",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LoopsPrimaryBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "$blocksUsed blocks",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoopsSlateText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main workspace area (scrolls internally only if user adds unusually many blocks)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("treasure_code_workspace")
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hoveredMainWorkspace) Color(0xFFEAF3FF) else Color(0xFFF9FBFF))
                    .border(
                        width = if (hoveredMainWorkspace) 1.8.dp else 1.dp,
                        color = if (hoveredMainWorkspace) LoopsPrimaryBlue else Color(0xFFDCE6F7),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = !isRunning && program.isNotEmpty()) {
                        onSelectInsertTarget(TreasureInsertTarget.TopLevel)
                    }
                    .padding(6.dp)
            ) {
                if (program.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "Drag or tap blocks here",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LoopsSlateText
                        )
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        program.forEachIndexed { index, block ->
                            when (block) {
                                is TreasureBlock.WhileCoinsBelow100 -> {
                                    TreasureWhileBlockCard(
                                        block = block,
                                        canMoveUp = index > 0,
                                        canMoveDown = index < program.lastIndex,
                                        isSelectedTarget = insertTarget == TreasureInsertTarget.InsideWhile(block.id),
                                        isHoveredBody = hoveredWhileBodyId == block.id,
                                        isActiveExecution = activeBlockId == block.id,
                                        activeBlockId = activeBlockId,
                                        activeDragBlockId = (activeDragPayload as? TreasureDragPayload.Workspace)?.blockId,
                                        isRunning = isRunning,
                                        onBodyBounds = { rect -> onWhileBodyBounds(block.id, rect) },
                                        onSelectInside = {
                                            onSelectInsertTarget(TreasureInsertTarget.InsideWhile(block.id))
                                        },
                                        onMoveUp = onMoveUp,
                                        onMoveDown = onMoveDown,
                                        onRemove = onRemove,
                                        onStartChildDrag = onStartWorkspaceDrag,
                                        onDragMove = onDragMove,
                                        onDragEnd = onDragEnd,
                                        onDragCancel = onDragCancel
                                    )
                                }

                                is TreasureBlock.DigForCoins,
                                is TreasureBlock.AddFoundCoinsToTotal,
                                is TreasureBlock.FinishMission -> {
                                    TreasureLeafBlockRow(
                                        block = block,
                                        canMoveUp = index > 0,
                                        canMoveDown = index < program.lastIndex,
                                        isActiveExecution = activeBlockId == block.id,
                                        isBeingDragged = (activeDragPayload as? TreasureDragPayload.Workspace)?.blockId == block.id,
                                        isRunning = isRunning,
                                        onMoveUp = { onMoveUp(block.id) },
                                        onMoveDown = { onMoveDown(block.id) },
                                        onRemove = { onRemove(block.id) },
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

            if (feedback != null) {
                Spacer(modifier = Modifier.height(6.dp))
                val (bgColor, accentColor) = when (feedback.tone) {
                    FeedbackTone.SUCCESS -> LoopsGoalGreenBg to LoopsGoalGreen
                    FeedbackTone.WARNING -> Color(0xFFFFF5E5) to Color(0xFFD97706)
                    FeedbackTone.ERROR -> Color(0xFFFFEFEF) to LoopsResetRed
                    FeedbackTone.INFO -> LoopsLightBlue to LoopsPrimaryBlue
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, accentColor, RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = "${feedback.title} ${feedback.message}",
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoopsNavyText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TreasureWhileBlockCard(
    block: TreasureBlock.WhileCoinsBelow100,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isSelectedTarget: Boolean,
    isHoveredBody: Boolean,
    isActiveExecution: Boolean,
    activeBlockId: Int?,
    activeDragBlockId: Int?,
    isRunning: Boolean,
    onBodyBounds: (Rect) -> Unit,
    onSelectInside: () -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onStartChildDrag: (Int, Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isActiveExecution -> LoopsStepBlue
            isSelectedTarget -> LoopsMintBorder
            else -> LoopsMintBorder.copy(alpha = 0.8f)
        },
        label = "whileBorder"
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = LoopsMintBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isActiveExecution || isSelectedTarget) 1.8.dp else 1.2.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = LoopsMintBorder,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "while coins < 100:",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = LoopsNavyText
                    )
                }

                if (!isRunning) {
                    CompactBlockControls(
                        canMoveUp = canMoveUp,
                        canMoveDown = canMoveDown,
                        onMoveUp = { onMoveUp(block.id) },
                        onMoveDown = { onMoveDown(block.id) },
                        onRemove = { onRemove(block.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp)
                    .testTag("treasure_while_body_${block.id}")
                    .onGloballyPositioned { coords ->
                        val topLeft = coords.positionInRoot()
                        val margin = 10f
                        onBodyBounds(
                            Rect(
                                left = topLeft.x - margin,
                                top = topLeft.y - margin,
                                right = topLeft.x + coords.size.width + margin,
                                bottom = topLeft.y + coords.size.height + margin
                            )
                        )
                    }
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isHoveredBody) Color(0xFFD1FAF0) else Color.White.copy(alpha = 0.8f))
                    .clickable(enabled = !isRunning, onClick = onSelectInside)
                    .padding(5.dp)
            ) {
                if (block.body.isEmpty()) {
                    Text(
                        text = if (isHoveredBody) {
                            "Drop inside while!"
                        } else {
                            "Drop or tap Dig for coins / Add found coins to total"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isHoveredBody) LoopsPrimaryBlue else LoopsSlateText,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        block.body.forEachIndexed { childIndex, child ->
                            TreasureLeafBlockRow(
                                block = child,
                                canMoveUp = childIndex > 0,
                                canMoveDown = childIndex < block.body.lastIndex,
                                isActiveExecution = activeBlockId == child.id,
                                isBeingDragged = activeDragBlockId == child.id,
                                isRunning = isRunning,
                                onMoveUp = { onMoveUp(child.id) },
                                onMoveDown = { onMoveDown(child.id) },
                                onRemove = { onRemove(child.id) },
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
}

@Composable
private fun TreasureLeafBlockRow(
    block: TreasureBlock,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isActiveExecution: Boolean,
    isBeingDragged: Boolean,
    isRunning: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    onStartDrag: (Offset, Size, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var topLeft by remember(block.id) { mutableStateOf(Offset.Zero) }
    var sizePx by remember(block.id) { mutableStateOf(Size.Zero) }

    val type = when (block) {
        is TreasureBlock.DigForCoins -> TreasureBlockType.DIG_FOR_COINS
        is TreasureBlock.AddFoundCoinsToTotal -> TreasureBlockType.ADD_FOUND_COINS
        is TreasureBlock.FinishMission -> TreasureBlockType.FINISH_MISSION
        is TreasureBlock.WhileCoinsBelow100 -> TreasureBlockType.WHILE_COINS_LT_100
    }
    val (baseBg, baseBorder) = treasureBlockColors(type)
    val bg by animateColorAsState(
        targetValue = if (isActiveExecution) Color(0xFFDBEAFE) else baseBg,
        label = "leafBg${block.id}"
    )
    val border by animateColorAsState(
        targetValue = if (isActiveExecution) LoopsStepBlue else baseBorder,
        label = "leafBorder${block.id}"
    )

    Surface(
        shape = RoundedCornerShape(9.dp),
        color = bg,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isBeingDragged) 0.3f else 1f)
            .onGloballyPositioned { coords ->
                topLeft = coords.positionInRoot()
                sizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .border(if (isActiveExecution) 1.8.dp else 1.2.dp, border, RoundedCornerShape(9.dp))
            .then(
                if (!isRunning) {
                    Modifier.pointerInput(block.id, isRunning) {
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
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = type.label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = LoopsNavyText
            )

            if (!isRunning) {
                CompactBlockControls(
                    canMoveUp = canMoveUp,
                    canMoveDown = canMoveDown,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                    onRemove = onRemove
                )
            }
        }
    }
}

@Composable
private fun CompactBlockControls(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (canMoveUp) {
            IconButton(onClick = onMoveUp, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Move up",
                    tint = LoopsSlateText,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        if (canMoveDown) {
            IconButton(onClick = onMoveDown, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = "Move down",
                    tint = LoopsSlateText,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove block",
                tint = LoopsResetRed,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Single-row compact controls: Run, Step, Reset, Hint.
 */
@Composable
fun TreasureControlsRow(
    isRunning: Boolean,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit,
    onHintClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onRunClick,
            enabled = !isRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = LoopsRunGreen,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier.weight(1.1f)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = if (isRunning) "..." else "Run",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        Button(
            onClick = onStepClick,
            enabled = !isRunning,
            colors = ButtonDefaults.buttonColors(
                containerColor = LoopsStepBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "Step",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        Button(
            onClick = onResetClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = LoopsResetRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "Reset",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        OutlinedButton(
            onClick = onHintClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = LoopsGoldBg,
                contentColor = LoopsNavyText
            ),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, LoopsGoldBorder),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            modifier = Modifier.weight(0.95f)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = LoopsGoldAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "Hint",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

private fun treasureBlockColors(type: TreasureBlockType): Pair<Color, Color> {
    return when (type) {
        TreasureBlockType.WHILE_COINS_LT_100 -> LoopsMintBg to LoopsMintBorder
        TreasureBlockType.DIG_FOR_COINS -> LoopsLightBlue to Color(0xFF7FB0F5)
        TreasureBlockType.ADD_FOUND_COINS -> LoopsGoldBg to LoopsGoldBorder
        TreasureBlockType.FINISH_MISSION -> LoopsGoalGreenBg to LoopsGoalGreen
    }
}
