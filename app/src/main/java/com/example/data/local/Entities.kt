package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "suvichar")
data class SuvicharEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hindiText: String,
    val englishText: String,
    val author: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pathshala_lessons")
data class PathshalaLessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val titleEn: String,
    val titleHi: String,
    val shloka: String,
    val summary: String,
    val content: String,
    val readMinutes: Int = 3,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "bhajans")
data class BhajanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val titleHi: String,
    val artist: String,
    val durationSeconds: Int,
    val audioUri: String = "",
    val lyricsHi: String,
    val lyricsEn: String
)

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val titleHi: String,
    val subtitle: String,
    val caption: String,
    val themeIndex: Int = 0,
    val videoUri: String = "",
    val likesCount: Int = 108,
    val isLiked: Boolean = false
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val questionEn: String,
    val questionHi: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanation: String
)

@Entity(tableName = "tambola_terms")
data class TambolaTermEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val term: String,
    val termHi: String,
    val meaning: String
)
