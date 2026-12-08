package com.example.data.remote

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val role: String = "STUDENT",
    val universityCode: String = "AAU",
    val academicTrack: String = "FRESHMAN",
    val premiumActive: Boolean = false,
    val subscriptionPlan: String = "Free Basic Access",
    val languageCode: String = "EN",
    val twoFactorEnabled: Boolean = true,
    val profileVisibility: String = "University Peers & Teachers",
    val showOnlineStatus: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreGpaEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val semesterName: String = "",
    val courseName: String = "",
    val creditHours: Long = 3L,
    val letterGrade: String = "A",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreQuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: Long = 1L,
    val courseTitle: String = "",
    val examType: String = "QUIZ",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreLessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val unitId: Long = 1L,
    val courseId: Long = 1L,
    val completed: Boolean = false,
    val savedOffline: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val provider: String = "Telebirr",
    val planName: String = "",
    val amountEtb: Double = 0.0,
    val amountUsd: Double = 0.0,
    val phoneNumber: String = "",
    val txReference: String = "",
    val status: String = "VERIFIED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreUniversity(
    @DocumentId val id: String = "",
    val code: String = "",
    val nameEn: String = "",
    val nameAm: String = "",
    val nameOm: String = "",
    val city: String = "",
    val studentCountLabel: String = "",
    val aMinusPoint: Double = 3.75,
    val bPlusPoint: Double = 3.5,
    val cPlusPoint: Double = 2.5,
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreAcademicTrack(
    @DocumentId val id: String = "",
    val trackId: String = "",
    val titleEn: String = "",
    val activated: Boolean = false,
    val courseCountLabel: String = "",
    val published: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCourse(
    @DocumentId val id: String = "",
    val courseId: Long = 1L,
    val code: String = "",
    val titleEn: String = "",
    val trackId: String = "FRESHMAN",
    val creditHours: Long = 3L,
    val description: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreChatMessage(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val messageText: String = "",
    val pinned: Boolean = false,
    val reported: Boolean = false,
    val threadPublic: Boolean = true,
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)
