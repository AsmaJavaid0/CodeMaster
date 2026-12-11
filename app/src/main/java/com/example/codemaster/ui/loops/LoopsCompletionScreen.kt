package com.example.codemaster.ui.loops

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.data.local.StageCompletionRewardResult
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stage 1 completion celebration screen matching the reference design:
 * confetti header, golden sunburst around the blue loop emblem,
 * "You made a loop!", 3 earned stars, +10 coins and Loop Starter badge cards,
 * learning takeaway, and "Next stage ->" CTA.
 */
@Composable
fun LoopsCompletionScreen(
    rewardResult: StageCompletionRewardResult?,
    onNextStageClick: () -> Unit,
    onReplayClick: () -> Unit,
    onBackToStagesClick: () -> Unit,
    stageNumber: Int = 1,
    headline: String = "You made a loop!",
    badgeTitle: String = "Loop Starter",
    defaultCoinsReward: Int = 10,
    achievementMessage: String = "Repeat 3 times beat writing the step 3 times.",
    emblemPrimaryColor: Color = LoopsPrimaryBlue,
    emblemRingColor: Color = Color(0xFFDCEBFF),
    modifier: Modifier = Modifier
) {
    val badgeScale = remember { Animatable(0.72f) }
    val starsScale = remember { Animatable(0.75f) }

    LaunchedEffect(Unit) {
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        starsScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
    }

    val isFirstCompletion = rewardResult?.isFirstCompletion ?: true
    val coinsShown = rewardResult?.newlyAwardedCoins ?: defaultCoinsReward
    val earnedStars = (rewardResult?.starsEarned ?: 3).coerceIn(1, 3)
    val badgeSubtitle = if (isFirstCompletion) "New badge" else "Badge unlocked"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Confetti pieces near the top
        ConfettiHeaderCanvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "STAGE $stageNumber COMPLETE!",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
                color = LoopsSlateText
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Sunburst rays + large circular loop badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(200.dp)
                    .scale(badgeScale.value)
            ) {
                SunburstRaysCanvas(modifier = Modifier.matchParentSize())

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(116.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = emblemPrimaryColor,
                            style = Stroke(
                                width = 2.4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(98.dp)
                            .clip(CircleShape)
                            .background(emblemRingColor)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .background(emblemPrimaryColor)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Loop Badge",
                                tint = Color.White,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = headline,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp,
                    color = LoopsNavyText
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Earned golden stars
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.scale(starsScale.value)
            ) {
                for (starIndex in 1..3) {
                    val isEarned = starIndex <= earnedStars
                    Icon(
                        imageVector = if (isEarned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (isEarned) "Earned Star" else "Unearned Star",
                        tint = LoopsGoldAccent,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Side-by-side Coins & Badge reward cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = LoopsGoldBg,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.3.dp, LoopsGoldBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CoinBadgeIcon(size = 24.dp)
                            Text(
                                text = "+ $coinsShown",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                color = LoopsNavyText
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isFirstCompletion) "Coins" else "Already claimed",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = LoopsSlateText
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF3F6FC),
                    modifier = Modifier
                        .weight(1f)
                        .border(1.3.dp, LoopsCardBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = badgeTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = LoopsNavyText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = badgeSubtitle,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = LoopsSlateText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = achievementMessage,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = LoopsSlateText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Primary Next stage button
            Button(
                onClick = onNextStageClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoopsStepBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Next stage",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.5.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onReplayClick) {
                    Text(
                        text = "Replay Stage $stageNumber",
                        fontWeight = FontWeight.Bold,
                        color = LoopsPrimaryBlue
                    )
                }
                TextButton(onClick = onBackToStagesClick) {
                    Text(
                        text = "Back to Map",
                        fontWeight = FontWeight.Bold,
                        color = LoopsSlateText
                    )
                }
            }
        }
    }
}

@Composable
private fun SunburstRaysCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.49f
        val rayCount = 24
        val sliceAngle = (2.0 * PI) / rayCount

        for (i in 0 until rayCount) {
            if (i % 2 == 0) {
                val startAngle = i * sliceAngle
                val endAngle = startAngle + sliceAngle * 0.52
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(
                        center.x + (radius * cos(startAngle)).toFloat(),
                        center.y + (radius * sin(startAngle)).toFloat()
                    )
                    lineTo(
                        center.x + (radius * cos(endAngle)).toFloat(),
                        center.y + (radius * sin(endAngle)).toFloat()
                    )
                    close()
                }
                drawPath(path = path, color = Color(0xFFFFEAB3).copy(alpha = 0.65f))
            }
        }
    }
}

@Composable
private fun ConfettiHeaderCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val confetti = listOf(
            Triple(0.05f, 0.34f, Color(0xFFF6C23E) to -20f),
            Triple(0.22f, 0.25f, Color(0xFFF6C23E) to 25f),
            Triple(0.26f, 0.28f, Color(0xFFEA5455) to -15f),
            Triple(0.36f, 0.14f, Color(0xFF7367F0) to 18f),
            Triple(0.62f, 0.18f, Color(0xFF1E9E63) to -30f),
            Triple(0.65f, 0.24f, Color(0xFF4285F4) to 20f),
            Triple(0.76f, 0.08f, Color(0xFF4285F4) to -25f),
            Triple(0.79f, 0.12f, Color(0xFF28C76F) to 15f),
            Triple(0.90f, 0.30f, Color(0xFF28C76F) to 32f)
        )
        val pieceW = 14.dp.toPx()
        val pieceH = 8.dp.toPx()
        confetti.forEach { (xf, yf, style) ->
            val cx = size.width * xf
            val cy = size.height * yf
            rotate(degrees = style.second, pivot = Offset(cx, cy)) {
                drawRect(
                    color = style.first,
                    topLeft = Offset(cx - pieceW / 2f, cy - pieceH / 2f),
                    size = Size(pieceW, pieceH)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoopsCompletionScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        LoopsCompletionScreen(
            rewardResult = StageCompletionRewardResult(
                newlyAwardedCoins = 10,
                newlyUnlockedBadge = "Loop Starter",
                starsEarned = 3,
                totalCoins = 10,
                isFirstCompletion = true,
                unlockedStage = 2
            ),
            onNextStageClick = {},
            onReplayClick = {},
            onBackToStagesClick = {}
        )
    }
}
