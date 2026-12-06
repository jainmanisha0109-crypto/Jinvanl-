package com.example.data.repository

import com.example.data.local.AppSettingsPrefs
import com.example.data.local.BhajanEntity
import com.example.data.local.JapMalaPrefs
import com.example.data.local.JinVaniDao
import com.example.data.local.PathshalaLessonEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuizPrefs
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.ReelEntity
import com.example.data.local.SeedData
import com.example.data.local.SuvicharEntity
import com.example.data.local.TambolaTermEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class JinVaniRepository(
    private val dao: JinVaniDao,
    private val prefs: PreferencesManager
) {
    val suvicharList: Flow<List<SuvicharEntity>> = dao.observeSuvichar()
    val lessonsList: Flow<List<PathshalaLessonEntity>> = dao.observeLessons()
    val bhajansList: Flow<List<BhajanEntity>> = dao.observeBhajans()
    val reelsList: Flow<List<ReelEntity>> = dao.observeReels()
    val quizQuestionsList: Flow<List<QuizQuestionEntity>> = dao.observeQuizQuestions()
    val tambolaTermsList: Flow<List<TambolaTermEntity>> = dao.observeTambolaTerms()

    val japMalaPrefs: Flow<JapMalaPrefs> = prefs.japMalaPrefs
    val quizPrefs: Flow<QuizPrefs> = prefs.quizPrefs
    val appSettingsPrefs: Flow<AppSettingsPrefs> = prefs.appSettingsPrefs

    suspend fun ensureSeeded() {
        val alreadySeeded = prefs.appSettingsPrefs.first().seededOnce
        if (!alreadySeeded) {
            if (dao.suvicharCount() == 0) dao.insertAllSuvichar(SeedData.suvicharList)
            if (dao.lessonCount() == 0) dao.insertAllLessons(SeedData.lessonsList)
            if (dao.bhajanCount() == 0) dao.insertAllBhajans(SeedData.bhajansList)
            if (dao.reelCount() == 0) dao.insertAllReels(SeedData.reelsList)
            if (dao.quizCount() == 0) dao.insertAllQuizQuestions(SeedData.quizQuestionsList)
            if (dao.tambolaCount() == 0) dao.insertAllTambolaTerms(SeedData.tambolaTermsList)
            prefs.markSeededOnce()
        }
    }

    // Jap Mala
    suspend fun incrementBead() = prefs.incrementBead()
    suspend fun resetBeadCount(resetMalas: Boolean = false) = prefs.resetBeadCount(resetMalas)
    suspend fun selectMantra(index: Int) = prefs.selectMantra(index)
    suspend fun toggleSound() = prefs.toggleSound()
    suspend fun toggleVibrate() = prefs.toggleVibrate()

    // Quiz
    suspend fun recordQuizCompletion(todayEpochDay: Long, score: Int) =
        prefs.recordQuizCompletion(todayEpochDay, score)

    // Settings
    suspend fun setShowHindi(enabled: Boolean) = prefs.setShowHindi(enabled)
    suspend fun setTtsRate(rate: Float) = prefs.setTtsRate(rate)
    suspend fun setAdminPin(pin: String) = prefs.setAdminPin(pin)

    // Suvichar CRUD
    suspend fun saveSuvichar(item: SuvicharEntity) {
        if (item.id == 0) dao.insertSuvichar(item) else dao.updateSuvichar(item)
    }
    suspend fun deleteSuvichar(item: SuvicharEntity) = dao.deleteSuvichar(item)

    // Pathshala CRUD
    suspend fun saveLesson(item: PathshalaLessonEntity) {
        if (item.id == 0) dao.insertLesson(item) else dao.updateLesson(item)
    }
    suspend fun deleteLesson(item: PathshalaLessonEntity) = dao.deleteLesson(item)

    // Bhajan CRUD
    suspend fun saveBhajan(item: BhajanEntity) {
        if (item.id == 0) dao.insertBhajan(item) else dao.updateBhajan(item)
    }
    suspend fun deleteBhajan(item: BhajanEntity) = dao.deleteBhajan(item)

    // Reels CRUD
    suspend fun saveReel(item: ReelEntity) {
        if (item.id == 0) dao.insertReel(item) else dao.updateReel(item)
    }
    suspend fun toggleLikeReel(reel: ReelEntity) {
        val nextLiked = !reel.isLiked
        val nextLikes = (reel.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        dao.updateReel(reel.copy(isLiked = nextLiked, likesCount = nextLikes))
    }
    suspend fun deleteReel(item: ReelEntity) = dao.deleteReel(item)

    // Quiz CRUD
    suspend fun saveQuizQuestion(item: QuizQuestionEntity) {
        if (item.id == 0) dao.insertQuizQuestion(item) else dao.updateQuizQuestion(item)
    }
    suspend fun deleteQuizQuestion(item: QuizQuestionEntity) = dao.deleteQuizQuestion(item)

    // Tambola CRUD
    suspend fun saveTambolaTerm(item: TambolaTermEntity) {
        if (item.id == 0) dao.insertTambolaTerm(item) else dao.updateTambolaTerm(item)
    }
    suspend fun deleteTambolaTerm(item: TambolaTermEntity) = dao.deleteTambolaTerm(item)
}
