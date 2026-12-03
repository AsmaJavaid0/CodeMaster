package com.example.codemaster.ui.stages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NavyText = Color(0xFF1A2744)
private val MutedSlateText = Color(0xFF64748B)
private val ActiveBlueBorder = Color(0xFF5B8DEF)
private val ActiveLavenderBorder = Color(0xFF9EA8F8)
private val LockedGreyBorder = Color(0xFFCBD5E1)
private val LockedGreyBadge = Color(0xFF94A3B8)

/**
 * Reusable circular stage node showing a full-color stage illustration, border state,
 * upper-right lock badge when locked, and stage title below the circle.
 */
@Composable
fun StageNode(
    stage: Stage,
    nodeSize: Dp,
    onClick: (Stage) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = if (stage.isUnlocked) {
        Brush.linearGradient(listOf(ActiveBlueBorder, ActiveLavenderBorder))
    } else {
        Brush.linearGradient(listOf(LockedGreyBorder, LockedGreyBorder))
    }

    val badgeSize = (nodeSize * 0.28f).coerceIn(28.dp, 36.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(nodeSize)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = if (stage.isUnlocked) 10.dp else 4.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x335B8DEF),
                        spotColor = Color(0x335B8DEF)
                    )
                    .border(width = 4.dp, brush = borderBrush, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable { onClick(stage) }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (stage.isUnlocked) Color(0xFFF3F7FF) else Color(0xFFF1F5F9)
                        )
                ) {
                    Image(
                        painter = painterResource(id = stage.drawableRes),
                        contentDescription = stage.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            // Overlapping upper-right lock badge for locked stages
            if (!stage.isUnlocked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .size(badgeSize)
                        .shadow(elevation = 4.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(LockedGreyBadge)
                        .border(width = 2.5.dp, color = Color.White, shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = Color.White,
                        modifier = Modifier.size(badgeSize * 0.58f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stage.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (stage.isUnlocked) NavyText else MutedSlateText
            ),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
