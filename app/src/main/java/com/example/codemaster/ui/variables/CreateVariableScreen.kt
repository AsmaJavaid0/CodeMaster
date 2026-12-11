package com.example.codemaster.ui.variables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.codemaster.ui.theme.CodeMasterTheme

private const val COMPULSORY_MISSIONS_COUNT = 3
private const val MAX_VARIABLES_COUNT = 5

/**
 * Stage 4 of Level 1 (Variables): "Variable Creator" featuring guided sequential
 * missions, floating robot scroll explanation, and persistent My Variables cards.
 */
@Composable
fun CreateVariableScreen(
    onHomeClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val missions = remember { defaultVariableMissions() }
    val createdVariables = remember { mutableStateListOf<CreatedVariable>() }
    var currentMissionIndex by remember { mutableIntStateOf(0) }
    var nextId by remember { mutableIntStateOf(1) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showLevelCompleteDialog by remember { mutableStateOf(false) }
    var isScrollOpen by remember { mutableStateOf(false) }

    val compulsoryCompleted = createdVariables.count { it.missionNumber <= COMPULSORY_MISSIONS_COUNT }
    val areCompulsoryMissionsDone = compulsoryCompleted >= COMPULSORY_MISSIONS_COUNT
    val areAllMissionsDone = createdVariables.size >= MAX_VARIABLES_COUNT
    val currentMission = missions.getOrNull(currentMissionIndex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Scaffold(
            containerColor = Color.White,
            topBar = {
                VariablesTopBar(
                    onHomeClick = onHomeClick,
                    currentStage = 4,
                    totalStages = 4
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .then(if (isScrollOpen) Modifier.blur(10.dp) else Modifier)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                InteractiveRobotHeader(
                    missionTitle = "Variable Creator",
                    missionSubtitle = "Complete the missions by creating variables for your game!",
                    isScrollOpen = isScrollOpen,
                    onToggleScroll = { isScrollOpen = !isScrollOpen }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Mission & Variable Progress Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProgressStatPill(
                        text = "Missions Completed: $compulsoryCompleted/$COMPULSORY_MISSIONS_COUNT",
                        isCompleted = areCompulsoryMissionsDone,
                        modifier = Modifier.weight(1f)
                    )
                    ProgressStatPill(
                        text = "Variables Created: ${createdVariables.size}/$MAX_VARIABLES_COUNT",
                        isCompleted = areAllMissionsDone,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Single Active Mission Card (or All-5-Complete Banner)
                if (!areAllMissionsDone && currentMission != null) {
                    AnimatedContent(
                        targetState = currentMission,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "activeMission"
                    ) { mission ->
                        MissionChallengeCard(
                            mission = mission,
                            completedMissionNumbers = createdVariables.map { it.missionNumber }.toSet(),
                            onCreateClick = { showCreateDialog = true }
                        )
                    }
                } else {
                    AllMissionsDoneCard(maxVariables = MAX_VARIABLES_COUNT)
                }

                // Stage Completion Banner & Complete Stage Button (enabled after Missions 1–3)
                AnimatedVisibility(
                    visible = areCompulsoryMissionsDone,
                    enter = fadeIn() + scaleIn(initialScale = 0.95f),
                    exit = fadeOut()
                ) {
                    StageCompletionSection(
                        onCompleteStageClick = { showLevelCompleteDialog = true },
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Persistent My Variables Section
                Text(
                    text = "My Variables",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = VariablesNavyText
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (createdVariables.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = VariablesLightBlueBg.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE0ECFC), RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                tint = VariablesPrimaryBlue.copy(alpha = 0.7f),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Your variables will appear here as you complete missions!",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = VariablesNavyText.copy(alpha = 0.72f),
                                    fontSize = 13.5.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        createdVariables.forEach { variable ->
                            CreatedVariableCard(variable = variable)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Centered mini scroll dialog over blurred background
        ScrollExplanationOverlay(
            visible = isScrollOpen,
            onDismiss = { isScrollOpen = false }
        ) {
            Text(
                text = "Time to create your own variables!",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = VariablesNavyText
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFDCE9FB), RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = "A variable needs three things: a data type, a name, and a value. Choose the right type to store your information!",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = VariablesNavyText,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }

    if (showCreateDialog && currentMission != null && !areAllMissionsDone) {
        CreateVariableDialog(
            mission = currentMission,
            existingNames = createdVariables.map { it.name },
            onDismiss = { showCreateDialog = false },
            onCreateVariable = { type, name, normalizedValue ->
                createdVariables.add(
                    CreatedVariable(
                        id = nextId++,
                        missionNumber = currentMission.number,
                        type = type,
                        name = name,
                        value = normalizedValue
                    )
                )
                if (currentMissionIndex < missions.lastIndex) {
                    currentMissionIndex += 1
                }
                showCreateDialog = false
            }
        )
    }

    if (showLevelCompleteDialog) {
        AlertDialog(
            onDismissRequest = { showLevelCompleteDialog = false },
            title = {
                Text(
                    text = "Variables Level Complete!",
                    fontWeight = FontWeight.ExtraBold,
                    color = VariablesNavyText
                )
            },
            text = {
                Text(
                    text = "You completed all 4 stages of Variables! Head back to Stage Selection to continue your journey.",
                    color = VariablesNavyText.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLevelCompleteDialog = false
                        onHomeClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VariablesGreen)
                ) {
                    Text("Back to Stages", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLevelCompleteDialog = false }) {
                    Text("Keep Exploring", color = VariablesPrimaryBlue)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun ProgressStatPill(
    text: String,
    isCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isCompleted) Color(0xFFEAF8EC) else VariablesLightBlueBg,
        modifier = modifier.border(
            1.dp,
            if (isCompleted) VariablesGreen else Color(0xFFD9E8FC),
            RoundedCornerShape(50)
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) VariablesGreen else VariablesPrimaryBlue,
                fontSize = 11.5.sp
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MissionChallengeCard(
    mission: VariableMission,
    completedMissionNumbers: Set<Int>,
    onCreateClick: () -> Unit
) {
    val cardAccent = if (mission.isCompulsory) VariablesPrimaryBlue else Color(0xFFE69F22)
    val cardBg = if (mission.isCompulsory) VariablesLightBlueBg else Color(0xFFFFF8E6)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, RoundedCornerShape(22.dp))
            .border(1.5.dp, cardAccent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top badges + 5-dot mission tracker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = cardAccent
                    ) {
                        Text(
                            text = "Mission ${mission.number} of 5",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White,
                        modifier = Modifier.border(1.dp, cardAccent.copy(alpha = 0.5f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (mission.isCompulsory) "Required" else "Bonus",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = cardAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (num in 1..MAX_VARIABLES_COUNT) {
                        val isDone = num in completedMissionNumbers
                        val isCurrent = num == mission.number
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isDone -> VariablesGreen
                                        isCurrent -> cardAccent
                                        else -> Color.White
                                    }
                                )
                                .border(
                                    1.dp,
                                    when {
                                        isDone -> VariablesGreen
                                        isCurrent -> cardAccent
                                        else -> Color(0xFFCBD8EB)
                                    },
                                    CircleShape
                                )
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            } else {
                                Text(
                                    text = num.toString(),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) Color.White else VariablesNavyText.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.5.dp, cardAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        imageVector = mission.icon,
                        contentDescription = null,
                        tint = cardAccent,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = VariablesNavyText
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = mission.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = VariablesNavyText.copy(alpha = 0.85f),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VariablesGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Create Variable",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun AllMissionsDoneCard(maxVariables: Int) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFEAF8EC),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, VariablesGreen, RoundedCornerShape(22.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = VariablesGreen,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "Awesome! You've created all $maxVariables variables!",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = VariablesNavyText
                )
            )
        }
    }
}

@Composable
private fun StageCompletionSection(
    onCompleteStageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFEAF8EC),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, VariablesGreen, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = VariablesGreen,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "Amazing Work! You've Created Your Own Variables!",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = VariablesNavyText
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "You now know how to choose a data type, give a variable a name, and assign it a value.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = VariablesNavyText.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCompleteStageClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VariablesPrimaryBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Complete Stage",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp
                )
            }
        }
    }
}

@Composable
private fun CreatedVariableCard(variable: CreatedVariable) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(18.dp))
            .border(1.5.dp, variable.type.accentColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = variable.type.containerColor,
                        modifier = Modifier.border(
                            1.dp,
                            variable.type.accentColor.copy(alpha = 0.6f),
                            RoundedCornerShape(8.dp)
                        )
                    ) {
                        Text(
                            text = variable.type.typeName,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = VariablesNavyText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = variable.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = VariablesNavyText
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = VariablesLightBlueBg
                ) {
                    Text(
                        text = "Mission #${variable.missionNumber}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = VariablesPrimaryBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = variable.type.containerColor.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = variable.declaration,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = VariablesNavyText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CreateVariableDialog(
    mission: VariableMission,
    existingNames: List<String>,
    onDismiss: () -> Unit,
    onCreateVariable: (VariableDataType, String, String) -> Unit
) {
    var selectedType by remember { mutableStateOf<VariableDataType?>(null) }
    var variableName by remember { mutableStateOf("") }
    var variableValue by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun attemptCreate() {
        val (normalizedValue, error) = validateMissionVariable(
            mission = mission,
            selectedType = selectedType,
            rawName = variableName,
            rawValue = variableValue,
            existingNames = existingNames
        )
        val chosenType = selectedType
        if (error != null || normalizedValue == null || chosenType == null) {
            errorMessage = error ?: "Oops! Please check your inputs and try again."
            return
        }
        onCreateVariable(chosenType, variableName, normalizedValue)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .imePadding()
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .border(1.5.dp, Color(0xFFD7E7FC), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Text(
                    text = "Mission ${mission.number}: ${mission.title}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = VariablesNavyText
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                // A. Data Type Selection (no pre-selected default)
                Text(
                    text = "1. Select Data Type",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = VariablesNavyText
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                val typeRows = VariableDataType.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    typeRows.forEach { rowTypes ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowTypes.forEach { type ->
                                val isSelected = selectedType == type
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) type.containerColor else Color(0xFFF8FAFD),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (isSelected) 2.2.dp else 1.dp,
                                            color = if (isSelected) type.accentColor else Color(0xFFDCE6F2),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            selectedType = type
                                            errorMessage = null
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                                        Text(
                                            text = type.typeName,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = VariablesNavyText
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = type.shortHint,
                                            fontSize = 11.sp,
                                            color = VariablesNavyText.copy(alpha = 0.72f),
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // B. Variable Name
                Text(
                    text = "2. Variable Name",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = VariablesNavyText
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = variableName,
                    onValueChange = {
                        variableName = it
                        errorMessage = null
                    },
                    placeholder = { Text("Enter a variable name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VariablesPrimaryBlue,
                        unfocusedBorderColor = Color(0xFFCBD8EB),
                        focusedTextColor = VariablesNavyText,
                        unfocusedTextColor = VariablesNavyText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // C. Variable Value
                Text(
                    text = "3. Variable Value",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = VariablesNavyText
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = variableValue,
                    onValueChange = {
                        variableValue = it
                        errorMessage = null
                    },
                    placeholder = {
                        Text(selectedType?.valuePlaceholder ?: "Enter a value")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { attemptCreate() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VariablesPrimaryBlue,
                        unfocusedBorderColor = Color(0xFFCBD8EB),
                        focusedTextColor = VariablesNavyText,
                        unfocusedTextColor = VariablesNavyText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                AnimatedVisibility(visible = errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFEFEF),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .border(1.dp, VariablesCoral, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = VariablesCoral,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = VariablesNavyText,
                                    fontSize = 12.5.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Cancel",
                            fontWeight = FontWeight.Bold,
                            color = VariablesNavyText
                        )
                    }

                    Button(
                        onClick = { attemptCreate() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VariablesGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(
                            text = "Create Variable",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreateVariableScreenPreview() {
    CodeMasterTheme(dynamicColor = false) {
        CreateVariableScreen()
    }
}
