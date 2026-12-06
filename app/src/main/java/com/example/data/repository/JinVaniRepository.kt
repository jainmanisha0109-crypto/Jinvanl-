package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.BhajanTrack
import com.example.data.firebase.JapMalaProgress
import com.example.data.firebase.OperationType
import com.example.data.firebase.PathshalaLesson
import com.example.data.firebase.QuizQuestion
import com.example.data.firebase.QuizStats
import com.example.data.firebase.SpiritualReel
import com.example.data.firebase.SuvicharItem
import com.example.data.firebase.TambolaTerm
import com.example.data.firebase.UserBookmark
import com.example.data.firebase.UserReelLike
import com.example.data.firebase.handleFirestoreError
import com.example.data.local.AppSettingsPrefs
import com.example.data.local.PreferencesManager
import com.example.data.local.SeedData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAPPED_ADMIN_EMAIL = "jain.manisha0109@gmail.com"
private val VALID_CATEGORIES = setOf("Tattva", "Tirthankaras", "Vrat", "Granth", "Stories", "Glossary")

class JinVaniRepository(
    private val db: FirebaseFirestore,
    private val prefs: PreferencesManager,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context, prefs: PreferencesManager) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        prefs = prefs
    )

    val appSettingsPrefs: Flow<AppSettingsPrefs> = prefs.appSettingsPrefs

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- Admin Status Check ---
    suspend fun checkIsAdmin(userId: String): Boolean {
        val user = auth.currentUser
        if (user != null && user.uid == userId &&
            user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) &&
            user.isEmailVerified
        ) {
            return true
        }
        val path = "admins/$userId"
        return try {
            val snap = db.collection("admins").document(userId).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // --- Real-time Shared Published Collections ---
    fun observeSuvichar(userId: String): Flow<List<SuvicharItem>> = flow {
        val path = "suvichar"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SuvicharItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeLessons(userId: String): Flow<List<PathshalaLesson>> = flow {
        val path = "pathshala_lessons"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PathshalaLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeBhajans(userId: String): Flow<List<BhajanTrack>> = flow {
        val path = "bhajans"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BhajanTrack::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeReels(userId: String): Flow<List<SpiritualReel>> = flow {
        val path = "reels"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SpiritualReel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeQuizQuestions(userId: String): Flow<List<QuizQuestion>> = flow {
        val path = "quiz_questions"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeTambolaTerms(userId: String): Flow<List<TambolaTerm>> = flow {
        val path = "tambola_terms"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TambolaTerm::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    // --- Real-time User-Scoped Progress ---
    fun observeJapMala(userId: String): Flow<JapMalaProgress> = flow {
        val path = "users/$userId/jap_mala/state"
        emitAll(
            db.collection("users").document(userId).collection("jap_mala").document("state")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(JapMalaProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: JapMalaProgress(userId = userId)
                    } else {
                        JapMalaProgress(userId = userId)
                    }
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeQuizStats(userId: String): Flow<QuizStats> = flow {
        val path = "users/$userId/quiz_stats/state"
        emitAll(
            db.collection("users").document(userId).collection("quiz_stats").document("state")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(QuizStats::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: QuizStats(userId = userId)
                    } else {
                        QuizStats(userId = userId)
                    }
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    fun observeBookmarkIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.lessonId }
                        .toSet()
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeLikedReelIds(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/liked_reels"
        emitAll(
            db.collection("users").document(userId).collection("liked_reels")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserReelLike::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.reelId }
                        .toSet()
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    // --- User-Scoped Mutations ---
    suspend fun saveJapMalaState(
        userId: String,
        beadCount: Long,
        malasCompleted: Long,
        selectedMantraIndex: Long,
        soundEnabled: Boolean,
        vibrateEnabled: Boolean,
        docExists: Boolean
    ): Result<Unit> {
        val path = "users/$userId/jap_mala/state"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val ref = db.collection("users").document(uid).collection("jap_mala").document("state")
            val safeBead = beadCount.coerceIn(0L, 108L)
            val safeMalas = malasCompleted.coerceIn(0L, 1000000L)
            val safeMantra = selectedMantraIndex.coerceIn(0L, 50L)

            if (docExists) {
                ref.update(
                    mapOf(
                        "beadCount" to safeBead,
                        "malasCompleted" to safeMalas,
                        "selectedMantraIndex" to safeMantra,
                        "soundEnabled" to soundEnabled,
                        "vibrateEnabled" to vibrateEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "beadCount" to safeBead,
                        "malasCompleted" to safeMalas,
                        "selectedMantraIndex" to safeMantra,
                        "soundEnabled" to soundEnabled,
                        "vibrateEnabled" to vibrateEnabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (docExists) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuizStats(
        userId: String,
        streakCount: Long,
        lastCompletedEpochDay: Long,
        lastScore: Long,
        docExists: Boolean
    ): Result<Unit> {
        val path = "users/$userId/quiz_stats/state"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val ref = db.collection("users").document(uid).collection("quiz_stats").document("state")
            if (docExists) {
                ref.update(
                    mapOf(
                        "streakCount" to streakCount.coerceIn(0L, 100000L),
                        "lastCompletedEpochDay" to lastCompletedEpochDay,
                        "lastScore" to lastScore.coerceIn(0L, 50L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "streakCount" to streakCount.coerceIn(0L, 100000L),
                        "lastCompletedEpochDay" to lastCompletedEpochDay,
                        "lastScore" to lastScore.coerceIn(0L, 50L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (docExists) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonBookmark(userId: String, lessonId: String, currentlyBookmarked: Boolean): Result<Unit> {
        val path = "users/$userId/bookmarks/$lessonId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(lessonId.isNotBlank() && lessonId.length <= 128) { "Invalid lessonId" }
            val ref = db.collection("users").document(uid).collection("bookmarks").document(lessonId)
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to lessonId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyBookmarked) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReelLike(
        userId: String,
        reel: SpiritualReel,
        currentlyLiked: Boolean,
        isCloudBackedReel: Boolean
    ): Result<Unit> {
        val likePath = "users/$userId/liked_reels/${reel.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(reel.id.isNotBlank() && reel.id.length <= 128) { "Invalid reelId" }
            val likeRef = db.collection("users").document(uid).collection("liked_reels").document(reel.id)
            if (currentlyLiked) {
                likeRef.delete().await()
            } else {
                likeRef.set(
                    mapOf(
                        "userId" to uid,
                        "reelId" to reel.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (isCloudBackedReel) {
                val delta = if (currentlyLiked) -1L else 1L
                val nextCount = (reel.likesCount + delta).coerceAtLeast(0L)
                db.collection("reels").document(reel.id).update(
                    mapOf(
                        "likesCount" to nextCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, likePath)
            Result.failure(e)
        }
    }

    // --- Admin Cloud Seeding ---
    suspend fun seedDefaultContentIfEmpty(): Result<Int> {
        return try {
            val uid = requireUserId()
            var seededCount = 0

            if (db.collection("suvichar").whereEqualTo("published", true).limit(1).get().await().isEmpty) {
                SeedData.suvicharList.forEach { item ->
                    db.collection("suvichar").document(item.id).set(
                        mapOf(
                            "hindiText" to item.hindiText,
                            "englishText" to item.englishText,
                            "author" to item.author,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    seededCount++
                }
            }

            if (db.collection("pathshala_lessons").whereEqualTo("published", true).limit(1).get().await().isEmpty) {
                SeedData.lessonsList.forEach { item ->
                    db.collection("pathshala_lessons").document(item.id).set(
                        mapOf(
                            "category" to item.category,
                            "titleEn" to item.titleEn,
                            "titleHi" to item.titleHi,
                            "shloka" to item.shloka,
                            "summary" to item.summary,
                            "content" to item.content,
                            "readMinutes" to item.readMinutes,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    seededCount++
                }
            }

            if (db.collection("bhajans").whereEqualTo("published", true).limit(1).get().await().isEmpty) {
                SeedData.bhajansList.forEach { item ->
                    db.collection("bhajans").document(item.id).set(
                        mapOf(
                            "title" to item.title,
                            "titleHi" to item.titleHi,
                            "artist" to item.artist,
                            "durationSeconds" to item.durationSeconds,
                            "audioUri" to item.audioUri,
                            "lyricsHi" to item.lyricsHi,
                            "lyricsEn" to item.lyricsEn,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    seededCount++
                }
            }

            if (db.collection("reels").whereEqualTo("published", true).limit(1).get().await().isEmpty) {
                SeedData.reelsList.forEach { item ->
                    db.collection("reels").document(item.id).set(
                        mapOf(
                            "title" to item.title,
                            "titleHi" to item.titleHi,
                            "subtitle" to item.subtitle,
                            "caption" to item.caption,
                            "themeIndex" to item.themeIndex,
                            "videoUri" to item.videoUri,
                            "likesCount" to item.likesCount,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    seededCount++
                }
            }

            if (db.collection("quiz_questions").whereEqualTo("published", true).limit(1).get().await().isEmpty) {
                SeedData.quizQuestionsList.forEach { item ->
                    db.collection("quiz_questions").document(item.id).set(
                        mapOf(
                            "questionEn" to item.questionEn,
                            "questionHi" to item.questionHi,
                            "optionA" to item.optionA,
                            "optionB" to item.optionB,
                            "optionC" to item.optionC,
                            "optionD" to item.optionD,
                            "correctIndex" to item.correctIndex,
                            "explanation" to item.explanation,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    seededCount++
                }
            }

            if (db.collection("tambola_terms").whereEqualTo("published", true).limit(1).get().await().isEmpty) {
                SeedData.tambolaTermsList.forEach { item ->
                    db.collection("tambola_terms").document(item.id).set(
                        mapOf(
                            "term" to item.term,
                            "termHi" to item.termHi,
                            "meaning" to item.meaning,
                            "published" to true,
                            "createdBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    seededCount++
                }
            }

            Result.success(seededCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_default_content")
            Result.failure(e)
        }
    }

    // --- Admin CRUD Operations ---
    suspend fun saveSuvichar(item: SuvicharItem, isUpdate: Boolean): Result<Unit> {
        var path = "suvichar"
        return try {
            val uid = requireUserId()
            val hindi = item.hindiText.trim().take(600)
            val english = item.englishText.trim().take(600)
            val author = item.author.trim().ifBlank { "Jain Wisdom" }.take(160)
            require(hindi.isNotEmpty() || english.isNotEmpty()) { "Quote text is required" }

            if (isUpdate && item.id.isNotBlank()) {
                val ref = db.collection("suvichar").document(item.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "hindiText" to hindi,
                        "englishText" to english,
                        "author" to author,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("suvichar").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "hindiText" to hindi,
                        "englishText" to english,
                        "author" to author,
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSuvichar(id: String): Result<Unit> = deleteDoc("suvichar", id)

    suspend fun saveLesson(item: PathshalaLesson, isUpdate: Boolean): Result<Unit> {
        var path = "pathshala_lessons"
        return try {
            val uid = requireUserId()
            val cat = item.category.trim().let { if (it in VALID_CATEGORIES) it else "Tattva" }
            val titleEn = item.titleEn.trim().take(200)
            val content = item.content.trim().take(10000)
            require(titleEn.isNotEmpty() && content.isNotEmpty()) { "Title and content required" }
            val summary = item.summary.trim().ifBlank { content.take(120) }.take(600)

            if (isUpdate && item.id.isNotBlank()) {
                val ref = db.collection("pathshala_lessons").document(item.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "category" to cat,
                        "titleEn" to titleEn,
                        "titleHi" to item.titleHi.trim().take(200),
                        "shloka" to item.shloka.trim().take(500),
                        "summary" to summary,
                        "content" to content,
                        "readMinutes" to item.readMinutes.coerceIn(1L, 120L),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("pathshala_lessons").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "category" to cat,
                        "titleEn" to titleEn,
                        "titleHi" to item.titleHi.trim().take(200),
                        "shloka" to item.shloka.trim().take(500),
                        "summary" to summary,
                        "content" to content,
                        "readMinutes" to item.readMinutes.coerceIn(1L, 120L),
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLesson(id: String): Result<Unit> = deleteDoc("pathshala_lessons", id)

    suspend fun saveBhajan(item: BhajanTrack, isUpdate: Boolean): Result<Unit> {
        var path = "bhajans"
        return try {
            val uid = requireUserId()
            val title = item.title.trim().take(200)
            require(title.isNotEmpty()) { "Bhajan title required" }
            val artist = item.artist.trim().ifBlank { "Sacred Jin Vani" }.take(160)

            if (isUpdate && item.id.isNotBlank()) {
                val ref = db.collection("bhajans").document(item.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "title" to title,
                        "titleHi" to item.titleHi.trim().take(200),
                        "artist" to artist,
                        "durationSeconds" to item.durationSeconds.coerceIn(5L, 7200L),
                        "audioUri" to item.audioUri.trim().take(1000),
                        "lyricsHi" to item.lyricsHi.trim().take(8000),
                        "lyricsEn" to item.lyricsEn.trim().take(8000),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("bhajans").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "title" to title,
                        "titleHi" to item.titleHi.trim().take(200),
                        "artist" to artist,
                        "durationSeconds" to item.durationSeconds.coerceIn(5L, 7200L),
                        "audioUri" to item.audioUri.trim().take(1000),
                        "lyricsHi" to item.lyricsHi.trim().take(8000),
                        "lyricsEn" to item.lyricsEn.trim().take(8000),
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBhajan(id: String): Result<Unit> = deleteDoc("bhajans", id)

    suspend fun saveReel(item: SpiritualReel, isUpdate: Boolean): Result<Unit> {
        var path = "reels"
        return try {
            val uid = requireUserId()
            val title = item.title.trim().take(200)
            require(title.isNotEmpty()) { "Reel title required" }

            if (isUpdate && item.id.isNotBlank()) {
                val ref = db.collection("reels").document(item.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "title" to title,
                        "titleHi" to item.titleHi.trim().take(200),
                        "subtitle" to item.subtitle.trim().take(240),
                        "caption" to item.caption.trim().take(1200),
                        "themeIndex" to item.themeIndex.coerceIn(0L, 20L),
                        "videoUri" to item.videoUri.trim().take(1000),
                        "likesCount" to item.likesCount.coerceIn(0L, 100000000L),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("reels").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "title" to title,
                        "titleHi" to item.titleHi.trim().take(200),
                        "subtitle" to item.subtitle.trim().ifBlank { "Jain Reflection" }.take(240),
                        "caption" to item.caption.trim().take(1200),
                        "themeIndex" to item.themeIndex.coerceIn(0L, 20L),
                        "videoUri" to item.videoUri.trim().take(1000),
                        "likesCount" to item.likesCount.coerceIn(0L, 100000000L),
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReel(id: String): Result<Unit> = deleteDoc("reels", id)

    suspend fun saveQuizQuestion(item: QuizQuestion, isUpdate: Boolean): Result<Unit> {
        var path = "quiz_questions"
        return try {
            val uid = requireUserId()
            val qEn = item.questionEn.trim().take(500)
            val a = item.optionA.trim().take(240)
            val b = item.optionB.trim().take(240)
            val c = item.optionC.trim().ifBlank { "-" }.take(240)
            val d = item.optionD.trim().ifBlank { "-" }.take(240)
            require(qEn.isNotEmpty() && a.isNotEmpty() && b.isNotEmpty()) { "Question and options required" }

            if (isUpdate && item.id.isNotBlank()) {
                val ref = db.collection("quiz_questions").document(item.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "questionEn" to qEn,
                        "questionHi" to item.questionHi.trim().take(500),
                        "optionA" to a,
                        "optionB" to b,
                        "optionC" to c,
                        "optionD" to d,
                        "correctIndex" to item.correctIndex.coerceIn(0L, 3L),
                        "explanation" to item.explanation.trim().take(1000),
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("quiz_questions").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "questionEn" to qEn,
                        "questionHi" to item.questionHi.trim().take(500),
                        "optionA" to a,
                        "optionB" to b,
                        "optionC" to c,
                        "optionD" to d,
                        "correctIndex" to item.correctIndex.coerceIn(0L, 3L),
                        "explanation" to item.explanation.trim().take(1000),
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuizQuestion(id: String): Result<Unit> = deleteDoc("quiz_questions", id)

    suspend fun saveTambolaTerm(item: TambolaTerm, isUpdate: Boolean): Result<Unit> {
        var path = "tambola_terms"
        return try {
            val uid = requireUserId()
            val term = item.term.trim().take(100)
            val meaning = item.meaning.trim().ifBlank { "Sacred Jain concept" }.take(500)
            require(term.isNotEmpty()) { "Term is required" }

            if (isUpdate && item.id.isNotBlank()) {
                val ref = db.collection("tambola_terms").document(item.id)
                path = ref.path
                ref.update(
                    mapOf(
                        "term" to term,
                        "termHi" to item.termHi.trim().take(100),
                        "meaning" to meaning,
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val ref = db.collection("tambola_terms").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "term" to term,
                        "termHi" to item.termHi.trim().take(100),
                        "meaning" to meaning,
                        "published" to true,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTambolaTerm(id: String): Result<Unit> = deleteDoc("tambola_terms", id)

    private suspend fun deleteDoc(collection: String, id: String): Result<Unit> {
        val path = "$collection/$id"
        return try {
            requireUserId()
            require(id.isNotBlank()) { "Document ID cannot be blank" }
            db.collection(collection).document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Local UI Preferences ---
    suspend fun setShowHindi(enabled: Boolean) = prefs.setShowHindi(enabled)
    suspend fun setTtsRate(rate: Float) = prefs.setTtsRate(rate)
}
