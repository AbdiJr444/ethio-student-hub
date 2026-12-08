package com.example.data.local

import com.example.domain.SecurityUtils
import kotlinx.coroutines.flow.Flow

class StudentHubRepository(private val dao: StudentHubDao) {

    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()
    val allUniversities: Flow<List<UniversityEntity>> = dao.getAllUniversities()
    val academicTracks: Flow<List<AcademicTrackConfigEntity>> = dao.getAcademicTracks()
    val allCourses: Flow<List<CourseEntity>> = dao.getAllCourses()
    val allLessonUnits: Flow<List<LessonUnitEntity>> = dao.getAllLessonUnits()
    val offlineSavedUnits: Flow<List<LessonUnitEntity>> = dao.getOfflineSavedUnits()
    val allQuizQuestions: Flow<List<QuizQuestionEntity>> = dao.getAllQuizQuestions()
    val allQuizAttempts: Flow<List<QuizAttemptEntity>> = dao.getAllQuizAttempts()
    val allGpaEntries: Flow<List<GpaCourseEntryEntity>> = dao.getAllGpaEntries()
    val allChatThreads: Flow<List<ChatThreadEntity>> = dao.getAllChatThreads()
    val allChatMessages: Flow<List<ChatMessageEntity>> = dao.getAllChatMessages()
    val allTransactions: Flow<List<PaymentTransactionEntity>> = dao.getAllTransactions()
    val allNotifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()

    suspend fun ensureSeeded() {
        if (dao.getUserCount() == 0) {
            StudentHubSeedData.defaultUsers().forEach { dao.insertUser(it) }
            dao.insertUniversities(StudentHubSeedData.defaultUniversities())
            dao.insertAcademicTracks(StudentHubSeedData.defaultAcademicTracks())
            dao.insertCourses(StudentHubSeedData.defaultCourses())
            dao.insertLessonUnits(StudentHubSeedData.defaultLessonUnits())
            dao.insertQuizQuestions(StudentHubSeedData.defaultQuizQuestions())
            dao.insertGpaEntries(StudentHubSeedData.defaultGpaEntries())
            dao.insertChatThreads(StudentHubSeedData.defaultChatThreads())
            dao.insertChatMessages(StudentHubSeedData.defaultChatMessages())
            dao.insertNotifications(StudentHubSeedData.defaultNotifications())
            // Seed one verified Telebirr transaction for Abebe Kebede
            dao.insertTransaction(
                PaymentTransactionEntity(
                    userId = 1,
                    userName = "Abebe Kebede",
                    provider = "Telebirr",
                    planName = "Premium Monthly",
                    amountEtb = 199.0,
                    amountUsd = 4.99,
                    phoneNumber = "+251911234567",
                    txReference = "TLB-ETH-948201AB",
                    status = "VERIFIED"
                )
            )
        }
    }

    suspend fun authenticate(emailOrPhone: String, rawPassword: String): Result<UserEntity> {
        val user = dao.getUserByEmailOrPhone(emailOrPhone.trim())
            ?: return Result.failure(IllegalArgumentException("No account found for '$emailOrPhone'. Try Signing Up or use a quick demo account."))
        if (!SecurityUtils.verifyPassword(rawPassword, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again or reset your password."))
        }
        return Result.success(user)
    }

    suspend fun registerUser(
        fullName: String,
        emailOrPhone: String,
        rawPassword: String,
        universityCode: String,
        languageCode: String
    ): Result<UserEntity> {
        val existing = dao.getUserByEmailOrPhone(emailOrPhone.trim())
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with '$emailOrPhone' already exists. Please log in."))
        }
        val newUser = UserEntity(
            fullName = fullName.trim(),
            emailOrPhone = emailOrPhone.trim(),
            passwordHash = SecurityUtils.hashPassword(rawPassword),
            role = "STUDENT",
            universityCode = universityCode,
            academicTrack = "FRESHMAN",
            isPremium = false,
            subscriptionPlan = "Free Basic Access",
            languageCode = languageCode
        )
        val id = dao.insertUser(newUser).toInt()
        return Result.success(newUser.copy(id = id))
    }

