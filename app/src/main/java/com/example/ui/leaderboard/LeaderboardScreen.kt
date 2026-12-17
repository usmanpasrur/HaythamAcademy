package com.example.ui.leaderboard

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BoardCategory
import com.example.data.model.CustomBoard
import com.example.data.model.LeaderboardEntry
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.PlayerAvatar
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksBorder
import com.example.ui.theme.MatiksCoral
import com.example.ui.theme.MatiksCyan
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksSurfaceElevated
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.example.ui.theme.MatiksYellow

@Composable
fun LeaderboardScreen(
    profile: UserProfile,
    boardsState: UiState<List<CustomBoard>>,
    selectedBoardId: String,
    entriesState: UiState<List<LeaderboardEntry>>,
    isActionLoading: Boolean,
    onSelectBoard: (String) -> Unit,
    onCreateBoard: (name: String, category: BoardCategory, isPublic: Boolean) -> Unit,
    onJoinBoard: (inviteCode: String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var scoreFilter by remember { mutableStateOf<BoardCategory?>(null) }
    var copiedCodeBanner by remember { mutableStateOf<String?>(null) }

    val boards = (boardsState as? UiState.Success)?.data.orEmpty()
    val activeBoard = boards.firstOrNull { it.id == selectedBoardId } ?: boards.firstOrNull()
    val effectiveCategory = scoreFilter ?: activeBoard?.let { BoardCategory.fromRaw(it.category) } ?: BoardCategory.OVERALL

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LEADERBOARDS",
                            style = MaterialTheme.typography.displayMedium,
                            color = MatiksTextPrimary
                        )
                        Text(
                            text = "Global rankings & custom private friend rooms",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MatiksTextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("create_board_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MatiksLime,
                            contentColor = MatiksOnLime
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CREATE BOARD", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { showJoinDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("join_board_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MatiksBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MatiksSurfaceElevated,
                            contentColor = MatiksTextPrimary
                        )
                    ) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp), tint = MatiksCyan)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("JOIN BY CODE", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Board Selector Chips
        if (boards.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    boards.forEach { board ->
                        val isSelected = board.id == activeBoard?.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                scoreFilter = null
                                onSelectBoard(board.id)
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (board.publicBoard) Icons.Default.Public else Icons.Default.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(board.name)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MatiksLime,
                                selectedLabelColor = MatiksOnLime,
                                containerColor = MatiksSurface,
                                labelColor = MatiksTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MatiksBorder
                            )
                        )
                    }
                }
            }
        }

        // Active Board Header + Invite Code + Category Filter
        if (activeBoard != null) {
            item {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MatiksSurface,
                    border = BorderStroke(1.dp, MatiksBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeBoard.name.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MatiksTextPrimary
                                )
                                Text(
                                    text = if (activeBoard.publicBoard) "Public Arena Leaderboard" else "Private Room • ${activeBoard.memberUids.size} members",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MatiksTextSecondary
                                )
                            }
                            if (!activeBoard.publicBoard || activeBoard.inviteCode.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MatiksSurfaceElevated,
                                    border = BorderStroke(1.dp, MatiksLime.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 10.dp)
                                    ) {
                                        Text(
                                            text = activeBoard.inviteCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MatiksLime
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(activeBoard.inviteCode))
                                                copiedCodeBanner = "Copied ${activeBoard.inviteCode}"
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy invite code",
                                                tint = MatiksLime,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!copiedCodeBanner.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = copiedCodeBanner ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MatiksLime
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BoardCategory.entries.forEach { cat ->
                                val selected = effectiveCategory == cat
                                Surface(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { scoreFilter = cat },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MatiksYellow else MatiksSurfaceElevated
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = cat.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) MatiksOnLime else MatiksTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Entries List
        when (entriesState) {
            is UiState.Loading -> {
                item {
                    CircularProgressIndicator(color = MatiksLime, modifier = Modifier.padding(32.dp))
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = entriesState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MatiksCoral
                    )
                }
            }
            is UiState.Success -> {
                val sorted = entriesState.data.sortedByDescending { it.scoreFor(effectiveCategory) }
                if (sorted.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MatiksSurface,
                            border = BorderStroke(1.dp, MatiksBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MatiksYellow, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Play a duel to claim #1 on this board!", style = MaterialTheme.typography.titleMedium, color = MatiksTextPrimary)
                            }
                        }
                    }
                } else {
                    itemsIndexed(sorted, key = { _, e -> e.userId }) { index, entry ->
                        val isMe = entry.userId == profile.userId
                        val rank = index + 1
                        val rankColor = when (rank) {
                            1 -> MatiksYellow
                            2 -> MatiksCyan
                            3 -> MatiksLime
                            else -> MatiksTextSecondary
                        }
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isMe) MatiksLime.copy(alpha = 0.12f) else MatiksSurface,
                            border = BorderStroke(1.dp, if (isMe) MatiksLime else MatiksBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#$rank",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                    color = rankColor,
                                    modifier = Modifier.width(40.dp)
                                )
                                PlayerAvatar(
                                    avatarIndex = entry.avatarIndex,
                                    initials = entry.username.take(2),
                                    size = 42.dp,
                                    borderColor = if (isMe) MatiksLime else MatiksBorder
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMe) "${entry.username} (You)" else entry.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isMe) MatiksLime else MatiksTextPrimary
                                    )
                                    Text(
                                        text = "${entry.totalWins} wins • ${entry.totalXp} XP",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MatiksTextSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MatiksSurfaceElevated
                                ) {
                                    Text(
                                        text = "${entry.scoreFor(effectiveCategory)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = rankColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateBoardDialog(
            isLoading = isActionLoading,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, category, isPublic ->
                onCreateBoard(name, category, isPublic)
                showCreateDialog = false
            }
        )
    }

    if (showJoinDialog) {
        JoinBoardDialog(
            isLoading = isActionLoading,
            onDismiss = { showJoinDialog = false },
            onJoin = { code ->
                onJoinBoard(code)
                showJoinDialog = false
            }
        )
    }
}

