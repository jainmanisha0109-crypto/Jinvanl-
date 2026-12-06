package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettingsPrefs
import com.example.data.local.BhajanEntity
import com.example.data.local.JapMalaPrefs
import com.example.data.local.PathshalaLessonEntity
import com.example.data.local.QuizPrefs
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.ReelEntity
import com.example.data.local.SuvicharEntity
import com.example.data.local.TambolaTermEntity
import com.example.data.repository.JinVaniRepository
import com.example.util.PanchangCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val calledTermIds: List<Int> = emptyList(),
    val markedTermIds: Set<Int> = emptySet(),
    val currentCall: TambolaTermEntity? = null,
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
    private val repository: JinVaniRepository
) : ViewModel() {

    val suvicharList: StateFlow<List<SuvicharEntity>> = repository.suvicharList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lessonsList: StateFlow<List<PathshalaLessonEntity>> = repository.lessonsList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bhajansList: StateFlow<List<BhajanEntity>> = repository.bhajansList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reelsList: StateFlow<List<ReelEntity>> = repository.reelsList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizQuestionsList: StateFlow<List<QuizQuestionEntity>> = repository.quizQuestionsList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tambolaTermsList: StateFlow<List<TambolaTermEntity>> = repository.tambolaTermsList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val japMalaPrefs: StateFlow<JapMalaPrefs> = repository.japMalaPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), JapMalaPrefs())

    val quizPrefs: StateFlow<QuizPrefs> = repository.quizPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuizPrefs())

    val appSettingsPrefs: StateFlow<AppSettingsPrefs> = repository.appSettingsPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsPrefs())

    private val todaySeed: Long = PanchangCalculator.todayEpochDay()

    val dailySuvichar: StateFlow<SuvicharEntity?> = suvicharList.map { list ->
        if (list.isEmpty()) null else list[(todaySeed % list.size).toInt().let { if (it < 0) 0 else it }]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyQuizQuestions: StateFlow<List<QuizQuestionEntity>> = quizQuestionsList.map { all ->
        if (all.size <= 5) all else all.shuffled(Random(todaySeed)).take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyTambolaTicket: StateFlow<List<TambolaTermEntity>> = tambolaTermsList.map { all ->
        if (all.size <= 15) all else all.shuffled(Random(todaySeed * 31L + 7L)).take(15)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _tambolaState = MutableStateFlow(TambolaUiState())
    val tambolaState: StateFlow<TambolaUiState> = _tambolaState.asStateFlow()

    private var tambolaAutoJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    // --- Jap Mala ---
    fun onBeadTapped(onFeedback: (completedMala: Boolean) -> Unit) {
        val willComplete = japMalaPrefs.value.beadCount + 1 >= 108
        viewModelScope.launch {
            repository.incrementBead()
        }
        onFeedback(willComplete)
    }

    fun resetBeadCount(resetMalas: Boolean = false) {
        viewModelScope.launch { repository.resetBeadCount(resetMalas) }
    }

    fun selectMantra(index: Int) {
        viewModelScope.launch { repository.selectMantra(index) }
    }

    fun toggleJapSound() {
        viewModelScope.launch { repository.toggleSound() }
    }

    fun toggleJapVibrate() {
        viewModelScope.launch { repository.toggleVibrate() }
    }

    // --- Pathshala ---
    fun toggleBookmarkLesson(lesson: PathshalaLessonEntity) {
        viewModelScope.launch {
            repository.saveLesson(lesson.copy(isBookmarked = !lesson.isBookmarked))
        }
    }

    // --- Reels ---
    fun toggleLikeReel(reel: ReelEntity) {
        viewModelScope.launch { repository.toggleLikeReel(reel) }
    }

    // --- Quiz ---
    fun selectQuizOption(optionIndex: Int) {
        val current = _quizSession.value
        val questions = dailyQuizQuestions.value
        if (current.selectedOption != null || current.currentIndex >= questions.size) return
        val isCorrect = questions[current.currentIndex].correctIndex == optionIndex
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
            viewModelScope.launch {
                repository.recordQuizCompletion(todaySeed, current.score)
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
    fun callNextTambolaTerm(onSpeak: (TambolaTermEntity) -> Unit) {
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

    fun toggleTambolaAuto(onSpeak: (TambolaTermEntity) -> Unit) {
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

    fun tapTambolaCell(term: TambolaTermEntity) {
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
        _tambolaState.update {
            TambolaUiState(voiceEnabled = it.voiceEnabled)
        }
    }

    fun clearTambolaAnnouncement() {
        _tambolaState.update { it.copy(announcement = null) }
    }

    private fun detectPrizes(
        ticket: List<TambolaTermEntity>,
        marked: Set<Int>
    ): Set<TambolaPrize> {
        if (ticket.size < 15) return emptySet()
        val won = mutableSetOf<TambolaPrize>()
        val ticketMarkedCount = ticket.count { it.id in marked }
        if (ticketMarkedCount >= 5) won += TambolaPrize.EARLY_5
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

    fun setAdminPin(pin: String) {
        viewModelScope.launch { repository.setAdminPin(pin) }
    }

    // --- Admin CRUD ---
    fun saveSuvichar(item: SuvicharEntity) {
        viewModelScope.launch { repository.saveSuvichar(item) }
    }

    fun deleteSuvichar(item: SuvicharEntity) {
        viewModelScope.launch { repository.deleteSuvichar(item) }
    }

    fun saveLesson(item: PathshalaLessonEntity) {
        viewModelScope.launch { repository.saveLesson(item) }
    }

    fun deleteLesson(item: PathshalaLessonEntity) {
        viewModelScope.launch { repository.deleteLesson(item) }
    }

    fun saveBhajan(item: BhajanEntity) {
        viewModelScope.launch { repository.saveBhajan(item) }
    }

    fun deleteBhajan(item: BhajanEntity) {
        viewModelScope.launch { repository.deleteBhajan(item) }
    }

    fun saveReel(item: ReelEntity) {
        viewModelScope.launch { repository.saveReel(item) }
    }

    fun deleteReel(item: ReelEntity) {
        viewModelScope.launch { repository.deleteReel(item) }
    }

    fun saveQuizQuestion(item: QuizQuestionEntity) {
        viewModelScope.launch { repository.saveQuizQuestion(item) }
    }

    fun deleteQuizQuestion(item: QuizQuestionEntity) {
        viewModelScope.launch { repository.deleteQuizQuestion(item) }
    }

    fun saveTambolaTerm(item: TambolaTermEntity) {
        viewModelScope.launch { repository.saveTambolaTerm(item) }
    }

    fun deleteTambolaTerm(item: TambolaTermEntity) {
        viewModelScope.launch { repository.deleteTambolaTerm(item) }
    }

    override fun onCleared() {
        super.onCleared()
        tambolaAutoJob?.cancel()
    }

    class Factory(private val repository: JinVaniRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return JinVaniViewModel(repository) as T
        }
    }
}
