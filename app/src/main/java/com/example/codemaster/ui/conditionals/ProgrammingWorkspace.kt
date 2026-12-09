package com.example.codemaster.ui.conditionals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compact Code Toolbox presenting Conditional Containers, Logical Operators,
 * Conditions, and Actions with distinct visual styling.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodeToolboxSection(
    blocks: List<ToolboxBlockItem>,
    enabled: Boolean,
    helperMessage: String?,
    onBlockClick: (ToolboxBlockItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val controlAndLogicBlocks = blocks.filter {
        it.category == BlockCategory.CONDITIONAL_CONTAINER ||
            it.category == BlockCategory.ELSE_BRANCH ||
            it.category == BlockCategory.LOGICAL_OPERATOR ||
            it.category == BlockCategory.LOGICAL_NOT
    }
    val sensorBlocks = blocks.filter { it.category == BlockCategory.CONDITION_CHECK }
    val actionBlocks = blocks.filter { it.category == BlockCategory.ACTION }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ConditionalsColors.LightBlueBg.copy(alpha = 0.78f),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ConditionalsColors.LightBlueBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Code Toolbox",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = ConditionalsColors.NavyText
                    )
                )
                Text(
                    text = "Tap blocks to build",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = ConditionalsColors.MutedText,
                        fontSize = 11.sp
                    )
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                controlAndLogicBlocks.forEach { block ->
                    ToolboxBlockChip(
                        block = block,
                        enabled = enabled,
                        onClick = { onBlockClick(block) }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                sensorBlocks.forEach { block ->
                    ToolboxBlockChip(
                        block = block,
                        enabled = enabled,
                        onClick = { onBlockClick(block) }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                actionBlocks.forEach { block ->
                    ToolboxBlockChip(
                        block = block,
                        enabled = enabled,
                        onClick = { onBlockClick(block) }
                    )
                }
            }

            if (!helperMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = ConditionalsColors.YellowBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ConditionalsColors.Yellow, RoundedCornerShape(9.dp))
                ) {
                    Text(
                        text = helperMessage,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ConditionalsColors.NavyText,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact Programming Workspace showing arranged blocks and recursive nested IF/ELSE bodies.
 */
@Composable
fun ProgrammingWorkspaceSection(
    program: List<WorkspaceStatement>,
    insertTarget: WorkspaceInsertTarget,
    activeBlockId: Int?,
    isEditingEnabled: Boolean,
    onSelectTarget: (WorkspaceInsertTarget) -> Unit,
    onClearIfCondition: (Int) -> Unit,
    onRemoveElseBranch: (Int) -> Unit,
    onMoveBlockUp: (Int) -> Unit,
    onMoveBlockDown: (Int) -> Unit,
    onRemoveStatement: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isMainTarget = insertTarget is WorkspaceInsertTarget.MainProgram

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, ConditionalsColors.LightBlueBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Your Program",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = ConditionalsColors.NavyText
                    )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ConditionalsColors.LightBlueBg,
                    modifier = Modifier.border(
                        1.dp,
                        ConditionalsColors.LightBlueBorder,
                        RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = "${program.size} ${if (program.size == 1) "block" else "blocks"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ConditionalsColors.PrimaryBlue,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (program.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(11.dp))
                        .background(ConditionalsColors.LightBlueBg.copy(alpha = 0.65f))
                        .padding(vertical = 14.dp, horizontal = 12.dp)
                ) {
                    Text(
                        text = "Workspace is empty",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = ConditionalsColors.NavyText
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap IF above to begin, then add a condition and actions.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ConditionalsColors.MutedText,
                            fontSize = 11.5.sp
                        )
                    )
                }
            } else {
                program.forEachIndexed { index, statement ->
                    val canMoveUp = index > 0
                    val canMoveDown = index < program.lastIndex
                    when (statement) {
                        is WorkspaceStatement.ActionStatement -> {
                            WorkspaceActionBlockRow(
                                statement = statement,
                                isActive = activeBlockId == statement.id,
                                canMoveUp = canMoveUp,
                                canMoveDown = canMoveDown,
                                isEditingEnabled = isEditingEnabled,
                                onMoveUp = { onMoveBlockUp(statement.id) },
                                onMoveDown = { onMoveBlockDown(statement.id) },
                                onRemove = { onRemoveStatement(statement.id) }
                            )
                        }

                        is WorkspaceStatement.IfStatement -> {
                            WorkspaceIfBlockCard(
                                statement = statement,
                                insertTarget = insertTarget,
                                activeBlockId = activeBlockId,
                                canMoveUp = canMoveUp,
                                canMoveDown = canMoveDown,
                                isEditingEnabled = isEditingEnabled,
                                onSelectTarget = onSelectTarget,
                                onClearCondition = onClearIfCondition,
                                onRemoveElse = onRemoveElseBranch,
                                onMoveUp = onMoveBlockUp,
                                onMoveDown = onMoveBlockDown,
                                onRemoveStatement = onRemoveStatement
                            )
                        }
                    }
                }

                if (isEditingEnabled) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isMainTarget) Color(0xFFE6F0FF) else ConditionalsColors.LightBlueBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (isMainTarget) 1.5.dp else 1.dp,
                                color = if (isMainTarget) ConditionalsColors.PrimaryBlue
                                else ConditionalsColors.LightBlueBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectTarget(WorkspaceInsertTarget.MainProgram) }
                    ) {
                        Text(
                            text = if (isMainTarget) {
                                "Adding next block to Main Program"
                            } else {
                                "+ Tap to add next block to Main Program"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMainTarget) ConditionalsColors.PrimaryBlue
                            else ConditionalsColors.MutedText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
