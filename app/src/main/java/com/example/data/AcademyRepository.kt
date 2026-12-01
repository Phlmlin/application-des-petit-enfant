package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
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

class AcademyRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("L'utilisateur doit être connecté avec Google avant d'accéder aux données.")
        }
        return uid
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeStages(): Flow<Map<String, StageProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/stages"
        emitAll(
            db.collection("users").document(uid).collection("stages")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val item = doc.toObject(
                            StageProgress::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                        if (item != null) doc.id to item else null
                    }.toMap()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createInitialProfile(
        childName: String,
        avatarSkin: Int,
        avatarHair: Int,
        avatarShirt: Int,
        niveauIndex: Int
    ): Result<Unit> {
        val trimmedName = childName.trim().take(40)
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Merci d'indiquer un prénom."))
        }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "childName" to trimmedName,
                "avatarId" to "hero",
                "avatarSkin" to avatarSkin.coerceIn(0, 3),
                "avatarHair" to avatarHair.coerceIn(0, 3),
                "avatarShirt" to avatarShirt.coerceIn(0, 3),
                "avatarAccessory" to "",
                "ownedAccessories" to emptyList<String>(),
                "totalStars" to 0,
                "coins" to 0,
                "currentStage" to 1,
                "streakDays" to 1,
                "niveauIndex" to niveauIndex.coerceIn(0, 14),
                "activeMode" to "enfants",
                "soundEnabled" to true,
                "profileCompleted" to true,
                "unlockedBadges" to emptyList<String>(),
                "visitedWorlds" to emptyList<String>(),
                "acquiredSkills" to emptyList<String>(),
                "playSeconds" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safePayload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(safePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordStageCompletion(
        stageId: String,
        mode: String,
        worldId: String,
        existingStage: StageProgress?,
        stars: Int,
        bestScore: Int,
        runs: Int,
        perfect: Boolean,
        adaptiveLevel: Int,
        profileUpdates: Map<String, Any>
    ): Result<Unit> {
        var stagePath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stages/$stageId"
        return try {
            val uid = requireUserId()
            require(stageId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Identifiant d'étape invalide" }
            val userRef = db.collection("users").document(uid)
            val stageRef = userRef.collection("stages").document(stageId)
            stagePath = stageRef.path

            val safeStars = stars.coerceIn(0, 3)
            val safeScore = bestScore.coerceIn(0, 100)
            val safeRuns = runs.coerceIn(0, 100000)
            val safeLevel = adaptiveLevel.coerceIn(1, 8)
            val safeMode = if (mode == "adultes") "adultes" else "enfants"

            val stageSnapshot = if (existingStage != null) null else stageRef.get().await()
            val exists = existingStage != null || (stageSnapshot?.exists() == true)

            if (!exists) {
                val createMap = mapOf(
                    "userId" to uid,
                    "mode" to safeMode,
                    "worldId" to worldId.take(32),
                    "completed" to true,
                    "stars" to safeStars,
                    "bestScore" to safeScore,
                    "runs" to safeRuns,
                    "perfect" to perfect,
                    "adaptiveLevel" to safeLevel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stageRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "completed" to true,
                    "stars" to safeStars,
                    "bestScore" to safeScore,
                    "runs" to safeRuns,
                    "perfect" to perfect,
                    "adaptiveLevel" to safeLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stageRef.update(updateMap).await()
            }

            val profileMap = profileUpdates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userRef.update(profileMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, stagePath)
            Result.failure(e)
        }
    }

    suspend fun resetAllProgress(existingStageIds: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path

            // Delete existing stage documents
            val stagesCol = userRef.collection("stages")
            for (stageId in existingStageIds) {
                if (stageId.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
                    stagesCol.document(stageId).delete().await()
                }
            }

            // Reset user profile progress counters while keeping childName & avatar colors
            userRef.update(
                mapOf(
                    "totalStars" to 0,
                    "coins" to 0,
                    "currentStage" to 1,
                    "streakDays" to 0,
                    "ownedAccessories" to emptyList<String>(),
                    "avatarAccessory" to "",
                    "niveauIndex" to 0,
                    "activeMode" to "enfants",
                    "unlockedBadges" to emptyList<String>(),
                    "visitedWorlds" to emptyList<String>(),
                    "acquiredSkills" to emptyList<String>(),
                    "playSeconds" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
