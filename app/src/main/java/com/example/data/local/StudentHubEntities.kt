package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val emailOrPhone: String,
    val passwordHash: String,
    val role: String = "STUDENT", // STUDENT, TEACHER, ADMIN
    val universityCode: String = "AAU",
    val academicTrack: String = "FRESHMAN",
    val isPremium: Boolean = false,
    val subscriptionPlan: String = "Free Plan",
    val languageCode: String = "EN",
    val twoFactorEnabled: Boolean = true,
    val profileVisibility: String = "University Peers & Teachers",
    val showOnlineStatus: Boolean = true,
    val lastLoginDevice: String = "Android • Addis Ababa, ET",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "universities")
data class UniversityEntity(
    @PrimaryKey val code: String,
    val nameEn: String,
    val nameAm: String,
    val nameOm: String,
    val city: String,
    val studentCountLabel: String,
    // Configurable GPA grading scale points per university
    val aPlusPoint: Double = 4.0,
    val aPoint: Double = 4.0,
    val aMinusPoint: Double = 3.75,
    val bPlusPoint: Double = 3.5,
    val bPoint: Double = 3.0,
    val bMinusPoint: Double = 2.75,
    val cPlusPoint: Double = 2.5,
    val cPoint: Double = 2.0,
    val cMinusPoint: Double = 1.75,
    val dPoint: Double = 1.0,
    val fPoint: Double = 0.0
)

@Serializable
@Entity(tableName = "academic_tracks")
data class AcademicTrackConfigEntity(
    @PrimaryKey val trackId: String, // FRESHMAN, GRADE_9_12, SECOND_TO_FINAL, ENTRANCE_EXAM, EXIT_EXAM
    val titleEn: String,
    val titleAm: String,
    val titleOm: String,
    val subtitleEn: String,
    val courseCountLabel: String,
    val isActivated: Boolean, // Initially true only for FRESHMAN
    val badgeColorHex: String
)

@Serializable
@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,
    val titleEn: String,
    val titleAm: String,
    val titleOm: String,
    val trackId: String, // FRESHMAN, GRADE_9_12, SECOND_TO_FINAL, ENTRANCE_EXAM, EXIT_EXAM
    val levelLabel: String,
    val creditHours: Int,
    val description: String,
    val totalUnits: Int,
    val completedUnits: Int,
    val colorHex: String,
    val iconKey: String // MATH, PHYSICS, CHEMISTRY, BIOLOGY, ENGLISH, CS, LOGIC, PSYCH
)

@Serializable
@Entity(tableName = "lesson_units")
data class LessonUnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val unitNumber: Int,
    val title: String,
    val lessonCount: Int,
    val durationLabel: String,
    val summaryText: String,
    val studyNotesText: String, // Free accessible core summary & study notes
    val teacherNotesText: String, // Premium Teacher exclusive insights & exam tips
    val pdfPagesDelimited: String, // Delimited by "|||" for in-app multi-page PDF reader
    val videoTitle: String,
    val videoDurationLabel: String,
    val videoDurationSec: Int,
    val videoKeyFormulas: String, // Delimited by "|" for interactive video blackboard
    val isCompleted: Boolean = false,
    val isSavedOffline: Boolean = false,
    val offlineFileName: String = "",
    val offlineFileSizeLabel: String = "14 MB"
)

@Serializable
@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val examType: String, // QUIZ, MIDTERM, FINAL
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int, // 0=A, 1=B, 2=C, 3=D
    val explanation: String
)

@Serializable
@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val courseId: Int,
    val courseTitle: String,
    val examType: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "gpa_entries")
data class GpaCourseEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val semesterName: String, // e.g. "Year 1 • Semester I", "Year 1 • Semester II"
    val courseName: String,
    val creditHours: Int,
    val letterGrade: String, // A+, A, A-, B+, B, B-, C+, C, C-, D, F
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "chat_threads")
data class ChatThreadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val roleOrMembersLabel: String,
    val category: String, // SAVED, CONTACT, TEACHER, GROUP, CHANNEL
    val avatarInitials: String,
    val avatarColorHex: String,
    val isOnline: Boolean,
    val lastMessage: String,
    val lastMessageTime: String,
    val unreadCount: Int = 0,
    val isBlocked: Boolean = false
)

@Serializable
@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val threadId: Int,
    val senderName: String,
    val isFromMe: Boolean,
    val isTeacherBadge: Boolean = false,
    val messageText: String,
    val timeLabel: String,
    val isPinned: Boolean = false,
    val isReported: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userName: String,
    val provider: String, // Telebirr, CBE Birr
    val planName: String, // Monthly Premium, Yearly Premium, Lifetime Access
    val amountEtb: Double,
    val amountUsd: Double,
    val phoneNumber: String,
    val txReference: String,
    val status: String = "VERIFIED",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val category: String, // EXAM, COURSE, PAYMENT, SYSTEM
    val timeLabel: String,
    val isRead: Boolean = false
)
