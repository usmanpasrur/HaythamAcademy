package com.example.ui.arena

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GameCategory
import com.example.data.model.GameMode
import com.example.data.model.QuestProgress
import com.example.data.model.UserProfile
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.TopCurrencyStrip
import com.example.ui.theme.MatiksBg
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
fun ArenaScreen(
    profile: UserProfile,
    todayDateKey: String,
    quests: List<QuestProgress>,
    isWideLayout: Boolean,
    onSelectMode: (GameMode) -> Unit,
    onOpenQuestsTab: () -> Unit,
    onClaimQuest: (QuestProgress) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(GameCategory.MATH) }
    val dailyCount = if (profile.lastDailyDate == todayDateKey) profile.dailySolvedCount else 0

    val arenaModes = remember(selectedCategory) {
        when (selectedCategory) {
            GameCategory.MATH -> listOf(
                GameMode.SPRINT,
                GameMode.ABILITY,
                GameMode.FASTEST_FINGERS,
                GameMode.FLASH_ANZAN
            )
            GameCategory.MEMORY -> listOf(GameMode.MIND_SNAP, GameMode.FLASH_ANZAN)
            GameCategory.PUZZLE -> listOf(GameMode.GRAVITY_BALANCE, GameMode.KEN_KEN)
            GameCategory.STRATEGY -> listOf(GameMode.OPERATOR_BLITZ, GameMode.KEN_KEN)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header + Currency Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "o/o MATIKS",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MatiksLime
                        )
                    }
                    TopCurrencyStrip(
                        piCoins = profile.piCoins,
                        streak = profile.currentStreak,
                        totalXp = profile.totalXp
                    )
                }
            }

            // Live Showdown & Active Players Strip (from screenshot 4)
            item {
                val activePlayers = remember(profile) {
                    listOf(
                        Triple(profile.username.uppercase(), profile.avatarIndex, true),
                        Triple("DUARTE_H", 1, false),
                        Triple("PRAME01", 2, false),
                        Triple("KHUSH_PI", 3, false),
                        Triple("VEDANT", 4, false),
                        Triple("SHASVI", 5, false)
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Surface(
                            modifier = Modifier
                                .size(66.dp)
                                .clickable { onSelectMode(GameMode.KEN_KEN) }
                                .testTag("showdown_badge"),
                            shape = CircleShape,
                            color = MatiksSurfaceElevated,
                            border = BorderStroke(1.5.dp, MatiksLime)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = "KEN KEN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MatiksLime
                                )
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MatiksYellow
                                )
                            }
                        }
                    }
                    items(activePlayers) { (handle, avIdx, isYou) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(64.dp)
                        ) {
                            PlayerAvatar(
                                avatarIndex = avIdx,
                                initials = handle.take(2),
                                size = 54.dp,
                                borderColor = if (isYou) MatiksLime else MatiksBorder
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isYou) "YOU" else handle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isYou) MatiksLime else MatiksTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Daily Challenges Banner (0/7 progress)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectMode(GameMode.DAILY_CHALLENGE) }
                        .testTag("daily_challenges_banner"),
                    shape = RoundedCornerShape(20.dp),
                    color = MatiksSurface,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MatiksSurface,
                                        MatiksLime.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "DAILY CHALLENGES",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MatiksTextPrimary
                                    )
                                    Text(
                                        text = "Complete 7 mixed rounds to earn bonus Pi-Coins",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MatiksTextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Play Daily Challenge",
                                    tint = MatiksLime,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MatiksLime
                                ) {
                                    Text(
                                        text = "$dailyCount/7",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MatiksOnLime,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (dailyCount / 7f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MatiksLime,
                                    trackColor = MatiksSurfaceElevated
                                )
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = MatiksLime,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // DUELS Category Selector Row (MATH, MEMORY, PUZZLE, STRATEGY)
            item {
                Column {
                    Text(
                        text = "DUELS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MatiksTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GameCategory.entries.forEach { category ->
                            val isSelected = selectedCategory == category
                            val accent = Color(category.accentHex)
                            val elo = profile.eloFor(category)
                            val icon = categoryIcon(category)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(96.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedCategory = category }
                                    .testTag("category_tab_${category.name}")
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(82.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) accent else MatiksSurface,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) accent else MatiksBorder
                                    )
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = category.label,
                                            tint = if (isSelected) MatiksOnLime else accent,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .align(Alignment.Center)
                                                .padding(bottom = 6.dp)
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 6.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            color = MatiksBg.copy(alpha = 0.85f)
                                        ) {
                                            Text(
                                                text = "$elo",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) accent else MatiksTextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) accent else MatiksTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Duel Mode Cards Grid (2 columns on wide/medium, adaptive stack on compact)
            items(arenaModes.chunked(2)) { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowModes.forEach { mode ->
                        DuelModeCard(
                            modifier = Modifier.weight(1f),
                            mode = mode,
                            elo = profile.eloFor(mode.category),
                            onClick = { onSelectMode(mode) }
                        )
                    }
                    if (rowModes.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // On compact phones, show inline Daily Quests preview below duel cards
            if (!isWideLayout && quests.isNotEmpty()) {
                item {
                    DailyQuestsPanel(
                        quests = quests.take(3),
                        onViewAll = onOpenQuestsTab,
                        onClaimQuest = onClaimQuest
                    )
                }
            }
        }

        // On tablets/foldables/wide screens, show side-by-side Supporting Pane for Daily Quests!
        if (isWideLayout) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .fillMaxSize()
                    .background(MatiksBg)
                    .padding(top = 14.dp, end = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DailyQuestsPanel(
                    quests = quests,
                    onViewAll = onOpenQuestsTab,
                    onClaimQuest = onClaimQuest
                )
            }
        }
    }
}

