package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameCategory(val label: String, val accentHex: Long) {
    MATH("MATH", 0xFFFFD60A),
    MEMORY("MEMORY", 0xFF38BDF8),
    PUZZLE("PUZZLE", 0xFF22C55E),
    STRATEGY("STRATEGY", 0xFFF43F5E);

    companion object {
        fun fromRaw(raw: String): GameCategory =
            entries.firstOrNull { it.name == raw } ?: MATH
    }
}

enum class GameMode(
    val title: String,
    val subtitle: String,
    val category: GameCategory,
    val durationSeconds: Int,
    val badge: String,
    val howToPlay: List<String>
) {
    SPRINT(
        title = "SPRINT DUELS",
        subtitle = "RACE TO SOLVE THE MOST IN 1 MINUTE",
        category = GameCategory.MATH,
        durationSeconds = 60,
        badge = "1 MIN DUEL",
        howToPlay = listOf(
            "Solve rapid-fire arithmetic problems stacked vertically.",
            "Answers auto-submit as soon as the exact digits match, or tap GO.",
            "Build answer streaks for bonus accuracy XP and outscore your rival."
        )
    ),
    ABILITY(
        title = "ABILITY DUELS",
        subtitle = "SPEED MEETS FULL MATH SKILLSET",
        category = GameCategory.MATH,
        durationSeconds = 60,
        badge = "1 MIN DUEL",
        howToPlay = listOf(
            "Tackle missing operands, percentages, squares, and multi-step ops.",
            "Think fast and lock in your numeric answer before your opponent.",
            "Higher difficulty rounds award boosted rating points."
        )
    ),
    FASTEST_FINGERS(
        title = "FASTEST FINGERS",
        subtitle = "BE THE FIRST TO TAP EACH ANSWER",
        category = GameCategory.MATH,
        durationSeconds = 60,
        badge = "1 MIN DUEL",
        howToPlay = listOf(
            "Pick the right option from 4 choices in split-second rounds.",
            "Speed and precision beat hesitation—mistakes cost a brief freeze.",
            "Chain fast correct taps to outrun your opponent."
        )
    ),
    FLASH_ANZAN(
        title = "FLASH ANZAN",
        subtitle = "NUMBERS FLASH, SUM THEM WITH SPEED",
        category = GameCategory.MATH,
        durationSeconds = 60,
        badge = "MENTAL",
        howToPlay = listOf(
            "Watch signed numbers flash rapidly one by one on screen.",
            "Keep a running mental total as each number appears.",
            "Enter the final sum when the sequence finishes."
        )
    ),
    MIND_SNAP(
        title = "MIND SNAP",
        subtitle = "MEMORIZE THE GLOWING GRID PATTERN",
        category = GameCategory.MEMORY,
        durationSeconds = 60,
        badge = "1 MIN DUEL",
        howToPlay = listOf(
            "Cyan tiles illuminate briefly on the grid—lock the pattern in memory.",
            "Once tiles turn dark, tap every tile that was illuminated.",
            "Clear rounds cleanly to escalate grid density and score big."
        )
    ),
    KEN_KEN(
        title = "KENKEN 4×4",
        subtitle = "LATIN SQUARE ARITHMETIC CAGE SHOWDOWN",
        category = GameCategory.PUZZLE,
        durationSeconds = 90,
        badge = "90S PUZZLE",
        howToPlay = listOf(
            "Fill the 4×4 grid with digits 1–4 so no digit repeats in any row or column.",
            "Each highlighted cage shows a target number and operator (e.g. 6×, 3-).",
            "Tap a cell and select a digit to complete boards within the clock."
        )
    ),
    GRAVITY_BALANCE(
        title = "GRAVITY BALANCE",
        subtitle = "PHYSICS TORQUE & MASS EQUILIBRIUM",
        category = GameCategory.PUZZLE,
        durationSeconds = 75,
        badge = "PHYSICS",
        howToPlay = listOf(
            "Observe the anchor masses creating torque on the fulcrum beam.",
            "Select a mass block from the tray and tap a beam slot to place it.",
            "Achieve zero net torque (Σ m × distance = 0) to balance the beam!"
        )
    ),
    OPERATOR_BLITZ(
        title = "OPERATOR BLITZ",
        subtitle = "CHAIN OPERATORS TO HIT THE TARGET",
        category = GameCategory.STRATEGY,
        durationSeconds = 60,
        badge = "LOGIC",
        howToPlay = listOf(
            "Inspect the numbers and target output shown on the equation rail.",
            "Tap operators (+, −, ×, ÷) to fill each blank slot left-to-right.",
            "Solve as many logic chains as possible before time expires."
        )
    ),
    DAILY_CHALLENGE(
        title = "DAILY GAUNTLET",
        subtitle = "7 MIXED MATH, MEMORY & PHYSICS ROUNDS",
        category = GameCategory.MATH,
        durationSeconds = 120,
        badge = "DAILY 0/7",
        howToPlay = listOf(
            "Complete 7 curated challenges mixing Sprint, Memory, Physics, and Logic.",
            "Every solved stage updates your Daily Challenge tracker toward 7/7.",
            "Earn bonus Pi-Coins, XP, and keep your daily streak alive."
        )
    );

    companion object {
        fun fromRaw(raw: String): GameMode =
            entries.firstOrNull { it.name == raw } ?: SPRINT
    }
}

