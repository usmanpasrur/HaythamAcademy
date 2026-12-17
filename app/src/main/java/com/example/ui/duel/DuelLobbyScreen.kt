package com.example.ui.duel

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameMode
import com.example.data.model.UserProfile
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary

@Composable
fun DuelLobbyScreen(
    mode: GameMode,
    profile: UserProfile,
    onBack: () -> Unit,
    onStartDuel: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showHowToPlay by remember { mutableStateOf(false) }
    val categoryColor = Color(mode.category.accentHex)
    val userElo = profile.eloFor(mode.category)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 700.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MatiksSurfaceElevated,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lobby_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MatiksTextPrimary
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showHowToPlay = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("how_to_play_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MatiksBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MatiksSurfaceElevated,
                        contentColor = MatiksTextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = categoryColor
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("HOW TO PLAY?", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MatiksSurfaceElevated,
                        border = BorderStroke(1.dp, MatiksBorder)
                    ) {
                        Text(
                            text = "${mode.category.label} RATING: $userElo",
                            style = MaterialTheme.typography.labelMedium,
                            color = categoryColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MatiksSurfaceElevated,
                        border = BorderStroke(1.dp, MatiksBorder)
                    ) {
                        Text(
                            text = mode.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MatiksTextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.displayLarge,
                    color = MatiksTextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MatiksTextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MatiksSurface,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = categoryColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "QUICK RULES",
                                style = MaterialTheme.typography.labelLarge,
                                color = categoryColor
                            )
                        }
                        mode.howToPlay.forEachIndexed { idx, rule ->
                            Text(
                                text = "${idx + 1}. $rule",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MatiksTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = onStartDuel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_duel_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = categoryColor,
                        contentColor = MatiksOnLime
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (mode == GameMode.DAILY_CHALLENGE) "START DAILY GAUNTLET" else "PLAY DUEL",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }

    if (showHowToPlay) {
        AlertDialog(
            onDismissRequest = { showHowToPlay = false },
            containerColor = MatiksSurface,
            titleContentColor = MatiksTextPrimary,
            textContentColor = MatiksTextSecondary,
            title = {
                Text(
                    text = "HOW TO PLAY: ${mode.title}",
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    mode.howToPlay.forEachIndexed { index, step ->
                        Text(
                            text = "${index + 1}. $step",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showHowToPlay = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("GOT IT", color = MatiksLime, style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}
