package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.remote.MatiksRepository
import com.example.ui.arena.ArenaScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.OnboardingScreen
import com.example.ui.auth.signOut
import com.example.ui.duel.DuelLobbyScreen
import com.example.ui.duel.DuelPlayScreen
import com.example.ui.duel.DuelViewModel
import com.example.ui.leaderboard.LeaderboardScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.quests.QuestsScreen
import com.example.ui.theme.MatiksBg
import com.example.ui.theme.MatiksLime
import com.example.ui.theme.MatiksOnLime
import com.example.ui.theme.MatiksSurface
import com.example.ui.theme.MatiksTextPrimary
import com.example.ui.theme.MatiksTextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val ARENA = "arena"
    const val QUESTS = "quests"
    const val COMPETE = "compete"
    const val PROFILE = "profile"
    const val DUEL_LOBBY = "duel_lobby/{mode}"
    const val DUEL_PLAY = "duel_play/{mode}"

    fun duelLobby(mode: GameMode) = "duel_lobby/${mode.name}"
    fun duelPlay(mode: GameMode) = "duel_play/${mode.name}"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val PrimaryTabs = listOf(
    NavTab(Routes.ARENA, "ARENA", Icons.Filled.Bolt, Icons.Outlined.Bolt),
    NavTab(Routes.QUESTS, "QUESTS", Icons.Filled.Shield, Icons.Outlined.Shield),
    NavTab(Routes.COMPETE, "COMPETE", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavTab(Routes.PROFILE, "PROFILE", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun MatiksApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedMatiksShell(
                currentUserId = user.uid,
                suggestedName = user.displayName ?: user.email?.substringBefore("@") ?: "Player"
            )
        }
    }
}

@Composable
private fun AuthenticatedMatiksShell(
    currentUserId: String,
    suggestedName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MatiksViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MatiksViewModel(MatiksRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val actionLoading by viewModel.actionLoading.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val actionBanner by viewModel.actionBanner.collectAsStateWithLifecycle()

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MatiksBg),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MatiksLime)
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MatiksBg)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pState.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MatiksTextPrimary
                )
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                OnboardingScreen(
                    suggestedName = suggestedName,
                    isSubmitting = actionLoading,
                    errorMessage = actionError,
                    onCompleteSetup = viewModel::completeOnboarding
                )
            } else {
                MainNavHostShell(
                    currentUserId = currentUserId,
                    profile = profile,
                    viewModel = viewModel,
                    actionBanner = actionBanner,
                    actionError = actionError,
                    onSignOut = {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun MainNavHostShell(
    currentUserId: String,
    profile: UserProfile,
    viewModel: MatiksViewModel,
    actionBanner: String?,
    actionError: String?,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val matchHistoryState by viewModel.matchHistoryState.collectAsStateWithLifecycle()
    val questsState by viewModel.questsState.collectAsStateWithLifecycle()
    val boardsState by viewModel.boardsState.collectAsStateWithLifecycle()
    val selectedBoardId by viewModel.selectedBoardId.collectAsStateWithLifecycle()
    val entriesState by viewModel.selectedBoardEntriesState.collectAsStateWithLifecycle()
    val actionLoading by viewModel.actionLoading.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionBanner, actionError) {
        val msg = actionBanner ?: actionError
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val isFullScreenDuel = currentRoute?.startsWith("duel_") == true

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MatiksBg)
    ) {
        val useNavRail = maxWidth >= 700.dp
        val isWideArena = maxWidth >= 900.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MatiksBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail && !isFullScreenDuel) {
                    NavigationBar(
                        containerColor = MatiksSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        PrimaryTabs.forEach { tab ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MatiksOnLime,
                                    selectedTextColor = MatiksLime,
                                    indicatorColor = MatiksLime,
                                    unselectedIconColor = MatiksTextSecondary,
                                    unselectedTextColor = MatiksTextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && !isFullScreenDuel) {
                    NavigationRail(
                        containerColor = MatiksSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            PrimaryTabs.forEach { tab ->
                                val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MatiksOnLime,
                                        selectedTextColor = MatiksLime,
                                        indicatorColor = MatiksLime,
                                        unselectedIconColor = MatiksTextSecondary,
                                        unselectedTextColor = MatiksTextSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.ARENA,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.ARENA) {
                        val quests = (questsState as? UiState.Success)?.data.orEmpty()
                        ArenaScreen(
                            profile = profile,
                            todayDateKey = viewModel.todayDateKey(),
                            quests = quests,
                            isWideLayout = isWideArena,
                            onSelectMode = { mode -> navController.navigate(Routes.duelLobby(mode)) },
                            onOpenQuestsTab = {
                                navController.navigate(Routes.QUESTS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onClaimQuest = viewModel::claimQuest
                        )
                    }

                    composable(Routes.QUESTS) {
                        val quests = (questsState as? UiState.Success)?.data.orEmpty()
                        QuestsScreen(
                            profile = profile,
                            todayDateKey = viewModel.todayDateKey(),
                            quests = quests,
                            onStartDailyGauntlet = {
                                navController.navigate(Routes.duelLobby(GameMode.DAILY_CHALLENGE))
                            },
                            onPlayQuestCategory = { catRaw ->
                                val mode = when (catRaw) {
                                    "MEMORY" -> GameMode.MIND_SNAP
                                    "PUZZLE" -> GameMode.GRAVITY_BALANCE
                                    "STRATEGY" -> GameMode.OPERATOR_BLITZ
                                    else -> GameMode.SPRINT
                                }
                                navController.navigate(Routes.duelLobby(mode))
                            },
                            onClaimQuest = viewModel::claimQuest
                        )
                    }

                    composable(Routes.COMPETE) {
                        LeaderboardScreen(
                            profile = profile,
                            boardsState = boardsState,
                            selectedBoardId = selectedBoardId,
                            entriesState = entriesState,
                            isActionLoading = actionLoading,
                            onSelectBoard = viewModel::selectBoard,
                            onCreateBoard = { name, cat, isPublic ->
                                viewModel.createCustomBoard(profile, name, cat, isPublic)
                            },
                            onJoinBoard = { code ->
                                viewModel.joinCustomBoard(profile, code)
                            }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            profile = profile,
                            matchHistoryState = matchHistoryState,
                            onUpdateIdentity = viewModel::updateProfileIdentity,
                            onSignOut = onSignOut
                        )
                    }

                    composable(Routes.DUEL_LOBBY) { backStackEntry ->
                        val modeRaw = backStackEntry.arguments?.getString("mode") ?: GameMode.SPRINT.name
                        val mode = GameMode.fromRaw(modeRaw)
                        DuelLobbyScreen(
                            mode = mode,
                            profile = profile,
                            onBack = { navController.popBackStack() },
                            onStartDuel = {
                                navController.navigate(Routes.duelPlay(mode)) {
                                    popUpTo(Routes.duelLobby(mode)) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Routes.DUEL_PLAY) { backStackEntry ->
                        val modeRaw = backStackEntry.arguments?.getString("mode") ?: GameMode.SPRINT.name
                        val mode = GameMode.fromRaw(modeRaw)
                        val duelViewModel: DuelViewModel = viewModel(
                            key = "${currentUserId}_${mode.name}_${backStackEntry.id}",
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val dbId = app.getString(R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(dbId)
                                    DuelViewModel(MatiksRepository(db), mode, profile)
                                }
                            }
                        )
                        DuelPlayScreen(
                            viewModel = duelViewModel,
                            profile = profile,
                            onExitToArena = {
                                navController.popBackStack(Routes.ARENA, inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}