enum class BoardCategory(val label: String) {
    OVERALL("OVERALL"),
    MATH("MATH"),
    MEMORY("MEMORY"),
    PUZZLE("PUZZLE"),
    STRATEGY("STRATEGY");

    companion object {
        fun fromRaw(raw: String): BoardCategory =
            entries.firstOrNull { it.name == raw } ?: OVERALL
    }
}

enum class RankTier(val title: String, val minElo: Int, val colorHex: Long) {
    BRONZE("BRONZE", 0, 0xFFCD7F32),
    SILVER("SILVER", 1050, 0xFFC0C0C0),
    GOLD("GOLD", 1200, 0xFFFFD60A),
    PLATINUM("PLATINUM", 1400, 0xFF38BDF8),
    APEX("APEX", 1600, 0xFFB8FF3B);

    companion object {
        fun fromElo(elo: Int, totalDuels: Int): Pair<String, Long> {
            if (totalDuels < 5) return "UNRANKED" to 0xFF9E9E9E
            val tier = entries.lastOrNull { elo >= it.minElo } ?: BRONZE
            return tier.title to tier.colorHex
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val avatarIndex: Int = 0,
    val mathElo: Int = 1000,
    val memoryElo: Int = 1000,
    val puzzleElo: Int = 1000,
    val strategyElo: Int = 1000,
    val totalXp: Int = 0,
    val piCoins: Int = 250,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val totalDuels: Int = 0,
    val totalWins: Int = 0,
    val dailySolvedCount: Int = 0,
    val lastDailyDate: String = "",
    val acceptedTerms: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun eloFor(category: GameCategory): Int = when (category) {
        GameCategory.MATH -> mathElo
        GameCategory.MEMORY -> memoryElo
        GameCategory.PUZZLE -> puzzleElo
        GameCategory.STRATEGY -> strategyElo
    }

    fun overallElo(): Int = (mathElo + memoryElo + puzzleElo + strategyElo) / 4
}

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val mode: String = GameMode.SPRINT.name,
    val category: String = GameCategory.MATH.name,
    val playerScore: Int = 0,
    val opponentScore: Int = 0,
    val opponentName: String = "",
    val eloBefore: Int = 1000,
    val eloAfter: Int = 1000,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    val won: Boolean = false,
    val accuracyPercent: Int = 100,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestProgress(
    @DocumentId val id: String = "",
    val questKey: String = "",
    val title: String = "",
    val category: String = "ANY",
    val progress: Int = 0,
    val target: Int = 1,
    val rewardCoins: Int = 30,
    val rewardXp: Int = 40,
    val claimed: Boolean = false,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomBoard(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val category: String = BoardCategory.OVERALL.name,
    val publicBoard: Boolean = false,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val avatarIndex: Int = 0,
    val mathElo: Int = 1000,
    val memoryElo: Int = 1000,
    val puzzleElo: Int = 1000,
    val strategyElo: Int = 1000,
    val totalXp: Int = 0,
    val totalWins: Int = 0,
    val publicBoard: Boolean = false,
    val boardMemberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun scoreFor(category: BoardCategory): Int = when (category) {
        BoardCategory.OVERALL -> (mathElo + memoryElo + puzzleElo + strategyElo) / 4
        BoardCategory.MATH -> mathElo
        BoardCategory.MEMORY -> memoryElo
        BoardCategory.PUZZLE -> puzzleElo
        BoardCategory.STRATEGY -> strategyElo
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
