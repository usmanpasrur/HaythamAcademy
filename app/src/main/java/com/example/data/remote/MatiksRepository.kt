package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.BoardCategory
import com.example.data.model.CustomBoard
import com.example.data.model.GameCategory
import com.example.data.model.GameMode
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRecord
import com.example.data.model.QuestProgress
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MatiksRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val GLOBAL_BOARD_ID = "global_arena"
        const val GLOBAL_INVITE_CODE = "MATIKSGLOBAL"
        private val USERNAME_REGEX = Regex("^[a-zA-Z0-9_]{3,24}$")
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        if (userId.isBlank()) return flow { emit(null) }
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        val path = "users/$userId/match_history"
        return db.collection("users").document(userId)
            .collection("match_history")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(MatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeQuests(userId: String): Flow<List<QuestProgress>> {
        if (userId.isBlank()) return flow { emit(emptyList()) }
        val path = "users/$userId/quests"
        return db.collection("users").document(userId)
            .collection("quests")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(QuestProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeAvailableBoards(userId: String): Flow<List<CustomBoard>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val publicFlow = db.collection("custom_boards")
            .whereEqualTo("publicBoard", true)
            .snapshots()
            .map { it.toObjects(CustomBoard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

        val memberFlow = db.collection("custom_boards")
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { it.toObjects(CustomBoard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

        emitAll(
            combine(publicFlow, memberFlow) { publicBoards, memberBoards ->
                val merged = LinkedHashMap<String, CustomBoard>()
                publicBoards.forEach { merged[it.id] = it }
                memberBoards.forEach { merged[it.id] = it }
                merged.values.sortedWith(
                    compareByDescending<CustomBoard> { it.id == GLOBAL_BOARD_ID }
                        .thenByDescending { it.publicBoard }
                        .thenBy { it.name.lowercase() }
                )
            }.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, "custom_boards")
                }
                throw error
            }
        )
    }

    fun observeBoardEntries(board: CustomBoard, userId: String): Flow<List<LeaderboardEntry>> = flow {
        if (userId.isBlank() || board.id.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val entriesCollection = db.collection("custom_boards").document(board.id).collection("entries")
        val query = if (board.publicBoard) {
            entriesCollection.whereEqualTo("publicBoard", true)
        } else {
            entriesCollection.whereArrayContains("boardMemberUids", userId)
        }
        val category = BoardCategory.fromRaw(board.category)
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.scoreFor(category) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, "custom_boards/${board.id}/entries")
                    }
                    throw error
                }
        )
    }

    suspend fun createUserProfile(
        username: String,
        displayName: String,
        avatarIndex: Int
    ): Result<Unit> {
        val cleanUsername = username.trim().replace("@", "")
        var docPath = "users"
        return try {
            val uid = requireUserId()
            require(USERNAME_REGEX.matches(cleanUsername)) {
                "Username must be 3-24 characters using letters, numbers, or underscores."
            }
            val safeDisplayName = displayName.trim().ifBlank { cleanUsername }.take(40)
            val safeAvatar = avatarIndex.coerceIn(0, 5)
            val today = todayDateKey()
            docPath = "users/$uid"

            val payload = mapOf(
                "userId" to uid,
                "username" to cleanUsername,
                "displayName" to safeDisplayName,
                "avatarIndex" to safeAvatar,
                "mathElo" to 1000,
                "memoryElo" to 1000,
                "puzzleElo" to 1000,
                "strategyElo" to 1000,
                "totalXp" to 0,
                "piCoins" to 250,
                "currentStreak" to 0,
                "maxStreak" to 0,
                "totalDuels" to 0,
                "totalWins" to 0,
                "dailySolvedCount" to 0,
                "lastDailyDate" to today,
                "acceptedTerms" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(payload).await()

            seedTodayQuestsIfNeeded(uid)
            ensureGlobalBoardAndSyncEntry(
                uid = uid,
                username = cleanUsername,
                avatarIndex = safeAvatar,
                mathElo = 1000,
                memoryElo = 1000,
                puzzleElo = 1000,
                strategyElo = 1000,
                totalXp = 0,
                totalWins = 0
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileIdentity(
        username: String,
        displayName: String,
        avatarIndex: Int
    ): Result<Unit> {
        val cleanUsername = username.trim().replace("@", "")
        var docPath = "users"
        return try {
            val uid = requireUserId()
            require(USERNAME_REGEX.matches(cleanUsername)) {
                "Username must be 3-24 characters using letters, numbers, or underscores."
            }
            val safeDisplayName = displayName.trim().ifBlank { cleanUsername }.take(40)
            val safeAvatar = avatarIndex.coerceIn(0, 5)
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "username" to cleanUsername,
                    "displayName" to safeDisplayName,
                    "avatarIndex" to safeAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Sync public global entry username/avatar if exists
            val globalEntryRef = db.collection("custom_boards")
                .document(GLOBAL_BOARD_ID)
                .collection("entries")
                .document(uid)
            val entrySnap = globalEntryRef.get().await()
            if (entrySnap.exists()) {
                globalEntryRef.update(
                    mapOf(
                        "username" to cleanUsername,
                        "avatarIndex" to safeAvatar,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedTodayQuestsIfNeeded(userId: String): Result<Unit> {
        var docPath = "users/$userId/quests"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val today = todayDateKey()
            val questsRef = db.collection("users").document(uid).collection("quests")
            val existing = questsRef.get().await()
            val existingByKey = existing.documents.associateBy { it.getString("questKey") ?: it.id }

            val templates = listOf(
                QuestTemplate("quest_sprint_1", "Play 1 Sprint Duel", GameCategory.MATH.name, 1, 30, 40),
                QuestTemplate("quest_memory_1", "Play 1 Mind Snap Duel", GameCategory.MEMORY.name, 1, 35, 50),
                QuestTemplate("quest_puzzle_1", "Solve 1 Physics or KenKen Duel", GameCategory.PUZZLE.name, 1, 45, 60),
                QuestTemplate("quest_win_2", "Win 2 Arena Duels", "ANY", 2, 75, 100)
            )

            for (template in templates) {
                val snap = existingByKey[template.key]
                val existingDate = snap?.getString("dateKey")
                if (snap == null) {
                    val docRef = questsRef.document(template.key)
                    docPath = docRef.path
                    docRef.set(
                        mapOf(
                            "questKey" to template.key,
                            "title" to template.title,
                            "category" to template.category,
                            "progress" to 0,
                            "target" to template.target,
                            "rewardCoins" to template.rewardCoins,
                            "rewardXp" to template.rewardXp,
                            "claimed" to false,
                            "dateKey" to today,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else if (existingDate != today) {
                    val docRef = questsRef.document(snap.id)
                    docPath = docRef.path
                    docRef.update(
                        mapOf(
                            "progress" to 0,
                            "claimed" to false,
                            "dateKey" to today,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimQuestReward(quest: QuestProgress): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            require(quest.id.isNotBlank()) { "Quest ID required" }
            require(!quest.claimed && quest.progress >= quest.target) { "Quest not ready to claim" }
            val questRef = db.collection("users").document(uid).collection("quests").document(quest.id)
            docPath = questRef.path
            questRef.update(
                mapOf(
                    "claimed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "piCoins" to FieldValue.increment(quest.rewardCoins.toLong()),
                    "totalXp" to FieldValue.increment(quest.rewardXp.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        profile: UserProfile,
        mode: GameMode,
        playerScore: Int,
        opponentScore: Int,
        opponentName: String,
        accuracyPercent: Int,
        dailyRoundsCleared: Int = 0
    ): Result<MatchOutcomeSummary> {
        var docPath = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Profile UID mismatch." }

            val won = playerScore >= opponentScore
            val eloBefore = profile.eloFor(mode.category)
            val eloDelta = when {
                mode == GameMode.DAILY_CHALLENGE -> if (dailyRoundsCleared >= 4) 12 else 4
                won -> (8 + (playerScore - opponentScore).coerceAtMost(14))
                else -> -(4 + (opponentScore - playerScore).coerceAtMost(8))
            }
            val eloAfter = (eloBefore + eloDelta).coerceIn(100, 5000)
            val xpEarned = (20 + playerScore * 3 + if (won) 25 else 5).coerceIn(10, 500)
            val coinsEarned = (10 + if (won) 20 else 5 + dailyRoundsCleared * 5).coerceIn(5, 300)

            val newStreak = if (won) profile.currentStreak + 1 else 0
            val newMaxStreak = maxOf(profile.maxStreak, newStreak)
            val today = todayDateKey()
            val prevDaily = if (profile.lastDailyDate == today) profile.dailySolvedCount else 0
            val newDaily = if (mode == GameMode.DAILY_CHALLENGE) {
                (prevDaily + dailyRoundsCleared).coerceIn(0, 7)
            } else {
                (prevDaily + if (won) 1 else 0).coerceIn(0, 7)
            }

            val newMathElo = if (mode.category == GameCategory.MATH) eloAfter else profile.mathElo
            val newMemoryElo = if (mode.category == GameCategory.MEMORY) eloAfter else profile.memoryElo
            val newPuzzleElo = if (mode.category == GameCategory.PUZZLE) eloAfter else profile.puzzleElo
            val newStrategyElo = if (mode.category == GameCategory.STRATEGY) eloAfter else profile.strategyElo
            val newTotalXp = profile.totalXp + xpEarned
            val newPiCoins = profile.piCoins + coinsEarned
            val newTotalDuels = profile.totalDuels + 1
            val newTotalWins = profile.totalWins + if (won) 1 else 0

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "mathElo" to newMathElo,
                    "memoryElo" to newMemoryElo,
                    "puzzleElo" to newPuzzleElo,
                    "strategyElo" to newStrategyElo,
                    "totalXp" to newTotalXp,
                    "piCoins" to newPiCoins,
                    "currentStreak" to newStreak,
                    "maxStreak" to newMaxStreak,
                    "totalDuels" to newTotalDuels,
                    "totalWins" to newTotalWins,
                    "dailySolvedCount" to newDaily,
                    "lastDailyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val matchRef = userRef.collection("match_history").document()
            docPath = matchRef.path
            matchRef.set(
                mapOf(
                    "mode" to mode.name,
                    "category" to mode.category.name,
                    "playerScore" to playerScore.coerceAtLeast(0),
                    "opponentScore" to opponentScore.coerceAtLeast(0),
                    "opponentName" to opponentName.take(40).ifBlank { "Arena Bot" },
                    "eloBefore" to eloBefore,
                    "eloAfter" to eloAfter,
                    "xpEarned" to xpEarned,
                    "coinsEarned" to coinsEarned,
                    "won" to won,
                    "accuracyPercent" to accuracyPercent.coerceIn(0, 100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Advance matching quests
            val questsSnap = userRef.collection("quests").get().await()
            for (qDoc in questsSnap.documents) {
                val questKey = qDoc.getString("questKey") ?: continue
                val currentProg = (qDoc.getLong("progress") ?: 0L).toInt()
                val target = (qDoc.getLong("target") ?: 1L).toInt()
                val increment = when (questKey) {
                    "quest_sprint_1" -> if (mode == GameMode.SPRINT) 1 else 0
                    "quest_memory_1" -> if (mode == GameMode.MIND_SNAP) 1 else 0
                    "quest_puzzle_1" -> if (mode == GameMode.KEN_KEN || mode == GameMode.GRAVITY_BALANCE) 1 else 0
                    "quest_win_2" -> if (won) 1 else 0
                    else -> 0
                }
                if (increment > 0 && currentProg < target) {
                    qDoc.reference.update(
                        mapOf(
                            "progress" to (currentProg + increment).coerceAtMost(target),
                            "dateKey" to today,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Update leaderboard entries across Global + joined custom boards
            ensureGlobalBoardAndSyncEntry(
                uid = uid,
                username = profile.username,
                avatarIndex = profile.avatarIndex,
                mathElo = newMathElo,
                memoryElo = newMemoryElo,
                puzzleElo = newPuzzleElo,
                strategyElo = newStrategyElo,
                totalXp = newTotalXp,
                totalWins = newTotalWins
            )

            val memberBoards = db.collection("custom_boards")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            for (boardDoc in memberBoards.documents) {
                if (boardDoc.id == GLOBAL_BOARD_ID) continue
                val board = boardDoc.toObject(CustomBoard::class.java) ?: continue
                upsertBoardEntry(
                    boardId = boardDoc.id,
                    publicBoard = board.publicBoard,
                    memberUids = board.memberUids.ifEmpty { listOf(uid) },
                    uid = uid,
                    username = profile.username,
                    avatarIndex = profile.avatarIndex,
                    mathElo = newMathElo,
                    memoryElo = newMemoryElo,
                    puzzleElo = newPuzzleElo,
                    strategyElo = newStrategyElo,
                    totalXp = newTotalXp,
                    totalWins = newTotalWins
                )
            }

            Result.success(
                MatchOutcomeSummary(
                    won = won,
                    eloBefore = eloBefore,
                    eloAfter = eloAfter,
                    eloDelta = eloAfter - eloBefore,
                    xpEarned = xpEarned,
                    coinsEarned = coinsEarned
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun ensureGlobalBoardAndSyncEntry(
        uid: String,
        username: String,
        avatarIndex: Int,
        mathElo: Int,
        memoryElo: Int,
        puzzleElo: Int,
        strategyElo: Int,
        totalXp: Int,
        totalWins: Int
    ): Result<Unit> {
        var docPath = "custom_boards/$GLOBAL_BOARD_ID"
        return try {
            val boardRef = db.collection("custom_boards").document(GLOBAL_BOARD_ID)
            val boardSnap = boardRef.get().await()
            if (!boardSnap.exists()) {
                boardRef.set(
                    mapOf(
                        "ownerId" to uid,
                        "name" to "Global Matiks Arena",
                        "inviteCode" to GLOBAL_INVITE_CODE,
                        "category" to BoardCategory.OVERALL.name,
                        "publicBoard" to true,
                        "memberUids" to listOf(uid),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            docPath = "custom_boards/$GLOBAL_BOARD_ID/entries/$uid"
            upsertBoardEntry(
                boardId = GLOBAL_BOARD_ID,
                publicBoard = true,
                memberUids = listOf(uid),
                uid = uid,
                username = username,
                avatarIndex = avatarIndex,
                mathElo = mathElo,
                memoryElo = memoryElo,
                puzzleElo = puzzleElo,
                strategyElo = strategyElo,
                totalXp = totalXp,
                totalWins = totalWins
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun upsertBoardEntry(
        boardId: String,
        publicBoard: Boolean,
        memberUids: List<String>,
        uid: String,
        username: String,
        avatarIndex: Int,
        mathElo: Int,
        memoryElo: Int,
        puzzleElo: Int,
        strategyElo: Int,
        totalXp: Int,
        totalWins: Int
    ) {
        val entryRef = db.collection("custom_boards")
            .document(boardId)
            .collection("entries")
            .document(uid)
        val snap = entryRef.get().await()
        if (!snap.exists()) {
            entryRef.set(
                mapOf(
                    "userId" to uid,
                    "username" to username,
                    "avatarIndex" to avatarIndex,
                    "mathElo" to mathElo,
                    "memoryElo" to memoryElo,
                    "puzzleElo" to puzzleElo,
                    "strategyElo" to strategyElo,
                    "totalXp" to totalXp,
                    "totalWins" to totalWins,
                    "publicBoard" to publicBoard,
                    "boardMemberUids" to memberUids.distinct().take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            entryRef.update(
                mapOf(
                    "username" to username,
                    "avatarIndex" to avatarIndex,
                    "mathElo" to mathElo,
                    "memoryElo" to memoryElo,
                    "puzzleElo" to puzzleElo,
                    "strategyElo" to strategyElo,
                    "totalXp" to totalXp,
                    "totalWins" to totalWins,
                    "boardMemberUids" to memberUids.distinct().take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun createCustomBoard(
        profile: UserProfile,
        name: String,
        category: BoardCategory,
        isPublic: Boolean
    ): Result<CustomBoard> {
        val cleanName = name.trim()
        var docPath = "custom_boards"
        return try {
            val uid = requireUserId()
            require(cleanName.length in 2..40) { "Board name must be 2 to 40 characters." }

            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val inviteCode = buildString {
                repeat(6) { append(chars.random()) }
            }
            val boardRef = db.collection("custom_boards").document()
            docPath = boardRef.path
            boardRef.set(
                mapOf(
                    "ownerId" to uid,
                    "name" to cleanName,
                    "inviteCode" to inviteCode,
                    "category" to category.name,
                    "publicBoard" to isPublic,
                    "memberUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val inviteRef = db.collection("board_invites").document(inviteCode)
            docPath = inviteRef.path
            inviteRef.set(
                mapOf(
                    "boardId" to boardRef.id,
                    "ownerId" to uid,
                    "boardName" to cleanName,
                    "category" to category.name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            upsertBoardEntry(
                boardId = boardRef.id,
                publicBoard = isPublic,
                memberUids = listOf(uid),
                uid = uid,
                username = profile.username,
                avatarIndex = profile.avatarIndex,
                mathElo = profile.mathElo,
                memoryElo = profile.memoryElo,
                puzzleElo = profile.puzzleElo,
                strategyElo = profile.strategyElo,
                totalXp = profile.totalXp,
                totalWins = profile.totalWins
            )

            val created = boardRef.get().await()
                .toObject(CustomBoard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: CustomBoard(
                    id = boardRef.id,
                    ownerId = uid,
                    name = cleanName,
                    inviteCode = inviteCode,
                    category = category.name,
                    publicBoard = isPublic,
                    memberUids = listOf(uid)
                )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinCustomBoardByCode(
        profile: UserProfile,
        rawCode: String
    ): Result<CustomBoard> {
        val code = rawCode.trim().uppercase(Locale.US)
        var docPath = "board_invites/$code"
        return try {
            val uid = requireUserId()
            require(code.length in 4..16 && code.matches(Regex("^[A-Z0-9\\-]+$"))) {
                "Enter a valid 6-character board invite code."
            }
            val inviteSnap = db.collection("board_invites").document(code).get().await()
            if (!inviteSnap.exists()) {
                return Result.failure(IllegalArgumentException("No leaderboard found for code $code."))
            }
            val boardId = inviteSnap.getString("boardId")
                ?: return Result.failure(IllegalStateException("Invalid invite record."))

            val boardRef = db.collection("custom_boards").document(boardId)
            docPath = boardRef.path
            boardRef.update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val boardSnap = boardRef.get().await()
            val board = boardSnap.toObject(CustomBoard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to load joined board."))

            // Sync current user onto board entries
            upsertBoardEntry(
                boardId = board.id,
                publicBoard = board.publicBoard,
                memberUids = board.memberUids,
                uid = uid,
                username = profile.username,
                avatarIndex = profile.avatarIndex,
                mathElo = profile.mathElo,
                memoryElo = profile.memoryElo,
                puzzleElo = profile.puzzleElo,
                strategyElo = profile.strategyElo,
                totalXp = profile.totalXp,
                totalWins = profile.totalWins
            )

            // Sync new memberUid onto existing members' entries so queries immediately reflect all players
            for (memberId in board.memberUids) {
                if (memberId != uid) {
                    val memberEntryRef = boardRef.collection("entries").document(memberId)
                    val memberEntrySnap = memberEntryRef.get().await()
                    if (memberEntrySnap.exists()) {
                        memberEntryRef.update(
                            mapOf(
                                "boardMemberUids" to board.memberUids.distinct().take(50),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            Result.success(board)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private data class QuestTemplate(
        val key: String,
        val title: String,
        val category: String,
        val target: Int,
        val rewardCoins: Int,
        val rewardXp: Int
    )
}

data class MatchOutcomeSummary(
    val won: Boolean,
    val eloBefore: Int,
    val eloAfter: Int,
    val eloDelta: Int,
    val xpEarned: Int,
    val coinsEarned: Int
)
