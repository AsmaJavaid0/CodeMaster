package com.example.codemaster.ui.stages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Small decorative 5-point yellow star drawn on a Compose Canvas.
 */
@Composable
fun StarDecoration(
    size: Dp = 20.dp,
    color: Color = Color(0xFFFFCA3A),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerRadius = this.size.minDimension / 2f
        val innerRadius = outerRadius * 0.45f
        val starPath = Path()

        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * (PI / 5.0)
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        drawPath(path = starPath, color = color)
    }
}

/**
 * Lightweight coding symbol badge (such as "</>") for the playful coding theme.
 */
@Composable
fun CodeSymbolBadge(
    symbol: String = "</>",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEAF1FF))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = symbol,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color(0xFF5B8DEF)
        )
    }
}

/**
 * Soft cloud silhouette drawn with overlapping circles in translucent light blue/lavender.
 */
@Composable
fun SoftCloudShape(
    width: Dp = 76.dp,
    height: Dp = 36.dp,
    color: Color = Color(0xFFE8F0FE),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.1f, h * 0.42f),
            size = Size(w * 0.8f, h * 0.58f),
            cornerRadius = CornerRadius(h * 0.35f, h * 0.35f)
        )
        drawCircle(
            color = color,
            radius = h * 0.34f,
            center = Offset(w * 0.33f, h * 0.44f)
        )
        drawCircle(
            color = color,
            radius = h * 0.42f,
            center = Offset(w * 0.56f, h * 0.38f)
        )
    }
}

/**
 * Playful flat 2D game controller illustration drawn with Compose Canvas.
 */
@Composable
fun GameControllerIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 96.dp, height = 56.dp)) {
        val w = size.width
        val h = size.height

        val bodyColor = Color(0xFFDCE7FF)
        val bodyAccent = Color(0xFFB7CCFB)
        val dpadColor = Color(0xFF5B8DEF)
        val buttonYellow = Color(0xFFFFCA3A)
        val buttonLavender = Color(0xFF8E9BF7)

        // Left & right controller grips
        drawCircle(
            color = bodyAccent,
            radius = h * 0.36f,
            center = Offset(w * 0.22f, h * 0.60f)
        )
        drawCircle(
            color = bodyAccent,
            radius = h * 0.36f,
            center = Offset(w * 0.78f, h * 0.60f)
        )

        // Main rounded body
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(w * 0.12f, h * 0.16f),
            size = Size(w * 0.76f, h * 0.62f),
            cornerRadius = CornerRadius(h * 0.32f, h * 0.32f)
        )

        // D-pad on left
        val dpadCx = w * 0.31f
        val dpadCy = h * 0.47f
        val armLen = h * 0.26f
        val armThick = h * 0.10f
        drawRoundRect(
            color = dpadColor,
            topLeft = Offset(dpadCx - armLen / 2f, dpadCy - armThick / 2f),
            size = Size(armLen, armThick),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = dpadColor,
            topLeft = Offset(dpadCx - armThick / 2f, dpadCy - armLen / 2f),
            size = Size(armThick, armLen),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Action buttons on right
        drawCircle(
            color = buttonLavender,
            radius = h * 0.085f,
            center = Offset(w * 0.68f, h * 0.39f)
        )
        drawCircle(
            color = buttonYellow,
            radius = h * 0.085f,
            center = Offset(w * 0.76f, h * 0.51f)
        )
    }
}
