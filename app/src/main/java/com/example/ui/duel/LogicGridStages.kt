package com.example.ui.duel

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.KenKenCage
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOrange
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksSurfaceHigh
import com.example.ui.theme.MatiksTextMuted
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow
import kotlin.math.abs

@Composable
fun MindSnapStage(
    state: DuelUiState,
    onTileTap: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val puzzle = state.mindSnapPuzzle ?: return

    var revealTarget by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(puzzle, state.mindSnapRevealing) {
        revealTarget = if (state.mindSnapRevealing) 0f else 1f
    }
    val revealProgress by animateFloatAsState(
        targetValue = if (state.mindSnapRevealing) revealTarget else 0f,
        animationSpec = tween(durationMillis = if (state.mindSnapRevealing) 1550 else 150, easing = LinearEasing),
        label = "mindSnapRevealTimer"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (state.mindSnapRevealing) MatiksCyan.copy(alpha = 0.16f) else MatiksSurfaceElevated,
            border = BorderStroke(1.dp, if (state.mindSnapRevealing) MatiksCyan else MatiksBorder)
        ) {
            Text(
                text = if (state.mindSnapRevealing) {
                    "MEMORIZE ${puzzle.targets.size} TILES..."
                } else {
                    "TAP ${puzzle.targets.size - state.mindSnapSelected.size} REMAINING TILES"
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (state.mindSnapRevealing) MatiksCyan else MatiksTextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.mindSnapRevealing) {
            LinearProgressIndicator(
                progress = { revealProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 260.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = MatiksCyan,
                trackColor = MatiksSurfaceElevated
            )
        } else {
            Spacer(modifier = Modifier.height(5.dp))
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until puzzle.gridSize) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until puzzle.gridSize) {
                        val idx = r * puzzle.gridSize + c
                        val isTarget = idx in puzzle.targets
                        val isSelected = idx in state.mindSnapSelected
                        val isWrong = state.mindSnapWrongCell == idx

                        val tileColor by animateColorAsState(
                            targetValue = when {
                                state.mindSnapRevealing && isTarget -> MatiksCyan
                                isSelected -> MatiksCyan
                                isWrong -> MatiksCoral
                                else -> MatiksSurfaceHigh
                            },
                            label = "mindSnapTile"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tileColor)
                                .border(
                                    width = if (isSelected || (state.mindSnapRevealing && isTarget)) 1.5.dp else 1.dp,
                                    color = if (isWrong) MatiksCoral else if (isSelected) MatiksLime else MatiksBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = !state.mindSnapRevealing) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTileTap(idx)
                                }
                                .testTag("mind_snap_tile_$idx")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KenKenStage(
    state: DuelUiState,
    onSelectCell: (Int) -> Unit,
    onDigitInput: (Int) -> Unit
) {
    val puzzle = state.kenKenPuzzle ?: return
    val cageColors = listOf(
        MatiksLime.copy(alpha = 0.14f),
        MatiksCyan.copy(alpha = 0.14f),
        MatiksYellow.copy(alpha = 0.14f),
        MatiksCoral.copy(alpha = 0.14f),
        MatiksOrange.copy(alpha = 0.14f)
    )

    // Compute live row/column conflict cells and cage satisfaction state
    val conflictCells = remember(state.kenKenValues) {
        findKenKenConflicts(state.kenKenValues)
    }
    val cageStatuses = remember(puzzle, state.kenKenValues) {
        puzzle.cages.associate { cage ->
            cage.id to evaluateCageStatus(cage, state.kenKenValues)
        }
    }
    val solvedCagesCount = cageStatuses.values.count { it == CageValidation.SATISFIED }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 880.dp)
    ) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    KenKenHeaderBar(
                        solvedCages = solvedCagesCount,
                        totalCages = puzzle.cages.size,
                        hasConflict = conflictCells.isNotEmpty()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    KenKenGridBoard(
                        state = state,
                        cageColors = cageColors,
                        conflictCells = conflictCells,
                        cageStatuses = cageStatuses,
                        onSelectCell = onSelectCell
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .widthIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SELECT A CELL, THEN TAP 1–4",
                        style = MaterialTheme.typography.labelLarge,
                        color = MatiksTextSecondary
                    )
                    KenKenDigitPad(onDigitInput = onDigitInput)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KenKenHeaderBar(
                    solvedCages = solvedCagesCount,
                    totalCages = puzzle.cages.size,
                    hasConflict = conflictCells.isNotEmpty()
                )
                KenKenGridBoard(
                    state = state,
                    cageColors = cageColors,
                    conflictCells = conflictCells,
                    cageStatuses = cageStatuses,
                    onSelectCell = onSelectCell
                )
                KenKenDigitPad(onDigitInput = onDigitInput)
            }
        }
    }
}

