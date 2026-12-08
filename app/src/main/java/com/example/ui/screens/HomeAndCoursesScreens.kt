package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.*
import com.example.domain.AppLanguage
import com.example.domain.HubStrings
import com.example.ui.MainBottomTab
import com.example.ui.RootScreen
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeDashboardScreen(
    isDark: Boolean,
    strings: HubStrings,
    currentLanguage: AppLanguage,
    user: UserEntity?,
    universities: List<UniversityEntity>,
    tracks: List<AcademicTrackConfigEntity>,
    courses: List<CourseEntity>,
    gpaCount: Int,
    onOpenCourse: (CourseEntity) -> Unit,
    onNavigateTab: (MainBottomTab) -> Unit,
    onNavigateScreen: (RootScreen) -> Unit,
    onOpenTrackOrComingSoon: (AcademicTrackConfigEntity) -> Unit
) {
    val activeUniv = universities.find { it.code == user?.universityCode }
    val activeCourses = remember(courses, tracks) {
        val activeTrackIds = tracks.filter { it.isActivated }.map { it.trackId }.toSet()
        courses.filter { it.trackId in activeTrackIds }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .clickable {
                        activeCourses.firstOrNull()?.let(onOpenCourse)
                    }
            ) {
                AsyncDrawableImage(
                    resId = R.drawable.img_campus_hero,
                    contentDescription = "Student Hub Campus Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(HubHeroDarkOverlayGradient)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPillBadge(
                            text = activeUniv?.code ?: "AAU",
                            color = HubSoftSky,
                            icon = Icons.Rounded.AccountBalance
                        )
                        StatusPillBadge(
                            text = if (user?.isPremium == true) "PREMIUM • AD-FREE" else "FREE PLAN",
                            color = if (user?.isPremium == true) HubAmberGold else Color.White,
                            icon = if (user?.isPremium == true) Icons.Rounded.WorkspacePremium else Icons.Rounded.Person
                        )
                    }
                    Column {
                        Text(
                            text = "${strings.welcomeBack} ${user?.fullName ?: "Student"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = activeUniv?.nameEn ?: "Ethiopian Higher Education Hub",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = HubSkyCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${strings.continueLearning}: ${activeCourses.firstOrNull()?.titleEn ?: "Freshman Modules"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = HubSkyCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Ad-Free Notice / Free Tier Sponsor Card (Hidden for Premium users -> Ad-free experience!)
        if (user?.isPremium != true) {
            item {
                GlassCard(
                    isDark = isDark,
                    borderColor = HubAmberGold.copy(alpha = 0.5f),
                    onClick = { onNavigateScreen(RootScreen.PREMIUM_PLANS) },
                    modifier = Modifier.fillMaxWidth().testTag("upgrade_banner_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(HubPremiumCardGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Unlock Premium & Go Ad-Free", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Videos, Teacher Notes, Quizzes, Midterm/Final Exams, AI Tutor & Messaging via Telebirr / CBE Birr.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }

        // Quick Actions Grid (2x2 or 4-column adaptive)
        item {
            Text("Quick Tools", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    isDark = isDark,
                    icon = Icons.Rounded.Calculate,
                    label = "Free GPA\n($gpaCount)",
                    accent = HubEmerald,
                    modifier = Modifier.weight(1f).testTag("home_gpa_tile"),
                    onClick = { onNavigateTab(MainBottomTab.GPA_CALCULATOR) }
                )
                QuickActionTile(
                    isDark = isDark,
                    icon = Icons.Rounded.AutoAwesome,
                    label = "AI Study\nTutor",
                    accent = HubViolet,
                    modifier = Modifier.weight(1f).testTag("home_ai_tile"),
                    onClick = { onNavigateTab(MainBottomTab.COMMUNITY_AI) }
                )
                QuickActionTile(
                    isDark = isDark,
                    icon = Icons.Rounded.OfflinePin,
                    label = "Offline\nVault",
                    accent = HubSkyCyan,
                    modifier = Modifier.weight(1f).testTag("home_offline_tile"),
                    onClick = { onNavigateScreen(RootScreen.OFFLINE_LEARNING) }
                )
                QuickActionTile(
                    isDark = isDark,
                    icon = if (user?.role == "ADMIN") Icons.Rounded.AdminPanelSettings else Icons.Rounded.AccountBalance,
                    label = if (user?.role == "ADMIN") "Admin\nConsole" else "Univs\n(${universities.size})",
                    accent = HubAmberGold,
                    modifier = Modifier.weight(1f).testTag("home_admin_or_univ_tile"),
                    onClick = {
                        if (user?.role == "ADMIN") onNavigateScreen(RootScreen.ADMIN_DASHBOARD)
                        else onNavigateScreen(RootScreen.UNIVERSITY_SELECT)
                    }
                )
            }
        }

        // Academic Tracks (Freshman Active, Others "Coming Soon" unless activated by Admin)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.academicPrograms, style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { onNavigateTab(MainBottomTab.COURSES) }) {
                    Text("View All")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tracks, key = { it.trackId }) { track ->
                    val title = when (currentLanguage) {
                        AppLanguage.AMHARIC -> track.titleAm
                        AppLanguage.OROMO -> track.titleOm
                        AppLanguage.ENGLISH -> track.titleEn
                    }
                    val accent = parseHexColor(track.badgeColorHex)
                    GlassCard(
                        isDark = isDark,
                        modifier = Modifier
                            .width(225.dp)
                            .testTag("track_card_${track.trackId.lowercase()}"),
                        borderColor = if (track.isActivated) accent.copy(alpha = 0.6f) else null,
                        onClick = { onOpenTrackOrComingSoon(track) }
                    ) {
                        StatusPillBadge(
                            text = if (track.isActivated) strings.activeNow else strings.comingSoon,
                            color = if (track.isActivated) HubEmerald else HubAmberGold,
                            icon = if (track.isActivated) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = track.subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Active Freshman Courses
        item {
            Text("Active Freshman Courses", style = MaterialTheme.typography.titleMedium)
        }

        items(activeCourses, key = { it.id }) { course ->
            CourseListCard(
                isDark = isDark,
                currentLanguage = currentLanguage,
                course = course,
                isTrackActivated = true,
                onClick = { onOpenCourse(course) }
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    isDark: Boolean,
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        isDark = isDark,
        modifier = modifier,
        contentPadding = PaddingValues(10.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 14.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
fun CoursesCatalogScreen(
    isDark: Boolean,
    strings: HubStrings,
    currentLanguage: AppLanguage,
    tracks: List<AcademicTrackConfigEntity>,
    courses: List<CourseEntity>,
    isAdmin: Boolean,
    onOpenCourse: (CourseEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTrackId by remember { mutableStateOf("ALL") }

    val activeTrackIds = remember(tracks) {
        tracks.filter { it.isActivated }.map { it.trackId }.toSet()
    }

    val filteredCourses = remember(courses, searchQuery, selectedTrackId) {
        courses.filter { c ->
            val matchesTrack = selectedTrackId == "ALL" || c.trackId == selectedTrackId
            val matchesSearch = searchQuery.isBlank() ||
                c.titleEn.contains(searchQuery, ignoreCase = true) ||
                c.titleAm.contains(searchQuery, ignoreCase = true) ||
                c.code.contains(searchQuery, ignoreCase = true)
            matchesTrack && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchCourses) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("courses_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedTrackId == "ALL",
                        onClick = { selectedTrackId = "ALL" },
                        label = { Text("All Programs") }
                    )
                }
                items(tracks, key = { it.trackId }) { track ->
                    FilterChip(
                        selected = selectedTrackId == track.trackId,
                        onClick = { selectedTrackId = track.trackId },
                        label = {
                            Text(
                                if (track.isActivated) track.titleEn
                                else "${track.titleEn} (Soon)"
                            )
                        }
                    )
                }
            }
        }

        items(filteredCourses, key = { it.id }) { course ->
            val unlocked = (course.trackId in activeTrackIds) || isAdmin
            CourseListCard(
                isDark = isDark,
                currentLanguage = currentLanguage,
                course = course,
                isTrackActivated = unlocked,
                onClick = { onOpenCourse(course) }
            )
        }
    }
}

@Composable
fun CourseListCard(
    isDark: Boolean,
    currentLanguage: AppLanguage,
    course: CourseEntity,
    isTrackActivated: Boolean,
    onClick: () -> Unit
) {
    val accent = parseHexColor(course.colorHex)
    val title = when (currentLanguage) {
        AppLanguage.AMHARIC -> course.titleAm
        AppLanguage.OROMO -> course.titleOm
        AppLanguage.ENGLISH -> course.titleEn
    }
    val progress = if (course.totalUnits > 0) course.completedUnits.toFloat() / course.totalUnits else 0f

    GlassCard(
        isDark = isDark,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("course_card_${course.id}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForCourseKey(course.iconKey),
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${course.code} • ${course.creditHours} Cr.Hr",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isTrackActivated) {
                        StatusPillBadge(text = "Coming Soon", color = HubAmberGold, icon = Icons.Rounded.Schedule)
                    } else {
                        Text(
                            text = "${course.completedUnits}/${course.totalUnits} Units",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.16f)
                )
            }
        }
    }
}

@Composable
fun CourseDetailScreen(
    isDark: Boolean,
    currentLanguage: AppLanguage,
    course: CourseEntity?,
    units: List<LessonUnitEntity>,
    isPremiumOrAdmin: Boolean,
    onOpenUnit: (LessonUnitEntity) -> Unit,
    onStartAssessment: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    GlassBackground(isDark = isDark) {
        if (course == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Course not found")
            }
            return@GlassBackground
        }
        val title = when (currentLanguage) {
            AppLanguage.AMHARIC -> course.titleAm
            AppLanguage.OROMO -> course.titleOm
            AppLanguage.ENGLISH -> course.titleEn
        }
        val accent = parseHexColor(course.colorHex)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 720.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("course_detail_back")
                ) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.code, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
                    Text(title, style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                            .clip(RoundedCornerShape(24.dp))
                    ) {
                        AsyncDrawableImage(
                            resId = R.drawable.img_math_lesson_thumb,
                            contentDescription = "$title banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(HubHeroDarkOverlayGradient)
                        )
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                        ) {
                            StatusPillBadge(text = "${course.creditHours} Credit Hours • ${course.levelLabel}", color = HubSoftSky)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = course.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Assessments Row: Quiz, Midterm, Final Exam
                item {
                    Text("Practice & University Exams", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssessmentActionChip(
                            label = "Unit Quiz",
                            icon = Icons.Rounded.Quiz,
                            locked = !isPremiumOrAdmin,
                            modifier = Modifier.weight(1f).testTag("start_quiz_btn"),
                            onClick = { onStartAssessment(course.id, "QUIZ") }
                        )
                        AssessmentActionChip(
                            label = "Midterm",
                            icon = Icons.Rounded.Assignment,
                            locked = !isPremiumOrAdmin,
                            modifier = Modifier.weight(1f).testTag("start_midterm_btn"),
                            onClick = { onStartAssessment(course.id, "MIDTERM") }
                        )
                        AssessmentActionChip(
                            label = "Final Exam",
                            icon = Icons.Rounded.School,
                            locked = !isPremiumOrAdmin,
                            modifier = Modifier.weight(1f).testTag("start_final_btn"),
                            onClick = { onStartAssessment(course.id, "FINAL") }
                        )
                    }
                }

                item {
                    Text("Course Units (${units.size})", style = MaterialTheme.typography.titleMedium)
                }

                items(units, key = { it.id }) { unit ->
                    GlassCard(
                        isDark = isDark,
                        onClick = { onOpenUnit(unit) },
                        modifier = Modifier.fillMaxWidth().testTag("unit_card_${unit.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (unit.isCompleted) HubEmerald.copy(alpha = 0.16f) else accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (unit.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = if (unit.isCompleted) HubEmerald else accent
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(unit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "${unit.lessonCount} Lessons • ${unit.durationLabel} • PDF + Video",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (unit.isSavedOffline) {
                                Icon(
                                    Icons.Rounded.OfflinePin,
                                    contentDescription = "Saved in App Offline Vault",
                                    tint = HubSkyCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssessmentActionChip(
    label: String,
    icon: ImageVector,
    locked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                if (locked) {
                    Spacer(Modifier.width(3.dp))
                    Icon(Icons.Rounded.Lock, contentDescription = "Premium", modifier = Modifier.size(12.dp), tint = HubAmberGold)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

fun iconForCourseKey(key: String): ImageVector = when (key.uppercase()) {
    "MATH" -> Icons.Rounded.Functions
    "PHYSICS" -> Icons.Rounded.Science
    "LOGIC" -> Icons.Rounded.Psychology
    "BIOLOGY" -> Icons.Rounded.Biotech
    "ENGLISH" -> Icons.Rounded.Translate
    "CS" -> Icons.Rounded.Computer
    "CHEMISTRY" -> Icons.Rounded.Science
    else -> Icons.Rounded.MenuBook
}