    suspend fun resetPassword(emailOrPhone: String, newRawPassword: String): Result<Unit> {
        val existing = dao.getUserByEmailOrPhone(emailOrPhone.trim())
            ?: return Result.failure(IllegalArgumentException("Account not found for '$emailOrPhone'."))
        dao.updateUser(existing.copy(passwordHash = SecurityUtils.hashPassword(newRawPassword)))
        return Result.success(Unit)
    }

    suspend fun updateUser(user: UserEntity) = dao.updateUser(user)

    suspend fun upsertUniversity(university: UniversityEntity) = dao.upsertUniversity(university)

    suspend fun updateAcademicTrack(track: AcademicTrackConfigEntity) = dao.updateAcademicTrack(track)

    suspend fun insertCourse(course: CourseEntity): Int = dao.insertCourse(course).toInt()

    suspend fun updateCourse(course: CourseEntity) = dao.updateCourse(course)

    suspend fun insertLessonUnit(unit: LessonUnitEntity) = dao.insertLessonUnit(unit)

    suspend fun updateLessonUnit(unit: LessonUnitEntity) = dao.updateLessonUnit(unit)

    suspend fun insertQuizQuestion(question: QuizQuestionEntity) = dao.insertQuizQuestion(question)

    suspend fun recordQuizAttempt(attempt: QuizAttemptEntity) = dao.insertQuizAttempt(attempt)

    suspend fun upsertGpaEntry(entry: GpaCourseEntryEntity) = dao.upsertGpaEntry(entry)

    suspend fun deleteGpaEntry(id: Int) = dao.deleteGpaEntryById(id)

    suspend fun sendChatMessage(thread: ChatThreadEntity, messageText: String, senderName: String, isTeacher: Boolean) {
        val msg = ChatMessageEntity(
            threadId = thread.id,
            senderName = senderName,
            isFromMe = true,
            isTeacherBadge = isTeacher,
            messageText = messageText.trim(),
            timeLabel = "Just now"
        )
        dao.insertChatMessage(msg)
        dao.updateChatThread(thread.copy(lastMessage = messageText.trim(), lastMessageTime = "Now", unreadCount = 0))
    }

    suspend fun togglePinMessage(msg: ChatMessageEntity) {
        dao.updateChatMessage(msg.copy(isPinned = !msg.isPinned))
    }

    suspend fun reportMessage(msg: ChatMessageEntity) {
        dao.updateChatMessage(msg.copy(isReported = true))
    }

    suspend fun deleteReportedMessage(messageId: Int) {
        dao.deleteChatMessageById(messageId)
    }

    suspend fun toggleBlockThread(thread: ChatThreadEntity) {
        dao.updateChatThread(thread.copy(isBlocked = !thread.isBlocked))
    }

    suspend fun processVerifiedPayment(
        user: UserEntity,
        provider: String,
        planName: String,
        amountEtb: Double,
        amountUsd: Double,
        phoneNumber: String
    ): PaymentTransactionEntity {
        val txRef = SecurityUtils.generateVerifiedTxReference(provider)
        val tx = PaymentTransactionEntity(
            userId = user.id,
            userName = user.fullName,
            provider = provider,
            planName = planName,
            amountEtb = amountEtb,
            amountUsd = amountUsd,
            phoneNumber = phoneNumber,
            txReference = txRef,
            status = "VERIFIED"
        )
        dao.insertTransaction(tx)
        dao.updateUser(user.copy(isPremium = true, subscriptionPlan = "$planName ($provider)"))
        dao.insertNotification(
            NotificationEntity(
                title = "Premium Activated ($provider)",
                message = "Your $planName subscription is now active! Ref: $txRef",
                category = "PAYMENT",
                timeLabel = "Just now"
            )
        )
        return tx
    }

    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
}
