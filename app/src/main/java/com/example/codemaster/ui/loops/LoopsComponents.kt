package com.example.codemaster.ui.loops

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

val LoopsBgTint = Color(0xFFF6F9FF)
val LoopsDotGridColor = Color(0xFFD5E2FA)
val LoopsNavyText = Color(0xFF1A2744)
val LoopsSlateText = Color(0xFF64748B)
val LoopsPrimaryBlue = Color(0xFF3E7FE0)
val LoopsLightBlue = Color(0xFFEBF3FF)
val LoopsCardBorder = Color(0xFFDCE8FC)
val LoopsMintBg = Color(0xFFE6F8F3)
val LoopsMintBorder = Color(0xFF00A683)
val LoopsLavenderBg = Color(0xFFF1EEFF)
val LoopsLavenderBorder = Color(0xFFC0C3F7)
val LoopsGoldBg = Color(0xFFFFF8DF)
val LoopsGoldBorder = Color(0xFFF5D77F)
val LoopsGoldAccent = Color(0xFFF3B316)
val LoopsGoalGreenBg = Color(0xFFE9F8EE)
val LoopsGoalGreen = Color(0xFF2FA84F)
val LoopsRunGreen = Color(0xFF1D783B)
val LoopsResetRed = Color(0xFFC83434)
val LoopsStepBlue = Color(0xFF2D6FD6)

/**
 * Light blue-tinted dotted grid background matching the Loops Stage 1 visual style.
 */
@Composable
fun LoopsDottedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LoopsBgTint)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 22.dp.toPx()
            val radius = 1.6.dp.toPx()
            var x = spacing / 2f
            while (x < size.width) {
                var y = spacing / 2f
                while (y < size.height) {
                    drawCircle(
                        color = LoopsDotGridColor,
                        radius = radius,
                        center = Offset(x, y)
                    )
                    y += spacing
                }
                x += spacing
            }
        }
        content()
    }
}

/**
 * Top bar with Home icon button, "Loops / Stage 1 of 5 • Repeat It!", and coin badge.
 */
