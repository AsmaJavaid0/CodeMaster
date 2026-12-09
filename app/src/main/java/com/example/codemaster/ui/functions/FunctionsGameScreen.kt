package com.example.codemaster.ui.functions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.conditionals.ActionType
import com.example.codemaster.ui.conditionals.CompactLearningStrip
import com.example.codemaster.ui.conditionals.ConditionalFeedback
import com.example.codemaster.ui.conditionals.ConditionalsColors
import com.example.codemaster.ui.conditionals.MazeBoard
import com.example.codemaster.ui.theme.CodeMasterTheme

/**
 * Stateful route connecting [FunctionsGameViewModel] to [FunctionsGameScreen].
 */
@Composable
fun FunctionsGameRoute(
    viewModel: FunctionsGameViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    FunctionsGameScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onToolboxBlockClick = viewModel::onToolboxBlockClick,
        onSelectInsertTarget = viewModel::selectInsertTarget,
        onRemoveFunction = viewModel::removeDefinedFunction,
        onRemoveFunctionStatement = viewModel::removeFunctionStatement,
        onSetCallArgument = viewModel::setCallArgument,
        onCycleCallTarget = viewModel::cycleCallTarget,
        onRemoveElseFromIf = viewModel::removeElseFromIf,
        onRemoveIfBranchAction = viewModel::removeIfBranchAction,
        onMoveMainUp = viewModel::moveMainStatementUp,
        onMoveMainDown = viewModel::moveMainStatementDown,
        onRemoveMainStatement = viewModel::removeMainStatement,
        onRunClick = viewModel::runProgram,
        onResetClick = viewModel::resetWorkspace,
        onDismissFeedback = viewModel::dismissFeedback,
        onHintClick = { viewModel.setShowHintDialog(true) },
        onInstructionsClick = { viewModel.setShowInstructionsDialog(true) },
        onDismissHint = { viewModel.setShowHintDialog(false) },
        onDismissInstructions = { viewModel.setShowInstructionsDialog(false) },
        onNextLevelClick = viewModel::onNextLevelClick,
        onDismissNextLevel = { viewModel.setShowNextLevelDialog(false) },
        onOpenLevelPicker = { viewModel.setShowLevelPickerDialog(true) },
        onDismissLevelPicker = { viewModel.setShowLevelPickerDialog(false) },
        onSelectLevel = viewModel::selectLevel,
        modifier = modifier
    )
}

/**
 * Compact, convenient Functions screen for Levels 1–5 reusing CodeMaster's MazeBoard,
 * CompactLearningStrip, color palette, and sticky control bar.
 */
