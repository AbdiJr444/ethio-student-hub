package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.StudentHubDatabase
import com.example.data.local.StudentHubRepository
import com.example.data.remote.FirebaseAiTutorRepository
import com.example.data.remote.FirestoreCloudRepository
import com.example.data.remote.configureAppCheck
import com.example.domain.AppLanguage
import com.example.domain.LocalizationProvider
import com.example.ui.MainBottomTab
import com.example.ui.RootScreen
import com.example.ui.StudentHubViewModel
import com.example.ui.auth.GoogleSignInAuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOut
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST initialize in Activity.onCreate() before setContent, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            StudentHubRoot()
        }
    }
}

@Composable
fun StudentHubRoot() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val firebaseUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = null)

    var preAuthDark by remember { mutableStateOf(false) }
    var preAuthLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }

    val user = firebaseUser
    if (user == null) {
        MyApplicationTheme(darkTheme = preAuthDark) {
            GoogleSignInAuthScreen(
                isDark = preAuthDark,
                currentLanguage = preAuthLanguage,
                credentialManager = credentialManager,
                onSelectLanguage = { preAuthLanguage = it },
                onToggleTheme = { preAuthDark = !preAuthDark },
                onAuthSuccess = {}
            )
        }
    } else {
        val uid = user.uid
        val cloudRepo = remember(appContext) { FirestoreCloudRepository(appContext) }

        LaunchedEffect(uid) {
            cloudRepo.ensureUserProfile(user)
        }

        key(uid) {
            val viewModel: StudentHubViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        StudentHubViewModel(
                            cloudRepo = cloudRepo,
                            aiRepo = FirebaseAiTutorRepository(),
                            localRepo = StudentHubRepository(StudentHubDatabase.getInstance(appContext).dao()),
                            currentUserId = uid
                        )
                    }
                }
            )
            StudentHubApp(
                viewModel = viewModel,
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
fun StudentHubApp(
    viewModel: StudentHubViewModel,
    onSignOut: () -> Unit
) {
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val universities by viewModel.universities.collectAsStateWithLifecycle()
    val academicTracks by viewModel.academicTracks.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val allUnits by viewModel.allUnits.collectAsStateWithLifecycle()
    val offlineUnits by viewModel.offlineUnits.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val gpaEntries by viewModel.gpaEntries.collectAsStateWithLifecycle()
    val chatThreads by viewModel.chatThreads.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val selectedCourseId by viewModel.selectedCourseId.collectAsStateWithLifecycle()
    val selectedUnitId by viewModel.selectedUnitId.collectAsStateWithLifecycle()
    val selectedExamType by viewModel.selectedExamType.collectAsStateWithLifecycle()
    val activeChatThreadId by viewModel.activeChatThreadId.collectAsStateWithLifecycle()
    val communitySubTab by viewModel.communitySubTab.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiTutorMessages.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val strings = remember(currentLanguage) { LocalizationProvider.getStrings(currentLanguage) }
    val isPremiumOrAdmin = currentUser?.let { it.isPremium || it.role == "ADMIN" || it.role == "TEACHER" } == true
    val isAdmin = currentUser?.role == "ADMIN"
    val activeUniv = universities.find { it.code == currentUser?.universityCode } ?: universities.firstOrNull()
    val unreadNotifications = notifications.count { !it.isRead }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3500L)
            viewModel.clearBanner()
        }
    }

    val cycleLanguage: () -> Unit = {
        val next = when (currentLanguage) {
            AppLanguage.ENGLISH -> AppLanguage.AMHARIC
            AppLanguage.AMHARIC -> AppLanguage.OROMO
            AppLanguage.OROMO -> AppLanguage.ENGLISH
        }
        viewModel.setLanguage(next)
    }

    MyApplicationTheme(darkTheme = isDark) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                RootScreen.LANGUAGE_SELECT -> {
                    LanguageSelectScreen(
                        isDark = isDark,
                        currentLanguage = currentLanguage,
                        strings = strings,
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onContinue = { viewModel.selectBottomTab(MainBottomTab.HOME) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.UNIVERSITY_SELECT -> {
                    UniversitySelectScreen(
                        isDark = isDark,
                        currentLanguage = currentLanguage,
                        universities = universities,
                        selectedCode = currentUser?.universityCode ?: "AAU",
                        onSelectUniversity = { viewModel.selectUniversityForCurrentUser(it) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.COURSE_DETAIL -> {
                    val course = courses.find { it.id == selectedCourseId }
                    val units = allUnits.filter { it.courseId == selectedCourseId }
                    CourseDetailScreen(
                        isDark = isDark,
                        currentLanguage = currentLanguage,
                        course = course,
                        units = units,
                        isPremiumOrAdmin = isPremiumOrAdmin,
                        onOpenUnit = { viewModel.openLessonUnit(it) },
                        onStartAssessment = { cId, type -> viewModel.startQuizOrExam(cId, type) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.LESSON_PLAYER -> {
                    val course = courses.find { it.id == selectedCourseId }
                    val unit = allUnits.find { it.id == selectedUnitId }
                    LessonPlayerScreen(
                        isDark = isDark,
                        strings = strings,
                        course = course,
                        unit = unit,
                        isPremiumOrAdmin = isPremiumOrAdmin,
                        onToggleComplete = { viewModel.toggleUnitCompleted(it) },
                        onToggleSaveOffline = { viewModel.toggleSaveUnitOffline(it) },
                        onUpgradeClick = { viewModel.navigateTo(RootScreen.PREMIUM_PLANS) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.QUIZ_EXAM_ENGINE -> {
                    val course = courses.find { it.id == selectedCourseId }
                    QuizExamEngineScreen(
                        isDark = isDark,
                        course = course,
                        examType = selectedExamType,
                        questions = quizQuestions,
                        attempts = quizAttempts,
                        onSubmitAttempt = { cId, title, type, score, total ->
                            viewModel.submitQuizAttempt(cId, title, type, score, total)
                        },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.OFFLINE_LEARNING -> {
                    OfflineLearningScreen(
                        isDark = isDark,
                        strings = strings,
                        offlineUnits = offlineUnits,
                        isPremiumOrAdmin = isPremiumOrAdmin,
                        onOpenUnit = { viewModel.openLessonUnit(it) },
                        onRemoveOffline = { viewModel.toggleSaveUnitOffline(it) },
                        onUpgradeClick = { viewModel.navigateTo(RootScreen.PREMIUM_PLANS) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.PREMIUM_PLANS -> {
                    PremiumPlansScreen(
                        isDark = isDark,
                        strings = strings,
                        user = currentUser,
                        transactions = transactions,
                        onCompletePayment = { prov, plan, etb, usd, phone, onDone ->
                            viewModel.completeVerifiedSubscription(prov, plan, etb, usd, phone, onDone)
                        },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.SECURITY_SETTINGS -> {
                    SecuritySettingsScreen(
                        isDark = isDark,
                        strings = strings,
                        user = currentUser,
                        onToggleTwoFactor = { viewModel.toggleTwoFactorAuth() },
                        onCycleVisibility = { viewModel.cycleProfileVisibility() },
                        onSignOut = onSignOut,
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.ADMIN_DASHBOARD -> {
                    AdminDashboardScreen(
                        isDark = isDark,
                        user = currentUser,
                        tracks = academicTracks,
                        courses = courses,
                        universities = universities,
                        allUsers = allUsers,
                        reportedMessages = chatMessages.filter { it.isReported },
                        onToggleTrack = { viewModel.toggleAcademicTrackActivation(it) },
                        onAddCourse = { code, title, trackId, cr, desc ->
                            viewModel.addNewCourseByAdmin(code, title, trackId, cr, desc)
                        },
                        onAddQuestion = { cId, type, q, a, b, c, d, corr, expl ->
                            viewModel.addQuizQuestionByAdmin(cId, type, q, a, b, c, d, corr, expl)
                        },
                        onAddUniversity = { code, name, city ->
                            viewModel.addNewUniversityByAdmin(code, name, city)
                        },
                        onUpdateUnivScale = { univ, aMinus, bPlus, cPlus ->
                            viewModel.updateUniversityGradingScale(univ, aMinus, bPlus, cPlus)
                        },
                        onToggleUserPremium = { viewModel.toggleUserPremiumByAdmin(it) },
                        onDeleteReportedMessage = { viewModel.deleteReportedChatMessage(it) },
                        onBack = { viewModel.navigateBack() }
                    )
                }

                RootScreen.MAIN_SHELL -> {
                    if (selectedTab != MainBottomTab.HOME) {
                        BackHandler { viewModel.selectBottomTab(MainBottomTab.HOME) }
                    }

                    val navItems = listOf(
                        NavTabMeta(MainBottomTab.HOME, strings.homeTab, Icons.Rounded.Home, Icons.Outlined.Home),
                        NavTabMeta(MainBottomTab.COURSES, strings.coursesTab, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
                        NavTabMeta(MainBottomTab.GPA_CALCULATOR, strings.gpaTab, Icons.Rounded.Calculate, Icons.Outlined.Calculate),
                        NavTabMeta(MainBottomTab.COMMUNITY_AI, strings.chatAiTab, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
                        NavTabMeta(MainBottomTab.PROFILE, strings.profileTab, Icons.Rounded.Person, Icons.Outlined.Person)
                    )

                    GlassBackground(isDark = isDark) {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 680.dp

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = if (isDark) HubDarkCardGlass else HubLightCardGlass,
                                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                                    ) {
                                        Spacer(Modifier.height(12.dp))
                                        navItems.forEach { item ->
                                            val selected = selectedTab == item.tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { viewModel.selectBottomTab(item.tab) },
                                                icon = {
                                                    Icon(
                                                        if (selected) item.activeIcon else item.inactiveIcon,
                                                        contentDescription = item.label
                                                    )
                                                },
                                                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }

                                Scaffold(
                                    containerColor = Color.Transparent,
                                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                    topBar = {
                                        Box(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                                            HubTopBar(
                                                title = when (selectedTab) {
                                                    MainBottomTab.HOME -> strings.appTitle
                                                    MainBottomTab.COURSES -> strings.coursesTab
                                                    MainBottomTab.GPA_CALCULATOR -> strings.freeGpaCalculator
                                                    MainBottomTab.COMMUNITY_AI -> strings.chatAiTab
                                                    MainBottomTab.PROFILE -> strings.profileTab
                                                },
                                                subtitle = if (selectedTab == MainBottomTab.HOME) strings.tagline else null,
                                                isDark = isDark,
                                                currentLanguage = currentLanguage,
                                                unreadNotificationCount = unreadNotifications,
                                                onCycleLanguage = cycleLanguage,
                                                onToggleTheme = { viewModel.toggleDarkMode() },
                                                onOpenNotifications = { showNotificationsDialog = true }
                                            )
                                        }
                                    },
                                    bottomBar = {
                                        if (!useRail) {
                                            NavigationBar(
                                                containerColor = if (isDark) HubDarkSurface.copy(alpha = 0.94f) else HubLightSurface.copy(alpha = 0.94f),
                                                windowInsets = WindowInsets.navigationBars
                                            ) {
                                                navItems.forEach { item ->
                                                    val selected = selectedTab == item.tab
                                                    NavigationBarItem(
                                                        selected = selected,
                                                        onClick = { viewModel.selectBottomTab(item.tab) },
                                                        icon = {
                                                            Icon(
                                                                if (selected) item.activeIcon else item.inactiveIcon,
                                                                contentDescription = item.label
                                                            )
                                                        },
                                                        label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        when (selectedTab) {
                                            MainBottomTab.HOME -> HomeDashboardScreen(
                                                isDark = isDark,
                                                strings = strings,
                                                currentLanguage = currentLanguage,
                                                user = currentUser,
                                                universities = universities,
                                                tracks = academicTracks,
                                                courses = courses,
                                                gpaCount = gpaEntries.size,
                                                onOpenCourse = { viewModel.openCourseDetail(it) },
                                                onNavigateTab = { viewModel.selectBottomTab(it) },
                                                onNavigateScreen = { viewModel.navigateTo(it) },
                                                onOpenTrackOrComingSoon = { track ->
                                                    if (track.isActivated || isAdmin) {
                                                        viewModel.selectBottomTab(MainBottomTab.COURSES)
                                                    } else {
                                                        viewModel.showBanner("${track.titleEn}: Coming Soon! Only Freshman courses are active initially.")
                                                    }
                                                }
                                            )

                                            MainBottomTab.COURSES -> CoursesCatalogScreen(
                                                isDark = isDark,
                                                strings = strings,
                                                currentLanguage = currentLanguage,
                                                tracks = academicTracks,
                                                courses = courses,
                                                isAdmin = isAdmin,
                                                onOpenCourse = { viewModel.openCourseDetail(it) }
                                            )

                                            MainBottomTab.GPA_CALCULATOR -> GpaCalculatorScreen(
                                                isDark = isDark,
                                                strings = strings,
                                                entries = gpaEntries,
                                                activeUniversity = activeUniv,
                                                gradePointLookup = { letter, univ -> viewModel.gradePointForLetter(letter, univ) },
                                                onSaveEntry = { id, sem, name, cr, letter ->
                                                    viewModel.saveGpaCourseEntry(id, sem, name, cr, letter)
                                                },
                                                onDeleteEntry = { viewModel.deleteGpaCourseEntry(it) },
                                                onSelectUniversityClick = { viewModel.navigateTo(RootScreen.UNIVERSITY_SELECT) }
                                            )

                                            MainBottomTab.COMMUNITY_AI -> CommunityAndAiScreen(
                                                isDark = isDark,
                                                strings = strings,
                                                isPremiumOrAdmin = isPremiumOrAdmin,
                                                subTab = communitySubTab,
                                                aiMessages = aiMessages,
                                                isAiLoading = isAiLoading,
                                                chatThreads = chatThreads,
                                                chatMessages = chatMessages,
                                                activeThreadId = activeChatThreadId,
                                                onSelectSubTab = { viewModel.openCommunitySubTab(it) },
                                                onSendAiPrompt = { viewModel.sendAiTutorPrompt(it) },
                                                onOpenThread = { viewModel.openChatThread(it) },
                                                onCloseThread = { viewModel.closeChatThread() },
                                                onSendChatMessage = { t, txt -> viewModel.sendChatMessage(t, txt) },
                                                onTogglePinMessage = { viewModel.togglePinChatMessage(it) },
                                                onReportMessage = { viewModel.reportChatMessage(it) },
                                                onToggleBlockThread = { viewModel.toggleBlockContact(it) },
                                                onUpgradeClick = { viewModel.navigateTo(RootScreen.PREMIUM_PLANS) }
                                            )

                                            MainBottomTab.PROFILE -> ProfileScreen(
                                                isDark = isDark,
                                                strings = strings,
                                                currentLanguage = currentLanguage,
                                                user = currentUser,
                                                universities = universities,
                                                onSelectLanguage = { viewModel.setLanguage(it) },
                                                onToggleTheme = { viewModel.toggleDarkMode() },
                                                onNavigate = { viewModel.navigateTo(it) },
                                                onSignOut = onSignOut
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingStatusBanner(
                message = statusBanner,
                onDismiss = { viewModel.clearBanner() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 56.dp)
            )

            if (showNotificationsDialog) {
                NotificationsDialog(
                    isDark = isDark,
                    notifications = notifications,
                    onMarkAllRead = { viewModel.markNotificationsRead() },
                    onDismiss = { showNotificationsDialog = false }
                )
            }
        }
    }
}

private data class NavTabMeta(
    val tab: MainBottomTab,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)
