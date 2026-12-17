package com.example.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameCategory
import com.example.data.model.GameMode
import com.example.data.model.MatchRecord
import com.example.data.model.RankTier
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksEmerald
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksMagenta
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksOrange
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow

@Composable
fun ProfileScreen(
    profile: UserProfile,
    matchHistoryState: UiState<List<MatchRecord>>,
    onUpdateIdentity: (username: String, displayName: String, avatarIndex: Int) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(GameCategory.MATH) }
    var showEditDialog by remember { mutableStateOf(false) }

    val selectedElo = profile.eloFor(selectedCategory)
    val (tierName, tierColorHex) = RankTier.fromElo(selectedElo, profile.totalDuels)
    val tierColor = Color(tierColorHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pink/Magenta Geometric Banner + Profile Identity (matches screenshot 6!)
        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Geometric Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(MatiksMagenta, Color(0xFF9D174D))
                                )
                            )
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            for (i in 1..5) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = size.height * (0.4f * i),
                                    center = Offset(size.width * 0.25f, size.height * 0.5f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 18.dp.toPx())
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MatiksBg.copy(alpha = 0.6f)
                        ) {
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = MatiksTextPrimary
                                )
                            }
                        }
                    }

                    // Overlapping Avatar
                    Box(
                        modifier = Modifier
                            .padding(start = 18.dp)
                            .offset(y = 92.dp)
                    ) {
                        PlayerAvatar(
                            avatarIndex = profile.avatarIndex,
                            initials = profile.username.take(2),
                            size = 76.dp,
                            borderColor = MatiksBg
                        )
                    }
                }

                Spacer(modifier = Modifier.height(44.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = profile.displayName.uppercase(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MatiksTextPrimary
                        )
                        Text(
                            text = "@${profile.username}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MatiksLime
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sign_out_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MatiksCoral.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MatiksCoral)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SIGN OUT", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Game Ranking Card (matches screenshot 6 right pane)
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MatiksSurface,
                border = BorderStroke(1.dp, MatiksBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Game Ranking",
                            style = MaterialTheme.typography.titleLarge,
                            color = MatiksTextPrimary
                        )
                        Text(
                            text = "ELO: $selectedElo",
                            style = MaterialTheme.typography.labelLarge,
                            color = MatiksLime
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameCategory.entries.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            val accent = Color(cat.accentHex)
                            Surface(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedCategory = cat },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) accent else MatiksSurfaceElevated,
                                border = BorderStroke(1.dp, if (isSelected) accent else MatiksBorder)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = "${cat.label} (${profile.eloFor(cat)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MatiksOnLime else MatiksTextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Icon(
                        imageVector = Icons.Default.MilitaryTech,
                        contentDescription = tierName,
                        tint = tierColor,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tierName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = tierColor
                    )
                    Text(
                        text = if (profile.totalDuels < 5) "${profile.totalDuels}/5 GAMES TO RANK" else "${profile.totalWins} WINS • ${profile.totalDuels} DUELS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MatiksTextSecondary
                    )
                    if (profile.totalDuels < 5) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (profile.totalDuels / 5f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MatiksYellow,
                            trackColor = MatiksSurfaceElevated
                        )
                    }
                }
            }
        }

        // Stats Overview 2x2 Grid (MAX STREAK, TOTAL DUELS, LEAGUE, TOTAL XP)
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Stats Overview",
                    style = MaterialTheme.typography.titleLarge,
                    color = MatiksTextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        modifier = Modifier.weight(1f),
                        value = "${profile.maxStreak}",
                        label = "MAX STREAK",
                        icon = Icons.Default.LocalFireDepartment,
                        tint = MatiksOrange
                    )
                    StatTile(
                        modifier = Modifier.weight(1f),
                        value = "${profile.totalDuels}",
                        label = "TOTAL DUELS",
                        icon = Icons.Default.EmojiEvents,
                        tint = MatiksCyan
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        modifier = Modifier.weight(1f),
                        value = tierName,
                        label = "LEAGUE",
                        icon = Icons.Default.MilitaryTech,
                        tint = tierColor
                    )
                    StatTile(
                        modifier = Modifier.weight(1f),
                        value = "${profile.totalXp}",
                        label = "TOTAL XP",
                        icon = Icons.Default.Bolt,
                        tint = MatiksLime
                    )
                }
            }
        }

        // Recent Match History
        item {
            Text(
                text = "Recent Duels",
                style = MaterialTheme.typography.titleLarge,
                color = MatiksTextPrimary,
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
            )
        }

        when (matchHistoryState) {
            is UiState.Loading -> Unit
            is UiState.Error -> {
                item {
                    Text(matchHistoryState.message, color = MatiksCoral)
                }
            }
            is UiState.Success -> {
                if (matchHistoryState.data.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MatiksSurface,
                            border = BorderStroke(1.dp, MatiksBorder)
                        ) {
                            Text(
                                text = "No duels played yet. Head to the Arena to start your first match!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MatiksTextSecondary,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(matchHistoryState.data, key = { it.id }) { match ->
                        val delta = match.eloAfter - match.eloBefore
                        val modeObj = GameMode.fromRaw(match.mode)
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MatiksSurface,
                            border = BorderStroke(1.dp, MatiksBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = modeObj.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MatiksTextPrimary
                                    )
                                    Text(
                                        text = "vs ${match.opponentName} • ${match.accuracyPercent}% acc",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MatiksTextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${match.playerScore} - ${match.opponentScore} (${if (match.won) "WIN" else "LOSS"})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (match.won) MatiksLime else MatiksCoral
                                    )
                                    Text(
                                        text = "ELO ${if (delta >= 0) "+$delta" else "$delta"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (delta >= 0) MatiksEmerald else MatiksCoral
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { newUsername, newDisplayName, newAvatar ->
                onUpdateIdentity(newUsername, newDisplayName, newAvatar)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun StatTile(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    tint: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MatiksSurface,
        border = BorderStroke(1.dp, MatiksBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MatiksTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MatiksTextSecondary
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var username by remember { mutableStateOf(profile.username) }
    var displayName by remember { mutableStateOf(profile.displayName) }
    var avatarIndex by remember { mutableIntStateOf(profile.avatarIndex) }

    val validUsername = Regex("^[a-zA-Z0-9_]{3,24}$").matches(username.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MatiksSurface,
        titleContentColor = MatiksTextPrimary,
        textContentColor = MatiksTextSecondary,
        title = { Text("EDIT PROFILE", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (idx in 0..5) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { avatarIndex = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (avatarIndex == idx) MatiksLime.copy(alpha = 0.2f) else MatiksSurfaceElevated,
                            border = BorderStroke(1.5.dp, if (avatarIndex == idx) MatiksLime else MatiksBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                PlayerAvatar(avatarIndex = idx, initials = username.take(2).ifBlank { "MK" }, size = 32.dp)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(24) },
                    label = { Text("Username") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MatiksLime,
                        unfocusedBorderColor = MatiksBorder,
                        focusedTextColor = MatiksTextPrimary,
                        unfocusedTextColor = MatiksTextPrimary
                    )
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(40) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MatiksLime,
                        unfocusedBorderColor = MatiksBorder,
                        focusedTextColor = MatiksTextPrimary,
                        unfocusedTextColor = MatiksTextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(username.trim(), displayName.trim().ifBlank { username.trim() }, avatarIndex) },
                enabled = validUsername,
                colors = ButtonDefaults.buttonColors(containerColor = MatiksLime, contentColor = MatiksOnLime)
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MatiksTextSecondary)
            }
        }
    )
}
