package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FamilyMathRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "Parent must be signed in with Google before accessing family data."
        }
        return uid
    }

    fun observeKids(userId: String): Flow<List<KidProfile>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/kids"
        emitAll(
            db.collection("users").document(userId).collection("kids")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        KidProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSessions(userId: String): Flow<List<GameSession>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/sessions"
        emitAll(
            db.collection("users").document(userId).collection("sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addKid(
        userId: String,
        name: String,
        ageGroup: AgeGroup,
        avatarKey: String,
        colorKey: String,
        dailyGoalStars: Int
    ): Result<String> {
        val docPath = "users/$userId/kids"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val cleanName = name.trim().take(30)
            require(cleanName.isNotEmpty()) { "Please enter a name for your child." }
            val safeAvatar = if (KidCatalog.avatars.any { it.key == avatarKey }) avatarKey else "fox"
            val safeColor = if (KidCatalog.colors.any { it.key == colorKey }) colorKey else "teal"
            val safeGoal = dailyGoalStars.coerceIn(5, 100)
            val today = DateUtils.todayIso()

            val docRef = db.collection("users").document(uid).collection("kids").document()
            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "ageGroup" to ageGroup.name,
                "avatarKey" to safeAvatar,
                "colorKey" to safeColor,
                "totalStars" to 0L,
                "dailyStarsEarned" to 0L,
                "dailyGoalStars" to safeGoal.toLong(),
                "dailyGoalDate" to today,
                "currentStreak" to 0L,
                "bestStreak" to 0L,
                "totalSolved" to 0L,
                "totalCorrect" to 0L,
                "gamesPlayed" to 0L,
                "bestBubbleScore" to 0L,
                "lastPlayedDate" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateKidProfile(
        userId: String,
        kidId: String,
        name: String,
        ageGroup: AgeGroup,
        avatarKey: String,
        colorKey: String,
        dailyGoalStars: Int
    ): Result<Unit> {
        val docPath = "users/$userId/kids/$kidId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(kidId.isNotBlank()) { "Kid ID must not be blank." }
            val cleanName = name.trim().take(30)
            require(cleanName.isNotEmpty()) { "Please enter a name for your child." }
            val safeAvatar = if (KidCatalog.avatars.any { it.key == avatarKey }) avatarKey else "fox"
            val safeColor = if (KidCatalog.colors.any { it.key == colorKey }) colorKey else "teal"
            val safeGoal = dailyGoalStars.coerceIn(5, 100)

            db.collection("users").document(uid).collection("kids").document(kidId)
                .update(
                    mapOf(
                        "name" to cleanName,
                        "ageGroup" to ageGroup.name,
                        "avatarKey" to safeAvatar,
                        "colorKey" to safeColor,
                        "dailyGoalStars" to safeGoal.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordGameCompletion(
        userId: String,
        kid: KidProfile,
        gameType: GameType,
        topic: MathTopic,
        correctCount: Int,
        totalCount: Int,
        starsEarned: Int,
        score: Int
    ): Result<Unit> {
        val batchPath = "users/$userId/kids/${kid.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(kid.id.isNotBlank()) { "Kid ID must not be blank." }

            val safeTotal = totalCount.coerceIn(1, 500)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safeStars = starsEarned.coerceIn(0, 200)
            val safeScore = score.coerceIn(0, 100000)

            val today = DateUtils.todayIso()
            val yesterday = DateUtils.yesterdayIso()
            val newDailyStars = if (kid.dailyGoalDate == today) {
                (kid.dailyStarsEarned + safeStars).coerceIn(0L, 10000L)
            } else {
                safeStars.toLong().coerceIn(0L, 10000L)
            }
            val newStreak = when (kid.lastPlayedDate) {
                today -> kid.currentStreak.coerceAtLeast(1L)
                yesterday -> kid.currentStreak + 1L
                else -> 1L
            }.coerceIn(0L, 3650L)
            val newBestStreak = maxOf(kid.bestStreak, newStreak).coerceIn(0L, 3650L)
            val newBubbleHigh = if (gameType == GameType.BUBBLE_POP) {
                maxOf(kid.bestBubbleScore, safeScore.toLong())
            } else {
                kid.bestBubbleScore
            }.coerceIn(0L, 100000L)

            val newTotalSolved = (kid.totalSolved + safeTotal).coerceIn(0L, 1000000L)
            val newTotalCorrect = (kid.totalCorrect + safeCorrect).coerceIn(0L, newTotalSolved)
            val newTotalStars = (kid.totalStars + safeStars).coerceIn(0L, 1000000L)
            val newGamesPlayed = (kid.gamesPlayed + 1L).coerceIn(0L, 1000000L)

            val kidRef = db.collection("users").document(uid).collection("kids").document(kid.id)
            val sessionRef = db.collection("users").document(uid).collection("sessions").document()

            val batch = db.batch()
            batch.update(
                kidRef,
                mapOf(
                    "totalStars" to newTotalStars,
                    "dailyStarsEarned" to newDailyStars,
                    "dailyGoalDate" to today,
                    "currentStreak" to newStreak,
                    "bestStreak" to newBestStreak,
                    "totalSolved" to newTotalSolved,
                    "totalCorrect" to newTotalCorrect,
                    "gamesPlayed" to newGamesPlayed,
                    "bestBubbleScore" to newBubbleHigh,
                    "lastPlayedDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                sessionRef,
                mapOf(
                    "userId" to uid,
                    "kidId" to kid.id,
                    "gameType" to gameType.name,
                    "topic" to topic.name,
                    "correctCount" to safeCorrect.toLong(),
                    "totalCount" to safeTotal.toLong(),
                    "starsEarned" to safeStars.toLong(),
                    "score" to safeScore.toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, batchPath)
            Result.failure(e)
        }
    }

    suspend fun deleteKidWithSessions(userId: String, kidId: String): Result<Unit> {
        val docPath = "users/$userId/kids/$kidId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(kidId.isNotBlank()) { "Kid ID must not be blank." }

            val sessionsSnapshot = db.collection("users").document(uid)
                .collection("sessions")
                .whereEqualTo("kidId", kidId)
                .get()
                .await()

            val batch = db.batch()
            for (doc in sessionsSnapshot.documents) {
                batch.delete(doc.reference)
            }
            val kidRef = db.collection("users").document(uid).collection("kids").document(kidId)
            batch.delete(kidRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
