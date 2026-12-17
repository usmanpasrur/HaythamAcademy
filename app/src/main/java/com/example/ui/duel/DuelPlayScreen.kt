package com.example.ui.duel

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GameMode
import com.example.data.model.UserProfile
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary

@Composable
fun DuelPlayScreen(
    viewModel: DuelViewModel,
    profile: UserProfile,
    onExitToArena: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler {
        if (state.phase == DuelPhase.PLAYING) {
            viewModel.finishMatchEarly()
        } else {
            onExitToArena()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DuelMatchHud(
                profile = profile,
                state = state,
                onQuit = {
                    if (state.phase == DuelPhase.PLAYING) viewModel.finishMatchEarly()
                    else onExitToArena()
                }
            )

            if (state.phase == DuelPhase.PLAYING) {
                Spacer(modifier = Modifier.height(8.dp))
                DuelMomentumBar(state = state)
            }

            if (state.mode == GameMode.DAILY_CHALLENGE && state.phase == DuelPhase.PLAYING) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "STAGE ${state.dailyStageIndex + 1}/7 • ${state.dailySubMode.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MatiksLime
                    )
                    LinearProgressIndicator(
                        progress = { (state.dailyStageIndex / 7f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp),
                        color = MatiksLime,
                        trackColor = MatiksSurfaceElevated
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (state.phase) {
                    DuelPhase.COUNTDOWN -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.mode.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MatiksTextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "Starting in ",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MatiksTextPrimary
                                )
                                Text(
                                    text = "${state.countdownSeconds}",
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                                    color = MatiksCyan
                                )
                            }
                        }
                    }

                    DuelPhase.PLAYING -> {
                        val activeMode = if (state.mode == GameMode.DAILY_CHALLENGE) state.dailySubMode else state.mode
                        when (activeMode) {
                            GameMode.SPRINT, GameMode.ABILITY -> MathNumericStage(
                                state = state,
                                isFlashAnzan = false,
                                onDigit = viewModel::onDigitPressed,
                                onBackspace = viewModel::onBackspacePressed,
                                onSubmit = viewModel::onSubmitTypedAnswer
                            )
                            GameMode.FLASH_ANZAN -> MathNumericStage(
                                state = state,
                                isFlashAnzan = true,
                                onDigit = viewModel::onDigitPressed,
                                onBackspace = viewModel::onBackspacePressed,
                                onSubmit = viewModel::onSubmitTypedAnswer
                            )
                            GameMode.FASTEST_FINGERS -> FastestFingersStage(
                                state = state,
                                onSelectOption = viewModel::onChoiceOptionSelected
                            )
                            GameMode.MIND_SNAP -> MindSnapStage(
                                state = state,
                                onTileTap = viewModel::onMindSnapTileTap
                            )
                            GameMode.KEN_KEN -> KenKenStage(
                                state = state,
                                onSelectCell = viewModel::onKenKenCellSelected,
                                onDigitInput = viewModel::onKenKenDigitInput
                            )
                            GameMode.GRAVITY_BALANCE -> GravityBalanceStage(
                                state = state,
                                onSelectTrayMass = viewModel::onSelectTrayMass,
                                onBeamSlotTap = viewModel::onBeamSlotTapped,
                                onResetBeam = viewModel::onResetGravityBeam
                            )
                            GameMode.OPERATOR_BLITZ -> OperatorBlitzStage(
                                state = state,
                                onOperatorTap = viewModel::onOperatorTapped,
                                onClear = viewModel::onOperatorClear
                            )
                            GameMode.DAILY_CHALLENGE -> Unit
                        }
                    }

                    DuelPhase.CALCULATING -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = "Calculating result",
                                tint = MatiksLime,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Calculating result...",
                                style = MaterialTheme.typography.titleLarge,
                                color = MatiksLime
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            CircularProgressIndicator(
                                color = MatiksLime,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    DuelPhase.RESULT -> {
                        DuelResultCard(
                            profile = profile,
                            state = state,
                            onRematch = { viewModel.startNewMatch(state.mode) },
                            onExit = onExitToArena
                        )
                    }
                }
            }
        }
    }
}
