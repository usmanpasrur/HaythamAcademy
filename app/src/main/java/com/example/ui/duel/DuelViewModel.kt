package com.example.ui.duel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.GameMode
import com.example.data.model.UserProfile
import com.example.data.remote.MatchOutcomeSummary
import com.example.data.remote.MatiksRepository
import com.example.game.BeamMass
import com.example.game.ChoiceProblem
import com.example.game.FlashAnzanPuzzle
import com.example.game.GravityBalancePuzzle
import com.example.game.KenKenPuzzle
import com.example.game.MathProblem
import com.example.game.MindSnapPuzzle
import com.example.game.OperatorBlitzPuzzle
import com.example.game.PuzzleGenerators
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class DuelPhase {
    COUNTDOWN,
    PLAYING,
    CALCULATING,
    RESULT
}

data class DuelUiState(
    val mode: GameMode = GameMode.SPRINT,
    val phase: DuelPhase = DuelPhase.COUNTDOWN,
    val countdownSeconds: Int = 3,
    val remainingSeconds: Int = 60,
    val playerScore: Int = 0,
    val opponentScore: Int = 0,
    val opponentName: String = "duartehavlik",
    val opponentElo: Int = 1002,
    val opponentAvatarIndex: Int = 1,
    val attempts: Int = 0,
    val correctCount: Int = 0,
    val streak: Int = 0,
    val feedbackFlash: Boolean? = null, // true = correct green, false = wrong coral

    // Numeric input state (Sprint, Ability, Flash Anzan)
    val typedAnswer: String = "",
    val mathProblem: MathProblem? = null,

    // Fastest Fingers
    val choiceProblem: ChoiceProblem? = null,

    // Flash Anzan
    val flashAnzanPuzzle: FlashAnzanPuzzle? = null,
    val flashStepIndex: Int = -1, // -1 = ready, 0..N-1 = showing number, N = awaiting input

    // Mind Snap
    val mindSnapPuzzle: MindSnapPuzzle? = null,
    val mindSnapRevealing: Boolean = true,
    val mindSnapSelected: Set<Int> = emptySet(),
    val mindSnapWrongCell: Int? = null,

    // KenKen
    val kenKenPuzzle: KenKenPuzzle? = null,
    val kenKenValues: List<Int> = List(16) { 0 },
    val kenKenSelectedCell: Int = 0,

    // Gravity Balance Physics
    val gravityPuzzle: GravityBalancePuzzle? = null,
    val gravityPlacedMasses: List<BeamMass> = emptyList(),
    val gravityTrayMasses: List<BeamMass> = emptyList(),
    val gravitySelectedTrayId: Int? = null,

    // Operator Blitz
    val operatorPuzzle: OperatorBlitzPuzzle? = null,
    val operatorSlots: List<Char?> = emptyList(),

    // Daily Gauntlet (7 curated stages)
    val dailyStageIndex: Int = 0,
    val dailySubMode: GameMode = GameMode.SPRINT,

    // Result summary
    val isSavingResult: Boolean = false,
    val outcomeSummary: MatchOutcomeSummary? = null,
    val saveError: String? = null
)

