package com.example.codemaster.ui.functions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Output
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PlayForWork
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codemaster.ui.conditionals.ActionType
import com.example.codemaster.ui.conditionals.ConditionalsColors
import com.example.codemaster.ui.conditionals.WorkspaceActionBlockRow
import com.example.codemaster.ui.conditionals.WorkspaceStatement

/**
 * Compact Function Toolbox supporting Functions, Parameters, Return Values,
 * Nested Calls, Return-Check Conditionals, and Movement Actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FunctionToolboxSection(
    blocks: List<FunctionToolboxItem>,
    enabled: Boolean,
    helperMessage: String?,
    onBlockClick: (FunctionToolboxItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val functionAndLogicBlocks = blocks.filter {
        it.category != FunctionBlockCategory.ACTION &&
            it.category != FunctionBlockCategory.INPUT_VALUE
    }
    val inputBlocks = blocks.filter { it.category == FunctionBlockCategory.INPUT_VALUE }
    val actionBlocks = blocks.filter { it.category == FunctionBlockCategory.ACTION }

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
                    text = "Function Toolbox",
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
                functionAndLogicBlocks.forEach { item ->
                    FunctionToolboxChip(
                        item = item,
                        enabled = enabled,
                        onClick = { onBlockClick(item) }
                    )
                }
            }

            if (inputBlocks.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    inputBlocks.forEach { item ->
                        FunctionToolboxChip(
                            item = item,
                            enabled = enabled,
                            onClick = { onBlockClick(item) }
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                actionBlocks.forEach { item ->
                    FunctionToolboxChip(
                        item = item,
                        enabled = enabled,
                        onClick = { onBlockClick(item) }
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

@Composable
private fun FunctionToolboxChip(
    item: FunctionToolboxItem,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val visual = when (item.category) {
        FunctionBlockCategory.DEFINE_FUNCTION -> ChipSpec(
            bgColor = ConditionalsColors.LavenderBg,
            borderColor = ConditionalsColors.ElsePurple,
            accentColor = ConditionalsColors.ElsePurple,
            icon = Icons.Rounded.Functions
        )

        FunctionBlockCategory.CALL_FUNCTION -> ChipSpec(
            bgColor = ConditionalsColors.OperatorBg,
            borderColor = ConditionalsColors.OperatorTeal,
            accentColor = ConditionalsColors.OperatorTeal,
            icon = Icons.Rounded.PlayForWork
        )

        FunctionBlockCategory.NESTED_CALL -> ChipSpec(
            bgColor = ConditionalsColors.OperatorBg,
            borderColor = ConditionalsColors.OperatorTeal,
            accentColor = ConditionalsColors.OperatorTeal,
            icon = Icons.AutoMirrored.Rounded.CallSplit
        )

        FunctionBlockCategory.PARAMETER -> ChipSpec(
            bgColor = ConditionalsColors.YellowBg,
            borderColor = ConditionalsColors.Yellow,
            accentColor = Color(0xFFB37E12),
            icon = Icons.Rounded.Tune
        )

        FunctionBlockCategory.INPUT_VALUE -> ChipSpec(
            bgColor = ConditionalsColors.YellowBg,
            borderColor = ConditionalsColors.Yellow,
            accentColor = Color(0xFFB37E12),
            icon = Icons.Rounded.Pin
        )

        FunctionBlockCategory.RETURN_STATEMENT -> ChipSpec(
            bgColor = ConditionalsColors.YellowBg,
            borderColor = ConditionalsColors.Yellow,
            accentColor = Color(0xFFB37E12),
            icon = Icons.Rounded.Output
        )

        FunctionBlockCategory.IF_RETURN_CHECK -> ChipSpec(
            bgColor = ConditionalsColors.LavenderBg,
            borderColor = Color(0xFF8B78E6),
            accentColor = Color(0xFF6B53D6),
            icon = Icons.Rounded.Code
        )

        FunctionBlockCategory.ELSE_BRANCH -> ChipSpec(
            bgColor = ConditionalsColors.ElseBg,
            borderColor = ConditionalsColors.ElsePurple,
            accentColor = ConditionalsColors.ElsePurple,
            icon = Icons.AutoMirrored.Rounded.AltRoute
        )

        FunctionBlockCategory.ACTION -> ChipSpec(
            bgColor = Color(0xFFEAF3FF),
            borderColor = ConditionalsColors.PrimaryBlue,
            accentColor = ConditionalsColors.PrimaryBlue,
            icon = actionIcon(item.actionType ?: ActionType.MOVE_FORWARD)
        )
    }

    Surface(
        shape = RoundedCornerShape(11.dp),
        color = visual.bgColor,
        modifier = Modifier
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(11.dp))
            .clip(RoundedCornerShape(11.dp))
            .border(1.2.dp, visual.borderColor.copy(alpha = 0.78f), RoundedCornerShape(11.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                tint = visual.accentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ConditionalsColors.NavyText
                )
            )
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add ${item.label}",
                tint = visual.accentColor,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

/**
 * Compact Programming Workspace showing one or more Function Definitions and Main Program.
 */
