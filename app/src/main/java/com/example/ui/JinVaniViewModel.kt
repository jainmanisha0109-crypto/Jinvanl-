package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.BhajanTrack
import com.example.data.firebase.JapMalaProgress
import com.example.data.firebase.PathshalaLesson
import com.example.data.firebase.QuizQuestion
import com.example.data.firebase.QuizStats
import com.example.data.firebase.SpiritualReel
import com.example.data.firebase.SuvicharItem
import com.example.data.firebase.TambolaTerm
import com.example.data.local.AppSettingsPrefs
import com.example.data.local.SeedData
import com.example.data.repository.JinVaniRepository
import com.example.util.PanchangCalculator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class TambolaPrize(val label: String) {
    EARLY_5("Early 5"),
    TOP_LINE("Top Line"),
    MIDDLE_LINE("Middle Line"),
    BOTTOM_LINE("Bottom Line"),
    FULL_HOUSE("Full House")
}

data class TambolaUiState(
    val calledTermIds: List<String> = emptyList(),
    val markedTermIds: Set<String> = emptySet(),
    val currentCall: TambolaTerm? = null,
    val autoCallEnabled: Boolean = false,
    val voiceEnabled: Boolean = true,
    val wonPrizes: Set<TambolaPrize> = emptySet(),
    val announcement: String? = null
)

data class QuizSessionState(
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val score: Int = 0,
    val isFinished: Boolean = false
)