class DuelViewModel(
    private val repository: MatiksRepository,
    private val initialMode: GameMode,
    private val profile: UserProfile
) : ViewModel() {

    private val _uiState = MutableStateFlow(DuelUiState())
    val uiState: StateFlow<DuelUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var flashJob: Job? = null

    private val botHandles = listOf(
        "duartehavlik" to 1,
        "khush_math" to 3,
        "vedant_pi" to 2,
        "shasvi_blitz" to 4,
        "akk15_apex" to 5
    )

    init {
        startNewMatch(initialMode)
    }

    fun startNewMatch(mode: GameMode = _uiState.value.mode) {
        timerJob?.cancel()
        flashJob?.cancel()

        val (botName, botAvatar) = botHandles.random()
        val baseElo = profile.eloFor(mode.category)
        val botElo = (baseElo + Random.nextInt(-28, 36)).coerceAtLeast(800)

        _uiState.value = DuelUiState(
            mode = mode,
            phase = DuelPhase.COUNTDOWN,
            countdownSeconds = 3,
            remainingSeconds = mode.durationSeconds,
            opponentName = if (mode == GameMode.DAILY_CHALLENGE) "Daily Par" else botName,
            opponentElo = botElo,
            opponentAvatarIndex = botAvatar,
            dailyStageIndex = 0,
            dailySubMode = if (mode == GameMode.DAILY_CHALLENGE) dailyStageMode(0) else mode
        )

        loadNextPuzzleForState()

        timerJob = viewModelScope.launch {
            for (c in 3 downTo 1) {
                _uiState.update { it.copy(countdownSeconds = c, phase = DuelPhase.COUNTDOWN) }
                delay(750L)
            }
            _uiState.update { it.copy(phase = DuelPhase.PLAYING) }
            triggerActiveStageAnimation()

            while (_uiState.value.remainingSeconds > 0 && _uiState.value.phase == DuelPhase.PLAYING) {
                delay(1000L)
                _uiState.update { current ->
                    val nextSec = (current.remainingSeconds - 1).coerceAtLeast(0)
                    val botScoresNow = shouldOpponentScore(current.mode, current.remainingSeconds)
                    current.copy(
                        remainingSeconds = nextSec,
                        opponentScore = current.opponentScore + if (botScoresNow) 1 else 0
                    )
                }
            }

            if (_uiState.value.phase == DuelPhase.PLAYING) {
                finishMatch()
            }
        }
    }

    private fun shouldOpponentScore(mode: GameMode, remaining: Int): Boolean {
        val paceChance = when (mode) {
            GameMode.SPRINT, GameMode.FASTEST_FINGERS -> 17
            GameMode.ABILITY, GameMode.OPERATOR_BLITZ -> 13
            GameMode.MIND_SNAP, GameMode.FLASH_ANZAN -> 10
            GameMode.GRAVITY_BALANCE -> 9
            GameMode.KEN_KEN -> 5
            GameMode.DAILY_CHALLENGE -> 6
        }
        return remaining % 2 == 0 && Random.nextInt(100) < (paceChance * 2)
    }

    private fun dailyStageMode(stage: Int): GameMode = when (stage % 7) {
        0 -> GameMode.SPRINT
        1 -> GameMode.MIND_SNAP
        2 -> GameMode.ABILITY
        3 -> GameMode.GRAVITY_BALANCE
        4 -> GameMode.FASTEST_FINGERS
        5 -> GameMode.OPERATOR_BLITZ
        else -> GameMode.SPRINT
    }

    private fun activeEngineMode(state: DuelUiState = _uiState.value): GameMode =
        if (state.mode == GameMode.DAILY_CHALLENGE) state.dailySubMode else state.mode

    private fun loadNextPuzzleForState() {
        val current = _uiState.value
        val activeMode = activeEngineMode(current)
        val diff = current.correctCount

        when (activeMode) {
            GameMode.SPRINT -> {
                _uiState.update {
                    it.copy(
                        mathProblem = PuzzleGenerators.nextSprintProblem(diff),
                        typedAnswer = ""
                    )
                }
            }
            GameMode.ABILITY -> {
                _uiState.update {
                    it.copy(
                        mathProblem = PuzzleGenerators.nextAbilityProblem(diff),
                        typedAnswer = ""
                    )
                }
            }
            GameMode.FASTEST_FINGERS -> {
                _uiState.update {
                    it.copy(choiceProblem = PuzzleGenerators.nextFastestFingers(diff))
                }
            }
            GameMode.FLASH_ANZAN -> {
                val puzzle = PuzzleGenerators.nextFlashAnzan(diff)
                _uiState.update {
                    it.copy(
                        flashAnzanPuzzle = puzzle,
                        flashStepIndex = 0,
                        typedAnswer = ""
                    )
                }
                if (current.phase == DuelPhase.PLAYING) startFlashAnzanSequence(puzzle)
            }
            GameMode.MIND_SNAP -> {
                val puzzle = PuzzleGenerators.nextMindSnap(diff)
                _uiState.update {
                    it.copy(
                        mindSnapPuzzle = puzzle,
                        mindSnapRevealing = true,
                        mindSnapSelected = emptySet(),
                        mindSnapWrongCell = null
                    )
                }
                if (current.phase == DuelPhase.PLAYING) startMindSnapReveal()
            }
            GameMode.KEN_KEN -> {
                val puzzle = PuzzleGenerators.nextKenKen4x4()
                _uiState.update {
                    it.copy(
                        kenKenPuzzle = puzzle,
                        kenKenValues = List(16) { 0 },
                        kenKenSelectedCell = 0
                    )
                }
            }
            GameMode.GRAVITY_BALANCE -> {
                val puzzle = PuzzleGenerators.nextGravityBalance(diff)
                _uiState.update {
                    it.copy(
                        gravityPuzzle = puzzle,
                        gravityPlacedMasses = puzzle.anchors,
                        gravityTrayMasses = puzzle.trayMasses,
                        gravitySelectedTrayId = puzzle.trayMasses.firstOrNull()?.id
                    )
                }
            }
            GameMode.OPERATOR_BLITZ -> {
                val puzzle = PuzzleGenerators.nextOperatorBlitz(diff)
                _uiState.update {
                    it.copy(
                        operatorPuzzle = puzzle,
                        operatorSlots = List(puzzle.solutionOps.size) { null }
                    )
                }
            }
            GameMode.DAILY_CHALLENGE -> Unit
        }
    }

    private fun triggerActiveStageAnimation() {
        val state = _uiState.value
        when (activeEngineMode(state)) {
            GameMode.FLASH_ANZAN -> state.flashAnzanPuzzle?.let { startFlashAnzanSequence(it) }
            GameMode.MIND_SNAP -> startMindSnapReveal()
            else -> Unit
        }
    }

    private fun startFlashAnzanSequence(puzzle: FlashAnzanPuzzle) {
        flashJob?.cancel()
        flashJob = viewModelScope.launch {
            for (i in puzzle.steps.indices) {
                _uiState.update { it.copy(flashStepIndex = i) }
                delay(720L)
            }
            _uiState.update { it.copy(flashStepIndex = puzzle.steps.size) }
        }
    }

    private fun startMindSnapReveal() {
        flashJob?.cancel()
        flashJob = viewModelScope.launch {
            _uiState.update { it.copy(mindSnapRevealing = true) }
            delay(1600L)
            _uiState.update { it.copy(mindSnapRevealing = false) }
        }
    }

    // --- Numeric Keypad Actions ---
    fun onDigitPressed(digit: String) {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING) return
        val active = activeEngineMode(state)
        if (active !in listOf(GameMode.SPRINT, GameMode.ABILITY, GameMode.FLASH_ANZAN)) return
        if (active == GameMode.FLASH_ANZAN && state.flashStepIndex < (state.flashAnzanPuzzle?.steps?.size ?: 0)) return

        val nextText = if (digit == "-") {
            if (state.typedAnswer.startsWith("-")) state.typedAnswer.drop(1)
            else "-${state.typedAnswer}"
        } else {
            (state.typedAnswer + digit).take(6)
        }

        _uiState.update { it.copy(typedAnswer = nextText) }

        val targetAnswer = if (active == GameMode.FLASH_ANZAN) {
            state.flashAnzanPuzzle?.totalSum
        } else {
            state.mathProblem?.answer
        } ?: return

        val parsed = nextText.toIntOrNull() ?: return
        val expectedLength = targetAnswer.toString().length
        if (parsed == targetAnswer) {
            handleCorrectSolve(points = if (active == GameMode.FLASH_ANZAN) 3 else 1)
        } else if (nextText.length >= expectedLength && !targetAnswer.toString().startsWith(nextText)) {
            handleWrongAttempt()
            _uiState.update { it.copy(typedAnswer = "") }
        }
    }

    fun onBackspacePressed() {
        _uiState.update {
            if (it.typedAnswer.isNotEmpty()) it.copy(typedAnswer = it.typedAnswer.dropLast(1)) else it
        }
    }

    fun onSubmitTypedAnswer() {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING) return
        val active = activeEngineMode(state)
        val parsed = state.typedAnswer.toIntOrNull() ?: return
        val targetAnswer = if (active == GameMode.FLASH_ANZAN) {
            state.flashAnzanPuzzle?.totalSum
        } else {
            state.mathProblem?.answer
        } ?: return

        if (parsed == targetAnswer) {
            handleCorrectSolve(points = if (active == GameMode.FLASH_ANZAN) 3 else 1)
        } else {
            handleWrongAttempt()
            _uiState.update { it.copy(typedAnswer = "") }
        }
    }

    // --- Fastest Fingers Action ---
    fun onChoiceOptionSelected(option: Int) {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING) return
        val problem = state.choiceProblem ?: return
        if (option == problem.correctAnswer) {
            handleCorrectSolve(points = 1)
        } else {
            handleWrongAttempt()
        }
    }

    // --- Mind Snap Grid Action ---
    fun onMindSnapTileTap(index: Int) {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING || state.mindSnapRevealing) return
        val puzzle = state.mindSnapPuzzle ?: return
        if (index in state.mindSnapSelected) return

        if (index in puzzle.targets) {
            val updated = state.mindSnapSelected + index
            _uiState.update { it.copy(mindSnapSelected = updated, mindSnapWrongCell = null) }
            if (updated.size == puzzle.targets.size) {
                handleCorrectSolve(points = 2)
            }
        } else {
            _uiState.update { it.copy(mindSnapWrongCell = index) }
            handleWrongAttempt()
        }
    }

    // --- KenKen 4x4 Actions ---
    fun onKenKenCellSelected(index: Int) {
        _uiState.update { it.copy(kenKenSelectedCell = index) }
    }

    fun onKenKenDigitInput(digit: Int) {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING) return
        val puzzle = state.kenKenPuzzle ?: return
        val cell = state.kenKenSelectedCell.coerceIn(0, 15)
        val updated = state.kenKenValues.toMutableList()
        updated[cell] = digit
        _uiState.update { it.copy(kenKenValues = updated) }

        if (PuzzleGenerators.isKenKenSolved(puzzle, updated)) {
            handleCorrectSolve(points = 5)
        }
    }

    // --- Gravity Balance Physics Actions ---
    fun onSelectTrayMass(massId: Int) {
        _uiState.update { it.copy(gravitySelectedTrayId = massId) }
    }

    fun onBeamSlotTapped(position: Int) {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING || position == 0) return

        val existingAtPos = state.gravityPlacedMasses.firstOrNull { it.position == position }
        if (existingAtPos != null) {
            if (existingAtPos.fixedAnchor) return
            // Return movable block back to tray
            val returned = existingAtPos.copy(position = null)
            _uiState.update {
                it.copy(
                    gravityPlacedMasses = it.gravityPlacedMasses.filterNot { m -> m.id == existingAtPos.id },
                    gravityTrayMasses = it.gravityTrayMasses + returned,
                    gravitySelectedTrayId = returned.id
                )
            }
            return
        }

        val selectedId = state.gravitySelectedTrayId ?: state.gravityTrayMasses.firstOrNull()?.id ?: return
        val chosenBlock = state.gravityTrayMasses.firstOrNull { it.id == selectedId } ?: return
        val placedBlock = chosenBlock.copy(position = position)
        val updatedPlaced = state.gravityPlacedMasses + placedBlock
        val updatedTray = state.gravityTrayMasses.filterNot { it.id == selectedId }

        _uiState.update {
            it.copy(
                gravityPlacedMasses = updatedPlaced,
                gravityTrayMasses = updatedTray,
                gravitySelectedTrayId = updatedTray.firstOrNull()?.id
            )
        }

        val netTorque = GravityBalancePuzzle.computeNetTorque(updatedPlaced)
        if (netTorque == 0 && updatedPlaced.any { !it.fixedAnchor }) {
            viewModelScope.launch {
                delay(420L) // Brief pause to let user see the beam level horizontally!
                handleCorrectSolve(points = 3)
            }
        }
    }

    fun onResetGravityBeam() {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING) return
        val anchorsOnly = state.gravityPlacedMasses.filter { it.fixedAnchor }
        val returned = state.gravityPlacedMasses
            .filter { !it.fixedAnchor }
            .map { it.copy(position = null) }
        if (returned.isEmpty()) return
        val allTray = (state.gravityTrayMasses + returned).sortedBy { it.id }
        _uiState.update {
            it.copy(
                gravityPlacedMasses = anchorsOnly,
                gravityTrayMasses = allTray,
                gravitySelectedTrayId = allTray.firstOrNull()?.id
            )
        }
    }

    // --- Operator Blitz Actions ---
    fun onOperatorTapped(op: Char) {
        val state = _uiState.value
        if (state.phase != DuelPhase.PLAYING) return
        val puzzle = state.operatorPuzzle ?: return
        val firstEmpty = state.operatorSlots.indexOfFirst { it == null }
        if (firstEmpty == -1) return

        val updated = state.operatorSlots.toMutableList()
        updated[firstEmpty] = op
        _uiState.update { it.copy(operatorSlots = updated) }

        if (updated.none { it == null }) {
            val result = PuzzleGenerators.evaluateLeftToRight(puzzle.numbers, updated.filterNotNull())
            if (result == puzzle.target) {
                handleCorrectSolve(points = 2)
            } else {
                handleWrongAttempt()
                viewModelScope.launch {
                    delay(280L)
                    _uiState.update { it.copy(operatorSlots = List(puzzle.solutionOps.size) { null }) }
                }
            }
        }
    }

    fun onOperatorClear() {
        _uiState.update { state ->
            state.copy(operatorSlots = List(state.operatorSlots.size) { null })
        }
    }

    // --- Core Scoring & Stage Progression ---
    private fun handleCorrectSolve(points: Int) {
        val current = _uiState.value
        val nextScore = current.playerScore + points
        val nextCorrect = current.correctCount + 1
        val nextAttempts = current.attempts + 1
        val nextStreak = current.streak + 1

        if (current.mode == GameMode.DAILY_CHALLENGE) {
            val nextStage = current.dailyStageIndex + 1
            if (nextStage >= 7) {
                _uiState.update {
                    it.copy(
                        playerScore = nextScore,
                        correctCount = nextCorrect,
                        attempts = nextAttempts,
                        streak = nextStreak,
                        dailyStageIndex = 7,
                        feedbackFlash = true
                    )
                }
                finishMatch()
                return
            }
            _uiState.update {
                it.copy(
                    playerScore = nextScore,
                    correctCount = nextCorrect,
                    attempts = nextAttempts,
                    streak = nextStreak,
                    dailyStageIndex = nextStage,
                    dailySubMode = dailyStageMode(nextStage),
                    feedbackFlash = true
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    playerScore = nextScore,
                    correctCount = nextCorrect,
                    attempts = nextAttempts,
                    streak = nextStreak,
                    feedbackFlash = true
                )
            }
        }

        viewModelScope.launch {
            delay(180L)
            _uiState.update { it.copy(feedbackFlash = null) }
        }
        loadNextPuzzleForState()
    }

    private fun handleWrongAttempt() {
        _uiState.update {
            it.copy(
                attempts = it.attempts + 1,
                streak = 0,
                feedbackFlash = false
            )
        }
        viewModelScope.launch {
            delay(220L)
            _uiState.update { it.copy(feedbackFlash = null, mindSnapWrongCell = null) }
        }
    }

    fun finishMatchEarly() {
        if (_uiState.value.phase == DuelPhase.PLAYING) {
            finishMatch()
        }
    }

    private fun finishMatch() {
        timerJob?.cancel()
        flashJob?.cancel()

        _uiState.update { it.copy(phase = DuelPhase.CALCULATING, isSavingResult = true) }

        viewModelScope.launch {
            delay(900L) // Brief Calculating Result... hourglass transition
            val state = _uiState.value
            val accuracy = if (state.attempts == 0) 100 else ((state.correctCount * 100) / state.attempts).coerceIn(0, 100)
            val result = repository.recordMatchResult(
                profile = profile,
                mode = state.mode,
                playerScore = state.playerScore,
                opponentScore = state.opponentScore,
                opponentName = state.opponentName,
                accuracyPercent = accuracy,
                dailyRoundsCleared = if (state.mode == GameMode.DAILY_CHALLENGE) state.dailyStageIndex else 0
            )
            _uiState.update {
                it.copy(
                    phase = DuelPhase.RESULT,
                    isSavingResult = false,
                    outcomeSummary = result.getOrNull(),
                    saveError = result.exceptionOrNull()?.localizedMessage
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        flashJob?.cancel()
    }
}