@Composable
fun FunctionWorkspaceSection(
    definedFunctions: List<DefinedFunction>,
    mainProgram: List<FunctionStatement>,
    insertTarget: FunctionInsertTarget,
    activeBlockId: Int?,
    isEditingEnabled: Boolean,
    onSelectTarget: (FunctionInsertTarget) -> Unit,
    onRemoveFunction: (String) -> Unit,
    onRemoveFunctionStatement: (String, Int) -> Unit,
    onSetCallArgument: (Int, Int) -> Unit,
    onCycleCallTarget: (Int) -> Unit,
    onRemoveElseFromIf: (Int) -> Unit,
    onRemoveIfBranchAction: (Int, Int, Boolean) -> Unit,
    onMoveMainUp: (Int) -> Unit,
    onMoveMainDown: (Int) -> Unit,
    onRemoveMainStatement: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount = definedFunctions.sumOf { it.body.size } + mainProgram.size
    val canCycleFnNames = definedFunctions.size >= 2

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .border(1.2.dp, ConditionalsColors.LightBlueBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    text = "Programming Workspace",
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
                        text = "$totalCount ${if (totalCount == 1) "step" else "steps"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = ConditionalsColors.PrimaryBlue,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // Defined Function cards
            definedFunctions.forEach { fn ->
                DefinedFunctionCard(
                    function = fn,
                    isTargetSelected = insertTarget == FunctionInsertTarget.InsideFunction(fn.name),
                    activeBlockId = activeBlockId,
                    isEditingEnabled = isEditingEnabled,
                    onSelectFunctionTarget = { onSelectTarget(FunctionInsertTarget.InsideFunction(fn.name)) },
                    onRemoveFunction = { onRemoveFunction(fn.name) },
                    onRemoveStatement = { stmtId -> onRemoveFunctionStatement(fn.name, stmtId) }
                )
            }

            // Main Program area
            val isMainTarget = insertTarget == FunctionInsertTarget.MainProgram
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ConditionalsColors.LightBlueBg.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isMainTarget && definedFunctions.isNotEmpty()) 1.6.dp else 1.dp,
                        color = if (isMainTarget && definedFunctions.isNotEmpty()) ConditionalsColors.PrimaryBlue
                        else ConditionalsColors.LightBlueBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Text(
                        text = "MAIN PROGRAM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp,
                            color = ConditionalsColors.PrimaryBlue,
                            fontSize = 10.5.sp
                        )
                    )

                    if (mainProgram.isEmpty()) {
                        Text(
                            text = if (definedFunctions.isEmpty()) {
                                "Tap Define Function above to create a function, then build your Main Program."
                            } else {
                                "Tap here or Call Function above to run ${definedFunctions.first().name}()."
                            },
                            fontSize = 11.5.sp,
                            color = ConditionalsColors.MutedText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = isEditingEnabled) {
                                    onSelectTarget(FunctionInsertTarget.MainProgram)
                                }
                                .padding(vertical = 6.dp)
                        )
                    } else {
                        mainProgram.forEachIndexed { index, stmt ->
                            val canMoveUp = index > 0
                            val canMoveDown = index < mainProgram.lastIndex
                            when (stmt) {
                                is FunctionStatement.CallFunction -> {
                                    CallFunctionRow(
                                        statement = stmt,
                                        isActive = activeBlockId == stmt.id,
                                        canMoveUp = canMoveUp,
                                        canMoveDown = canMoveDown,
                                        canCycleFunctionName = canCycleFnNames,
                                        isEditingEnabled = isEditingEnabled,
                                        onCycleFunctionName = { onCycleCallTarget(stmt.id) },
                                        onSelectArg = { value -> onSetCallArgument(stmt.id, value) },
                                        onMoveUp = { onMoveMainUp(stmt.id) },
                                        onMoveDown = { onMoveMainDown(stmt.id) },
                                        onRemove = { onRemoveMainStatement(stmt.id) }
                                    )
                                }

                                is FunctionStatement.IfReturnedTrue -> {
                                    IfReturnedCard(
                                        statement = stmt,
                                        insertTarget = insertTarget,
                                        activeBlockId = activeBlockId,
                                        canMoveUp = canMoveUp,
                                        canMoveDown = canMoveDown,
                                        isEditingEnabled = isEditingEnabled,
                                        onSelectTarget = onSelectTarget,
                                        onRemoveElse = { onRemoveElseFromIf(stmt.id) },
                                        onRemoveBranchAction = { actionId, fromElse ->
                                            onRemoveIfBranchAction(stmt.id, actionId, fromElse)
                                        },
                                        onMoveUp = { onMoveMainUp(stmt.id) },
                                        onMoveDown = { onMoveMainDown(stmt.id) },
                                        onRemove = { onRemoveMainStatement(stmt.id) }
                                    )
                                }

                                is FunctionStatement.Action -> {
                                    WorkspaceActionBlockRow(
                                        statement = WorkspaceStatement.ActionStatement(
                                            id = stmt.id,
                                            action = stmt.action
                                        ),
                                        isActive = activeBlockId == stmt.id,
                                        canMoveUp = canMoveUp,
                                        canMoveDown = canMoveDown,
                                        isEditingEnabled = isEditingEnabled,
                                        onMoveUp = { onMoveMainUp(stmt.id) },
                                        onMoveDown = { onMoveMainDown(stmt.id) },
                                        onRemove = { onRemoveMainStatement(stmt.id) }
                                    )
                                }

                                is FunctionStatement.ReturnPathAhead -> Unit
                            }
                        }
                    }

                    if (isEditingEnabled) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isMainTarget) Color(0xFFE6F0FF) else Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    if (isMainTarget) ConditionalsColors.PrimaryBlue
                                    else ConditionalsColors.LightBlueBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectTarget(FunctionInsertTarget.MainProgram) }
                        ) {
                            Text(
                                text = if (isMainTarget) {
                                    "Adding next block to Main Program"
                                } else {
                                    "+ Tap to add to Main Program"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isMainTarget) ConditionalsColors.PrimaryBlue
                                else ConditionalsColors.MutedText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DefinedFunctionCard(
    function: DefinedFunction,
    isTargetSelected: Boolean,
    activeBlockId: Int?,
    isEditingEnabled: Boolean,
    onSelectFunctionTarget: () -> Unit,
    onRemoveFunction: () -> Unit,
    onRemoveStatement: (Int) -> Unit
) {
    val signature = if (function.parameterName != null) {
        "${function.name}(${function.parameterName})"
    } else {
        "${function.name}()"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ConditionalsColors.LavenderBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isTargetSelected) 1.8.dp else 1.2.dp,
                color = if (isTargetSelected) ConditionalsColors.PrimaryBlue
                else ConditionalsColors.ElsePurple.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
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
                        shape = RoundedCornerShape(7.dp),
                        color = ConditionalsColors.ElsePurple
                    ) {
                        Text(
                            text = "DEFINE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = signature,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ConditionalsColors.NavyText
                    )
                }
                if (isEditingEnabled) {
                    SmallFnIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Remove function",
                        tint = ConditionalsColors.Coral,
                        onClick = onRemoveFunction
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (isTargetSelected) ConditionalsColors.PrimaryBlue
                            else ConditionalsColors.ElsePurple
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    function.body.forEach { stmt ->
                        when (stmt) {
                            is FunctionStatement.Action -> {
                                val label = if (stmt.usesParameter && function.parameterName != null) {
                                    "${stmt.action.label} (${function.parameterName})"
                                } else {
                                    stmt.action.label
                                }
                                NestedActionChip(
                                    label = label,
                                    icon = actionIcon(stmt.action),
                                    isActive = activeBlockId == stmt.id,
                                    isEditingEnabled = isEditingEnabled,
                                    onRemove = { onRemoveStatement(stmt.id) }
                                )
                            }

                            is FunctionStatement.ReturnPathAhead -> {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (activeBlockId == stmt.id) ConditionalsColors.GreenBg else ConditionalsColors.YellowBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            if (activeBlockId == stmt.id) ConditionalsColors.Green else ConditionalsColors.Yellow,
                                            RoundedCornerShape(9.dp)
                                        )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                    ) {
                                        Text(
                                            text = "RETURN Path Ahead Is Clear",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ConditionalsColors.NavyText
                                        )
                                        if (isEditingEnabled) {
                                            SmallFnIconButton(
                                                icon = Icons.Rounded.Close,
                                                contentDescription = "Remove return",
                                                tint = ConditionalsColors.Coral,
                                                onClick = { onRemoveStatement(stmt.id) }
                                            )
                                        }
                                    }
                                }
                            }

                            is FunctionStatement.CallFunction -> {
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (activeBlockId == stmt.id) ConditionalsColors.GreenBg else ConditionalsColors.OperatorBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            if (activeBlockId == stmt.id) ConditionalsColors.Green else ConditionalsColors.OperatorTeal,
                                            RoundedCornerShape(9.dp)
                                        )
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                    ) {
                                        Text(
                                            text = "Call ${stmt.functionName}() (nested)",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ConditionalsColors.NavyText
                                        )
                                        if (isEditingEnabled) {
                                            SmallFnIconButton(
                                                icon = Icons.Rounded.Close,
                                                contentDescription = "Remove nested call",
                                                tint = ConditionalsColors.Coral,
                                                onClick = { onRemoveStatement(stmt.id) }
                                            )
                                        }
                                    }
                                }
                            }

                            is FunctionStatement.IfReturnedTrue -> Unit
                        }
                    }

                    if (isEditingEnabled) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isTargetSelected) Color(0xFFE6F0FF) else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    if (isTargetSelected) ConditionalsColors.PrimaryBlue
                                    else ConditionalsColors.LavenderBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectFunctionTarget() }
                        ) {
                            Text(
                                text = if (isTargetSelected) {
                                    "Adding blocks inside ${function.name}()"
                                } else {
                                    "+ Tap to add blocks inside ${function.name}()"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isTargetSelected) ConditionalsColors.PrimaryBlue
                                else ConditionalsColors.MutedText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NestedActionChip(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    isEditingEnabled: Boolean,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (isActive) ConditionalsColors.GreenBg else Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 1.8.dp else 1.dp,
                color = if (isActive) ConditionalsColors.Green else ConditionalsColors.PrimaryBlue.copy(alpha = 0.55f),
                shape = RoundedCornerShape(9.dp)
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isActive) ConditionalsColors.Green else ConditionalsColors.PrimaryBlue,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ConditionalsColors.NavyText
                )
            }
            if (isEditingEnabled) {
                SmallFnIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Remove $label",
                    tint = ConditionalsColors.Coral,
                    onClick = onRemove
                )
            }
        }
    }
}