class JinVaniViewModel(
    private val repository: JinVaniRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private fun <T> Flow<T>.safeStateIn(fallback: T, label: String): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Stream error observing $label", rootError)
            _statusBanner.value = rootError.message ?: "Unable to sync $label"
            emit(fallback)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = fallback
        )

    // Raw cloud collections
    private val cloudSuvichar: StateFlow<List<SuvicharItem>> =
        repository.observeSuvichar(currentUserId).safeStateIn(emptyList(), "suvichar")
    private val cloudLessons: StateFlow<List<PathshalaLesson>> =
        repository.observeLessons(currentUserId).safeStateIn(emptyList(), "pathshala_lessons")
    private val cloudBhajans: StateFlow<List<BhajanTrack>> =
        repository.observeBhajans(currentUserId).safeStateIn(emptyList(), "bhajans")
    private val cloudReels: StateFlow<List<SpiritualReel>> =
        repository.observeReels(currentUserId).safeStateIn(emptyList(), "reels")
    private val cloudQuiz: StateFlow<List<QuizQuestion>> =
        repository.observeQuizQuestions(currentUserId).safeStateIn(emptyList(), "quiz_questions")
    private val cloudTambola: StateFlow<List<TambolaTerm>> =
        repository.observeTambolaTerms(currentUserId).safeStateIn(emptyList(), "tambola_terms")

    // Display lists seamlessly fall back to built-in SeedData when cloud collections are not yet seeded
    val suvicharList: StateFlow<List<SuvicharItem>> = cloudSuvichar
        .map { if (it.isEmpty()) SeedData.suvicharList else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.suvicharList)

    val lessonsList: StateFlow<List<PathshalaLesson>> = cloudLessons
        .map { if (it.isEmpty()) SeedData.lessonsList else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.lessonsList)

    val bhajansList: StateFlow<List<BhajanTrack>> = cloudBhajans
        .map { if (it.isEmpty()) SeedData.bhajansList else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.bhajansList)

    val reelsList: StateFlow<List<SpiritualReel>> = cloudReels
        .map { if (it.isEmpty()) SeedData.reelsList else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.reelsList)

    val quizQuestionsList: StateFlow<List<QuizQuestion>> = cloudQuiz
        .map { if (it.isEmpty()) SeedData.quizQuestionsList else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.quizQuestionsList)

    val tambolaTermsList: StateFlow<List<TambolaTerm>> = cloudTambola
        .map { if (it.isEmpty()) SeedData.tambolaTermsList else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.tambolaTermsList)

    // User-scoped cloud progress
    val japMalaProgress: StateFlow<JapMalaProgress> =
        repository.observeJapMala(currentUserId)
            .safeStateIn(JapMalaProgress(userId = currentUserId), "jap_mala")

    val quizStats: StateFlow<QuizStats> =
        repository.observeQuizStats(currentUserId)
            .safeStateIn(QuizStats(userId = currentUserId), "quiz_stats")

    val bookmarkedLessonIds: StateFlow<Set<String>> =
        repository.observeBookmarkIds(currentUserId)
            .safeStateIn(emptySet(), "bookmarks")

    val likedReelIds: StateFlow<Set<String>> =
        repository.observeLikedReelIds(currentUserId)
            .safeStateIn(emptySet(), "liked_reels")

    val appSettingsPrefs: StateFlow<AppSettingsPrefs> = repository.appSettingsPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettingsPrefs())

    private val todaySeed: Long = PanchangCalculator.todayEpochDay()

    val dailySuvichar: StateFlow<SuvicharItem?> = suvicharList.map { list ->
        if (list.isEmpty()) null else list[(todaySeed % list.size).toInt().let { if (it < 0) 0 else it }]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.suvicharList.firstOrNull())

    val dailyQuizQuestions: StateFlow<List<QuizQuestion>> = quizQuestionsList.map { all ->
        if (all.size <= 5) all else all.shuffled(Random(todaySeed)).take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.quizQuestionsList.take(5))

    val dailyTambolaTicket: StateFlow<List<TambolaTerm>> = tambolaTermsList.map { all ->
        if (all.size <= 15) all else all.shuffled(Random(todaySeed * 31L + 7L)).take(15)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedData.tambolaTermsList.take(15))

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _tambolaState = MutableStateFlow(TambolaUiState())
    val tambolaState: StateFlow<TambolaUiState> = _tambolaState.asStateFlow()

    private var tambolaAutoJob: Job? = null

    init {
        viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUserId)
            _isAdmin.value = admin
            if (admin) {
                repository.seedDefaultContentIfEmpty()
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun seedCloudDatabase() {
        viewModelScope.launch {
            repository.seedDefaultContentIfEmpty()
                .onSuccess { count ->
                    _statusBanner.value = if (count > 0) {
                        "Synced $count spiritual items to Cloud Firestore."
                    } else {
                        "Cloud Firestore collections are already populated."
                    }
                }
                .onFailure { e ->
                    _statusBanner.value = e.localizedMessage ?: "Failed to seed cloud content"
                }
        }
    }

    // --- Jap Mala (Synced to Cloud Firestore) ---
    fun onBeadTapped(onFeedback: (completedMala: Boolean) -> Unit) {
        val current = japMalaProgress.value
        val docExists = current.id.isNotBlank() && current.createdAt != null
        val willComplete = current.beadCount + 1L >= 108L
        val nextBead = if (willComplete) 0L else current.beadCount + 1L
        val nextMalas = if (willComplete) current.malasCompleted + 1L else current.malasCompleted
        onFeedback(willComplete)
        viewModelScope.launch {
            repository.saveJapMalaState(
                userId = currentUserId,
                beadCount = nextBead,
                malasCompleted = nextMalas,
                selectedMantraIndex = current.selectedMantraIndex,
                soundEnabled = current.soundEnabled,
                vibrateEnabled = current.vibrateEnabled,
                docExists = docExists
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun resetBeadCount(resetMalas: Boolean = false) {
        val current = japMalaProgress.value
        val docExists = current.id.isNotBlank() && current.createdAt != null
        viewModelScope.launch {
            repository.saveJapMalaState(
                userId = currentUserId,
                beadCount = 0L,
                malasCompleted = if (resetMalas) 0L else current.malasCompleted,
                selectedMantraIndex = current.selectedMantraIndex,
                soundEnabled = current.soundEnabled,
                vibrateEnabled = current.vibrateEnabled,
                docExists = docExists
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun selectMantra(index: Int) {
        val current = japMalaProgress.value
        val docExists = current.id.isNotBlank() && current.createdAt != null
        viewModelScope.launch {
            repository.saveJapMalaState(
                userId = currentUserId,
                beadCount = current.beadCount,
                malasCompleted = current.malasCompleted,
                selectedMantraIndex = index.toLong(),
                soundEnabled = current.soundEnabled,
                vibrateEnabled = current.vibrateEnabled,
                docExists = docExists
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun toggleJapSound() {
        val current = japMalaProgress.value
        val docExists = current.id.isNotBlank() && current.createdAt != null
        viewModelScope.launch {
            repository.saveJapMalaState(
                userId = currentUserId,
                beadCount = current.beadCount,
                malasCompleted = current.malasCompleted,
                selectedMantraIndex = current.selectedMantraIndex,
                soundEnabled = !current.soundEnabled,
                vibrateEnabled = current.vibrateEnabled,
                docExists = docExists
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun toggleJapVibrate() {
        val current = japMalaProgress.value
        val docExists = current.id.isNotBlank() && current.createdAt != null
        viewModelScope.launch {
            repository.saveJapMalaState(
                userId = currentUserId,
                beadCount = current.beadCount,
                malasCompleted = current.malasCompleted,
                selectedMantraIndex = current.selectedMantraIndex,
                soundEnabled = current.soundEnabled,
                vibrateEnabled = !current.vibrateEnabled,
                docExists = docExists
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    // --- Pathshala Bookmarks ---
    fun toggleBookmarkLesson(lesson: PathshalaLesson) {
        val already = lesson.id in bookmarkedLessonIds.value
        viewModelScope.launch {
            repository.toggleLessonBookmark(currentUserId, lesson.id, already)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    // --- Reels Likes ---
    fun toggleLikeReel(reel: SpiritualReel) {
        val already = reel.id in likedReelIds.value
        val isCloudDoc = cloudReels.value.any { it.id == reel.id }
        viewModelScope.launch {
            repository.toggleReelLike(currentUserId, reel, already, isCloudDoc)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    // --- Quiz ---
    fun selectQuizOption(optionIndex: Int) {
        val current = _quizSession.value
        val questions = dailyQuizQuestions.value
        if (current.selectedOption != null || current.currentIndex >= questions.size) return
        val isCorrect = questions[current.currentIndex].correctIndex.toInt() == optionIndex
        _quizSession.update {
            it.copy(
                selectedOption = optionIndex,
                score = if (isCorrect) it.score + 1 else it.score
            )
        }
    }

    fun nextQuizQuestion() {
        val current = _quizSession.value
        val questions = dailyQuizQuestions.value
        if (current.currentIndex + 1 >= questions.size) {
            _quizSession.update { it.copy(isFinished = true) }
            val stats = quizStats.value
            val docExists = stats.id.isNotBlank() && stats.createdAt != null
            val newStreak = when {
                stats.lastCompletedEpochDay == todaySeed -> stats.streakCount.coerceAtLeast(1L)
                stats.lastCompletedEpochDay == todaySeed - 1L -> stats.streakCount + 1L
                else -> 1L
            }
            viewModelScope.launch {
                repository.saveQuizStats(
                    userId = currentUserId,
                    streakCount = newStreak,
                    lastCompletedEpochDay = todaySeed,
                    lastScore = current.score.toLong(),
                    docExists = docExists
                ).onFailure { _statusBanner.value = it.localizedMessage }
            }
        } else {
            _quizSession.update {
                it.copy(currentIndex = it.currentIndex + 1, selectedOption = null)
            }
        }
    }

    fun restartQuiz() {
        _quizSession.value = QuizSessionState()
    }

    // --- Tambola ---
    fun callNextTambolaTerm(onSpeak: (TambolaTerm) -> Unit) {
        val pool = tambolaTermsList.value
        if (pool.isEmpty()) return
        val called = _tambolaState.value.calledTermIds.toSet()
        val remaining = pool.filter { it.id !in called }
        if (remaining.isEmpty()) {
            stopTambolaAuto()
            _tambolaState.update {
                it.copy(announcement = "All ${pool.size} sacred terms have been called!")
            }
            return
        }
        val next = remaining.random()
        _tambolaState.update {
            it.copy(
                calledTermIds = it.calledTermIds + next.id,
                currentCall = next,
                announcement = null
            )
        }
        if (_tambolaState.value.voiceEnabled) {
            onSpeak(next)
        }
    }

    fun toggleTambolaAuto(onSpeak: (TambolaTerm) -> Unit) {
        val enable = !_tambolaState.value.autoCallEnabled
        if (enable) {
            _tambolaState.update { it.copy(autoCallEnabled = true) }
            tambolaAutoJob?.cancel()
            tambolaAutoJob = viewModelScope.launch {
                callNextTambolaTerm(onSpeak)
                while (true) {
                    delay(4500L)
                    if (!_tambolaState.value.autoCallEnabled) break
                    callNextTambolaTerm(onSpeak)
                }
            }
        } else {
            stopTambolaAuto()
        }
    }

    fun stopTambolaAuto() {
        tambolaAutoJob?.cancel()
        tambolaAutoJob = null
        _tambolaState.update { it.copy(autoCallEnabled = false) }
    }

    fun toggleTambolaVoice() {
        _tambolaState.update { it.copy(voiceEnabled = !it.voiceEnabled) }
    }

    fun tapTambolaCell(term: TambolaTerm) {
        val state = _tambolaState.value
        if (term.id !in state.calledTermIds) {
            _tambolaState.update {
                it.copy(announcement = "Wait! \"${term.term}\" has not been called yet.")
            }
            return
        }
        if (term.id in state.markedTermIds) return

        val updatedMarked = state.markedTermIds + term.id
        val ticket = dailyTambolaTicket.value
        val newPrizes = detectPrizes(ticket, updatedMarked)
        val newlyWon = newPrizes - state.wonPrizes

        val banner = when {
            TambolaPrize.FULL_HOUSE in newlyWon -> "Full House! Jai Jinendra — Complete victory!"
            newlyWon.isNotEmpty() -> "Congratulations! Won ${newlyWon.joinToString { it.label }}!"
            else -> null
        }

        if (TambolaPrize.FULL_HOUSE in newlyWon) {
            stopTambolaAuto()
        }

        _tambolaState.update {
            it.copy(
                markedTermIds = updatedMarked,
                wonPrizes = newPrizes,
                announcement = banner
            )
        }
    }

    fun resetTambolaGame() {
        stopTambolaAuto()
        _tambolaState.update { TambolaUiState(voiceEnabled = it.voiceEnabled) }
    }

    private fun detectPrizes(ticket: List<TambolaTerm>, marked: Set<String>): Set<TambolaPrize> {
        if (ticket.size < 15) return emptySet()
        val won = mutableSetOf<TambolaPrize>()
        if (ticket.count { it.id in marked } >= 5) won += TambolaPrize.EARLY_5
        val row0 = ticket.subList(0, 5).all { it.id in marked }
        val row1 = ticket.subList(5, 10).all { it.id in marked }
        val row2 = ticket.subList(10, 15).all { it.id in marked }
        if (row0) won += TambolaPrize.TOP_LINE
        if (row1) won += TambolaPrize.MIDDLE_LINE
        if (row2) won += TambolaPrize.BOTTOM_LINE
        if (row0 && row1 && row2) won += TambolaPrize.FULL_HOUSE
        return won
    }

    // --- Settings ---
    fun setShowHindi(enabled: Boolean) {
        viewModelScope.launch { repository.setShowHindi(enabled) }
    }

    fun setTtsRate(rate: Float) {
        viewModelScope.launch { repository.setTtsRate(rate) }
    }

    // --- Admin Cloud CRUD ---
    fun saveSuvichar(item: SuvicharItem) {
        val isUpdate = item.id.isNotBlank() && cloudSuvichar.value.any { it.id == item.id }
        viewModelScope.launch {
            repository.saveSuvichar(item, isUpdate)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save Suvichar" }
        }
    }

    fun deleteSuvichar(item: SuvicharItem) {
        viewModelScope.launch {
            repository.deleteSuvichar(item.id)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete Suvichar" }
        }
    }

    fun saveLesson(item: PathshalaLesson) {
        val isUpdate = item.id.isNotBlank() && cloudLessons.value.any { it.id == item.id }
        viewModelScope.launch {
            repository.saveLesson(item, isUpdate)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save lesson" }
        }
    }

    fun deleteLesson(item: PathshalaLesson) {
        viewModelScope.launch {
            repository.deleteLesson(item.id)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete lesson" }
        }
    }

    fun saveBhajan(item: BhajanTrack) {
        val isUpdate = item.id.isNotBlank() && cloudBhajans.value.any { it.id == item.id }
        viewModelScope.launch {
            repository.saveBhajan(item, isUpdate)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save bhajan" }
        }
    }

    fun deleteBhajan(item: BhajanTrack) {
        viewModelScope.launch {
            repository.deleteBhajan(item.id)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete bhajan" }
        }
    }

    fun saveReel(item: SpiritualReel) {
        val isUpdate = item.id.isNotBlank() && cloudReels.value.any { it.id == item.id }
        viewModelScope.launch {
            repository.saveReel(item, isUpdate)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save reel" }
        }
    }

    fun deleteReel(item: SpiritualReel) {
        viewModelScope.launch {
            repository.deleteReel(item.id)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete reel" }
        }
    }

    fun saveQuizQuestion(item: QuizQuestion) {
        val isUpdate = item.id.isNotBlank() && cloudQuiz.value.any { it.id == item.id }
        viewModelScope.launch {
            repository.saveQuizQuestion(item, isUpdate)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save question" }
        }
    }

    fun deleteQuizQuestion(item: QuizQuestion) {
        viewModelScope.launch {
            repository.deleteQuizQuestion(item.id)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete question" }
        }
    }

    fun saveTambolaTerm(item: TambolaTerm) {
        val isUpdate = item.id.isNotBlank() && cloudTambola.value.any { it.id == item.id }
        viewModelScope.launch {
            repository.saveTambolaTerm(item, isUpdate)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to save term" }
        }
    }

    fun deleteTambolaTerm(item: TambolaTerm) {
        viewModelScope.launch {
            repository.deleteTambolaTerm(item.id)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Failed to delete term" }
        }
    }

    override fun onCleared() {
        super.onCleared()
        tambolaAutoJob?.cancel()
    }

    private companion object {
        const val TAG = "JinVaniVM"
    }
}
