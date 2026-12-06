package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class SuvicharItem(
    @DocumentId val id: String = "",
    val hindiText: String = "",
    val englishText: String = "",
    val author: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PathshalaLesson(
    @DocumentId val id: String = "",
    val category: String = "Tattva",
    val titleEn: String = "",
    val titleHi: String = "",
    val shloka: String = "",
    val summary: String = "",
    val content: String = "",
    val readMinutes: Long = 3L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BhajanTrack(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val artist: String = "",
    val durationSeconds: Long = 90L,
    val audioUri: String = "",
    val lyricsHi: String = "",
    val lyricsEn: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpiritualReel(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleHi: String = "",
    val subtitle: String = "",
    val caption: String = "",
    val themeIndex: Long = 0L,
    val videoUri: String = "",
    val likesCount: Long = 108L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    @DocumentId val id: String = "",
    val questionEn: String = "",
    val questionHi: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TambolaTerm(
    @DocumentId val id: String = "",
    val term: String = "",
    val termHi: String = "",
    val meaning: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JapMalaProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val beadCount: Long = 0L,
    val malasCompleted: Long = 0L,
    val selectedMantraIndex: Long = 0L,
    val soundEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizStats(
    @DocumentId val id: String = "",
    val userId: String = "",
    val streakCount: Long = 0L,
    val lastCompletedEpochDay: Long = -1L,
    val lastScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserReelLike(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reelId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