@Composable
private fun IfReturnedCard(
    statement: FunctionStatement.IfReturnedTrue,
    insertTarget: FunctionInsertTarget,
    activeBlockId: Int?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isEditingEnabled: Boolean,
    onSelectTarget: (FunctionInsertTarget) -> Unit,
    onRemoveElse: () -> Unit,
    onRemoveBranchAction: (Int, Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    val isIfTarget = insertTarget == FunctionInsertTarget.InsideIfReturn(statement.id)
    val isElseTarget = insertTarget == FunctionInsertTarget.InsideElseReturn(statement.id)
    val isActive = activeBlockId == statement.id

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) ConditionalsColors.GreenBg else ConditionalsColors.LavenderBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive || isIfTarget || isElseTarget) 1.6.dp else 1.dp,
                color = when {
                    isActive -> ConditionalsColors.Green
                    isIfTarget || isElseTarget -> ConditionalsColors.PrimaryBlue
                    else -> Color(0xFF9C7CE8)
                },
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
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
                        shape = RoundedCornerShape(7.dp),
                        color = ConditionalsColors.ElsePurple
                    ) {
                        Text(
                            text = "IF",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ConditionalsColors.YellowBg,
                        modifier = Modifier.border(1.dp, ConditionalsColors.Yellow, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "Returned == TRUE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ConditionalsColors.NavyText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (isEditingEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (canMoveUp) {
                            SmallFnIconButton(Icons.Rounded.KeyboardArrowUp, "Move up", onClick = onMoveUp)
                        }
                        if (canMoveDown) {
                            SmallFnIconButton(Icons.Rounded.KeyboardArrowDown, "Move down", onClick = onMoveDown)
                        }
                        SmallFnIconButton(Icons.Rounded.Close, "Remove IF", ConditionalsColors.Coral, onRemove)
                    }
                }
            }

            // IF branch actions
            IndentedReturnBranch(
                actions = statement.ifBody,
                activeBlockId = activeBlockId,
                isTargetSelected = isIfTarget,
                isEditingEnabled = isEditingEnabled,
                accentColor = if (isIfTarget) ConditionalsColors.PrimaryBlue else Color(0xFF9C7CE8),
                prompt = if (isIfTarget) "Adding inside IF" else "+ Add inside IF",
                onSelect = { onSelectTarget(FunctionInsertTarget.InsideIfReturn(statement.id)) },
                onRemoveAction = { actionId -> onRemoveBranchAction(actionId, false) }
            )

            if (statement.hasElse) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(shape = RoundedCornerShape(7.dp), color = Color(0xFF5D46C7)) {
                        Text(
                            text = "ELSE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    if (isEditingEnabled) {
                        SmallFnIconButton(Icons.Rounded.Close, "Remove ELSE", ConditionalsColors.Coral, onRemoveElse)
                    }
                }
                IndentedReturnBranch(
                    actions = statement.elseBody,
                    activeBlockId = activeBlockId,
                    isTargetSelected = isElseTarget,
                    isEditingEnabled = isEditingEnabled,
                    accentColor = if (isElseTarget) ConditionalsColors.PrimaryBlue else Color(0xFF5D46C7),
                    prompt = if (isElseTarget) "Adding inside ELSE" else "+ Add inside ELSE",
                    onSelect = { onSelectTarget(FunctionInsertTarget.InsideElseReturn(statement.id)) },
                    onRemoveAction = { actionId -> onRemoveBranchAction(actionId, true) }
                )
            }
        }
    }
}

