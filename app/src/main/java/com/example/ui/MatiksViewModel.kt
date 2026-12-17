package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BoardCategory
import com.example.data.model.CustomBoard
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRecord
import com.example.data.model.QuestProgress
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.remote.MatiksRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MatiksViewModel(
    private val repository: MatiksRepository,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "MatiksVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val matchHistoryState: StateFlow<UiState<List<MatchRecord>>> = repository.observeMatchHistory(currentUserId)
        .map<List<MatchRecord>, UiState<List<MatchRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing match history", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load match history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val questsState: StateFlow<UiState<List<QuestProgress>>> = repository.observeQuests(currentUserId)
        .map<List<QuestProgress>, UiState<List<QuestProgress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing quests", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load quests"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val boardsState: StateFlow<UiState<List<CustomBoard>>> = repository.observeAvailableBoards(currentUserId)
        .map<List<CustomBoard>, UiState<List<CustomBoard>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing boards", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load leaderboards"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedBoardId = MutableStateFlow(MatiksRepository.GLOBAL_BOARD_ID)
    val selectedBoardId: StateFlow<String> = _selectedBoardId.asStateFlow()

    val selectedBoardEntriesState: StateFlow<UiState<List<LeaderboardEntry>>> = combine(
        boardsState,
        _selectedBoardId
    ) { boardsUi, selectedId ->
        val boards = (boardsUi as? UiState.Success)?.data.orEmpty()
        boards.firstOrNull { it.id == selectedId } ?: boards.firstOrNull()
    }.flatMapLatest { board ->
        if (board == null) {
            flowOf(UiState.Success(emptyList()))
        } else {
            repository.observeBoardEntries(board, currentUserId)
                .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing board entries", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load rankings"))
                }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    private val _actionLoading = MutableStateFlow(false)
    val actionLoading: StateFlow<Boolean> = _actionLoading.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedTodayQuestsIfNeeded(currentUserId)
        }
    }

    fun selectBoard(boardId: String) {
        _selectedBoardId.value = boardId
    }

    fun clearMessages() {
        _actionError.value = null
        _actionBanner.value = null
    }

    fun completeOnboarding(username: String, displayName: String, avatarIndex: Int) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            val res = repository.createUserProfile(username, displayName, avatarIndex)
            _actionLoading.value = false
            res.onFailure { _actionError.value = it.localizedMessage ?: "Failed to create profile" }
        }
    }

    fun updateProfileIdentity(username: String, displayName: String, avatarIndex: Int) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            val res = repository.updateProfileIdentity(username, displayName, avatarIndex)
            _actionLoading.value = false
            res.onSuccess { _actionBanner.value = "Profile updated" }
                .onFailure { _actionError.value = it.localizedMessage ?: "Failed to update profile" }
        }
    }

    fun claimQuest(quest: QuestProgress) {
        viewModelScope.launch {
            _actionError.value = null
            val res = repository.claimQuestReward(quest)
            res.onSuccess {
                _actionBanner.value = "+${quest.rewardCoins} Pi Coins & +${quest.rewardXp} XP claimed!"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Failed to claim reward"
            }
        }
    }

    fun createCustomBoard(profile: UserProfile, name: String, category: BoardCategory, isPublic: Boolean) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            val res = repository.createCustomBoard(profile, name, category, isPublic)
            _actionLoading.value = false
            res.onSuccess { board ->
                _selectedBoardId.value = board.id
                _actionBanner.value = "Board '${board.name}' created! Code: ${board.inviteCode}"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Unable to create leaderboard"
            }
        }
    }

    fun joinCustomBoard(profile: UserProfile, inviteCode: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            val res = repository.joinCustomBoardByCode(profile, inviteCode)
            _actionLoading.value = false
            res.onSuccess { board ->
                _selectedBoardId.value = board.id
                _actionBanner.value = "Joined '${board.name}'!"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Unable to join leaderboard"
            }
        }
    }

    fun todayDateKey(): String = repository.todayDateKey()
}
