package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgeGroup
import com.example.data.AppSettings
import com.example.data.FamilyMathRepository
import com.example.data.GameSession
import com.example.data.GameType
import com.example.data.KidProfile
import com.example.data.MathTopic
import com.example.data.PreferencesRepository
import com.example.data.ThemeMode
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("Home"),
    GAMES("Games"),
    TROPHIES("Trophies"),
    FAMILY("Family")
}

sealed interface AppScreen {
    data object Tabs : AppScreen
    data object MathLab : AppScreen
    data class PlayGame(val gameType: GameType, val topic: MathTopic = gameType.defaultTopic) : AppScreen
}

class FamilyMathViewModel(
    private val repository: FamilyMathRepository,
    private val preferences: PreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    val kidsState: StateFlow<UiState<List<KidProfile>>> = repository.observeKids(currentUserId)
        .map<List<KidProfile>, UiState<List<KidProfile>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing kids", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Couldn't load family profiles"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val sessionsState: StateFlow<UiState<List<GameSession>>> = repository.observeSessions(currentUserId)
        .map<List<GameSession>, UiState<List<GameSession>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing sessions", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Couldn't load game history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val settings: StateFlow<AppSettings> = preferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppSettings()
        )

    val activeKid: StateFlow<KidProfile?> = combine(kidsState, settings) { kidsUi, prefs ->
        val kids = (kidsUi as? UiState.Success)?.data.orEmpty()
        kids.firstOrNull { it.id == prefs.activeKidId } ?: kids.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Tabs)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _currentScreen.value = AppScreen.Tabs
    }

    fun openGame(gameType: GameType, topic: MathTopic = gameType.defaultTopic) {
        if (activeKid.value == null) {
            _snackbarMessage.value = "Create a child profile first to save stars!"
            return
        }
        _currentScreen.value = AppScreen.PlayGame(gameType, topic)
    }

    fun openMathLab() {
        _currentScreen.value = AppScreen.MathLab
    }

    fun navigateBackToTabs() {
        _currentScreen.value = AppScreen.Tabs
    }

    fun selectKid(kidId: String) {
        viewModelScope.launch {
            preferences.setActiveKidId(kidId)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setHapticsEnabled(enabled) }
    }

    fun setShowHintsByDefault(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowHintsByDefault(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun createKid(
        name: String,
        ageGroup: AgeGroup,
        avatarKey: String,
        colorKey: String,
        dailyGoalStars: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.addKid(
                userId = currentUserId,
                name = name,
                ageGroup = ageGroup,
                avatarKey = avatarKey,
                colorKey = colorKey,
                dailyGoalStars = dailyGoalStars
            )
            _isSaving.value = false
            result.onSuccess { newId ->
                preferences.setActiveKidId(newId)
                _snackbarMessage.value = "Welcome, ${name.trim()}!"
                onComplete(true)
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Couldn't add child profile."
                onComplete(false)
            }
        }
    }

    fun updateKid(
        kidId: String,
        name: String,
        ageGroup: AgeGroup,
        avatarKey: String,
        colorKey: String,
        dailyGoalStars: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateKidProfile(
                userId = currentUserId,
                kidId = kidId,
                name = name,
                ageGroup = ageGroup,
                avatarKey = avatarKey,
                colorKey = colorKey,
                dailyGoalStars = dailyGoalStars
            )
            _isSaving.value = false
            result.onSuccess {
                _snackbarMessage.value = "Profile updated!"
                onComplete(true)
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Couldn't update profile."
                onComplete(false)
            }
        }
    }

    fun deleteKid(kidId: String, kidName: String) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteKidWithSessions(currentUserId, kidId)
            _isSaving.value = false
            result.onSuccess {
                _snackbarMessage.value = "Removed $kidName's profile."
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Couldn't remove profile."
            }
        }
    }

    fun recordGameResult(
        gameType: GameType,
        topic: MathTopic,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int,
        score: Int
    ) {
        val kid = activeKid.value ?: return
        viewModelScope.launch {
            val result = repository.recordGameCompletion(
                userId = currentUserId,
                kid = kid,
                gameType = gameType,
                topic = topic,
                correctCount = correctCount,
                totalCount = totalCount,
                starsEarned = starsEarned,
                score = score
            )
            result.onFailure {
                _snackbarMessage.value = "Progress couldn't sync right now. Check your connection."
            }
        }
    }

    private companion object {
        const val TAG = "FamilyMathVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
