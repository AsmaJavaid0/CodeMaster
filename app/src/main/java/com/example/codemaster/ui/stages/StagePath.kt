package com.example.codemaster.ui.stages

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.abs

private val DottedPathColor = Color(0xFFA7BAF8)

/**
 * Draws a responsive, dotted S-shaped path connecting the stage nodes using
 * cubic Bézier curves and rounded dots, routed cleanly between circles and labels.
 *
 * @param nodeCenters Center coordinates of each stage circle in pixels.
 * @param nodeRadiusPx Radius of each stage circle in pixels.
 */
@Composable
fun StagePath(
    nodeCenters: List<Offset>,
    nodeRadiusPx: Float,
    modifier: Modifier = Modifier
) {
    if (nodeCenters.size < 2) return

    Canvas(modifier = modifier) {
        val strokeWidthPx = 6.dp.toPx()
        val dotSpacingPx = 18.dp.toPx()
        val edgeGapPx = 8.dp.toPx()

        val dottedStroke = Stroke(
            width = strokeWidthPx,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(
                intervals = floatArrayOf(1f, dotSpacingPx),
                phase = 0f
            )
        )

        val path = Path()

        for (i in 0 until nodeCenters.lastIndex) {
            val from = nodeCenters[i]
            val to = nodeCenters[i + 1]
            val direction = if (to.x >= from.x) 1f else -1f

            val start = Offset(
                x = from.x + direction * (nodeRadiusPx + edgeGapPx),
                y = from.y
            )
            val end = Offset(
                x = to.x,
                y = to.y - nodeRadiusPx - edgeGapPx
            )

            val horizontalSpan = abs(end.x - start.x)
            val verticalSpan = end.y - start.y

            val control1 = Offset(
                x = start.x + direction * (horizontalSpan * 0.65f),
                y = start.y
            )
            val control2 = Offset(
                x = end.x,
                y = start.y + verticalSpan * 0.35f
            )

            path.moveTo(start.x, start.y)
            path.cubicTo(
                control1.x, control1.y,
                control2.x, control2.y,
                end.x, end.y
            )
        }

        drawPath(
            path = path,
            color = DottedPathColor,
            style = dottedStroke
        )
    }
}
