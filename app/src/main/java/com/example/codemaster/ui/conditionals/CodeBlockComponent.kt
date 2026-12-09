package com.example.codemaster.ui.conditionals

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
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.JoinFull
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Visibility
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

/**
 * Compact clickable block chip shown in the Code Toolbox, styled distinctly by category.
 */
@Composable
fun ToolboxBlockChip(
    block: ToolboxBlockItem,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = when (block.category) {
        BlockCategory.CONDITIONAL_CONTAINER -> BlockVisualSpec(
            bgColor = ConditionalsColors.LavenderBg,
            borderColor = Color(0xFF8B78E6),
            accentColor = Color(0xFF6B53D6),
            icon = Icons.Rounded.Code
        )

        BlockCategory.ELSE_BRANCH -> BlockVisualSpec(
            bgColor = ConditionalsColors.ElseBg,
            borderColor = ConditionalsColors.ElsePurple,
            accentColor = ConditionalsColors.ElsePurple,
            icon = Icons.AutoMirrored.Rounded.AltRoute
        )

        BlockCategory.LOGICAL_OPERATOR -> BlockVisualSpec(
            bgColor = ConditionalsColors.OperatorBg,
            borderColor = ConditionalsColors.OperatorTeal,
            accentColor = ConditionalsColors.OperatorTeal,
            icon = Icons.Rounded.JoinFull
        )

        BlockCategory.LOGICAL_NOT -> BlockVisualSpec(
            bgColor = ConditionalsColors.CoralBg,
            borderColor = ConditionalsColors.Coral,
            accentColor = ConditionalsColors.Coral,
            icon = Icons.Rounded.DoNotDisturbOn
        )

        BlockCategory.CONDITION_CHECK -> BlockVisualSpec(
            bgColor = ConditionalsColors.YellowBg,
            borderColor = ConditionalsColors.Yellow,
            accentColor = Color(0xFFB37E12),
            icon = Icons.Rounded.Visibility
        )

        BlockCategory.ACTION -> BlockVisualSpec(
            bgColor = Color(0xFFEAF3FF),
            borderColor = ConditionalsColors.PrimaryBlue,
            accentColor = ConditionalsColors.PrimaryBlue,
            icon = actionIconFor(block.actionType ?: ActionType.MOVE_FORWARD)
        )
    }

    Surface(
        shape = RoundedCornerShape(11.dp),
        color = visual.bgColor,
        modifier = modifier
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
                text = block.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = ConditionalsColors.NavyText
                )
            )
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add ${block.label}",
                tint = visual.accentColor,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

/**
 * Compact action block rendered inside the Programming Workspace or inside an IF/ELSE branch.
 */
@Composable
fun WorkspaceActionBlockRow(
    statement: WorkspaceStatement.ActionStatement,
    isActive: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isEditingEnabled: Boolean,
    isNested: Boolean = false,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isActive) ConditionalsColors.Green else ConditionalsColors.PrimaryBlue.copy(alpha = 0.6f)
    val bgColor = when {
        isActive -> ConditionalsColors.GreenBg
        isNested -> Color.White
        else -> Color(0xFFEAF3FF)
    }

    Surface(
        shape = RoundedCornerShape(if (isNested) 9.dp else 11.dp),
        color = bgColor,
        modifier = modifier
            .fillMaxWidth()
            .border(if (isActive) 1.8.dp else 1.dp, borderColor, RoundedCornerShape(if (isNested) 9.dp else 11.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isNested) 8.dp else 10.dp,
                    end = 4.dp,
                    top = if (isNested) 4.dp else 5.dp,
                    bottom = if (isNested) 4.dp else 5.dp
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = actionIconFor(statement.action),
                    contentDescription = null,
                    tint = if (isActive) ConditionalsColors.Green else ConditionalsColors.PrimaryBlue,
                    modifier = Modifier.size(if (isNested) 14.dp else 16.dp)
                )
                Text(
                    text = statement.action.label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isNested) 12.sp else 12.5.sp,
                        color = ConditionalsColors.NavyText
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isEditingEnabled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isNested && canMoveUp) {
                        SmallBlockIconButton(
                            icon = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Move up",
                            onClick = onMoveUp
                        )
                    }
                    if (!isNested && canMoveDown) {
                        SmallBlockIconButton(
                            icon = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Move down",
                            onClick = onMoveDown
                        )
                    }
                    SmallBlockIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Remove block",
                        tint = ConditionalsColors.Coral,
                        onClick = onRemove
                    )
                }
            }
        }
    }
}