@Composable
private fun KenKenHeaderBar(
    solvedCages: Int,
    totalCages: Int,
    hasConflict: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (hasConflict) "ROW/COLUMN DUPLICATE" else "FILL 1–4 LATIN SQUARE",
            style = MaterialTheme.typography.labelLarge,
            color = if (hasConflict) MatiksCoral else MatiksEmerald
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MatiksSurfaceElevated,
            border = BorderStroke(1.dp, MatiksBorder)
        ) {
            Text(
                text = "CAGES $solvedCages/$totalCages",
                style = MaterialTheme.typography.labelSmall,
                color = if (solvedCages == totalCages) MatiksEmerald else MatiksYellow,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun KenKenGridBoard(
    state: DuelUiState,
    cageColors: List<androidx.compose.ui.graphics.Color>,
    conflictCells: Set<Int>,
    cageStatuses: Map<Int, CageValidation>,
    onSelectCell: (Int) -> Unit
) {
    val puzzle = state.kenKenPuzzle ?: return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 350.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (r in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (c in 0 until 4) {
                    val idx = r * 4 + c
                    val cageId = puzzle.cellToCageId[idx] ?: 0
                    val cage = puzzle.cages.getOrNull(cageId)
                    val isAnchorCell = cage?.cells?.minOrNull() == idx
                    val isSelected = state.kenKenSelectedCell == idx
                    val value = state.kenKenValues[idx]
                    val isConflict = idx in conflictCells
                    val cageStatus = cageStatuses[cageId] ?: CageValidation.INCOMPLETE

                    val borderColor = when {
                        isSelected -> MatiksLime
                        isConflict || cageStatus == CageValidation.INVALID -> MatiksCoral
                        cageStatus == CageValidation.SATISFIED -> MatiksEmerald
                        else -> MatiksBorder
                    }
                    val bgColor = when {
                        cageStatus == CageValidation.SATISFIED -> MatiksEmerald.copy(alpha = 0.16f)
                        else -> cageColors[cageId % cageColors.size]
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(
                                width = if (isSelected || isConflict) 2.5.dp else 1.2.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectCell(idx) }
                            .padding(6.dp)
                            .testTag("kenken_cell_$idx")
                    ) {
                        if (isAnchorCell && cage != null) {
                            val opText = if (cage.operator == ' ') "" else cage.operator.toString()
                            Text(
                                text = "${cage.target}$opText",
                                style = MaterialTheme.typography.labelSmall,
                                color = when (cageStatus) {
                                    CageValidation.SATISFIED -> MatiksEmerald
                                    CageValidation.INVALID -> MatiksCoral
                                    CageValidation.INCOMPLETE -> MatiksYellow
                                },
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                        }
                        if (value > 0) {
                            Text(
                                text = "$value",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isConflict) MatiksCoral else MatiksTextPrimary,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KenKenDigitPad(onDigitInput: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (1..4).forEach { digit ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDigitInput(digit)
                    }
                    .testTag("kenken_digit_$digit"),
                shape = RoundedCornerShape(14.dp),
                color = MatiksSurfaceElevated,
                border = BorderStroke(1.dp, MatiksBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$digit",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MatiksLime
                    )
                }
            }
        }
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onDigitInput(0) }
                .testTag("kenken_clear_digit"),
            shape = RoundedCornerShape(14.dp),
            color = MatiksSurface,
            border = BorderStroke(1.dp, MatiksBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "CLR",
                    style = MaterialTheme.typography.labelLarge,
                    color = MatiksTextSecondary
                )
            }
        }
    }
}

private enum class CageValidation { INCOMPLETE, SATISFIED, INVALID }

private fun findKenKenConflicts(values: List<Int>): Set<Int> {
    if (values.size != 16) return emptySet()
    val conflicts = mutableSetOf<Int>()
    for (r in 0 until 4) {
        val seen = mutableMapOf<Int, MutableList<Int>>()
        for (c in 0 until 4) {
            val idx = r * 4 + c
            val v = values[idx]
            if (v in 1..4) seen.getOrPut(v) { mutableListOf() }.add(idx)
        }
        seen.values.filter { it.size > 1 }.forEach { conflicts.addAll(it) }
    }
    for (c in 0 until 4) {
        val seen = mutableMapOf<Int, MutableList<Int>>()
        for (r in 0 until 4) {
            val idx = r * 4 + c
            val v = values[idx]
            if (v in 1..4) seen.getOrPut(v) { mutableListOf() }.add(idx)
        }
        seen.values.filter { it.size > 1 }.forEach { conflicts.addAll(it) }
    }
    return conflicts
}

private fun evaluateCageStatus(cage: KenKenCage, values: List<Int>): CageValidation {
    val vals = cage.cells.map { values.getOrElse(it) { 0 } }
    if (vals.any { it !in 1..4 }) return CageValidation.INCOMPLETE
    val ok = when (cage.operator) {
        ' ' -> vals[0] == cage.target
        '+' -> vals.sum() == cage.target
        '×' -> vals.reduce { acc, v -> acc * v } == cage.target
        '-' -> vals.size == 2 && abs(vals[0] - vals[1]) == cage.target
        '÷' -> {
            if (vals.size != 2) false
            else {
                val hi = maxOf(vals[0], vals[1])
                val lo = minOf(vals[0], vals[1])
                lo != 0 && hi % lo == 0 && hi / lo == cage.target
            }
        }
        else -> false
    }
    return if (ok) CageValidation.SATISFIED else CageValidation.INVALID
}

@Composable
fun OperatorBlitzStage(
    state: DuelUiState,
    onOperatorTap: (Char) -> Unit,
    onClear: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val puzzle = state.operatorPuzzle ?: return

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 900.dp)
    ) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OperatorEquationBox(
                    state = state,
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                )
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OperatorControls(
                        onOperatorTap = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOperatorTap(it)
                        },
                        onClear = onClear
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                OperatorEquationBox(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                OperatorControls(
                    onOperatorTap = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOperatorTap(it)
                    },
                    onClear = onClear
                )
            }
        }
    }
}

