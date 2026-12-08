package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.remote.*
import com.example.domain.AppLanguage
import com.example.domain.SecurityUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class RootScreen {
    LANGUAGE_SELECT,
    UNIVERSITY_SELECT,
    MAIN_SHELL,
    COURSE_DETAIL,
    LESSON_PLAYER,
    QUIZ_EXAM_ENGINE,
    OFFLINE_LEARNING,
    PREMIUM_PLANS,
    SECURITY_SETTINGS,
    ADMIN_DASHBOARD
}

enum class MainBottomTab {
    HOME,
    COURSES,
    GPA_CALCULATOR,
    COMMUNITY_AI,
    PROFILE
}

data class AiChatBubble(
    val id: Long = System.currentTimeMillis(),
    val isUser: Boolean,
    val text: String,
    val timeLabel: String = "9:41"
)

@OptIn(ExperimentalCoroutinesApi::class)
class StudentHubViewModel(
    private val cloudRepo: FirestoreCloudRepository,
    private val aiRepo: FirebaseAiTutorRepository,
    private val localRepo: StudentHubRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private fun <T> Flow<T>.catchFirestoreErrors(fallbackValue: T, label: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        _statusBannerMessage.value = "$label: ${rootError.message ?: "Cloud sync error"}"
        emit(fallbackValue)
    }

    // Mapping tables from Int UI IDs to Firestore String document IDs
    private val gpaDocIdMap = MutableStateFlow<Map<Int, String>>(emptyMap())
    private val userUidMap = MutableStateFlow<Map<Int, String>>(emptyMap())
    private val chatDocIdMap = MutableStateFlow<Map<Int, Pair<String, String>>>(emptyMap())

    // --- Cloud User Profile ---
    private val cloudUserProfile: StateFlow<FirestoreUserProfile?> =
        cloudRepo.observeUserProfile(currentUserId)
            .catchFirestoreErrors(null, "Profile sync")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val currentUser: StateFlow<UserEntity?> = cloudUserProfile
        .map { profile ->
            profile?.toUserEntity(localId = 1)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    // --- Admin User Directory (Only queried when signed-in user is ADMIN) ---
    val allUsers: StateFlow<List<UserEntity>> = cloudUserProfile
        .flatMapLatest { profile ->
            if (profile?.role == "ADMIN") {
                cloudRepo.observeAllUsersForAdmin(currentUserId)
                    .map { list ->
                        val idMap = mutableMapOf<Int, String>()
                        val mapped = list.mapIndexed { idx, p ->
                            val uiId = idx + 100
                            idMap[uiId] = p.userId.ifBlank { p.id }
                            p.toUserEntity(localId = uiId)
                        }
                        userUidMap.value = idMap
                        mapped
                    }
                    .catchFirestoreErrors(emptyList(), "Users sync")
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- Shared Catalog & Cloud Overlays ---
    private val cloudUniversities: Flow<List<FirestoreUniversity>> =
        cloudRepo.observePublishedUniversities(currentUserId)
            .catchFirestoreErrors(emptyList(), "Universities sync")

    val universities: StateFlow<List<UniversityEntity>> = combine(
        localRepo.allUniversities,
        cloudUniversities
    ) { localList, remoteList ->
        val byCode = localList.associateBy { it.code }.toMutableMap()
        remoteList.forEach { remote ->
            val existing = byCode[remote.code]
            byCode[remote.code] = UniversityEntity(
                code = remote.code,
                nameEn = remote.nameEn.ifBlank { existing?.nameEn ?: remote.code },
                nameAm = remote.nameAm.ifBlank { existing?.nameAm ?: remote.nameEn },
                nameOm = remote.nameOm.ifBlank { existing?.nameOm ?: remote.nameEn },
                city = remote.city.ifBlank { existing?.city ?: "Ethiopia" },
                studentCountLabel = remote.studentCountLabel.ifBlank { existing?.studentCountLabel ?: "20,000+ Students" },
                aPlusPoint = existing?.aPlusPoint ?: 4.0,
                aPoint = existing?.aPoint ?: 4.0,
                aMinusPoint = remote.aMinusPoint,
                bPlusPoint = remote.bPlusPoint,
                bPoint = existing?.bPoint ?: 3.0,
                bMinusPoint = existing?.bMinusPoint ?: 2.75,
                cPlusPoint = remote.cPlusPoint,
                cPoint = existing?.cPoint ?: 2.0,
                cMinusPoint = existing?.cMinusPoint ?: 1.75,
                dPoint = existing?.dPoint ?: 1.0,
                fPoint = existing?.fPoint ?: 0.0
            )
        }
        byCode.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val cloudTracks: Flow<List<FirestoreAcademicTrack>> =
        cloudRepo.observePublishedAcademicTracks(currentUserId)
            .catchFirestoreErrors(emptyList(), "Tracks sync")

    val academicTracks: StateFlow<List<AcademicTrackConfigEntity>> = combine(
        localRepo.academicTracks,
        cloudTracks
    ) { localList, remoteList ->
        val remoteById = remoteList.associateBy { it.trackId.ifBlank { it.id } }
        localList.map { local ->
            val remote = remoteById[local.trackId]
            if (remote != null) {
                local.copy(
                    titleEn = remote.titleEn.ifBlank { local.titleEn },
                    isActivated = remote.activated,
                    courseCountLabel = remote.courseCountLabel.ifBlank { local.courseCountLabel }
                )
            } else {
                local
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- User Lesson Progress (Firestore) + Local Lesson Units ---
    private val cloudLessonProgress: Flow<List<FirestoreLessonProgress>> =
        cloudRepo.observeLessonProgress(currentUserId)
            .catchFirestoreErrors(emptyList(), "Progress sync")

    val allUnits: StateFlow<List<LessonUnitEntity>> = combine(
        localRepo.allLessonUnits,
        cloudLessonProgress
    ) { units, progressList ->
        val progressByUnit = progressList.associateBy { it.unitId.toInt() }
        units.map { unit ->
            val prog = progressByUnit[unit.id]
            if (prog != null) {
                unit.copy(
                    isCompleted = prog.completed,
                    isSavedOffline = prog.savedOffline,
                    offlineFileName = unit.offlineFileName.ifBlank {
                        if (prog.savedOffline) "${unit.title.take(18).replace(" ", "_")}.pdf" else ""
                    }
                )
            } else {
                unit
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val offlineUnits: StateFlow<List<LessonUnitEntity>> = allUnits
        .map { units -> units.filter { it.isSavedOffline } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val cloudCourses: Flow<List<FirestoreCourse>> =
        cloudRepo.observePublishedCourses(currentUserId)
            .catchFirestoreErrors(emptyList(), "Courses sync")

    val courses: StateFlow<List<CourseEntity>> = combine(
        localRepo.allCourses,
        cloudCourses,
        allUnits
    ) { localList, remoteList, mergedUnits ->
        val byId = localList.associateBy { it.id }.toMutableMap()
        remoteList.forEach { remote ->
            val cId = remote.courseId.toInt()
            if (cId >= 1 && !byId.containsKey(cId)) {
                byId[cId] = CourseEntity(
                    id = cId,
                    code = remote.code,
                    titleEn = remote.titleEn,
                    titleAm = remote.titleEn,
                    titleOm = remote.titleEn,
                    trackId = remote.trackId,
                    levelLabel = "${remote.trackId} • Units",
                    creditHours = remote.creditHours.toInt(),
                    description = remote.description,
                    totalUnits = 1,
                    completedUnits = 0,
                    colorHex = "#2563EB",
                    iconKey = "MATH"
                )
            }
        }
        byId.values.map { course ->
            val courseUnits = mergedUnits.filter { it.courseId == course.id }
            val completed = courseUnits.count { it.isCompleted }
            val total = courseUnits.size.coerceAtLeast(course.totalUnits)
            course.copy(completedUnits = completed, totalUnits = total)
        }.sortedBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val quizQuestions: StateFlow<List<QuizQuestionEntity>> = localRepo.allQuizQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> =
        cloudRepo.observeQuizAttempts(currentUserId)
            .map { list ->
                list.sortedByDescending { it.createdAt?.seconds ?: 0L }.mapIndexed { idx, att ->
                    QuizAttemptEntity(
                        id = idx + 1,
                        userId = 1,
                        courseId = att.courseId.toInt(),
                        courseTitle = att.courseTitle,
                        examType = att.examType,
                        score = att.score.toInt(),
                        totalQuestions = att.totalQuestions.toInt(),
                        timestamp = (att.createdAt?.seconds ?: 0L) * 1000L
                    )
                }
            }
            .catchFirestoreErrors(emptyList(), "Quiz attempts sync")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val gpaEntries: StateFlow<List<GpaCourseEntryEntity>> =
        cloudRepo.observeGpaEntries(currentUserId)
            .map { list ->
                val map = mutableMapOf<Int, String>()
                val entities = list.sortedBy { it.createdAt?.seconds ?: 0L }.mapIndexed { idx, item ->
                    val stableId = ((item.id.hashCode() and 0x7fffffff).takeIf { it > 0 } ?: (idx + 1))
                        .let { candidate -> if (map.containsKey(candidate)) idx + 10_000 else candidate }
                    map[stableId] = item.id
                    GpaCourseEntryEntity(
                        id = stableId,
                        userId = 1,
                        semesterName = item.semesterName,
                        courseName = item.courseName,
                        creditHours = item.creditHours.toInt(),
                        letterGrade = item.letterGrade,
                        timestamp = (item.createdAt?.seconds ?: 0L) * 1000L
                    )
                }
                gpaDocIdMap.value = map
                entities
            }
            .catchFirestoreErrors(emptyList(), "GPA sync")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatThreads: StateFlow<List<ChatThreadEntity>> = localRepo.allChatThreads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _activeChatThreadId = MutableStateFlow<Int?>(null)
    val activeChatThreadId: StateFlow<Int?> = _activeChatThreadId.asStateFlow()

    private val activeCloudChatMessages: Flow<List<ChatMessageEntity>> = _activeChatThreadId
        .flatMapLatest { threadId ->
            if (threadId == null) {
                flowOf(emptyList())
            } else {
                val threadDocId = "thread_$threadId"
                cloudRepo.observePublicThreadMessages(currentUserId, threadDocId)
                    .map { cloudList ->
                        val docMap = chatDocIdMap.value.toMutableMap()
                        cloudList.sortedBy { it.createdAt?.seconds ?: 0L }.mapIndexed { idx, msg ->
                            val uiId = ((msg.id.hashCode() and 0x7fffffff).takeIf { it > 0 } ?: (idx + 50_000))
                                .let { c -> if (c < 50_000) c + 50_000 else c }
                            docMap[uiId] = threadDocId to msg.id
                            ChatMessageEntity(
                                id = uiId,
                                threadId = threadId,
                                senderName = msg.senderName,
                                isFromMe = msg.senderUid == currentUserId,
                                isTeacherBadge = false,
                                messageText = msg.messageText,
                                timeLabel = "Cloud",
                                isPinned = msg.pinned,
                                isReported = msg.reported,
                                timestamp = (msg.createdAt?.seconds ?: 0L) * 1000L
                            )
                        }.also {
                            chatDocIdMap.value = docMap
                        }
                    }
                    .catchFirestoreErrors(emptyList(), "Chat sync")
            }
        }

    val chatMessages: StateFlow<List<ChatMessageEntity>> = combine(
        localRepo.allChatMessages,
        activeCloudChatMessages
    ) { localMsgs, remoteMsgs ->
        val remoteIds = remoteMsgs.map { it.id }.toSet()
        (localMsgs.filter { it.id !in remoteIds } + remoteMsgs).sortedBy { it.timestamp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<PaymentTransactionEntity>> =
        cloudRepo.observeTransactions(currentUserId)
            .map { list ->
                list.sortedByDescending { it.createdAt?.seconds ?: 0L }.mapIndexed { idx, tx ->
                    PaymentTransactionEntity(
                        id = idx + 1,
                        userId = 1,
                        userName = currentUser.value?.fullName ?: "Student",
                        provider = tx.provider,
                        planName = tx.planName,
                        amountEtb = tx.amountEtb,
                        amountUsd = tx.amountUsd,
                        phoneNumber = tx.phoneNumber,
                        txReference = tx.txReference,
                        status = tx.status,
                        timestamp = (tx.createdAt?.seconds ?: 0L) * 1000L
                    )
                }
            }
            .catchFirestoreErrors(emptyList(), "Transactions sync")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = localRepo.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- UI Navigation & Global State ---
    private val _navigationStack = MutableStateFlow(listOf(RootScreen.MAIN_SHELL))
    val currentScreen: StateFlow<RootScreen> = _navigationStack
        .map { it.lastOrNull() ?: RootScreen.MAIN_SHELL }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), RootScreen.MAIN_SHELL)

    private val _selectedTab = MutableStateFlow(MainBottomTab.HOME)
    val selectedTab: StateFlow<MainBottomTab> = _selectedTab.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _selectedCourseId = MutableStateFlow(1)
    val selectedCourseId: StateFlow<Int> = _selectedCourseId.asStateFlow()

    private val _selectedUnitId = MutableStateFlow(1)
    val selectedUnitId: StateFlow<Int> = _selectedUnitId.asStateFlow()

    private val _selectedExamType = MutableStateFlow("QUIZ")
    val selectedExamType: StateFlow<String> = _selectedExamType.asStateFlow()

    private val _communitySubTab = MutableStateFlow("AI_TUTOR")
    val communitySubTab: StateFlow<String> = _communitySubTab.asStateFlow()

    private val _aiTutorMessages = MutableStateFlow(
        listOf(
            AiChatBubble(
                id = 1L,
                isUser = true,
                text = "Explain the law of conservation of mass in simple words.",
                timeLabel = "9:40"
            ),
            AiChatBubble(
                id = 2L,
                isUser = false,
                text = "The law of conservation of mass means that matter cannot be created or destroyed in a closed system.\n\nIn a chemical reaction, the total mass of the reactants equals the total mass of the products.",
                timeLabel = "9:41"
            )
        )
    )
    val aiTutorMessages: StateFlow<List<AiChatBubble>> = _aiTutorMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private var aiTutorJob: Job? = null

    init {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            localRepo.ensureSeeded()
        }
        viewModelScope.launch {
            cloudUserProfile
                .filterNotNull()
                .distinctUntilChangedBy { it.languageCode }
                .collect { profile ->
                    _currentLanguage.value = AppLanguage.fromCode(profile.languageCode)
                }
        }
    }

    fun showBanner(message: String) {
        _statusBannerMessage.value = message
    }

    fun clearBanner() {
        _statusBannerMessage.value = null
    }

    // --- Navigation Helpers ---
    fun navigateTo(screen: RootScreen) {
        val current = _navigationStack.value
        if (current.lastOrNull() != screen) {
            _navigationStack.value = current + screen
        }
    }

    fun navigateBack(): Boolean {
        if (_activeChatThreadId.value != null && currentScreen.value == RootScreen.MAIN_SHELL && _selectedTab.value == MainBottomTab.COMMUNITY_AI) {
            _activeChatThreadId.value = null
            return true
        }
        val stack = _navigationStack.value
        if (stack.size > 1) {
            _navigationStack.value = stack.dropLast(1)
            return true
        }
        if (_selectedTab.value != MainBottomTab.HOME) {
            _selectedTab.value = MainBottomTab.HOME
            return true
        }
        return false
    }

    fun selectBottomTab(tab: MainBottomTab) {
        _selectedTab.value = tab
        _navigationStack.value = listOf(RootScreen.MAIN_SHELL)
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
        viewModelScope.launch {
            cloudRepo.updateUserProfileFields(currentUserId, mapOf("languageCode" to lang.code))
                .onFailure { showBanner("Language sync error: ${it.localizedMessage ?: "Retry later"}") }
        }
    }

    fun selectUniversityForCurrentUser(universityCode: String) {
        viewModelScope.launch {
            cloudRepo.updateUserProfileFields(currentUserId, mapOf("universityCode" to universityCode))
                .onSuccess { showBanner("University updated to $universityCode") }
                .onFailure { showBanner("Failed to save university: ${it.localizedMessage}") }
        }
    }

    // --- Backend Premium Gate Enforcement ---
    fun requirePremiumOrNavigate(featureName: String, onAllowed: () -> Unit) {
        val user = currentUser.value
        if (user != null && (user.isPremium || user.role == "ADMIN" || user.role == "TEACHER")) {
            onAllowed()
        } else {
            showBanner("$featureName requires Student Hub Premium. Upgrade via Telebirr or CBE Birr!")
            navigateTo(RootScreen.PREMIUM_PLANS)
        }
    }

    // --- Course, Lesson & Protected Offline Storage ---
    fun openCourseDetail(course: CourseEntity) {
        val track = academicTracks.value.find { it.trackId == course.trackId }
        if (track != null && !track.isActivated && currentUser.value?.role != "ADMIN") {
            showBanner("${track.titleEn} is Coming Soon! Activate it in Admin Dashboard to preview.")
            return
        }
        _selectedCourseId.value = course.id
        navigateTo(RootScreen.COURSE_DETAIL)
    }

    fun openLessonUnit(unit: LessonUnitEntity) {
        _selectedCourseId.value = unit.courseId
        _selectedUnitId.value = unit.id
        navigateTo(RootScreen.LESSON_PLAYER)
    }

    fun toggleUnitCompleted(unit: LessonUnitEntity) {
        viewModelScope.launch {
            val nextCompleted = !unit.isCompleted
            cloudRepo.saveLessonProgress(
                userId = currentUserId,
                unitId = unit.id,
                courseId = unit.courseId,
                completed = nextCompleted,
                savedOffline = unit.isSavedOffline
            ).onSuccess {
                showBanner(if (nextCompleted) "Lesson marked as complete! 🎉" else "Lesson marked as in-progress.")
            }.onFailure {
                showBanner("Failed to save progress: ${it.localizedMessage}")
            }
        }
    }

    fun toggleSaveUnitOffline(unit: LessonUnitEntity) {
        requirePremiumOrNavigate("Offline Learning Vault") {
            viewModelScope.launch {
                val nextOffline = !unit.isSavedOffline
                localRepo.updateLessonUnit(
                    unit.copy(
                        isSavedOffline = nextOffline,
                        offlineFileName = unit.offlineFileName.ifBlank { "${unit.title.take(18).replace(" ", "_")}.pdf" }
                    )
                )
                cloudRepo.saveLessonProgress(
                    userId = currentUserId,
                    unitId = unit.id,
                    courseId = unit.courseId,
                    completed = unit.isCompleted,
                    savedOffline = nextOffline
                ).onSuccess {
                    showBanner(
                        if (nextOffline) "Saved to protected in-app Offline Learning vault!"
                        else "Removed from Offline Learning vault."
                    )
                }.onFailure {
                    showBanner("Cloud sync error: ${it.localizedMessage}")
                }
            }
        }
    }

    // --- Quizzes, Midterm & Final Exams ---
    fun startQuizOrExam(courseId: Int, examType: String) {
        requirePremiumOrNavigate("$examType Assessment") {
            _selectedCourseId.value = courseId
            _selectedExamType.value = examType
            navigateTo(RootScreen.QUIZ_EXAM_ENGINE)
        }
    }

    fun submitQuizAttempt(courseId: Int, courseTitle: String, examType: String, score: Int, total: Int) {
        viewModelScope.launch {
            cloudRepo.recordQuizAttempt(
                userId = currentUserId,
                courseId = courseId,
                courseTitle = courseTitle,
                examType = examType,
                score = score,
                totalQuestions = total
            ).onSuccess {
                showBanner("$examType Completed: $score / $total (${(score * 100) / total.coerceAtLeast(1)}%)")
            }.onFailure {
                showBanner("Could not save quiz attempt: ${it.localizedMessage}")
            }
        }
    }

    // --- Free GPA Calculator (Cloud Firestore Persisted) ---
    fun saveGpaCourseEntry(id: Int = 0, semesterName: String, courseName: String, creditHours: Int, letterGrade: String) {
        viewModelScope.launch {
            val docId = if (id != 0) gpaDocIdMap.value[id] else null
            cloudRepo.upsertGpaEntry(
                userId = currentUserId,
                entryDocId = docId,
                semesterName = semesterName,
                courseName = courseName,
                creditHours = creditHours,
                letterGrade = letterGrade
            ).onSuccess {
                showBanner("Saved '$courseName' to $semesterName")
            }.onFailure {
                showBanner("Failed to save GPA entry: ${it.localizedMessage}")
            }
        }
    }

    fun deleteGpaCourseEntry(id: Int) {
        val docId = gpaDocIdMap.value[id] ?: return
        viewModelScope.launch {
            cloudRepo.deleteGpaEntry(currentUserId, docId)
                .onFailure { showBanner("Failed to delete GPA entry: ${it.localizedMessage}") }
        }
    }

    fun gradePointForLetter(letter: String, university: UniversityEntity?): Double {
        val u = university ?: UniversityEntity("AAU", "Addis Ababa University", "", "", "Addis Ababa", "")
        return when (letter.uppercase()) {
            "A+" -> u.aPlusPoint
            "A" -> u.aPoint
            "A-" -> u.aMinusPoint
            "B+" -> u.bPlusPoint
            "B" -> u.bPoint
            "B-" -> u.bMinusPoint
            "C+" -> u.cPlusPoint
            "C" -> u.cPoint
            "C-" -> u.cMinusPoint
            "D" -> u.dPoint
            else -> u.fPoint
        }
    }

    // --- AI Study Tutor (Firebase AI Logic Streaming) & Telegram-Style Messaging ---
    fun openCommunitySubTab(subTab: String) {
        _communitySubTab.value = subTab
        _activeChatThreadId.value = null
    }

    fun openChatThread(threadId: Int) {
        requirePremiumOrNavigate("Private Messaging & Study Groups") {
            _activeChatThreadId.value = threadId
        }
    }

    fun closeChatThread() {
        _activeChatThreadId.value = null
    }

    fun sendChatMessage(thread: ChatThreadEntity, text: String) {
        if (text.isBlank()) return
        val sender = currentUser.value?.fullName ?: "Student"
        viewModelScope.launch {
            cloudRepo.sendPublicThreadMessage(
                threadId = "thread_${thread.id}",
                senderName = sender,
                messageText = text
            ).onFailure {
                showBanner("Failed to send message: ${it.localizedMessage}")
            }
        }
    }

    fun togglePinChatMessage(message: ChatMessageEntity) {
        viewModelScope.launch {
            val cloudRef = chatDocIdMap.value[message.id]
            if (cloudRef != null) {
                cloudRepo.updateChatMessageFlags(
                    threadId = cloudRef.first,
                    messageDocId = cloudRef.second,
                    pinned = !message.isPinned,
                    reported = message.isReported
                ).onFailure { showBanner("Could not pin message: ${it.localizedMessage}") }
            } else {
                localRepo.togglePinMessage(message)
            }
        }
    }

    fun reportChatMessage(message: ChatMessageEntity) {
        viewModelScope.launch {
            val cloudRef = chatDocIdMap.value[message.id]
            if (cloudRef != null) {
                cloudRepo.updateChatMessageFlags(
                    threadId = cloudRef.first,
                    messageDocId = cloudRef.second,
                    pinned = message.isPinned,
                    reported = true
                ).onSuccess {
                    showBanner("Message reported to Admin Dashboard for review.")
                }.onFailure { showBanner("Report failed: ${it.localizedMessage}") }
            } else {
                localRepo.reportMessage(message)
                showBanner("Message reported to Admin Dashboard for review.")
            }
        }
    }

    fun deleteReportedChatMessage(messageId: Int) {
        viewModelScope.launch {
            val cloudRef = chatDocIdMap.value[messageId]
            if (cloudRef != null) {
                cloudRepo.deletePublicThreadMessage(cloudRef.first, cloudRef.second)
                    .onSuccess { showBanner("Reported message removed by Admin.") }
                    .onFailure { showBanner("Delete failed: ${it.localizedMessage}") }
            } else {
                localRepo.deleteReportedMessage(messageId)
                showBanner("Reported message removed by Admin.")
            }
        }
    }

    fun toggleBlockContact(thread: ChatThreadEntity) {
        viewModelScope.launch {
            localRepo.toggleBlockThread(thread)
            showBanner(if (!thread.isBlocked) "Blocked ${thread.title}" else "Unblocked ${thread.title}")
        }
    }

    fun sendAiTutorPrompt(promptText: String) {
        val trimmed = promptText.trim()
        if (trimmed.isEmpty()) return
        requirePremiumOrNavigate("AI Study Tutor") {
            val priorHistory = _aiTutorMessages.value.map { it.isUser to it.text }
            val userMsg = AiChatBubble(
                id = System.currentTimeMillis(),
                isUser = true,
                text = trimmed,
                timeLabel = "Now"
            )
            val replyBubbleId = userMsg.id + 1L
            _aiTutorMessages.value = _aiTutorMessages.value + userMsg

            val univCode = currentUser.value?.universityCode ?: "AAU"
            val univName = universities.value.find { it.code == univCode }?.nameEn ?: "Addis Ababa University"
            val langCode = _currentLanguage.value.code

            aiTutorJob?.cancel()
            aiTutorJob = viewModelScope.launch {
                aiRepo.streamTutorReply(
                    question = trimmed,
                    historyPairs = priorHistory,
                    universityName = univName,
                    preferredLanguage = langCode
                ).collect { event ->
                    when (event) {
                        AiTutorStreamEvent.Loading -> {
                            _isAiLoading.value = true
                        }
                        is AiTutorStreamEvent.Streaming -> {
                            _isAiLoading.value = false
                            upsertAiReplyBubble(replyBubbleId, event.partialText)
                        }
                        is AiTutorStreamEvent.Success -> {
                            _isAiLoading.value = false
                            upsertAiReplyBubble(replyBubbleId, event.fullText)
                        }
                        is AiTutorStreamEvent.Error -> {
                            _isAiLoading.value = false
                            upsertAiReplyBubble(replyBubbleId, "AI Tutor Error: ${event.message}")
                            showBanner("AI Tutor error: ${event.message}")
                        }
                    }
                }
            }
        }
    }

    private fun upsertAiReplyBubble(bubbleId: Long, text: String) {
        val current = _aiTutorMessages.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == bubbleId }
        val updated = AiChatBubble(id = bubbleId, isUser = false, text = text, timeLabel = "Now")
        if (existingIdx >= 0) {
            current[existingIdx] = updated
        } else {
            current.add(updated)
        }
        _aiTutorMessages.value = current
    }

    // --- Telebirr & CBE Birr Verified Payment Processing (Cloud Firestore) ---
    fun completeVerifiedSubscription(
        provider: String,
        planName: String,
        amountEtb: Double,
        amountUsd: Double,
        phoneNumber: String,
        onComplete: (PaymentTransactionEntity) -> Unit
    ) {
        val user = currentUser.value ?: return
        val txRef = SecurityUtils.generateVerifiedTxReference(provider)
        viewModelScope.launch {
            cloudRepo.recordVerifiedPayment(
                userId = currentUserId,
                provider = provider,
                planName = planName,
                amountEtb = amountEtb,
                amountUsd = amountUsd,
                phoneNumber = phoneNumber,
                txReference = txRef
            ).onSuccess {
                showBanner("Payment Verified via $provider! Ref: $txRef. Premium Unlocked! 👑")
                onComplete(
                    PaymentTransactionEntity(
                        id = 1,
                        userId = 1,
                        userName = user.fullName,
                        provider = provider,
                        planName = planName,
                        amountEtb = amountEtb,
                        amountUsd = amountUsd,
                        phoneNumber = phoneNumber,
                        txReference = txRef,
                        status = "VERIFIED"
                    )
                )
            }.onFailure {
                showBanner("Payment verification failed: ${it.localizedMessage}")
            }
        }
    }

    // --- Security & Privacy Controls (Firestore Persisted) ---
    fun toggleTwoFactorAuth() {
        val user = currentUser.value ?: return
        val next = !user.twoFactorEnabled
        viewModelScope.launch {
            cloudRepo.updateUserProfileFields(currentUserId, mapOf("twoFactorEnabled" to next))
                .onSuccess {
                    showBanner(if (next) "Two-Factor Authentication Enabled" else "Two-Factor Authentication Disabled")
                }
                .onFailure { showBanner("Update failed: ${it.localizedMessage}") }
        }
    }

    fun cycleProfileVisibility() {
        val user = currentUser.value ?: return
        val options = listOf("University Peers & Teachers", "Only My Contacts", "Private (Only Me)")
        val nextIndex = (options.indexOf(user.profileVisibility) + 1) % options.size
        val nextVisibility = options[nextIndex]
        viewModelScope.launch {
            cloudRepo.updateUserProfileFields(currentUserId, mapOf("profileVisibility" to nextVisibility))
                .onSuccess { showBanner("Privacy set to: $nextVisibility") }
                .onFailure { showBanner("Update failed: ${it.localizedMessage}") }
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            localRepo.markAllNotificationsRead()
        }
    }

    // --- Admin Dashboard Controls (Firestore Persisted) ---
    fun toggleAcademicTrackActivation(track: AcademicTrackConfigEntity) {
        viewModelScope.launch {
            val newActive = !track.isActivated
            val label = if (newActive) "Active • Open for Students" else "Coming Soon"
            cloudRepo.adminUpsertTrack(track.trackId, track.titleEn, newActive, label)
                .onSuccess {
                    localRepo.updateAcademicTrack(track.copy(isActivated = newActive, courseCountLabel = label))
                    showBanner("${track.titleEn} is now ${if (newActive) "ACTIVE" else "set to Coming Soon"}")
                }
                .onFailure { showBanner("Admin permission required: ${it.localizedMessage}") }
        }
    }

    fun toggleUserPremiumByAdmin(targetUser: UserEntity) {
        val targetUid = userUidMap.value[targetUser.id] ?: return
        viewModelScope.launch {
            val nextPremium = !targetUser.isPremium
            val nextPlan = if (nextPremium) "Admin Activated Premium" else "Free Basic Access"
            cloudRepo.adminUpdateUserPremium(targetUid, nextPremium, nextPlan)
                .onSuccess {
                    showBanner("${targetUser.fullName} Premium status: ${if (nextPremium) "ACTIVE" else "REVOKED"}")
                }
                .onFailure { showBanner("Admin update failed: ${it.localizedMessage}") }
        }
    }

    fun updateUniversityGradingScale(
        university: UniversityEntity,
        aMinusPoint: Double,
        bPlusPoint: Double,
        cPlusPoint: Double
    ) {
        viewModelScope.launch {
            cloudRepo.adminUpsertUniversity(
                code = university.code,
                nameEn = university.nameEn,
                city = university.city,
                aMinus = aMinusPoint,
                bPlus = bPlusPoint,
                cPlus = cPlusPoint
            ).onSuccess {
                localRepo.upsertUniversity(
                    university.copy(
                        aMinusPoint = aMinusPoint,
                        bPlusPoint = bPlusPoint,
                        cPlusPoint = cPlusPoint
                    )
                )
                showBanner("Updated GPA Grading Scale for ${university.nameEn}")
            }.onFailure { showBanner("Failed to update university scale: ${it.localizedMessage}") }
        }
    }

    fun addNewUniversityByAdmin(code: String, nameEn: String, city: String) {
        if (code.isBlank() || nameEn.isBlank()) return
        val cleanCode = code.uppercase().trim()
        val cleanName = nameEn.trim()
        val cleanCity = city.trim().ifBlank { "Ethiopia" }
        viewModelScope.launch {
            cloudRepo.adminUpsertUniversity(
                code = cleanCode,
                nameEn = cleanName,
                city = cleanCity,
                aMinus = 3.75,
                bPlus = 3.5,
                cPlus = 2.5
            ).onSuccess {
                localRepo.upsertUniversity(
                    UniversityEntity(
                        code = cleanCode,
                        nameEn = cleanName,
                        nameAm = cleanName,
                        nameOm = cleanName,
                        city = cleanCity,
                        studentCountLabel = "20,000+ Students"
                    )
                )
                showBanner("Added $cleanName ($cleanCode)")
            }.onFailure { showBanner("Failed to add university: ${it.localizedMessage}") }
        }
    }

    fun addNewCourseByAdmin(code: String, titleEn: String, trackId: String, creditHours: Int, description: String) {
        if (code.isBlank() || titleEn.isBlank()) return
        val cleanCode = code.trim()
        val cleanTitle = titleEn.trim()
        val cleanDesc = description.ifBlank { "Comprehensive lectures, notes, PDFs, and practice quizzes." }
        viewModelScope.launch {
            val newCourseId = localRepo.insertCourse(
                CourseEntity(
                    code = cleanCode,
                    titleEn = cleanTitle,
                    titleAm = cleanTitle,
                    titleOm = cleanTitle,
                    trackId = trackId,
                    levelLabel = "$trackId • 4 Units",
                    creditHours = creditHours.coerceIn(1, 6),
                    description = cleanDesc,
                    totalUnits = 1,
                    completedUnits = 0,
                    colorHex = "#2563EB",
                    iconKey = "MATH"
                )
            )
            localRepo.insertLessonUnit(
                LessonUnitEntity(
                    courseId = newCourseId,
                    unitNumber = 1,
                    title = "Unit 1: Foundations of $cleanTitle",
                    lessonCount = 4,
                    durationLabel = "2h 00m",
                    summaryText = "Core definitions, principles, and worked examples for $cleanTitle ($cleanCode).",
                    studyNotesText = "• Key Concept 1: Fundamental principles of $cleanTitle.\n• Key Concept 2: Problem-solving methodology for university exams.",
                    teacherNotesText = "★ Faculty Exam Tip: Focus on the worked definitions and practice questions at the end of Unit 1.",
                    pdfPagesDelimited = "PAGE 1 OF 1 — $cleanCode ($cleanTitle)\nOfficial Student Hub Module Notes.",
                    videoTitle = "Lecture 1.1: Introduction to $cleanTitle",
                    videoDurationLabel = "20:00",
                    videoDurationSec = 1200,
                    videoKeyFormulas = "$cleanCode Core Formula 1|Key Theorem 2"
                )
            )
            cloudRepo.adminPublishCourse(
                courseId = newCourseId,
                code = cleanCode,
                titleEn = cleanTitle,
                trackId = trackId,
                creditHours = creditHours,
                description = cleanDesc
            ).onSuccess {
                showBanner("Course '$cleanTitle ($cleanCode)' published with Unit 1 materials!")
            }.onFailure { showBanner("Cloud publish failed: ${it.localizedMessage}") }
        }
    }

    fun addQuizQuestionByAdmin(
        courseId: Int,
        examType: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String
    ) {
        if (questionText.isBlank()) return
        viewModelScope.launch {
            localRepo.insertQuizQuestion(
                QuizQuestionEntity(
                    courseId = courseId,
                    examType = examType,
                    questionText = questionText.trim(),
                    optionA = optionA.ifBlank { "Option A" },
                    optionB = optionB.ifBlank { "Option B" },
                    optionC = optionC.ifBlank { "Option C" },
                    optionD = optionD.ifBlank { "Option D" },
                    correctIndex = correctIndex.coerceIn(0, 3),
                    explanation = explanation.ifBlank { "Review the unit study notes for the complete derivation." }
                )
            )
            showBanner("Added new $examType question!")
        }
    }

    override fun onCleared() {
        aiTutorJob?.cancel()
        super.onCleared()
    }
}

private fun FirestoreUserProfile.toUserEntity(localId: Int): UserEntity = UserEntity(
    id = localId,
    fullName = fullName.ifBlank { "Ethiopian Student" },
    emailOrPhone = email,
    passwordHash = "",
    role = role.ifBlank { "STUDENT" },
    universityCode = universityCode.ifBlank { "AAU" },
    academicTrack = academicTrack.ifBlank { "FRESHMAN" },
    isPremium = premiumActive,
    subscriptionPlan = subscriptionPlan.ifBlank { "Free Basic Access" },
    languageCode = languageCode.ifBlank { "EN" },
    twoFactorEnabled = twoFactorEnabled,
    profileVisibility = profileVisibility.ifBlank { "University Peers & Teachers" },
    showOnlineStatus = showOnlineStatus,
    lastLoginDevice = "Android • Google Sign-In Verified",
    createdAt = (createdAt?.seconds ?: 0L) * 1000L
)
