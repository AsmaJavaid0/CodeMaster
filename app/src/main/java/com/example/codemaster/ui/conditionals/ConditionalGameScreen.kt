package com.example.codemaster.ui.conditionals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Stateful host composable connected to [ConditionalGameViewModel].
 */
@Composable
fun ConditionalGameRoute(
    viewModel: ConditionalGameViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    ConditionalGameScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onToolboxBlockClick = viewModel::onToolboxBlockClick,
        onSelectInsertTarget = viewModel::selectInsertTarget,
        onClearIfCondition = viewModel::clearIfCondition,
        onRemoveElseBranch = viewModel::removeElseBranch,
        onMoveBlockUp = viewModel::moveTopLevelBlockUp,
        onMoveBlockDown = viewModel::moveTopLevelBlockDown,
        onRemoveStatement = viewModel::removeStatement,
        onRunClick = viewModel::runProgram,
        onResetClick = viewModel::resetWorkspace,
        onDismissFeedback = viewModel::dismissFeedback,
        onHintClick = { viewModel.setShowHintDialog(true) },
        onInstructionsClick = { viewModel.setShowInstructionsDialog(true) },
        onDismissHint = { viewModel.setShowHintDialog(false) },
        onDismissInstructions = { viewModel.setShowInstructionsDialog(false) },
        onNextLevelClick = viewModel::onNextLevelClick,
        onDismissNextStage = { viewModel.setShowNextStageDialog(false) },
        onOpenStagePicker = { viewModel.setShowStagePickerDialog(true) },
        onDismissStagePicker = { viewModel.setShowStagePickerDialog(false) },
        onSelectStage = viewModel::selectStage,
        modifier = modifier
    )
}

/**
 * Convenient, compact screen for Conditional Logic stages (Stages 1–5) with a pinned
 * bottom action bar so Maze, Toolbox, Workspace, and Run/Reset stay effortless to use.
 */
