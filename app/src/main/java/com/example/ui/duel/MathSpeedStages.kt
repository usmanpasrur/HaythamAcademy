package com.example.ui.duel

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextMuted
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow

@Composable
fun MathNumericStage(
    state: DuelUiState,
    isFlashAnzan: Boolean,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit
) {
    val problemKey = if (isFlashAnzan) {
        "${state.flashAnzanPuzzle?.totalSum}_${state.flashStepIndex}"
    } else {
        "${state.mathProblem?.topLine}_${state.mathProblem?.bottomLine}"
    }
    var popScale by remember { mutableFloatStateOf(0.92f) }
    LaunchedEffect(problemKey) {
        popScale = 0.92f
        popScale = 1f
    }
    val animatedScale by animateFloatAsState(
        targetValue = popScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "problemPop"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 920.dp)
    ) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MathProblemArenaBox(
                    state = state,
                    isFlashAnzan = isFlashAnzan,
                    scale = animatedScale,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    MathAnswerInputAndKeypad(
                        state = state,
                        onDigit = onDigit,
                        onBackspace = onBackspace,
                        onSubmit = onSubmit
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
                MathProblemArenaBox(
                    state = state,
                    isFlashAnzan = isFlashAnzan,
                    scale = animatedScale,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                MathAnswerInputAndKeypad(
                    state = state,
                    onDigit = onDigit,
                    onBackspace = onBackspace,
                    onSubmit = onSubmit
                )
            }
        }
    }
}

@Composable
private fun MathProblemArenaBox(
    state: DuelUiState,
    isFlashAnzan: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        ArenaGridBackground()

        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
            contentAlignment = Alignment.Center
        ) {
            if (isFlashAnzan) {
                val puzzle = state.flashAnzanPuzzle
                if (puzzle != null) {
                    val showingStep = state.flashStepIndex < puzzle.steps.size
                    if (showingStep) {
                        val number = puzzle.steps[state.flashStepIndex.coerceAtLeast(0)]
                        val prefix = if (number >= 0 && state.flashStepIndex > 0) "+" else ""
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "MEMORIZE & SUM (${state.flashStepIndex + 1}/${puzzle.steps.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MatiksTextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "$prefix$number",
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                                color = if (number >= 0) MatiksYellow else MatiksCoral
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "ENTER TOTAL SUM",
                                style = MaterialTheme.typography.labelLarge,
                                color = MatiksLime
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = state.typedAnswer.ifEmpty { "?" },
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
                                color = MatiksTextPrimary
                            )
                        }
                    }
                }
            } else {
                val prob = state.mathProblem
                if (prob != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = prob.promptLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MatiksYellow
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (prob.isStacked) {
                            Text(
                                text = prob.topLine,
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                                color = MatiksTextPrimary
                            )
                            Text(
                                text = prob.bottomLine,
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                                color = MatiksTextPrimary
                            )
                        } else {
                            Text(
                                text = prob.topLine,
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp),
                                color = MatiksTextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MathAnswerInputAndKeypad(
    state: DuelUiState,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val borderColor by animateColorAsState(
        targetValue = when (state.feedbackFlash) {
            true -> MatiksEmerald
            false -> MatiksCoral
            null -> MatiksBorder
        },
        label = "answerBorder"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TYPE OUT YOUR ANSWER",
            style = MaterialTheme.typography.labelSmall,
            color = MatiksTextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            color = MatiksSurfaceElevated,
            border = BorderStroke(2.dp, borderColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = state.typedAnswer.ifEmpty { "—" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (state.typedAnswer.isEmpty()) MatiksTextMuted else MatiksTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("-", "0", "BACK")
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (key == "BACK") onBackspace() else onDigit(key)
                                }
                                .testTag("keypad_$key"),
                            shape = RoundedCornerShape(14.dp),
                            color = MatiksSurface,
                            border = BorderStroke(1.dp, MatiksBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (key == "BACK") {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Backspace",
                                        tint = MatiksTextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MatiksTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSubmit()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("keypad_submit"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MatiksLime,
                    contentColor = MatiksOnLime
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("LOCK IN ANSWER", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun FastestFingersStage(
    state: DuelUiState,
    onSelectOption: (Int) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val prob = state.choiceProblem ?: return

    val cardBorder by animateColorAsState(
        targetValue = when (state.feedbackFlash) {
            true -> MatiksEmerald
            false -> MatiksCoral
            null -> MatiksBorder
        },
        label = "choiceFeedbackBorder"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 920.dp)
    ) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    ArenaGridBackground()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TAP THE CORRECT ANSWER",
                            style = MaterialTheme.typography.labelLarge,
                            color = MatiksYellow
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = prob.prompt,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                            color = MatiksTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FastestFingersGrid(
                        options = prob.options,
                        borderColor = cardBorder,
                        onSelect = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelectOption(it)
                        }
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    ArenaGridBackground()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TAP THE CORRECT ANSWER",
                            style = MaterialTheme.typography.labelLarge,
                            color = MatiksYellow
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = prob.prompt,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                            color = MatiksTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                FastestFingersGrid(
                    options = prob.options,
                    borderColor = cardBorder,
                    onSelect = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectOption(it)
                    }
                )
            }
        }
    }
}

@Composable
private fun FastestFingersGrid(
    options: List<Int>,
    borderColor: androidx.compose.ui.graphics.Color,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { option ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelect(option) }
                            .testTag("choice_option_$option"),
                        shape = RoundedCornerShape(18.dp),
                        color = MatiksSurfaceElevated,
                        border = BorderStroke(1.5.dp, borderColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$option",
                                style = MaterialTheme.typography.displayMedium,
                                color = MatiksTextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
