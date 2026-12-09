package com.example.codemaster.ui.stages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.theme.CodeMasterTheme
import kotlinx.coroutines.launch

private val NavyText = Color(0xFF1A2744)
private val HeaderBackground = Color(0xFFF3F7FF)
private val HeaderBorder = Color(0xFFDCE8FF)
private val StarYellow = Color(0xFFFFC107)

/**
 * Responsive, vertically scrollable Stage Selection screen featuring a rounded header,
 * a winding S-shaped dotted path, four alternating stage nodes, and lightweight
 * coding/game decorations.
 */
@Composable
fun StageSelectionScreen(
    stages: List<Stage> = defaultStages(),
    playerName: String? = null,
    onBackClick: () -> Unit = {},
    onStageSelected: ((Stage) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val completedCount = stages.count { it.isCompleted }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
        ) {
            StageSelectionHeader(
                completedCount = completedCount,
                totalCount = stages.size,
                onBackClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )

            if (!playerName.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HeaderBackground,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 4.dp)
                        .border(1.dp, HeaderBorder, RoundedCornerShape(50))
                ) {
                    Text(
                        text = "Welcome, $playerName!",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = NavyText
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                StageMapSection(
                    stages = stages,
                    onStageClick = { stage ->
                        if (stage.isUnlocked && onStageSelected != null) {
                            onStageSelected(stage)
                        } else {
                            val message = if (stage.isUnlocked) {
                                "${stage.title} selected!"
                            } else {
                                "Complete previous stages to unlock ${stage.title}."
                            }
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    StarDecoration(size = 16.dp)
                    GameControllerIllustration()
                    CodeSymbolBadge(symbol = "{ }")
                }
            }
        }
    }
}

@Composable
private fun StageSelectionHeader(
    completedCount: Int,
    totalCount: Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = HeaderBackground,
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0x225B8DEF),
                spotColor = Color(0x225B8DEF)
            )
            .border(width = 1.dp, color = HeaderBorder, shape = RoundedCornerShape(24.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = NavyText
                )
            }

            Text(
                text = "Stage Selection",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = NavyText
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = HeaderBorder,
                    shape = RoundedCornerShape(50)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Progress",
                        tint = StarYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$completedCount / $totalCount",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = NavyText
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StageMapSection(
    stages: List<Stage>,
    onStageClick: (Stage) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth()
    ) {
        val density = LocalDensity.current
        val nodeSize = (maxWidth * 0.30f).coerceIn(96.dp, 128.dp)
        val nodeRadius = nodeSize / 2
        val nodeSlotWidth = nodeSize + 36.dp
        val rowSpacing = (nodeSize * 1.48f).coerceAtLeast(156.dp)
        val topPadding = 24.dp

        val leftCenterX = maxWidth * 0.27f
        val rightCenterX = maxWidth * 0.73f

        val nodeCenterOffsetsDp = stages.indices.map { index ->
            val cx = if (index % 2 == 0) leftCenterX else rightCenterX
            val cy = topPadding + nodeRadius + rowSpacing * index
            cx to cy
        }

        val nodeCentersPx = with(density) {
            nodeCenterOffsetsDp.map { (cx, cy) -> Offset(cx.toPx(), cy.toPx()) }
        }
        val nodeRadiusPx = with(density) { nodeRadius.toPx() }
        val totalMapHeight = topPadding + rowSpacing * (stages.size - 1) + nodeSize + 44.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalMapHeight)
        ) {
            // Soft background decorations placed in open areas
            SoftCloudShape(
                width = 84.dp,
                height = 38.dp,
                color = Color(0xFFEAF1FF),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-22).dp, y = 26.dp)
            )
            SoftCloudShape(
                width = 76.dp,
                height = 34.dp,
                color = Color(0xFFF0EDFF),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 18.dp, y = topPadding + rowSpacing + 18.dp)
            )
            SoftCloudShape(
                width = 80.dp,
                height = 36.dp,
                color = Color(0xFFEAF1FF),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-18).dp, y = topPadding + rowSpacing * 2 + 24.dp)
            )

            StarDecoration(
                size = 20.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-42).dp, y = 78.dp)
            )
            StarDecoration(
                size = 15.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 34.dp, y = topPadding + rowSpacing * 3 + 22.dp)
            )
            CodeSymbolBadge(
                symbol = "</>",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 24.dp, y = topPadding + rowSpacing - 8.dp)
            )

            // Dotted S-shaped connecting path
            StagePath(
                nodeCenters = nodeCentersPx,
                nodeRadiusPx = nodeRadiusPx,
                modifier = Modifier.matchParentSize()
            )

            // Alternating stage nodes
            stages.forEachIndexed { index, stage ->
                val (cx, cy) = nodeCenterOffsetsDp[index]
                StageNode(
                    stage = stage,
                    nodeSize = nodeSize,
                    onClick = onStageClick,
                    modifier = Modifier
                        .width(nodeSlotWidth)
                        .offset(
                            x = cx - nodeSlotWidth / 2,
                            y = cy - nodeRadius
                        )
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun StageSelectionScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        StageSelectionScreen()
    }
}
