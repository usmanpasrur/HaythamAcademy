package com.example.ui.duel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.UserProfile
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow

@Composable
fun DuelMatchHud(
    profile: UserProfile,
    state: DuelUiState,
    onQuit: () -> Unit
) {
    val minutes = state.remainingSeconds / 60
    val seconds = state.remainingSeconds % 60
    val timeText = "$minutes:${seconds.toString().padStart(2, '0')}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Player side
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayerAvatar(
                    avatarIndex = profile.avatarIndex,
                    initials = profile.username.take(2),
                    size = 38.dp,
                    borderColor = MatiksLime
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = profile.username,
                        style = MaterialTheme.typography.labelLarge,
                        color = MatiksTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${profile.eloFor(state.mode.category)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MatiksTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MatiksSurfaceElevated,
                border = BorderStroke(1.dp, MatiksBorder)
            ) {
                Text(
                    text = "${state.playerScore}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MatiksLime,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        // Center Timer Pill & Quit Button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onQuit,
                    modifier = Modifier.testTag("duel_quit_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "End Match",
                        tint = MatiksTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MatiksSurfaceElevated,
                    border = BorderStroke(
                        1.5.dp,
                        if (state.remainingSeconds <= 10) MatiksCoral else MatiksCyan
                    )
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (state.remainingSeconds <= 10) MatiksCoral else MatiksCyan,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Opponent side
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = state.opponentName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MatiksTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.opponentElo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MatiksTextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                PlayerAvatar(
                    avatarIndex = state.opponentAvatarIndex,
                    initials = state.opponentName.take(2),
                    size = 38.dp,
                    borderColor = MatiksCoral
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MatiksSurfaceElevated,
                border = BorderStroke(1.dp, MatiksBorder)
            ) {
                Text(
                    text = "${state.opponentScore}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MatiksTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun DuelMomentumBar(state: DuelUiState) {
    val activeMode = if (state.mode == GameMode.DAILY_CHALLENGE) state.dailySubMode else state.mode
    val modeAccent = Color(activeMode.category.accentHex)
    val total = state.playerScore + state.opponentScore
    val targetFraction = if (total == 0) 0.5f else (state.playerScore.toFloat() / total.toFloat()).coerceIn(0.08f, 0.92f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "momentumFraction"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Live Tug-of-War Momentum Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MatiksCoral.copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(MatiksLime)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MatiksSurfaceElevated,
                border = BorderStroke(1.dp, MatiksBorder)
            ) {
                Text(
                    text = activeMode.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = modeAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            AnimatedVisibility(
                visible = state.streak >= 2,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MatiksYellow.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MatiksYellow),
                    modifier = Modifier.testTag("streak_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Streak",
                            tint = MatiksYellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "STREAK x${state.streak}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MatiksYellow
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DuelResultCard(
    profile: UserProfile,
    state: DuelUiState,
    onRematch: () -> Unit,
    onExit: () -> Unit
) {
    val summary = state.outcomeSummary
    val won = summary?.won ?: (state.playerScore >= state.opponentScore)
    val accuracy = if (state.attempts == 0) 100 else ((state.correctCount * 100) / state.attempts).coerceIn(0, 100)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp),
        shape = RoundedCornerShape(26.dp),
        color = MatiksSurface,
        border = BorderStroke(1.5.dp, if (won) MatiksLime.copy(alpha = 0.5f) else MatiksBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MatiksSurfaceElevated,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    IconButton(onClick = onExit) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Arena",
                            tint = MatiksTextPrimary
                        )
                    }
                }
            }

            Text(
                text = if (won) "YOU WIN" else "DUEL COMPLETE",
                style = MaterialTheme.typography.displayLarge,
                color = if (won) MatiksLime else MatiksTextPrimary
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MatiksYellow,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = state.mode.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MatiksOnLime,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.playerScore}",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                        color = if (won) MatiksLime else MatiksTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = profile.username,
                        style = MaterialTheme.typography.labelLarge,
                        color = MatiksTextPrimary
                    )
                    val delta = summary?.eloDelta ?: 0
                    val eloNow = summary?.eloAfter ?: profile.eloFor(state.mode.category)
                    Text(
                        text = "$eloNow (${if (delta >= 0) "+$delta" else "$delta"})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (delta >= 0) MatiksEmerald else MatiksCoral
                    )
                }

                Text(
                    text = "—",
                    style = MaterialTheme.typography.displayMedium,
                    color = MatiksTextSecondary
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${state.opponentScore}",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
                        color = MatiksTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.opponentName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MatiksTextSecondary
                    )
                    Text(
                        text = "${state.opponentElo}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MatiksTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Rewards & Accuracy strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MatiksSurfaceElevated,
                border = BorderStroke(1.dp, MatiksBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ACCURACY", style = MaterialTheme.typography.labelSmall, color = MatiksTextSecondary)
                        Text("$accuracy%", style = MaterialTheme.typography.titleMedium, color = MatiksCyan)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("XP EARNED", style = MaterialTheme.typography.labelSmall, color = MatiksTextSecondary)
                        Text("+${summary?.xpEarned ?: 25}", style = MaterialTheme.typography.titleMedium, color = MatiksYellow)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("PI COINS", style = MaterialTheme.typography.labelSmall, color = MatiksTextSecondary)
                        Text("+${summary?.coinsEarned ?: 15}", style = MaterialTheme.typography.titleMedium, color = MatiksLime)
                    }
                }
            }

            if (!state.saveError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.saveError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MatiksCoral
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRematch,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("rematch_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MatiksLime),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MatiksLime)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("REMATCH", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onExit,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .testTag("new_duel_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MatiksLime,
                        contentColor = MatiksOnLime
                    )
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ARENA", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
internal fun ArenaGridBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val gridColor = MatiksBorder.copy(alpha = 0.28f)
        val step = 52.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(
                color = gridColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx()
            )
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
            y += step
        }
    }
}