@Composable
fun FunctionsGameScreen(
    uiState: FunctionsGameUiState,
    onBackClick: () -> Unit = {},
    onToolboxBlockClick: (FunctionToolboxItem) -> Unit = {},
    onSelectInsertTarget: (FunctionInsertTarget) -> Unit = {},
    onRemoveFunction: (String) -> Unit = {},
    onRemoveFunctionStatement: (String, Int) -> Unit = { _, _ -> },
    onSetCallArgument: (Int, Int) -> Unit = { _, _ -> },
    onCycleCallTarget: (Int) -> Unit = {},
    onRemoveElseFromIf: (Int) -> Unit = {},
    onRemoveIfBranchAction: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    onMoveMainUp: (Int) -> Unit = {},
    onMoveMainDown: (Int) -> Unit = {},
    onRemoveMainStatement: (Int) -> Unit = {},
    onRunClick: () -> Unit = {},
    onResetClick: () -> Unit = {},
    onDismissFeedback: () -> Unit = {},
    onHintClick: () -> Unit = {},
    onInstructionsClick: () -> Unit = {},
    onDismissHint: () -> Unit = {},
    onDismissInstructions: () -> Unit = {},
    onNextLevelClick: () -> Unit = {},
    onDismissNextLevel: () -> Unit = {},
    onOpenLevelPicker: () -> Unit = {},
    onDismissLevelPicker: () -> Unit = {},
    onSelectLevel: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val config = uiState.levelConfig

    Scaffold(
        containerColor = Color.White,
        topBar = {
            FunctionsTopBar(
                levelNumber = config.levelNumber,
                totalLevels = config.totalLevels,
                difficulty = config.difficulty,
                completedLevels = uiState.completedLevels,
                onBackClick = onBackClick,
                onLevelPillClick = onOpenLevelPicker
            )
        },
        bottomBar = {
            FunctionsStickyBottomBar(
                isRunning = uiState.isRunning,
                isLastLevel = config.levelNumber >= config.totalLevels,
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
                stageNumber = config.levelNumber,
                title = config.title,
                explanation = config.conceptExplanation,
                isCompleted = uiState.isCurrentLevelCompleted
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

            FunctionToolboxSection(
                blocks = config.toolboxBlocks,
                enabled = !uiState.isRunning,
                helperMessage = uiState.helperBannerMessage,
                onBlockClick = onToolboxBlockClick
            )

            FunctionWorkspaceSection(
                definedFunctions = uiState.definedFunctions,
                mainProgram = uiState.mainProgram,
                insertTarget = uiState.insertTarget,
                activeBlockId = uiState.activeBlockId,
                isEditingEnabled = !uiState.isRunning,
                onSelectTarget = onSelectInsertTarget,
                onRemoveFunction = onRemoveFunction,
                onRemoveFunctionStatement = onRemoveFunctionStatement,
                onSetCallArgument = onSetCallArgument,
                onCycleCallTarget = onCycleCallTarget,
                onRemoveElseFromIf = onRemoveElseFromIf,
                onRemoveIfBranchAction = onRemoveIfBranchAction,
                onMoveMainUp = onMoveMainUp,
                onMoveMainDown = onMoveMainDown,
                onRemoveMainStatement = onRemoveMainStatement
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (uiState.showHintDialog) {
        AlertDialog(
            onDismissRequest = onDismissHint,
            title = {
                Text(
                    text = "Level ${config.levelNumber} Hint",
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

    if (uiState.showLevelPickerDialog) {
        FunctionLevelPickerDialog(
            currentLevelNumber = config.levelNumber,
            completedLevels = uiState.completedLevels,
            isLevelUnlocked = uiState::isLevelUnlocked,
            onSelectLevel = onSelectLevel,
            onDismiss = onDismissLevelPicker
        )
    }

    if (uiState.showNextLevelDialog) {
        val isAllDone = config.levelNumber >= config.totalLevels
        AlertDialog(
            onDismissRequest = onDismissNextLevel,
            title = {
                Text(
                    text = if (isAllDone) "Functions Mastered!" else "Level ${config.levelNumber + 1} Ready!",
                    fontWeight = FontWeight.Bold,
                    color = ConditionalsColors.NavyText
                )
            },
            text = {
                Text(
                    text = if (isAllDone) {
                        "Congratulations! You completed all 5 Functions levels in CodeMaster. You can replay any level from the level picker anytime."
                    } else {
                        "Awesome work completing Level ${config.levelNumber} (${config.title})!"
                    },
                    color = ConditionalsColors.NavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissNextLevel()
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ConditionalsColors.PrimaryBlue)
                ) {
                    Text("Back to Stages")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissNextLevel) {
                    Text("Stay Here", color = ConditionalsColors.PrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun FunctionsTopBar(
    levelNumber: Int,
    totalLevels: Int,
    difficulty: String,
    completedLevels: Set<Int>,
    onBackClick: () -> Unit,
    onLevelPillClick: () -> Unit
) {
    Column(
        modifier = Modifier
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
                        text = "Functions",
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
                        .clickable(onClick = onLevelPillClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(start = 9.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = "Level $levelNumber/$totalLevels",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ConditionalsColors.PrimaryBlue,
                                fontSize = 11.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Levels",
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
            for (segment in 1..totalLevels) {
                val segColor = when {
                    segment in completedLevels -> ConditionalsColors.Green
                    segment == levelNumber -> ConditionalsColors.PrimaryBlue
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

@Composable
private fun FunctionsStickyBottomBar(
    isRunning: Boolean,
    isLastLevel: Boolean,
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
                                onClick = onDismissFeedback,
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
                            text = if (isLastLevel) "Finish" else "Next Level",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isLastLevel) "Finish" else "Next Level",
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FunctionLevelPickerDialog(
    currentLevelNumber: Int,
    completedLevels: Set<Int>,
    isLevelUnlocked: (Int) -> Boolean,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val levels = FunctionsLevelData.allLevelOverviews()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Functions Levels",
                fontWeight = FontWeight.ExtraBold,
                color = ConditionalsColors.NavyText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                levels.forEach { level ->
                    val unlocked = isLevelUnlocked(level.levelNumber) && level.isImplemented
                    val completed = level.levelNumber in completedLevels
                    val isCurrent = level.levelNumber == currentLevelNumber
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
                            .clickable(enabled = unlocked) { onSelectLevel(level.levelNumber) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Level ${level.levelNumber}: ${level.title}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (unlocked) ConditionalsColors.NavyText
                                    else ConditionalsColors.MutedText
                                )
                                Text(
                                    text = level.difficulty,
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FunctionsGameScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        FunctionsGameScreen(
            uiState = FunctionsGameUiState(
                levelConfig = FunctionsLevelData.level3Config(),
                definedFunctions = listOf(
                    DefinedFunction(
                        name = "moveSteps",
                        parameterName = "steps",
                        body = listOf(
                            FunctionStatement.Action(1, ActionType.MOVE_FORWARD, usesParameter = true)
                        )
                    )
                ),
                mainProgram = listOf(
                    FunctionStatement.CallFunction(3, "moveSteps", argument = 2),
                    FunctionStatement.Action(4, ActionType.TURN_RIGHT),
                    FunctionStatement.CallFunction(5, "moveSteps", argument = 3)
                )
            )
        )
    }
}
