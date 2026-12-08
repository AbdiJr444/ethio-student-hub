package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentHubDao {

    // --- Users ---
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Int): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE LOWER(emailOrPhone) = LOWER(:emailOrPhone) LIMIT 1")
    suspend fun getUserByEmailOrPhone(emailOrPhone: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // --- Universities ---
    @Query("SELECT * FROM universities ORDER BY nameEn ASC")
    fun getAllUniversities(): Flow<List<UniversityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversities(universities: List<UniversityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUniversity(university: UniversityEntity)

    // --- Academic Track Configs ---
    @Query("SELECT * FROM academic_tracks")
    fun getAcademicTracks(): Flow<List<AcademicTrackConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAcademicTracks(tracks: List<AcademicTrackConfigEntity>)

    @Update
    suspend fun updateAcademicTrack(track: AcademicTrackConfigEntity)

    // --- Courses ---
    @Query("SELECT * FROM courses ORDER BY id ASC")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Update
    suspend fun updateCourse(course: CourseEntity)

    // --- Lesson Units ---
    @Query("SELECT * FROM lesson_units ORDER BY courseId ASC, unitNumber ASC")
    fun getAllLessonUnits(): Flow<List<LessonUnitEntity>>

    @Query("SELECT * FROM lesson_units WHERE courseId = :courseId ORDER BY unitNumber ASC")
    fun getUnitsForCourse(courseId: Int): Flow<List<LessonUnitEntity>>

    @Query("SELECT * FROM lesson_units WHERE isSavedOffline = 1 ORDER BY id DESC")
    fun getOfflineSavedUnits(): Flow<List<LessonUnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonUnits(units: List<LessonUnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonUnit(unit: LessonUnitEntity): Long

    @Update
    suspend fun updateLessonUnit(unit: LessonUnitEntity)

    // --- Quizzes & Exams ---
    @Query("SELECT * FROM quiz_questions ORDER BY id ASC")
    fun getAllQuizQuestions(): Flow<List<QuizQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(question: QuizQuestionEntity): Long

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun getAllQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    // --- GPA Calculator Entries ---
    @Query("SELECT * FROM gpa_entries ORDER BY semesterName ASC, id ASC")
    fun getAllGpaEntries(): Flow<List<GpaCourseEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGpaEntries(entries: List<GpaCourseEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGpaEntry(entry: GpaCourseEntryEntity)

    @Query("DELETE FROM gpa_entries WHERE id = :id")
    suspend fun deleteGpaEntryById(id: Int)

    // --- Chats, Groups & Channels ---
    @Query("SELECT * FROM chat_threads ORDER BY id ASC")
    fun getAllChatThreads(): Flow<List<ChatThreadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatThreads(threads: List<ChatThreadEntity>)

    @Update
    suspend fun updateChatThread(thread: ChatThreadEntity)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessages(messages: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Update
    suspend fun updateChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteChatMessageById(messageId: Int)

    // --- Payments ---
    @Query("SELECT * FROM payment_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: PaymentTransactionEntity)

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()
}