@Composable
private fun IndentedReturnBranch(
    actions: List<FunctionStatement.Action>,
    activeBlockId: Int?,
    isTargetSelected: Boolean,
    isEditingEnabled: Boolean,
    accentColor: Color,
    prompt: String,
    onSelect: () -> Unit,
    onRemoveAction: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(
            modifier = Modifier
                .width(3.5.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            actions.forEach { action ->
                NestedActionChip(
                    label = action.action.label,
                    icon = actionIcon(action.action),
                    isActive = activeBlockId == action.id,
                    isEditingEnabled = isEditingEnabled,
                    onRemove = { onRemoveAction(action.id) }
                )
            }
            if (isEditingEnabled) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isTargetSelected) Color(0xFFE6F0FF) else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(
                            1.dp,
                            if (isTargetSelected) ConditionalsColors.PrimaryBlue else ConditionalsColors.LavenderBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(onClick = onSelect)
                ) {
                    Text(
                        text = prompt,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isTargetSelected) ConditionalsColors.PrimaryBlue else ConditionalsColors.MutedText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CallFunctionRow(
    statement: FunctionStatement.CallFunction,
    isActive: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canCycleFunctionName: Boolean,
    isEditingEnabled: Boolean,
    onCycleFunctionName: () -> Unit,
    onSelectArg: (Int) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    val borderColor = if (isActive) ConditionalsColors.Green else ConditionalsColors.OperatorTeal.copy(alpha = 0.75f)
    val bgColor = if (isActive) ConditionalsColors.GreenBg else ConditionalsColors.OperatorBg

    Surface(
        shape = RoundedCornerShape(11.dp),
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isActive) 1.8.dp else 1.dp, borderColor, RoundedCornerShape(11.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayForWork,
                    contentDescription = null,
                    tint = if (isActive) ConditionalsColors.Green else ConditionalsColors.OperatorTeal,
                    modifier = Modifier.size(16.dp)
                )
                val argText = statement.argument?.toString() ?: ""
                Text(
                    text = "Call ${statement.functionName}($argText)",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ConditionalsColors.NavyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (canCycleFunctionName && isEditingEnabled) {
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onCycleFunctionName)
                            .padding(horizontal = 3.dp, vertical = 1.dp)
                    } else {
                        Modifier
                    }
                )

                if (statement.argument != null && isEditingEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf(1, 2, 3).forEach { num ->
                            val selected = statement.argument == num
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (selected) ConditionalsColors.PrimaryBlue else Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(
                                        1.dp,
                                        if (selected) ConditionalsColors.PrimaryBlue else ConditionalsColors.LightBlueBorder,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onSelectArg(num) }
                            ) {
                                Text(
                                    text = "$num",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else ConditionalsColors.NavyText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isEditingEnabled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canMoveUp) {
                        SmallFnIconButton(Icons.Rounded.KeyboardArrowUp, "Move up", onClick = onMoveUp)
                    }
                    if (canMoveDown) {
                        SmallFnIconButton(Icons.Rounded.KeyboardArrowDown, "Move down", onClick = onMoveDown)
                    }
                    SmallFnIconButton(Icons.Rounded.Close, "Remove call", ConditionalsColors.Coral, onRemove)
                }
            }
        }
    }
}

@Composable
private fun SmallFnIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = ConditionalsColors.NavyText.copy(alpha = 0.7f),
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(24.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
    }
}

private fun actionIcon(action: ActionType): ImageVector = when (action) {
    ActionType.MOVE_FORWARD -> Icons.Rounded.ArrowUpward
    ActionType.TURN_LEFT -> Icons.AutoMirrored.Rounded.RotateLeft
    ActionType.TURN_RIGHT -> Icons.AutoMirrored.Rounded.RotateRight
}

private data class ChipSpec(
    val bgColor: Color,
    val borderColor: Color,
    val accentColor: Color,
    val icon: ImageVector
)
