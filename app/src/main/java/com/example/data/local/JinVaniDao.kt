package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface JinVaniDao {
    // Suvichar
    @Query("SELECT * FROM suvichar ORDER BY id ASC")
    fun observeSuvichar(): Flow<List<SuvicharEntity>>

    @Query("SELECT COUNT(*) FROM suvichar")
    suspend fun suvicharCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuvichar(item: SuvicharEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSuvichar(items: List<SuvicharEntity>)

    @Update
    suspend fun updateSuvichar(item: SuvicharEntity)

    @Delete
    suspend fun deleteSuvichar(item: SuvicharEntity)

    // Pathshala
    @Query("SELECT * FROM pathshala_lessons ORDER BY id ASC")
    fun observeLessons(): Flow<List<PathshalaLessonEntity>>

    @Query("SELECT COUNT(*) FROM pathshala_lessons")
    suspend fun lessonCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(item: PathshalaLessonEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLessons(items: List<PathshalaLessonEntity>)

    @Update
    suspend fun updateLesson(item: PathshalaLessonEntity)

    @Delete
    suspend fun deleteLesson(item: PathshalaLessonEntity)

    // Bhajans
    @Query("SELECT * FROM bhajans ORDER BY id ASC")
    fun observeBhajans(): Flow<List<BhajanEntity>>

    @Query("SELECT COUNT(*) FROM bhajans")
    suspend fun bhajanCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBhajan(item: BhajanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBhajans(items: List<BhajanEntity>)

    @Update
    suspend fun updateBhajan(item: BhajanEntity)

    @Delete
    suspend fun deleteBhajan(item: BhajanEntity)

    // Reels
    @Query("SELECT * FROM reels ORDER BY id ASC")
    fun observeReels(): Flow<List<ReelEntity>>

    @Query("SELECT COUNT(*) FROM reels")
    suspend fun reelCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(item: ReelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReels(items: List<ReelEntity>)

    @Update
    suspend fun updateReel(item: ReelEntity)

    @Delete
    suspend fun deleteReel(item: ReelEntity)

    // Quiz
    @Query("SELECT * FROM quiz_questions ORDER BY id ASC")
    fun observeQuizQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun quizCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(item: QuizQuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllQuizQuestions(items: List<QuizQuestionEntity>)

    @Update
    suspend fun updateQuizQuestion(item: QuizQuestionEntity)

    @Delete
    suspend fun deleteQuizQuestion(item: QuizQuestionEntity)

    // Tambola
    @Query("SELECT * FROM tambola_terms ORDER BY id ASC")
    fun observeTambolaTerms(): Flow<List<TambolaTermEntity>>

    @Query("SELECT COUNT(*) FROM tambola_terms")
    suspend fun tambolaCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTambolaTerm(item: TambolaTermEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTambolaTerms(items: List<TambolaTermEntity>)

    @Update
    suspend fun updateTambolaTerm(item: TambolaTermEntity)

    @Delete
    suspend fun deleteTambolaTerm(item: TambolaTermEntity)
}