/**
 * Recursive indented IF (and optional ELSE) block rendered inside the Programming Workspace,
 * supporting nested IFs and combined logical conditions (AND, OR, NOT).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkspaceIfBlockCard(
    statement: WorkspaceStatement.IfStatement,
    insertTarget: WorkspaceInsertTarget,
    activeBlockId: Int?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isEditingEnabled: Boolean,
    depth: Int = 0,
    onSelectTarget: (WorkspaceInsertTarget) -> Unit,
    onClearCondition: (Int) -> Unit,
    onRemoveElse: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveStatement: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = activeBlockId == statement.id
    val isIfTarget = insertTarget is WorkspaceInsertTarget.InsideIf &&
        insertTarget.ifBlockId == statement.id
    val isElseTarget = insertTarget is WorkspaceInsertTarget.InsideElse &&
        insertTarget.ifBlockId == statement.id
    val isAnyTarget = isIfTarget || isElseTarget

    val borderColor = when {
        isActive -> ConditionalsColors.Green
        isAnyTarget -> ConditionalsColors.PrimaryBlue
        depth > 0 -> Color(0xFF7B61FF).copy(alpha = 0.7f)
        else -> Color(0xFF9C7CE8).copy(alpha = 0.7f)
    }
    val containerBg = when {
        isActive -> Color(0xFFEFFBF1)
        depth > 0 -> Color(0xFFECE5FD)
        else -> ConditionalsColors.LavenderBg
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerBg,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isActive || isAnyTarget) 1.8.dp else 1.2.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // IF header + condition expression + block controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = ConditionalsColors.ElsePurple
                    ) {
                        Text(
                            text = if (depth > 0) "NESTED IF" else "IF",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    ConditionExpressionChip(
                        conditionExpr = statement.conditionExpr,
                        pendingNot = statement.pendingNot,
                        isEditingEnabled = isEditingEnabled,
                        onSelectIfTarget = { onSelectTarget(WorkspaceInsertTarget.InsideIf(statement.id)) },
                        onClearCondition = { onClearCondition(statement.id) }
                    )
                }

                if (isEditingEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (depth == 0 && canMoveUp) {
                            SmallBlockIconButton(
                                icon = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Move IF up",
                                onClick = { onMoveUp(statement.id) }
                            )
                        }
                        if (depth == 0 && canMoveDown) {
                            SmallBlockIconButton(
                                icon = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Move IF down",
                                onClick = { onMoveDown(statement.id) }
                            )
                        }
                        SmallBlockIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Remove IF block",
                            tint = ConditionalsColors.Coral,
                            onClick = { onRemoveStatement(statement.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Indented IF body
            IndentedStatementBranch(
                statements = statement.body,
                insertTarget = insertTarget,
                activeBlockId = activeBlockId,
                accentBarColor = if (isIfTarget) ConditionalsColors.PrimaryBlue else Color(0xFF9C7CE8),
                isTargetSelected = isIfTarget,
                isEditingEnabled = isEditingEnabled,
                depth = depth,
                addPromptSelected = "Adding inside IF",
                addPromptIdle = "+ Add inside IF",
                onSelectBranch = { onSelectTarget(WorkspaceInsertTarget.InsideIf(statement.id)) },
                onSelectTarget = onSelectTarget,
                onClearCondition = onClearCondition,
                onRemoveElse = onRemoveElse,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
                onRemoveStatement = onRemoveStatement
            )

            // Optional ELSE branch
            if (statement.hasElse) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color(0xFF5D46C7)
                    ) {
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
                        SmallBlockIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Remove ELSE branch",
                            tint = ConditionalsColors.Coral,
                            onClick = { onRemoveElse(statement.id) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                IndentedStatementBranch(
                    statements = statement.elseBody,
                    insertTarget = insertTarget,
                    activeBlockId = activeBlockId,
                    accentBarColor = if (isElseTarget) ConditionalsColors.PrimaryBlue else Color(0xFF5D46C7),
                    isTargetSelected = isElseTarget,
                    isEditingEnabled = isEditingEnabled,
                    depth = depth,
                    addPromptSelected = "Adding inside ELSE",
                    addPromptIdle = "+ Add inside ELSE",
                    onSelectBranch = { onSelectTarget(WorkspaceInsertTarget.InsideElse(statement.id)) },
                    onSelectTarget = onSelectTarget,
                    onClearCondition = onClearCondition,
                    onRemoveElse = onRemoveElse,
                    onMoveUp = onMoveUp,
                    onMoveDown = onMoveDown,
                    onRemoveStatement = onRemoveStatement
                )
            }
        }
    }
}

@Composable
private fun ConditionExpressionChip(
    conditionExpr: ConditionExpr?,
    pendingNot: Boolean,
    isEditingEnabled: Boolean,
    onSelectIfTarget: () -> Unit,
    onClearCondition: () -> Unit
) {
    if (conditionExpr == null) {
        val label = if (pendingNot) "NOT + Tap condition" else "Tap a condition"
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (pendingNot) ConditionalsColors.CoralBg else Color.White,
            modifier = Modifier
                .border(
                    1.dp,
                    if (pendingNot) ConditionalsColors.Coral else ConditionalsColors.Yellow.copy(alpha = 0.8f),
                    RoundedCornerShape(8.dp)
                )
                .clickable(enabled = isEditingEnabled, onClick = onSelectIfTarget)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (pendingNot) ConditionalsColors.Coral else ConditionalsColors.MutedText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    } else {
        val display = if (conditionExpr is ConditionExpr.Combined && conditionExpr.right == null && pendingNot) {
            val leftText = if (conditionExpr.left.isNegated) {
                "NOT ${conditionExpr.left.condition.shortLabel}"
            } else {
                conditionExpr.left.condition.shortLabel
            }
            "$leftText ${conditionExpr.operator.label} NOT ..."
        } else {
            conditionExpr.displayText()
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = ConditionalsColors.YellowBg,
            modifier = Modifier
                .border(1.dp, ConditionalsColors.Yellow, RoundedCornerShape(8.dp))
                .clickable(enabled = isEditingEnabled, onClick = onClearCondition)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = display,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ConditionalsColors.NavyText
                )
                if (isEditingEnabled) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear condition",
                        tint = ConditionalsColors.NavyText.copy(alpha = 0.6f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IndentedStatementBranch(
    statements: List<WorkspaceStatement>,
    insertTarget: WorkspaceInsertTarget,
    activeBlockId: Int?,
    accentBarColor: Color,
    isTargetSelected: Boolean,
    isEditingEnabled: Boolean,
    depth: Int,
    addPromptSelected: String,
    addPromptIdle: String,
    onSelectBranch: () -> Unit,
    onSelectTarget: (WorkspaceInsertTarget) -> Unit,
    onClearCondition: (Int) -> Unit,
    onRemoveElse: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveStatement: (Int) -> Unit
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
                .background(accentBarColor)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.weight(1f)
        ) {
            statements.forEach { child ->
                when (child) {
                    is WorkspaceStatement.ActionStatement -> {
                        WorkspaceActionBlockRow(
                            statement = child,
                            isActive = activeBlockId == child.id,
                            canMoveUp = false,
                            canMoveDown = false,
                            isEditingEnabled = isEditingEnabled,
                            isNested = true,
                            onRemove = { onRemoveStatement(child.id) }
                        )
                    }

                    is WorkspaceStatement.IfStatement -> {
                        WorkspaceIfBlockCard(
                            statement = child,
                            insertTarget = insertTarget,
                            activeBlockId = activeBlockId,
                            canMoveUp = false,
                            canMoveDown = false,
                            isEditingEnabled = isEditingEnabled,
                            depth = depth + 1,
                            onSelectTarget = onSelectTarget,
                            onClearCondition = onClearCondition,
                            onRemoveElse = onRemoveElse,
                            onMoveUp = onMoveUp,
                            onMoveDown = onMoveDown,
                            onRemoveStatement = onRemoveStatement
                        )
                    }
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
                        .clickable { onSelectBranch() }
                ) {
                    Text(
                        text = if (isTargetSelected) addPromptSelected else addPromptIdle,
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

@Composable
private fun SmallBlockIconButton(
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

private fun actionIconFor(action: ActionType): ImageVector = when (action) {
    ActionType.MOVE_FORWARD -> Icons.Rounded.ArrowUpward
    ActionType.TURN_LEFT -> Icons.AutoMirrored.Rounded.RotateLeft
    ActionType.TURN_RIGHT -> Icons.AutoMirrored.Rounded.RotateRight
}

private data class BlockVisualSpec(
    val bgColor: Color,
    val borderColor: Color,
    val accentColor: Color,
    val icon: ImageVector
)