@Composable
fun ConditionalGameScreen(
    uiState: ConditionalGameUiState,
    onBackClick: () -> Unit = {},
    onToolboxBlockClick: (ToolboxBlockItem) -> Unit = {},
    onSelectInsertTarget: (WorkspaceInsertTarget) -> Unit = {},
    onClearIfCondition: (Int) -> Unit = {},
    onRemoveElseBranch: (Int) -> Unit = {},
    onMoveBlockUp: (Int) -> Unit = {},
    onMoveBlockDown: (Int) -> Unit = {},
    onRemoveStatement: (Int) -> Unit = {},
    onRunClick: () -> Unit = {},
    onResetClick: () -> Unit = {},
    onDismissFeedback: () -> Unit = {},
    onHintClick: () -> Unit = {},
    onInstructionsClick: () -> Unit = {},
    onDismissHint: () -> Unit = {},
    onDismissInstructions: () -> Unit = {},
    onNextLevelClick: () -> Unit = {},
    onDismissNextStage: () -> Unit = {},
    onOpenStagePicker: () -> Unit = {},
    onDismissStagePicker: () -> Unit = {},
    onSelectStage: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val config = uiState.stageConfig

    Scaffold(
        containerColor = Color.White,
        topBar = {
            ConditionalStageTopBar(
                stageNumber = config.stageNumber,
                totalStages = config.totalStages,
                difficulty = config.difficulty,
                completedStages = uiState.completedStages,
                onBackClick = onBackClick,
                onStagePillClick = onOpenStagePicker
            )
        },
        bottomBar = {
            StickyControlBottomBar(
                isRunning = uiState.isRunning,
                isLastStage = config.stageNumber >= config.totalStages,
                feedback = uiState.feedback,
                onRunClick = onRunClick,
                onResetClick = onResetClick,
                onNextLevelClick = onNextLevelClick,
                onDismissFeedback = onDismissFeedback
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            CompactLearningStrip(
                stageNumber = config.stageNumber,
                title = config.title,
                explanation = config.conceptExplanation,
                isCompleted = uiState.isCurrentStageCompleted
            )

            MazeBoard(
                maze = config.maze,
                robotPos = uiState.robotPos,
                robotDir = uiState.robotDir,
                isCrashed = uiState.isCrashed,
                executionStatus = uiState.executionStatus,
                onHintClick = onHintClick,
                onInstructionsClick = onInstructionsClick
            )

            CodeToolboxSection(
                blocks = config.toolboxBlocks,
                enabled = !uiState.isRunning,
                helperMessage = uiState.helperBannerMessage,
                onBlockClick = onToolboxBlockClick
            )

            ProgrammingWorkspaceSection(
                program = uiState.program,
                insertTarget = uiState.insertTarget,
                activeBlockId = uiState.activeBlockId,
                isEditingEnabled = !uiState.isRunning,
                onSelectTarget = onSelectInsertTarget,
                onClearIfCondition = onClearIfCondition,
                onRemoveElseBranch = onRemoveElseBranch,
                onMoveBlockUp = onMoveBlockUp,
                onMoveBlockDown = onMoveBlockDown,
                onRemoveStatement = onRemoveStatement
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (uiState.showHintDialog) {
        AlertDialog(
            onDismissRequest = onDismissHint,
            title = {
                Text(
                    text = "Stage ${config.stageNumber} Hint",
                    fontWeight = FontWeight.ExtraBold,
                    color = ConditionalsColors.NavyText
                )
            },
            text = {
                Text(
                    text = config.hintText,
                    color = ConditionalsColors.NavyText.copy(alpha = 0.85f),
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissHint,
                    colors = ButtonDefaults.buttonColors(containerColor = ConditionalsColors.PrimaryBlue)
                ) {
                    Text("Got It")
                }
            },
            containerColor = Color.White
        )
    }

    if (uiState.showInstructionsDialog) {
        AlertDialog(
            onDismissRequest = onDismissInstructions,
            title = {
                Text(
                    text = "How to Play",
                    fontWeight = FontWeight.ExtraBold,
                    color = ConditionalsColors.NavyText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    config.instructions.forEachIndexed { index, step ->
                        Text(
                            text = "${index + 1}. $step",
                            color = ConditionalsColors.NavyText.copy(alpha = 0.85f),
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissInstructions,
                    colors = ButtonDefaults.buttonColors(containerColor = ConditionalsColors.PrimaryBlue)
                ) {
                    Text("Close")
                }
            },
            containerColor = Color.White
        )
    }

    if (uiState.showStagePickerDialog) {
        StagePickerDialog(
            currentStageNumber = config.stageNumber,
            completedStages = uiState.completedStages,
            isStageUnlocked = uiState::isStageUnlocked,
            onSelectStage = onSelectStage,
            onDismiss = onDismissStagePicker
        )
    }

    if (uiState.showNextStageDialog) {
        val isAllDone = config.stageNumber >= config.totalStages
        AlertDialog(
            onDismissRequest = onDismissNextStage,
            title = {
                Text(
                    text = if (isAllDone) "Conditional Logic Mastered!" else "Stage ${config.stageNumber + 1} Coming Soon!",
                    fontWeight = FontWeight.Bold,
                    color = ConditionalsColors.NavyText
                )
            },
            text = {
                Text(
                    text = if (isAllDone) {
                        "Congratulations! You completed all 5 Conditional Logic stages in CodeMaster. You can replay any stage from the stage picker anytime."
                    } else {
                        "Awesome work mastering Stage ${config.stageNumber} (${config.title})!"
                    },
                    color = ConditionalsColors.NavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissNextStage()
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ConditionalsColors.PrimaryBlue)
                ) {
                    Text("Back to Stages")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissNextStage) {
                    Text("Stay Here", color = ConditionalsColors.PrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

/**
 * Compact header with Back button, CodeMaster Conditionals title, difficulty pill,
 * clickable stage selector pill, and 5-segment progress bar.
 */
@Composable
fun ConditionalStageTopBar(
    stageNumber: Int,
    totalStages: Int,
    difficulty: String,
    completedStages: Set<Int>,
    onBackClick: () -> Unit,
    onStagePillClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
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
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(36.dp)
                        .background(ConditionalsColors.LightBlueBg, CircleShape)
                        .border(1.dp, ConditionalsColors.LightBlueBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ConditionalsColors.NavyText,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = "CODEMASTER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp,
                            color = ConditionalsColors.PrimaryBlue,
                            fontSize = 9.sp
                        )
                    )
                    Text(
                        text = "Conditionals",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = ConditionalsColors.NavyText
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ConditionalsColors.GreenBg,
                    modifier = Modifier.border(
                        1.dp,
                        ConditionalsColors.Green.copy(alpha = 0.5f),
                        RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = difficulty,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D7A36),
                            fontSize = 10.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = ConditionalsColors.LightBlueBg,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, ConditionalsColors.LightBlueBorder, RoundedCornerShape(50))
                        .clickable(onClick = onStagePillClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(start = 9.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "Stage $stageNumber/$totalStages",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ConditionalsColors.PrimaryBlue,
                                fontSize = 11.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Switch stage",
                            tint = ConditionalsColors.PrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            for (segment in 1..totalStages) {
                val segColor = when {
                    segment in completedStages -> ConditionalsColors.Green
                    segment == stageNumber -> ConditionalsColors.PrimaryBlue
                    else -> Color(0xFFE3ECF8)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(segColor)
                )
            }
        }
    }
}

/**
 * Sleek compact learning strip keeping the concept explanation concise and visible.
 */
@Composable
fun CompactLearningStrip(
    stageNumber: Int,
    title: String,
    explanation: String,
    isCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ConditionalsColors.LightBlueBg,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ConditionalsColors.LightBlueBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            MiniRobotBadge(modifier = Modifier.size(36.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Stage $stageNumber: $title",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = ConditionalsColors.NavyText
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ConditionalsColors.GreenBg,
                            modifier = Modifier.border(
                                1.dp,
                                ConditionalsColors.Green.copy(alpha = 0.6f),
                                RoundedCornerShape(50)
                            )
                        ) {
                            Text(
                                text = "Done",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D7A36),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ConditionalsColors.NavyText.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp,
                        fontSize = 12.sp
                    )
                )
            }
        }
    }
}

/**
 * Sticky bottom bar holding feedback and primary controls (Run Code, Reset, Next Level)
 * so the user never has to scroll to run or reset.
 */
@Composable
private fun StickyControlBottomBar(
    isRunning: Boolean,
    isLastStage: Boolean,
    feedback: ConditionalFeedback?,
    onRunClick: () -> Unit,
    onResetClick: () -> Unit,
    onNextLevelClick: () -> Unit,
    onDismissFeedback: () -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 10.dp)
            .border(1.dp, ConditionalsColors.LightBlueBorder)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                if (feedback != null) {
                    CompactFeedbackBanner(
                        feedback = feedback,
                        onDismiss = onDismissFeedback
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onRunClick,
                    enabled = !isRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ConditionalsColors.Green,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isRunning) "Running" else "Run Code",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onResetClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ConditionalsColors.Coral,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier.weight(0.85f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reset",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }

                if (feedback?.isSuccess == true) {
                    Button(
                        onClick = onNextLevelClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ConditionalsColors.PrimaryBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (isLastStage) "Finish" else "Next",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isLastStage) "Finish" else "Next Level",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFeedbackBanner(
    feedback: ConditionalFeedback,
    onDismiss: () -> Unit
) {
    val bannerColor = if (feedback.isSuccess) ConditionalsColors.GreenBg else ConditionalsColors.CoralBg
    val accentColor = if (feedback.isSuccess) ConditionalsColors.Green else ConditionalsColors.Coral

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bannerColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, accentColor, RoundedCornerShape(12.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp)
        ) {
            Icon(
                imageVector = if (feedback.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = feedback.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = ConditionalsColors.NavyText,
                        fontSize = 12.5.sp
                    )
                )
                Text(
                    text = feedback.explanation,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ConditionalsColors.NavyText.copy(alpha = 0.85f),
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp
                    )
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss feedback",
                    tint = ConditionalsColors.MutedText,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun StagePickerDialog(
    currentStageNumber: Int,
    completedStages: Set<Int>,
    isStageUnlocked: (Int) -> Boolean,
    onSelectStage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val stages = GameLevelData.allStageOverviews()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Conditional Stages",
                fontWeight = FontWeight.ExtraBold,
                color = ConditionalsColors.NavyText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stages.forEach { stage ->
                    val unlocked = isStageUnlocked(stage.stageNumber) && stage.isImplemented
                    val completed = stage.stageNumber in completedStages
                    val isCurrent = stage.stageNumber == currentStageNumber
                    val bgColor = when {
                        isCurrent -> Color(0xFFE6F0FF)
                        completed -> ConditionalsColors.GreenBg
                        unlocked -> ConditionalsColors.LightBlueBg
                        else -> Color(0xFFF1F5F9)
                    }
                    val borderColor = when {
                        isCurrent -> ConditionalsColors.PrimaryBlue
                        completed -> ConditionalsColors.Green
                        unlocked -> ConditionalsColors.LightBlueBorder
                        else -> Color(0xFFCBD5E1)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
                            .clickable(enabled = unlocked) { onSelectStage(stage.stageNumber) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Stage ${stage.stageNumber}: ${stage.title}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (unlocked) ConditionalsColors.NavyText
                                    else ConditionalsColors.MutedText
                                )
                                Text(
                                    text = if (stage.isImplemented) stage.difficulty else "${stage.difficulty} • Coming Soon",
                                    fontSize = 11.sp,
                                    color = ConditionalsColors.MutedText
                                )
                            }
                            when {
                                completed -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = ConditionalsColors.Green,
                                    modifier = Modifier.size(19.dp)
                                )

                                !unlocked -> Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = ConditionalsColors.MutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ConditionalsColors.PrimaryBlue)
            }
        },
        containerColor = Color.White
    )
}

@Composable
private fun MiniRobotBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawLine(
            color = ConditionalsColors.PrimaryBlue,
            start = Offset(w * 0.5f, h * 0.10f),
            end = Offset(w * 0.5f, h * 0.24f),
            strokeWidth = w * 0.06f
        )
        drawCircle(
            color = Color(0xFFFFE5A3),
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.10f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            color = ConditionalsColors.PrimaryBlue,
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.06f)
        )
        drawRoundRect(
            color = ConditionalsColors.NavyText,
            topLeft = Offset(w * 0.25f, h * 0.37f),
            size = Size(w * 0.50f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.055f,
            center = Offset(w * 0.40f, h * 0.52f)
        )
        drawCircle(
            color = Color(0xFF7CE8FF),
            radius = w * 0.055f,
            center = Offset(w * 0.60f, h * 0.52f)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ConditionalGameScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        ConditionalGameScreen(
            uiState = ConditionalGameUiState(
                stageConfig = GameLevelData.stage2Config(),
                program = listOf(
                    WorkspaceStatement.IfStatement(
                        id = 1,
                        conditionExpr = ConditionExpr.Single(ConditionType.PATH_AHEAD_CLEAR),
                        body = listOf(
                            WorkspaceStatement.ActionStatement(id = 2, action = ActionType.MOVE_FORWARD)
                        ),
                        hasElse = true,
                        elseBody = listOf(
                            WorkspaceStatement.ActionStatement(id = 3, action = ActionType.TURN_LEFT)
                        )
                    )
                )
            )
        )
    }
}