@Composable
private fun DuelModeCard(
    modifier: Modifier = Modifier,
    mode: GameMode,
    elo: Int,
    onClick: () -> Unit
) {
    val accent = Color(mode.category.accentHex)
    Surface(
        modifier = modifier
            .height(172.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.name}"),
        shape = RoundedCornerShape(20.dp),
        color = MatiksSurface,
        border = BorderStroke(1.dp, MatiksBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MatiksSurfaceElevated
                ) {
                    Text(
                        text = "Rating: $elo",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = modeIcon(mode),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MatiksTextPrimary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MatiksTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DailyQuestsPanel(
    quests: List<QuestProgress>,
    onViewAll: () -> Unit,
    onClaimQuest: (QuestProgress) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "DAILY QUESTS",
                style = MaterialTheme.typography.labelLarge,
                color = MatiksTextSecondary
            )
            Text(
                text = "VIEW ALL",
                style = MaterialTheme.typography.labelLarge,
                color = MatiksLime,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onViewAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        quests.forEach { quest ->
            val readyToClaim = !quest.claimed && quest.progress >= quest.target
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MatiksSurface,
                border = BorderStroke(1.dp, if (readyToClaim) MatiksLime else MatiksBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quest.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MatiksTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (quest.progress.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (quest.claimed) MatiksEmerald else MatiksYellow,
                            trackColor = MatiksSurfaceElevated
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    if (readyToClaim) {
                        Button(
                            onClick = { onClaimQuest(quest) },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MatiksLime,
                                contentColor = MatiksOnLime
                            )
                        ) {
                            Text("CLAIM", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Text(
                            text = if (quest.claimed) "DONE" else "${quest.progress}/${quest.target}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (quest.claimed) MatiksEmerald else MatiksTextSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun categoryIcon(category: GameCategory): ImageVector = when (category) {
    GameCategory.MATH -> Icons.Default.Calculate
    GameCategory.MEMORY -> Icons.Default.GridView
    GameCategory.PUZZLE -> Icons.Default.Extension
    GameCategory.STRATEGY -> Icons.Default.Psychology
}

private fun modeIcon(mode: GameMode): ImageVector = when (mode) {
    GameMode.SPRINT -> Icons.Default.Speed
    GameMode.ABILITY -> Icons.Default.Calculate
    GameMode.FASTEST_FINGERS -> Icons.Default.Bolt
    GameMode.FLASH_ANZAN -> Icons.Default.Psychology
    GameMode.MIND_SNAP -> Icons.Default.GridView
    GameMode.KEN_KEN -> Icons.Default.Extension
    GameMode.GRAVITY_BALANCE -> Icons.Default.Balance
    GameMode.OPERATOR_BLITZ -> Icons.Default.Psychology
    GameMode.DAILY_CHALLENGE -> Icons.Default.EmojiEvents
}