@Composable
private fun CreateBoardDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, BoardCategory, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(BoardCategory.OVERALL) }
    var isPublic by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MatiksSurface,
        titleContentColor = MatiksTextPrimary,
        textContentColor = MatiksTextSecondary,
        title = { Text("CREATE CUSTOM LEADERBOARD", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Board Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MatiksLime,
                        unfocusedBorderColor = MatiksBorder,
                        focusedTextColor = MatiksTextPrimary,
                        unfocusedTextColor = MatiksTextPrimary
                    )
                )
                Text("FOCUS CATEGORY", style = MaterialTheme.typography.labelSmall, color = MatiksTextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoardCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Public Community Board", style = MaterialTheme.typography.titleMedium, color = MatiksTextPrimary)
                        Text("Off = Invite-code private room", style = MaterialTheme.typography.bodyMedium, color = MatiksTextSecondary)
                    }
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = MatiksOnLime, checkedTrackColor = MatiksLime)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, category, isPublic) },
                enabled = name.trim().length >= 2 && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = MatiksLime, contentColor = MatiksOnLime)
            ) {
                Text("CREATE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MatiksTextSecondary)
            }
        }
    )
}

@Composable
private fun JoinBoardDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MatiksSurface,
        titleContentColor = MatiksTextPrimary,
        textContentColor = MatiksTextSecondary,
        title = { Text("JOIN WITH INVITE CODE", style = MaterialTheme.typography.headlineMedium) },
        text = {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '-' }.take(16) },
                label = { Text("Invite Code (e.g. OWL482)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MatiksLime,
                    unfocusedBorderColor = MatiksBorder,
                    focusedTextColor = MatiksTextPrimary,
                    unfocusedTextColor = MatiksTextPrimary
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onJoin(code) },
                enabled = code.trim().length >= 4 && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = MatiksLime, contentColor = MatiksOnLime)
            ) {
                Text("JOIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MatiksTextSecondary)
            }
        }
    )
}
