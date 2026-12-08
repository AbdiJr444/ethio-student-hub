package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.domain.HubStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun LessonPlayerScreen(
    isDark: Boolean,
    strings: HubStrings,
    course: CourseEntity?,
    unit: LessonUnitEntity?,
    isPremiumOrAdmin: Boolean,
    onToggleComplete: (LessonUnitEntity) -> Unit,
    onToggleSaveOffline: (LessonUnitEntity) -> Unit,
    onUpgradeClick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    GlassBackground(isDark = isDark) {
        if (unit == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Lesson unit not found")
            }
            return@GlassBackground
        }

        var selectedTab by remember { mutableIntStateOf(0) } // 0=Notes, 1=PDF, 2=Video, 3=Teacher Notes
        val tabs = listOf("Notes", "PDF Reader", "Video", "Teacher")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 720.dp)
                .align(Alignment.Center)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("lesson_back_button")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course?.code ?: "Lesson",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { onToggleSaveOffline(unit) },
                    modifier = Modifier.size(48.dp).testTag("lesson_save_offline_btn")
                ) {
                    Icon(
                        imageVector = if (unit.isSavedOffline) Icons.Rounded.OfflinePin else Icons.Rounded.SaveAlt,
                        contentDescription = if (unit.isSavedOffline) strings.savedOffline else strings.saveOffline,
                        tint = if (unit.isSavedOffline) HubEmerald else MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Tab Strip
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                edgePadding = 16.dp,
                divider = {}
            ) {
                tabs.forEachIndexed { index, label ->
                    val isLocked = (index == 2 || index == 3) && !isPremiumOrAdmin
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier.testTag("lesson_tab_${label.lowercase().replace(" ", "_")}"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium)
                                if (isLocked) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Lock, contentDescription = "Premium", modifier = Modifier.size(13.dp), tint = HubAmberGold)
                                }
                            }
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Free Core Study Notes
                        GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                            StatusPillBadge(text = "FREE CORE SUMMARY", color = HubEmerald, icon = Icons.Rounded.MenuBook)
                            Spacer(Modifier.height(10.dp))
                            Text(unit.summaryText, style = MaterialTheme.typography.bodyLarge)
                        }

                        GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                            Text("Lecture Study Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(unit.studyNotesText, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
                        }

                        GradientPrimaryButton(
                            text = if (unit.isCompleted) "${strings.completed} ✓" else strings.markAsComplete,
                            onClick = { onToggleComplete(unit) },
                            icon = if (unit.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.TaskAlt,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "mark_unit_complete_btn"
                        )
                    }

                    1 -> {
                        // In-App Protected PDF Reader (NO external download buttons)
                        val pages = remember(unit.pdfPagesDelimited) {
                            unit.pdfPagesDelimited.split("|||").map { it.trim() }.filter { it.isNotEmpty() }
                        }
                        var pageIndex by remember(unit.id) { mutableIntStateOf(0) }
                        var fontSizeSp by remember { mutableIntStateOf(14) }

                        GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPillBadge(
                                    text = "IN-APP PROTECTED PDF",
                                    color = MaterialTheme.colorScheme.primary,
                                    icon = Icons.Rounded.PictureAsPdf
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (fontSizeSp > 12) fontSizeSp -= 2 },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out")
                                    }
                                    IconButton(
                                        onClick = { if (fontSizeSp < 20) fontSizeSp += 2 },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in")
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))

                            // Simulated PDF Page Sheet inside App
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color(0xFF0B172E) else Color(0xFFFAFBFD),
                                border = BorderStroke(1.dp, if (isDark) HubDarkBorderGlass else Color(0xFFCBD5E1)),
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 260.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = pages.getOrElse(pageIndex) { "No PDF content" },
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp + 7).sp,
                                        fontFamily = FontFamily.Serif,
                                        color = if (isDark) HubDarkTextPrimary else HubLightTextPrimary
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { if (pageIndex > 0) pageIndex-- },
                                    enabled = pageIndex > 0,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Prev Page")
                                }
                                Text(
                                    "Page ${pageIndex + 1} / ${pages.size.coerceAtLeast(1)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = { if (pageIndex < pages.lastIndex) pageIndex++ },
                                    enabled = pageIndex < pages.lastIndex,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Next Page")
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onToggleSaveOffline(unit) },
                                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    if (unit.isSavedOffline) Icons.Rounded.OfflinePin else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (unit.isSavedOffline) strings.savedOffline else strings.saveOffline)
                            }
                        }
                    }

                    2 -> {
                        // In-App Video Lesson Player (Premium Gated)
                        if (!isPremiumOrAdmin) {
                            PremiumGateCard(
                                title = "In-App Video Lectures Locked",
                                strings = strings,
                                isDark = isDark,
                                onUpgradeClick = onUpgradeClick
                            )
                        } else {
                            InAppVideoPlayerCard(isDark = isDark, unit = unit)
                        }
                    }

                    3 -> {
                        // Teacher Notes (Premium Gated)
                        if (!isPremiumOrAdmin) {
                            PremiumGateCard(
                                title = "Teacher Exam Notes Locked",
                                strings = strings,
                                isDark = isDark,
                                onUpgradeClick = onUpgradeClick
                            )
                        } else {
                            GlassCard(
                                isDark = isDark,
                                borderColor = HubAmberGold.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = HubAmberGold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Faculty Exam Notes & Trap Alerts",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    unit.teacherNotesText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    lineHeight = 23.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InAppVideoPlayerCard(isDark: Boolean, unit: LessonUnitEntity) {
    var isPlaying by remember { mutableStateOf(false) }
    var positionSec by remember(unit.id) { mutableIntStateOf(42) }
    var playbackSpeed by remember { mutableStateOf("1.0x") }
    val formulas = remember(unit.videoKeyFormulas) {
        unit.videoKeyFormulas.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000L)
            if (positionSec < unit.videoDurationSec) {
                positionSec++
            } else {
                isPlaying = false
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "video_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
        Text(unit.videoTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        // Chalkboard Video Canvas (in-app protected stream player)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF0A192F), Color(0xFF172554), Color(0xFF1E3A8A))))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPillBadge(
                        text = if (isPlaying) "PLAYING IN-APP" else "IN-APP PLAYER",
                        color = if (isPlaying) HubEmerald else HubSkyCyan
                    )
                    Text(playbackSpeed, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                // Active Blackboard Formula Slide
                val formulaIndex = ((positionSec / 15) % formulas.size.coerceAtLeast(1))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = formulas.getOrElse(formulaIndex) { unit.title },
                        color = Color.White.copy(alpha = if (isPlaying) pulseAlpha else 0.95f),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Protected In-App Stream • No External Download",
                        color = Color(0xFF93C5FD),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                // Controls Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .testTag("video_play_pause_btn")
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(HubRoyalBlue)
                    ) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = positionSec.toFloat(),
                        onValueChange = { positionSec = it.toInt() },
                        valueRange = 0f..unit.videoDurationSec.coerceAtLeast(60).toFloat(),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${positionSec / 60}:${"%02d".format(positionSec % 60)} / ${unit.videoDurationLabel}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("1.0x", "1.25x", "1.5x").forEach { speed ->
                FilterChip(
                    selected = playbackSpeed == speed,
                    onClick = { playbackSpeed = speed },
                    label = { Text(speed) }
                )
            }
        }
    }
}

@Composable
fun PremiumGateCard(
    title: String,
    strings: HubStrings,
    isDark: Boolean,
    onUpgradeClick: () -> Unit
) {
    GlassCard(
        isDark = isDark,
        borderColor = HubAmberGold.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(HubAmberGold.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HubAmberGold, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                strings.premiumRequiredDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            GradientPrimaryButton(
                text = strings.upgradeToPremium,
                onClick = onUpgradeClick,
                icon = Icons.Rounded.Bolt,
                modifier = Modifier.fillMaxWidth(),
                testTag = "premium_gate_upgrade_btn"
            )
        }
    }
}

@Composable
fun QuizExamEngineScreen(
    isDark: Boolean,
    course: CourseEntity?,
    examType: String,
    questions: List<QuizQuestionEntity>,
    attempts: List<QuizAttemptEntity>,
    onSubmitAttempt: (courseId: Int, courseTitle: String, examType: String, score: Int, total: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val activeQuestions = remember(questions, course, examType) {
        val byCourseAndType = questions.filter { it.courseId == course?.id && it.examType == examType }
        if (byCourseAndType.isNotEmpty()) byCourseAndType
        else {
            val byCourse = questions.filter { it.courseId == course?.id }
            if (byCourse.isNotEmpty()) byCourse else questions
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var isSubmitted by remember { mutableStateOf(false) }
    var remainingSeconds by remember(examType) {
        mutableIntStateOf(if (examType == "FINAL") 1800 else if (examType == "MIDTERM") 900 else 300)
    }

    LaunchedEffect(isSubmitted) {
        while (!isSubmitted && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("quiz_back_button")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${course?.code ?: "Course"} • $examType", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${activeQuestions.size} Questions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPillBadge(
                    text = "${remainingSeconds / 60}:${"%02d".format(remainingSeconds % 60)}",
                    color = if (remainingSeconds < 60) HubCoralPink else HubRoyalBlue,
                    icon = Icons.Rounded.Timer
                )
            }

            Spacer(Modifier.height(12.dp))

            if (activeQuestions.isEmpty()) {
                GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                    Text("No questions available yet for this exam.", style = MaterialTheme.typography.bodyLarge)
                }
                return@GlassBackground
            }

            if (isSubmitted) {
                val score = activeQuestions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                val percent = (score * 100) / activeQuestions.size.coerceAtLeast(1)

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(
                        isDark = isDark,
                        borderColor = if (percent >= 50) HubEmerald else HubCoralPink,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("$examType Results", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Score: $score / ${activeQuestions.size} ($percent%)",
                            style = MaterialTheme.typography.displayMedium,
                            color = if (percent >= 50) HubEmerald else HubCoralPink
                        )
                        Spacer(Modifier.height(10.dp))
                        GradientPrimaryButton(
                            text = "Retake $examType",
                            onClick = {
                                selectedAnswers.clear()
                                currentIndex = 0
                                isSubmitted = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text("Detailed Explanations", style = MaterialTheme.typography.titleMedium)

                    activeQuestions.forEachIndexed { idx, q ->
                        val chosen = selectedAnswers[q.id]
                        val correct = chosen == q.correctIndex
                        GlassCard(
                            isDark = isDark,
                            borderColor = if (correct) HubEmerald.copy(alpha = 0.5f) else HubCoralPink.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Q${idx + 1}. ${q.questionText}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
                            Text(
                                "Correct Answer: ${options.getOrElse(q.correctIndex) { "" }}",
                                color = HubEmerald,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (attempts.isNotEmpty()) {
                        Text("Recent Exam History", style = MaterialTheme.typography.titleMedium)
                        attempts.take(5).forEach { att ->
                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${att.courseTitle} (${att.examType})", fontWeight = FontWeight.SemiBold)
                                    Text("${att.score}/${att.totalQuestions}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                val question = activeQuestions[currentIndex]
                val options = listOf(question.optionA, question.optionB, question.optionC, question.optionD)
                val letters = listOf("A", "B", "C", "D")

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / activeQuestions.size },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp))
                )
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Question ${currentIndex + 1} of ${activeQuestions.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(question.questionText, style = MaterialTheme.typography.titleLarge)
                    }

                    options.forEachIndexed { idx, optText ->
                        val isSelected = selectedAnswers[question.id] == idx
                        GlassCard(
                            isDark = isDark,
                            borderColor = if (isSelected) MaterialTheme.colorScheme.primary else null,
                            onClick = { selectedAnswers[question.id] = idx },
                            modifier = Modifier.fillMaxWidth().testTag("quiz_option_$idx")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        letters[idx],
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(optText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0,
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Previous")
                    }
                    if (currentIndex < activeQuestions.lastIndex) {
                        GradientPrimaryButton(
                            text = "Next Question",
                            onClick = { currentIndex++ },
                            modifier = Modifier.weight(1f),
                            testTag = "quiz_next_btn"
                        )
                    } else {
                        GradientPrimaryButton(
                            text = "Submit $examType",
                            onClick = {
                                val score = activeQuestions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                                onSubmitAttempt(
                                    course?.id ?: 1,
                                    course?.titleEn ?: "Course",
                                    examType,
                                    score,
                                    activeQuestions.size
                                )
                                isSubmitted = true
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "quiz_submit_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineLearningScreen(
    isDark: Boolean,
    strings: HubStrings,
    offlineUnits: List<LessonUnitEntity>,
    isPremiumOrAdmin: Boolean,
    onOpenUnit: (LessonUnitEntity) -> Unit,
    onRemoveOffline: (LessonUnitEntity) -> Unit,
    onUpgradeClick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("offline_back_button")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(strings.offlineLearning, style = MaterialTheme.typography.headlineMedium)
                    Text("Protected App-Managed Vault (In-App Only)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(14.dp))

            if (!isPremiumOrAdmin) {
                PremiumGateCard(
                    title = "Offline Learning Vault Locked",
                    strings = strings,
                    isDark = isDark,
                    onUpgradeClick = onUpgradeClick
                )
            } else if (offlineUnits.isEmpty()) {
                GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Icon(Icons.Rounded.OfflinePin, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text("No offline materials saved yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Open any lesson unit and tap the Save Offline icon to store protected PDFs and videos inside Student Hub.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(offlineUnits, key = { it.id }) { unit ->
                        GlassCard(
                            isDark = isDark,
                            onClick = { onOpenUnit(unit) },
                            modifier = Modifier.fillMaxWidth().testTag("offline_item_${unit.id}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Protected", tint = HubEmerald)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(unit.offlineFileName.ifBlank { unit.title }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${unit.title} • ${unit.offlineFileSizeLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onRemoveOffline(unit) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove from offline vault", tint = HubCoralPink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