@Composable
private fun OperatorEquationBox(
    state: DuelUiState,
    modifier: Modifier = Modifier
) {
    val puzzle = state.operatorPuzzle ?: return
    val nextEmptyIndex = state.operatorSlots.indexOfFirst { it == null }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        ArenaGridBackground()
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "EVALUATE LEFT-TO-RIGHT TO HIT TARGET",
                style = MaterialTheme.typography.labelLarge,
                color = MatiksCoral
            )
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                puzzle.numbers.forEachIndexed { idx, num ->
                    Text(
                        text = "$num",
                        style = MaterialTheme.typography.displayMedium,
                        color = MatiksTextPrimary
                    )
                    if (idx < state.operatorSlots.size) {
                        val op = state.operatorSlots[idx]
                        val isNextSlot = idx == nextEmptyIndex
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                op != null -> MatiksCoral.copy(alpha = 0.22f)
                                isNextSlot -> MatiksYellow.copy(alpha = 0.14f)
                                else -> MatiksSurfaceElevated
                            },
                            border = BorderStroke(
                                width = if (isNextSlot || op != null) 1.5.dp else 1.dp,
                                color = when {
                                    op != null -> MatiksCoral
                                    isNextSlot -> MatiksYellow
                                    else -> MatiksBorder
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = op?.toString() ?: "?",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (op != null) MatiksCoral else if (isNextSlot) MatiksYellow else MatiksTextMuted
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "= ${puzzle.target}",
                    style = MaterialTheme.typography.displayMedium,
                    color = MatiksLime
                )
            }
        }
    }
}

@Composable
private fun OperatorControls(
    onOperatorTap: (Char) -> Unit,
    onClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf('+', '-', '×').forEach { op ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOperatorTap(op) }
                        .testTag("op_btn_$op"),
                    shape = RoundedCornerShape(16.dp),
                    color = MatiksSurfaceElevated,
                    border = BorderStroke(1.5.dp, MatiksBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = op.toString(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MatiksTextPrimary
                        )
                    }
                }
            }
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onClear() }
                .testTag("op_clear_button"),
            shape = RoundedCornerShape(14.dp),
            color = MatiksSurface,
            border = BorderStroke(1.dp, MatiksBorder)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MatiksTextSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("CLEAR OPERATORS", style = MaterialTheme.typography.labelLarge, color = MatiksTextSecondary)
            }
        }
    }
}