@Composable
fun LoopsTopBar(
    coins: Int,
    currentStage: Int,
    totalStages: Int,
    stageTitle: String,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onHomeClick,
                modifier = Modifier
                    .size(42.dp)
                    .shadow(2.dp, CircleShape)
                    .background(Color.White, CircleShape)
                    .border(1.dp, LoopsCardBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Back to Stage Selection",
                    tint = LoopsNavyText,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column {
                Text(
                    text = "Loops",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = LoopsNavyText
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Stage $currentStage of $totalStages • $stageTitle",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = LoopsSlateText
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Coin pill
        Surface(
            shape = RoundedCornerShape(50),
            color = LoopsGoldBg,
            modifier = Modifier
                .shadow(2.dp, RoundedCornerShape(50))
                .border(1.2.dp, LoopsGoldBorder, RoundedCornerShape(50))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                CoinBadgeIcon(size = 18.dp)
                Text(
                    text = coins.toString(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = LoopsNavyText,
                    modifier = Modifier.testTag("loops_coins_value")
                )
            }
        }
    }
}

/**
 * 5-node horizontal stage progress indicator (Stages 1..4 + Trophy at 5).
 */
@Composable
fun LoopsStageStepper(
    currentStage: Int,
    totalStages: Int,
    highestUnlockedStage: Int,
    stage1Completed: Boolean,
    stage2Completed: Boolean = false,
    stage3Completed: Boolean = false,
    onStageSelected: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp)
    ) {
        for (stage in 1..totalStages) {
            val isCurrent = stage == currentStage
            val isCompleted = (stage == 1 && stage1Completed) ||
                (stage == 2 && stage2Completed) ||
                (stage == 3 && stage3Completed)
            val isUnlocked = stage <= highestUnlockedStage
            val canTapStage = onStageSelected != null && isUnlocked && stage <= 3 && !isCurrent

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .testTag("loops_stepper_stage_$stage")
                    .size(34.dp)
                    .then(
                        if (canTapStage) {
                            Modifier.clickable { onStageSelected?.invoke(stage) }
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (isCurrent) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = LoopsPrimaryBlue,
                            style = Stroke(
                                width = 1.8.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> LoopsPrimaryBlue
                                isCompleted -> LoopsGoalGreen
                                else -> Color.White
                            }
                        )
                        .border(
                            width = 1.4.dp,
                            color = when {
                                isCurrent -> LoopsPrimaryBlue
                                isCompleted -> LoopsGoalGreen
                                isUnlocked -> LoopsPrimaryBlue.copy(alpha = 0.55f)
                                else -> Color(0xFFCBD5E1)
                            },
                            shape = CircleShape
                        )
                ) {
                    when {
                        stage == totalStages -> {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Final Stage Trophy",
                                tint = if (isCurrent) Color.White else LoopsSlateText,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        isCompleted && !isCurrent -> {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        else -> {
                            Text(
                                text = stage.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) Color.White else LoopsSlateText
                            )
                        }
                    }
                }
            }

            if (stage < totalStages) {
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

/**
 * "Repeat It!" intro row with clickable robot mascot + "?" badge, plus Learn/Practice toggle.
 */
@Composable
fun RepeatItIntroRow(
    mode: LoopMode,
    onModeChange: (LoopMode) -> Unit,
    onMascotTap: () -> Unit,
    title: String = "Repeat It!",
    accentColor: Color = LoopsPrimaryBlue,
    containerColor: Color = LoopsLightBlue,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        // Robot mascot button with "?" badge
        Box(
            modifier = Modifier
                .size(62.dp)
                .clickable(onClick = onMascotTap)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.BottomStart)
                    .shadow(2.dp, RoundedCornerShape(16.dp))
                    .border(2.dp, accentColor, RoundedCornerShape(16.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CuteRobotHead(
                        bodyColor = accentColor,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(1.5.dp, Color.White, CircleShape)
            ) {
                Text(
                    text = "?",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = LoopsNavyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Tap me for a tip",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = LoopsSlateText,
                modifier = Modifier.clickable(onClick = onMascotTap)
            )
        }

        // Learn / Practice segmented pill
        LoopsModeTogglePill(
            mode = mode,
            onModeChange = onModeChange
        )
    }
}

/**
 * Compact Learn / Practice segmented toggle pill.
 */
@Composable
fun LoopsModeTogglePill(
    mode: LoopMode,
    onModeChange: (LoopMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White,
        modifier = modifier.border(1.dp, LoopsCardBorder, RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            LoopMode.entries.forEach { item ->
                val selected = mode == item
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) LoopsPrimaryBlue else Color.Transparent)
                        .clickable { onModeChange(item) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (item == LoopMode.LEARN) "Learn" else "Practice",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else LoopsSlateText
                    )
                }
            }
        }
    }
}

/**
 * Slim bar replacing the bulky top intro/reward/mission section on Stages 1, 2, and 3:
 * displays an attractive Info icon button that opens [LoopsStageInfoDialog] and the
 * Learn/Practice mode switcher.
 */
@Composable
fun LoopsCompactActionBar(
    accentColor: Color,
    containerColor: Color,
    mode: LoopMode,
    onModeChange: (LoopMode) -> Unit,
    onOpenInfoCard: () -> Unit,
    modifier: Modifier = Modifier,
    showModeToggle: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth()
    ) {
        // Attractive Info Icon button with Robot + "i" badge
        Box(
            modifier = Modifier
                .testTag("loops_stage_info_button")
                .size(46.dp)
                .clickable(onClick = onOpenInfoCard)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                modifier = Modifier
                    .size(42.dp)
                    .align(Alignment.BottomStart)
                    .shadow(3.dp, RoundedCornerShape(14.dp))
                    .border(1.8.dp, accentColor, RoundedCornerShape(14.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CuteRobotHead(
                        bodyColor = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(1.5.dp, Color.White, CircleShape)
            ) {
                Text(
                    text = "i",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp
                )
            }
        }

        if (showModeToggle) {
            LoopsModeTogglePill(
                mode = mode,
                onModeChange = onModeChange
            )
        }
    }
}

/**
 * Attractive modal card presenting the stage intro, robot tip button, reward banner,
 * and mission details when the user taps the stage info icon.
 */
@Composable
fun LoopsStageInfoDialog(
    stageNumber: Int,
    totalStages: Int,
    title: String,
    accentColor: Color,
    containerColor: Color,
    starsEarned: Int,
    rewardCoins: Int,
    badgeName: String,
    badgeUnlocked: Boolean,
    mode: LoopMode,
    onModeChange: (LoopMode) -> Unit,
    onMascotTipClick: () -> Unit,
    onDismiss: () -> Unit,
    showModeToggle: Boolean = true,
    missionContent: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .shadow(16.dp, RoundedCornerShape(26.dp))
                .border(2.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header card with Robot Mascot, Stage Badge, Title, and Close button
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = containerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clickable(onClick = onMascotTipClick)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .size(50.dp)
                                    .align(Alignment.BottomStart)
                                    .border(1.8.dp, accentColor, RoundedCornerShape(15.dp))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CuteRobotHead(
                                        bodyColor = accentColor,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(19.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(accentColor)
                                    .border(1.5.dp, Color.White, CircleShape)
                            ) {
                                Text(
                                    text = "?",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "STAGE $stageNumber OF $totalStages",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = accentColor
                            )
                            Text(
                                text = title,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = LoopsNavyText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap robot for a tip",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = LoopsSlateText,
                                modifier = Modifier.clickable(onClick = onMascotTipClick)
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color.White, CircleShape)
                                .border(1.dp, LoopsCardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close stage info",
                                tint = LoopsNavyText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (showModeToggle) {
                    // Mode switcher inside card as well for convenience
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "MODE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp,
                            color = LoopsSlateText
                        )
                        LoopsModeTogglePill(
                            mode = mode,
                            onModeChange = onModeChange
                        )
                    }
                }

                // Reward banner
                LoopsRewardBanner(
                    starsEarned = starsEarned,
                    rewardCoins = rewardCoins,
                    badgeName = badgeName,
                    badgeUnlocked = badgeUnlocked
                )

                // Stage-specific Mission & Learn details
                missionContent()

                // Primary dismiss CTA
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Got it, let's code!",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

/**
 * Yellow Reward preview bar showing 3 stars, +10 coins, and Loop Starter badge state.
 */
@Composable
fun LoopsRewardBanner(
    starsEarned: Int,
    rewardCoins: Int,
    badgeName: String,
    badgeUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LoopsGoldBg,
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, LoopsGoldBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "REWARD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    color = Color(0xFF9A6F10)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (starIndex in 1..3) {
                        val earned = starIndex <= starsEarned
                        Icon(
                            imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = null,
                            tint = LoopsGoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CoinBadgeIcon(size = 16.dp)
                    Text(
                        text = "+$rewardCoins",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = LoopsNavyText
                    )
                }
            }

            // Badge pill with dashed border when locked, solid green/blue when earned
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (badgeUnlocked) LoopsGoalGreenBg else Color.White.copy(alpha = 0.72f))
            ) {
                if (!badgeUnlocked) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = Color(0xFFD6B45A),
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .border(1.2.dp, LoopsGoalGreen, RoundedCornerShape(50))
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = if (badgeUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (badgeUnlocked) LoopsGoalGreen else Color(0xFF7D6B3D),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = badgeName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (badgeUnlocked) LoopsGoalGreen else LoopsNavyText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Mission summary card featuring the target text ("Mission: Help the robot reach the green flag."),
 * the visual formula strip (Robot -> Repeat x ? -> Flag), and Learn-mode explanation.
 */
@Composable
fun MissionSummaryCard(
    selectedCount: Int?,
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
                // Blue target icon pill
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LoopsPrimaryBlue)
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
                        text = "Mission: Help the robot reach the green flag.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = LoopsNavyText
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Visual flow strip matching Screenshot 1
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LoopsLightBlue,
                            modifier = Modifier.border(1.dp, LoopsCardBorder, RoundedCornerShape(50))
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                CuteRobotHead(modifier = Modifier.size(18.dp))
                            }
                        }

                        Text(text = "→", fontWeight = FontWeight.Bold, color = LoopsSlateText)

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LoopsMintBg,
                            modifier = Modifier.border(1.dp, LoopsMintBorder.copy(alpha = 0.65f), RoundedCornerShape(50))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = LoopsMintBorder,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "× ${selectedCount?.toString() ?: "?"}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = LoopsNavyText
                                )
                            }
                        }

                        Text(text = "→", fontWeight = FontWeight.Bold, color = LoopsSlateText)

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LoopsGoalGreenBg,
                            modifier = Modifier.border(1.dp, LoopsGoalGreen.copy(alpha = 0.45f), RoundedCornerShape(50))
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = LoopsGoalGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = mode == LoopMode.LEARN) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LoopsLightBlue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .border(1.dp, LoopsCardBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = LoopsPrimaryBlue,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Learn: A loop repeats one command! Count the hops to the green flag, pick the number of steps, then press Run.",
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
 * Interactive 3-movement tile path board (4 tiles: Start 0, Tile 1, Tile 2, Goal Flag 3)
 * with dashed hop arcs, live iteration counter, tile highlights, and smooth hopping robot animation.
 */
@Composable
fun LoopsTilePathBoard(
    robotPosition: Int,
    visitedTiles: Set<Int>,
    currentIteration: Int,
    selectedRepeatCount: Int?,
    isOvershot: Boolean,
    goalPosition: Int = 3,
    robotFacingDegrees: Int = 0,
    isOffPath: Boolean = false,
    pathLabel: String = if (goalPosition == 3) "3-STEP PATH" else "$goalPosition-STEP PATH",
    iterationLabelOverride: String? = null,
    showRobotStepsDots: Boolean = false,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = robotPosition.toFloat(),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "robotTileProgress"
    )
    val animatedRotation by animateFloatAsState(
        targetValue = robotFacingDegrees.toFloat(),
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "robotRotation"
    )

    // Parabolic bounce while moving between integer tiles
    val fractional = abs(animatedProgress - kotlin.math.floor(animatedProgress))
    val hopArcLift = (sin(fractional * PI)).toFloat()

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
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = pathLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                    color = LoopsSlateText
                )

                val iterTarget = selectedRepeatCount?.toString() ?: "?"
                val badgeText = iterationLabelOverride ?: "Iteration: $currentIteration / $iterTarget"
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (currentIteration > 0 || robotPosition > 0) LoopsLightBlue else Color(0xFFF4F7FC),
                    modifier = Modifier.border(
                        1.dp,
                        if (currentIteration > 0 || robotPosition > 0) LoopsPrimaryBlue.copy(alpha = 0.5f) else LoopsCardBorder,
                        RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentIteration > 0 || robotPosition > 0) LoopsPrimaryBlue else LoopsSlateText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (goalPosition > 4) 114.dp else 126.dp)
            ) {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }

                val sideMarginPx = with(density) { if (goalPosition > 4) 24.dp.toPx() else 36.dp.toPx() }
                val usableWidth = (widthPx - sideMarginPx * 2f).coerceAtLeast(120f)
                val stepWidthPx = usableWidth / goalPosition.toFloat()
                val tileCenterY = heightPx * 0.68f

                val tileCentersX = (0..goalPosition).map { idx ->
                    sideMarginPx + stepWidthPx * idx
                }

                // Draw baseline dashes, hop arcs, and tiles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                    // Horizontal dashed connector
                    drawLine(
                        color = Color(0xFFBBD0F5),
                        start = Offset(tileCentersX.first(), tileCenterY),
                        end = Offset(tileCentersX.last(), tileCenterY),
                        strokeWidth = 2.2.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    // Parabolic hop arcs above the gaps
                    val arcPeakOffset = if (goalPosition > 4) 36.dp.toPx() else 46.dp.toPx()
                    val arcBaseOffset = if (goalPosition > 4) 14.dp.toPx() else 18.dp.toPx()
                    for (i in 0 until goalPosition) {
                        val x1 = tileCentersX[i]
                        val x2 = tileCentersX[i + 1]
                        val midX = (x1 + x2) / 2f
                        val arcTopY = tileCenterY - arcPeakOffset
                        val traversed = (i + 1) in visitedTiles && robotPosition >= i + 1

                        val arcPath = Path().apply {
                            moveTo(x1, tileCenterY - arcBaseOffset)
                            quadraticTo(midX, arcTopY, x2, tileCenterY - arcBaseOffset)
                        }
                        drawPath(
                            path = arcPath,
                            color = if (traversed) LoopsPrimaryBlue else Color(0xFFAFC6EF),
                            style = Stroke(
                                width = if (traversed) 2.4.dp.toPx() else 1.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = if (traversed) null else dashEffect
                            )
                        )
                    }
                }

                // Render tiles (compact sizing for 6-step path)
                val squareTileSize = if (goalPosition > 4) 36.dp else 50.dp
                val circleTileSize = if (goalPosition > 4) 30.dp else 44.dp

                tileCentersX.forEachIndexed { index, centerX ->
                    val isStart = index == 0
                    val isGoal = index == goalPosition
                    val isCurrent = robotPosition == index
                    val isVisited = index in visitedTiles

                    val sizeDp = if (isStart || isGoal) squareTileSize else circleTileSize
                    val sizePx = with(density) { sizeDp.toPx() }
                    val offsetX = with(density) { (centerX - sizePx / 2f).toDp() }
                    val offsetY = with(density) { (tileCenterY - sizePx / 2f).toDp() }

                    val tileBg by animateColorAsState(
                        targetValue = when {
                            isGoal && isCurrent -> Color(0xFFD5F5DF)
                            isGoal -> LoopsGoalGreenBg
                            isStart -> LoopsLightBlue
                            isCurrent -> Color(0xFFDCEBFF)
                            isVisited -> Color(0xFFE6F8F3)
                            else -> Color.White
                        },
                        label = "tileBg$index"
                    )
                    val tileBorder by animateColorAsState(
                        targetValue = when {
                            isGoal -> LoopsGoalGreen
                            isStart -> LoopsPrimaryBlue
                            isCurrent -> LoopsPrimaryBlue
                            isVisited -> LoopsMintBorder
                            else -> Color(0xFFB6C6DF)
                        },
                        label = "tileBorder$index"
                    )

                    val tileShape = if (isStart || isGoal) RoundedCornerShape(10.dp) else CircleShape
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = offsetX, y = offsetY)
                            .size(sizeDp)
                            .shadow(if (isCurrent) 4.dp else 1.dp, tileShape)
                            .clip(tileShape)
                            .background(tileBg)
                            .border(
                                width = if (isCurrent || isStart || isGoal) 2.dp else 1.4.dp,
                                color = tileBorder,
                                shape = tileShape
                            )
                    ) {
                        if (isGoal) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = "Green Flag Goal",
                                tint = LoopsGoalGreen,
                                modifier = Modifier.size(if (goalPosition > 4) 20.dp else 26.dp)
                            )
                        } else if (!isStart) {
                            Text(
                                text = index.toString(),
                                fontSize = if (goalPosition > 4) 11.sp else 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isVisited) LoopsMintBorder else LoopsSlateText.copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                // Animated robot mascot positioned along the path (handles rotation & overshoot)
                val robotSize = if (goalPosition > 4) 34.dp else 40.dp
                val robotSizePx = with(density) { robotSize.toPx() }
                val rawRobotCenterX = if (animatedProgress <= goalPosition) {
                    sideMarginPx + stepWidthPx * animatedProgress
                } else {
                    val extra = (animatedProgress - goalPosition).coerceAtMost(0.55f)
                    tileCentersX.last() + stepWidthPx * extra * 0.65f
                }.coerceIn(robotSizePx / 2f, widthPx - robotSizePx / 2f)

                val baseRobotY = tileCenterY - with(density) { if (goalPosition > 4) 36.dp.toPx() else 46.dp.toPx() }
                val robotY = baseRobotY - hopArcLift * with(density) { 16.dp.toPx() }

                val robotOffsetX = with(density) { (rawRobotCenterX - robotSizePx / 2f).toDp() }
                val robotOffsetY = with(density) { (robotY - robotSizePx / 2f).toDp() }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(x = robotOffsetX, y = robotOffsetY)
                        .size(robotSize)
                        .graphicsLayer { rotationZ = animatedRotation }
                ) {
                    CuteRobotHead(
                        isWarning = isOvershot || isOffPath,
                        bodyColor = if (goalPosition > 4) LoopsMintBorder else Color(0xFF4285F4),
                        modifier = Modifier.size(if (goalPosition > 4) 30.dp else 36.dp)
                    )
                }
            }

            if (showRobotStepsDots) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Robot steps",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LoopsSlateText
                    )
                    for (stepIdx in 1..goalPosition) {
                        val reached = stepIdx in visitedTiles || robotPosition >= stepIdx
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(if (reached) LoopsMintBorder else Color(0xFFE2E8F0))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Visual coding workspace ("YOUR CODE") containing `repeat [Drop] times` and `-> step forward`.
 */
@Composable
fun LoopsCodeWorkspace(
    selectedRepeatCount: Int?,
    isHoveredDropTarget: Boolean,
    activeBodyStep: Boolean,
    isRunning: Boolean,
    onSlotBoundsChanged: (Rect) -> Unit,
    onClearSlot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slotScale by animateFloatAsState(
        targetValue = if (isHoveredDropTarget) 1.08f else 1f,
        label = "dropSlotScale"
    )
    val stepBg by animateColorAsState(
        targetValue = if (activeBodyStep) Color(0xFFD2E5FF) else LoopsLightBlue,
        label = "stepForwardBg"
    )
    val stepBorder by animateColorAsState(
        targetValue = if (activeBodyStep) LoopsStepBlue else Color(0xFF7FB0F5),
        label = "stepForwardBorder"
    )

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
            Text(
                text = "YOUR CODE",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.7.sp,
                color = LoopsSlateText
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Mint repeat container block
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LoopsMintBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, LoopsMintBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = LoopsMintBorder,
                            modifier = Modifier.size(22.dp)
                        )

                        Text(
                            text = "repeat",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = LoopsNavyText
                        )

                        // Drop slot for 2, 3, 4, or 5
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .testTag("loop_drop_slot")
                                .scale(slotScale)
                                .width(72.dp)
                                .height(42.dp)
                                .onGloballyPositioned { coords ->
                                    val rootBounds = coords.localToRoot(Offset.Zero)
                                    val expandedMargin = 20f
                                    onSlotBoundsChanged(
                                        Rect(
                                            left = rootBounds.x - expandedMargin,
                                            top = rootBounds.y - expandedMargin,
                                            right = rootBounds.x + coords.size.width + expandedMargin,
                                            bottom = rootBounds.y + coords.size.height + expandedMargin
                                        )
                                    )
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isHoveredDropTarget -> Color(0xFFD1FAF0)
                                        selectedRepeatCount != null -> LoopsLavenderBg
                                        else -> Color.White
                                    }
                                )
                                .then(
                                    if (selectedRepeatCount != null && !isRunning) {
                                        Modifier.clickable(onClick = onClearSlot)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            if (selectedRepeatCount == null) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    drawRoundRect(
                                        color = if (isHoveredDropTarget) LoopsPrimaryBlue else LoopsMintBorder,
                                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                        style = Stroke(
                                            width = 1.8.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
                                        )
                                    )
                                }
                                Text(
                                    text = if (isHoveredDropTarget) "Here!" else "Drop",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isHoveredDropTarget) LoopsPrimaryBlue else LoopsSlateText
                                )
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .border(2.dp, LoopsLavenderBorder, RoundedCornerShape(12.dp))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = selectedRepeatCount.toString(),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp,
                                            color = LoopsNavyText
                                        )
                                        if (!isRunning) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear number",
                                                tint = LoopsSlateText,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "times",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = LoopsNavyText
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Indented step forward block
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = stepBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp)
                            .border(2.dp, stepBorder, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = LoopsNavyText,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "step forward",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = LoopsNavyText
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Draggable & tappable number block tray containing 2, 3, 4, and 5.
 */
@Composable
fun NumberBlocksTray(
    numbers: List<Int>,
    selectedNumber: Int?,
    activeDragNumber: Int?,
    enabled: Boolean,
    onTapNumber: (Int) -> Unit,
    onDragStart: (number: Int, chipTopLeftInRoot: Offset, chipSizePx: Size, pointerInRoot: Offset) -> Unit,
    onDragMove: (dragDelta: Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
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
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            numbers.forEach { number ->
                var chipTopLeftInRoot by remember(number) { mutableStateOf(Offset.Zero) }
                var chipSizePx by remember(number) { mutableStateOf(Size.Zero) }
                val isBeingDragged = activeDragNumber == number
                val isSelected = selectedNumber == number

                NumberBlockChip(
                    number = number,
                    isSelected = isSelected,
                    modifier = Modifier
                        .testTag("number_chip_$number")
                        .weight(1f)
                        .alpha(if (isBeingDragged) 0.28f else 1f)
                        .onGloballyPositioned { coords ->
                            chipTopLeftInRoot = coords.positionInRoot()
                            chipSizePx = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                        }
                        .then(
                            if (enabled) {
                                Modifier
                                    .clickable { onTapNumber(number) }
                                    .pointerInput(number, enabled) {
                                        detectDragGestures(
                                            onDragStart = { localOffset ->
                                                onDragStart(
                                                    number,
                                                    chipTopLeftInRoot,
                                                    chipSizePx,
                                                    chipTopLeftInRoot + localOffset
                                                )
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                onDragMove(dragAmount)
                                            },
                                            onDragEnd = { onDragEnd() },
                                            onDragCancel = { onDragCancel() }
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

/**
 * Single lavender number chip rendered in the tray or as a floating drag preview.
 */
@Composable
fun NumberBlockChip(
    number: Int,
    isSelected: Boolean = false,
    isDragging: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFFE0E5FF) else LoopsLavenderBg,
        modifier = modifier
            .height(48.dp)
            .shadow(if (isDragging) 12.dp else 1.dp, RoundedCornerShape(14.dp))
            .border(
                width = if (isSelected || isDragging) 2.2.dp else 1.6.dp,
                color = if (isSelected || isDragging) LoopsPrimaryBlue else LoopsLavenderBorder,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = number.toString(),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = LoopsNavyText
            )
        }
    }
}

/**
 * Feedback banner explaining why 2 stopped short, why 4/5 overshot, or celebrating 3.
 */
@Composable
fun LoopFeedbackBanner(
    feedback: LoopFeedback?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = feedback != null,
        enter = fadeIn() + scaleIn(initialScale = 0.95f),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (feedback != null) {
            val (bgColor, accentColor, icon) = when (feedback.tone) {
                FeedbackTone.SUCCESS -> Triple(LoopsGoalGreenBg, LoopsGoalGreen, Icons.Rounded.CheckCircle)
                FeedbackTone.WARNING -> Triple(Color(0xFFFFF5E5), Color(0xFFD97706), Icons.Rounded.ErrorOutline)
                FeedbackTone.ERROR -> Triple(Color(0xFFFFEFEF), LoopsResetRed, Icons.Rounded.ErrorOutline)
                FeedbackTone.INFO -> Triple(LoopsLightBlue, LoopsPrimaryBlue, Icons.Rounded.Info)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, accentColor, RoundedCornerShape(16.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(21.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = feedback.title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = LoopsNavyText
                        )
                        Text(
                            text = feedback.message,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            color = LoopsNavyText.copy(alpha = 0.86f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Responsive control bar providing Run, Step, Reset, and Hint actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoopsControlsBar(
    isRunning: Boolean,
    onRunClick: () -> Unit,
    onStepClick: () -> Unit,
    onResetClick: () -> Unit,
    onHintClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onRunClick,
                enabled = !isRunning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoopsRunGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.weight(1f, fill = true)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isRunning) "Running" else "Run",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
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
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.weight(1f, fill = true)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Step",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    maxLines = 1
                )
            }

            Button(
                onClick = onResetClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoopsResetRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                modifier = Modifier.weight(1f, fill = true)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Reset",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    maxLines = 1
                )
            }
        }

        OutlinedButton(
            onClick = onHintClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = LoopsGoldBg,
                contentColor = LoopsNavyText
            ),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, LoopsGoldBorder),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = LoopsGoldAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Hint",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * Flat-2D Canvas robot head icon matching CodeMaster's mascot & screenshot style.
 */
@Composable
fun CuteRobotHead(
    isWarning: Boolean = false,
    bodyColor: Color = Color(0xFF4285F4),
    modifier: Modifier = Modifier
) {
    val activeBodyColor = if (isWarning) LoopsResetRed else bodyColor
    val eyeColor = if (isWarning) Color(0xFFFFD5D5) else Color.White

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Antenna
        drawLine(
            color = activeBodyColor,
            start = Offset(w * 0.5f, h * 0.08f),
            end = Offset(w * 0.5f, h * 0.24f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (isWarning) LoopsGoldAccent else activeBodyColor,
            radius = w * 0.085f,
            center = Offset(w * 0.5f, h * 0.08f)
        )

        // Side ears
        drawCircle(
            color = activeBodyColor,
            radius = w * 0.09f,
            center = Offset(w * 0.10f, h * 0.56f)
        )
        drawCircle(
            color = activeBodyColor,
            radius = w * 0.09f,
            center = Offset(w * 0.90f, h * 0.56f)
        )

        // Rounded robot head
        drawRoundRect(
            color = activeBodyColor,
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
        )

        // Eyes
        drawCircle(
            color = eyeColor,
            radius = w * 0.085f,
            center = Offset(w * 0.37f, h * 0.50f)
        )
        drawCircle(
            color = eyeColor,
            radius = w * 0.085f,
            center = Offset(w * 0.63f, h * 0.50f)
        )

        // Mouth / visor line
        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(w * 0.34f, h * 0.68f),
            size = Size(w * 0.32f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

/**
 * Simple golden coin badge icon.
 */
@Composable
fun CoinBadgeIcon(
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = LoopsGoldAccent, radius = r, center = center)
        drawCircle(
            color = Color(0xFFD98A06),
            radius = r,
            center = center,
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawLine(
            color = Color(0xFF8C5500),
            start = Offset(center.x, center.y - r * 0.42f),
            end = Offset(center.x, center.y + r * 0.42f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
