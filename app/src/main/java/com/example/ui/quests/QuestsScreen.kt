package com.example.ui.quests

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameMode
import com.example.data.model.QuestProgress
import com.example.data.model.UserProfile
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow

@Composable
fun QuestsScreen(
    profile: UserProfile,
    todayDateKey: String,
    quests: List<QuestProgress>,
    onStartDailyGauntlet: () -> Unit,
    onPlayQuestCategory: (String) -> Unit,
    onClaimQuest: (QuestProgress) -> Unit
) {
    val dailyCount = if (profile.lastDailyDate == todayDateKey) profile.dailySolvedCount else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                Text(
                    text = "DAILY QUESTS & CHALLENGES",
                    style = MaterialTheme.typography.displayMedium,
                    color = MatiksTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Complete daily missions to earn Pi-Coins and climb faster.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MatiksTextSecondary
                )
            }
        }

        // 7-Stage Daily Gauntlet Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MatiksSurface,
                border = BorderStroke(1.5.dp, MatiksLime.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "7-STAGE DAILY GAUNTLET",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MatiksLime
                            )
                            Text(
                                text = "Sprint, Mind Snap, Gravity Balance & Operator Blitz",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MatiksTextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = MatiksYellow,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "$dailyCount / 7",
                            style = MaterialTheme.typography.labelLarge,
                            color = MatiksLime
                        )
                        LinearProgressIndicator(
                            progress = { (dailyCount / 7f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MatiksLime,
                            trackColor = MatiksSurfaceElevated
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onStartDailyGauntlet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_daily_gauntlet_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MatiksLime,
                            contentColor = MatiksOnLime
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (dailyCount >= 7) "REPLAY DAILY GAUNTLET" else "PLAY DAILY GAUNTLET",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Individual Quests
        if (quests.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MatiksSurface,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = MatiksYellow, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Loading today's quests...", style = MaterialTheme.typography.titleMedium, color = MatiksTextPrimary)
                    }
                }
            }
        } else {
            items(quests, key = { it.id }) { quest ->
                val readyToClaim = !quest.claimed && quest.progress >= quest.target
                Surface(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MatiksSurface,
                    border = BorderStroke(1.dp, if (readyToClaim) MatiksLime else MatiksBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quest.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MatiksTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Reward: +${quest.rewardCoins} π  •  +${quest.rewardXp} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MatiksYellow
                                )
                            }
                            if (quest.claimed) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Claimed",
                                    tint = MatiksEmerald,
                                    modifier = Modifier.size(28.dp)
                                )
                            } else if (readyToClaim) {
                                Button(
                                    onClick = { onClaimQuest(quest) },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("claim_quest_${quest.questKey}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MatiksLime,
                                        contentColor = MatiksOnLime
                                    )
                                ) {
                                    Text("CLAIM", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Button(
                                    onClick = { onPlayQuestCategory(quest.category) },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MatiksSurfaceElevated,
                                        contentColor = MatiksTextPrimary
                                    )
                                ) {
                                    Text("PLAY", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { (quest.progress.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (quest.claimed) MatiksEmerald else MatiksLime,
                                trackColor = MatiksSurfaceElevated
                            )
                            Text(
                                text = "${quest.progress}/${quest.target}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MatiksTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
