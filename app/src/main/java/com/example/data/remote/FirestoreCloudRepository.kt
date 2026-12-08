package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

class FirestoreCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun handleListenerError(error: Throwable, operationType: OperationType, path: String, expectedUid: String?) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    suspend fun ensureUserProfile(firebaseUser: FirebaseUser): Result<FirestoreUserProfile> {
        val uid = firebaseUser.uid
        val docPath = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(FirestoreUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) return Result.success(existing)
            }
            val isBootstrapAdmin = firebaseUser.isEmailVerified &&
                firebaseUser.email.equals("maherhusen04@gmail.com", ignoreCase = true)
            val initialRole = if (isBootstrapAdmin) "ADMIN" else "STUDENT"
            val initialName = firebaseUser.displayName?.takeIf { it.isNotBlank() }?.take(100)
                ?: firebaseUser.email?.substringBefore("@")?.take(100)
                ?: "Ethiopian Student"
            val payload = mapOf(
                "userId" to uid,
                "fullName" to initialName,
                "email" to (firebaseUser.email ?: "").take(150),
                "role" to initialRole,
                "universityCode" to "AAU",
                "academicTrack" to "FRESHMAN",
                "premiumActive" to isBootstrapAdmin,
                "subscriptionPlan" to if (isBootstrapAdmin) "Faculty & Admin Access" else "Free Basic Access",
                "languageCode" to "EN",
                "twoFactorEnabled" to true,
                "profileVisibility" to "University Peers & Teachers",
                "showOnlineStatus" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val created = docRef.get().await()
                .toObject(FirestoreUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: FirestoreUserProfile(id = uid, userId = uid, fullName = initialName, email = firebaseUser.email ?: "", role = initialRole, premiumActive = isBootstrapAdmin)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(FirestoreUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun updateUserProfileFields(userId: String, updates: Map<String, Any>): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId || updates.isNotEmpty())
            val safeUpdates = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(userId).update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeGpaEntries(userId: String): Flow<List<FirestoreGpaEntry>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/gpa_entries"
        emitAll(
            db.collection("users").document(userId).collection("gpa_entries")
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreGpaEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun upsertGpaEntry(
        userId: String,
        entryDocId: String?,
        semesterName: String,
        courseName: String,
        creditHours: Int,
        letterGrade: String
    ): Result<Unit> {
        val colPath = "users/$userId/gpa_entries"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCredits = creditHours.coerceIn(1, 10).toLong()
            val safeSem = semesterName.trim().take(80)
            val safeCourse = courseName.trim().take(120)
            require(safeSem.isNotEmpty() && safeCourse.isNotEmpty()) { "Semester and course name are required." }
            val col = db.collection("users").document(uid).collection("gpa_entries")
            if (entryDocId.isNullOrBlank()) {
                val ref = col.document()
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "semesterName" to safeSem,
                        "courseName" to safeCourse,
                        "creditHours" to safeCredits,
                        "letterGrade" to letterGrade,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                col.document(entryDocId).update(
                    mapOf(
                        "semesterName" to safeSem,
                        "courseName" to safeCourse,
                        "creditHours" to safeCredits,
                        "letterGrade" to letterGrade,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, colPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGpaEntry(userId: String, entryDocId: String): Result<Unit> {
        val docPath = "users/$userId/gpa_entries/$entryDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(entryDocId.isNotBlank())
            db.collection("users").document(uid).collection("gpa_entries").document(entryDocId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeQuizAttempts(userId: String): Flow<List<FirestoreQuizAttempt>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/quiz_attempts"
        emitAll(
            db.collection("users").document(userId).collection("quiz_attempts")
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreQuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun recordQuizAttempt(
        userId: String,
        courseId: Int,
        courseTitle: String,
        examType: String,
        score: Int,
        totalQuestions: Int
    ): Result<Unit> {
        val path = "users/$userId/quiz_attempts"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val ref = db.collection("users").document(uid).collection("quiz_attempts").document()
            ref.set(
                mapOf(
                    "userId" to uid,
                    "courseId" to courseId.toLong(),
                    "courseTitle" to courseTitle.take(120),
                    "examType" to examType,
                    "score" to score.coerceAtLeast(0).toLong(),
                    "totalQuestions" to totalQuestions.coerceAtLeast(1).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeLessonProgress(userId: String): Flow<List<FirestoreLessonProgress>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/lesson_progress"
        emitAll(
            db.collection("users").document(userId).collection("lesson_progress")
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreLessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun saveLessonProgress(
        userId: String,
        unitId: Int,
        courseId: Int,
        completed: Boolean,
        savedOffline: Boolean
    ): Result<Unit> {
        val docId = "unit_$unitId"
        val docPath = "users/$userId/lesson_progress/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("lesson_progress").document(docId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "savedOffline" to savedOffline,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "unitId" to unitId.toLong(),
                        "courseId" to courseId.toLong(),
                        "completed" to completed,
                        "savedOffline" to savedOffline,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeTransactions(userId: String): Flow<List<FirestoreTransaction>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun recordVerifiedPayment(
        userId: String,
        provider: String,
        planName: String,
        amountEtb: Double,
        amountUsd: Double,
        phoneNumber: String,
        txReference: String
    ): Result<Unit> {
        val path = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val batch = db.batch()
            val txRef = db.collection("users").document(uid).collection("transactions").document()
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "provider" to provider,
                    "planName" to planName.take(80),
                    "amountEtb" to amountEtb,
                    "amountUsd" to amountUsd,
                    "phoneNumber" to phoneNumber.take(30),
                    "txReference" to txReference.take(64),
                    "status" to "VERIFIED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val userRef = db.collection("users").document(uid)
            batch.update(
                userRef,
                mapOf(
                    "premiumActive" to true,
                    "subscriptionPlan" to "$planName ($provider)".take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // Published Shared Curriculum Streams (Query filter aligns 1:1 with firestore.rules)
    fun observePublishedAcademicTracks(userId: String): Flow<List<FirestoreAcademicTrack>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "academic_tracks"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreAcademicTrack::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observePublishedUniversities(userId: String): Flow<List<FirestoreUniversity>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "universities"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreUniversity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observePublishedCourses(userId: String): Flow<List<FirestoreCourse>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "courses"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreCourse::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observePublicThreadMessages(userId: String, threadId: String): Flow<List<FirestoreChatMessage>> = flow {
        if (userId.isBlank() || threadId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "chat_threads/$threadId/messages"
        emitAll(
            db.collection("chat_threads").document(threadId).collection("messages")
                .whereEqualTo("threadPublic", true)
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun sendPublicThreadMessage(
        threadId: String,
        senderName: String,
        messageText: String
    ): Result<Unit> {
        val path = "chat_threads/$threadId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = messageText.trim().take(2000)
            require(cleanText.isNotEmpty())
            val msgRef = db.collection("chat_threads").document(threadId).collection("messages").document()
            msgRef.set(
                mapOf(
                    "threadId" to threadId,
                    "senderUid" to uid,
                    "senderName" to senderName.take(100),
                    "messageText" to cleanText,
                    "pinned" to false,
                    "reported" to false,
                    "threadPublic" to true,
                    "participantUids" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // Admin Cloud Mutations
    suspend fun adminUpsertTrack(trackId: String, titleEn: String, activated: Boolean, label: String): Result<Unit> {
        val docPath = "academic_tracks/$trackId"
        return try {
            requireUserId()
            db.collection("academic_tracks").document(trackId).set(
                mapOf(
                    "trackId" to trackId,
                    "titleEn" to titleEn.take(100),
                    "activated" to activated,
                    "courseCountLabel" to label.take(80),
                    "published" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminUpsertUniversity(
        code: String,
        nameEn: String,
        city: String,
        aMinus: Double,
        bPlus: Double,
        cPlus: Double
    ): Result<Unit> {
        val cleanCode = code.uppercase().trim()
        val docPath = "universities/$cleanCode"
        return try {
            requireUserId()
            db.collection("universities").document(cleanCode).set(
                mapOf(
                    "code" to cleanCode,
                    "nameEn" to nameEn.take(120),
                    "city" to city.take(60),
                    "aMinusPoint" to aMinus,
                    "bPlusPoint" to bPlus,
                    "cPlusPoint" to cPlus,
                    "published" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminPublishCourse(
        courseId: Int,
        code: String,
        titleEn: String,
        trackId: String,
        creditHours: Int,
        description: String
    ): Result<Unit> {
        val docId = "course_$courseId"
        val docPath = "courses/$docId"
        return try {
            requireUserId()
            db.collection("courses").document(docId).set(
                mapOf(
                    "courseId" to courseId.toLong(),
                    "code" to code.take(30),
                    "titleEn" to titleEn.take(120),
                    "trackId" to trackId,
                    "creditHours" to creditHours.coerceIn(1, 10).toLong(),
                    "description" to description.take(800),
                    "published" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllUsersForAdmin(adminUid: String): Flow<List<FirestoreUserProfile>> = flow {
        if (adminUid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap -> snap.toObjects(FirestoreUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleListenerError(error, OperationType.LIST, path, adminUid)
                    throw error
                }
        )
    }

    suspend fun adminUpdateUserPremium(
        targetUserId: String,
        premiumActive: Boolean,
        subscriptionPlan: String
    ): Result<Unit> {
        val docPath = "users/$targetUserId"
        return try {
            requireUserId()
            require(targetUserId.isNotBlank())
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "premiumActive" to premiumActive,
                    "subscriptionPlan" to subscriptionPlan.take(80),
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

    suspend fun updateChatMessageFlags(
        threadId: String,
        messageDocId: String,
        pinned: Boolean,
        reported: Boolean
    ): Result<Unit> {
        val docPath = "chat_threads/$threadId/messages/$messageDocId"
        return try {
            requireUserId()
            require(threadId.isNotBlank() && messageDocId.isNotBlank())
            db.collection("chat_threads").document(threadId)
                .collection("messages").document(messageDocId)
                .update(mapOf("pinned" to pinned, "reported" to reported))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePublicThreadMessage(threadId: String, messageDocId: String): Result<Unit> {
        val docPath = "chat_threads/$threadId/messages/$messageDocId"
        return try {
            requireUserId()
            require(threadId.isNotBlank() && messageDocId.isNotBlank())
            db.collection("chat_threads").document(threadId)
                .collection("messages").document(messageDocId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
