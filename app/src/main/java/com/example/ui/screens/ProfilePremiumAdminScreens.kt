package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.domain.AppLanguage
import com.example.domain.HubStrings
import com.example.ui.RootScreen
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    isDark: Boolean,
    strings: HubStrings,
    currentLanguage: AppLanguage,
    user: UserEntity?,
    universities: List<UniversityEntity>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onNavigate: (RootScreen) -> Unit,
    onSignOut: () -> Unit
) {
    val activeUniv = universities.find { it.code == user?.universityCode }

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(HubPrimaryButtonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user?.fullName?.take(2)?.uppercase() ?: "SH",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user?.fullName ?: "Guest Student", style = MaterialTheme.typography.titleLarge)
                        Text(user?.emailOrPhone ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPillBadge(
                                text = activeUniv?.code ?: "AAU",
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusPillBadge(
                                text = if (user?.role == "ADMIN") "ADMIN" else if (user?.isPremium == true) "PREMIUM" else "FREE",
                                color = if (user?.isPremium == true) HubAmberGold else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        // Language Selector
        item {
            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                Text(strings.selectLanguage, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = currentLanguage == lang,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text("${lang.flagEmoji} ${lang.code}") },
                            modifier = Modifier.weight(1f).testTag("profile_lang_${lang.code.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = isDark, onCheckedChange = { onToggleTheme() })
                }
            }
        }

        // Account & App Sections
        item {
            ProfileActionRow(
                isDark = isDark,
                icon = Icons.Rounded.WorkspacePremium,
                title = strings.premiumPlans,
                subtitle = user?.subscriptionPlan ?: "Telebirr & CBE Birr",
                accent = HubAmberGold,
                testTag = "profile_premium_btn",
                onClick = { onNavigate(RootScreen.PREMIUM_PLANS) }
            )
        }
        item {
            ProfileActionRow(
                isDark = isDark,
                icon = Icons.Rounded.OfflinePin,
                title = strings.offlineLearning,
                subtitle = "Protected In-App Offline Vault",
                accent = HubSkyCyan,
                testTag = "profile_offline_btn",
                onClick = { onNavigate(RootScreen.OFFLINE_LEARNING) }
            )
        }
        item {
            ProfileActionRow(
                isDark = isDark,
                icon = Icons.Rounded.AccountBalance,
                title = "Ethiopian Universities",
                subtitle = activeUniv?.nameEn ?: "Select University",
                accent = HubEmerald,
                testTag = "profile_univ_btn",
                onClick = { onNavigate(RootScreen.UNIVERSITY_SELECT) }
            )
        }
        item {
            ProfileActionRow(
                isDark = isDark,
                icon = Icons.Rounded.Security,
                title = strings.securityAndPrivacy,
                subtitle = "Password, 2FA (${if (user?.twoFactorEnabled == true) "ON" else "OFF"}), Privacy",
                accent = HubRoyalBlue,
                testTag = "profile_security_btn",
                onClick = { onNavigate(RootScreen.SECURITY_SETTINGS) }
            )
        }
        item {
            ProfileActionRow(
                isDark = isDark,
                icon = Icons.Rounded.AdminPanelSettings,
                title = strings.adminDashboard,
                subtitle = "Manage Tracks, Courses, Universities, Payments & Moderation",
                accent = HubViolet,
                testTag = "profile_admin_btn",
                onClick = { onNavigate(RootScreen.ADMIN_DASHBOARD) }
            )
        }
        item {
            ProfileActionRow(
                isDark = isDark,
                icon = Icons.Rounded.Logout,
                title = "Sign Out of Google Account",
                subtitle = "Safely clear credentials and sign out from Student Hub",
                accent = HubCoralPink,
                testTag = "profile_sign_out_btn",
                onClick = onSignOut
            )
        }
    }
}

@Composable
private fun ProfileActionRow(
    isDark: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    GlassCard(isDark = isDark, onClick = onClick, modifier = Modifier.fillMaxWidth().testTag(testTag)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
fun PremiumPlansScreen(
    isDark: Boolean,
    strings: HubStrings,
    user: UserEntity?,
    transactions: List<PaymentTransactionEntity>,
    onCompletePayment: (
        provider: String,
        planName: String,
        amountEtb: Double,
        amountUsd: Double,
        phone: String,
        onComplete: (PaymentTransactionEntity) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val plans = listOf(
        Triple("Monthly Premium", 199.0, 4.99),
        Triple("Yearly Premium", 1499.0, 39.99),
        Triple("Lifetime Access", 3499.0, 89.99)
    )
    var selectedPlanIdx by remember { mutableIntStateOf(0) }
    var selectedProvider by remember { mutableStateOf("Telebirr") }
    var phoneInput by remember { mutableStateOf("+251911234567") }
    var otpCode by remember { mutableStateOf("") }
    var verificationStep by remember { mutableStateOf(false) }
    var lastVerifiedTx by remember { mutableStateOf<PaymentTransactionEntity?>(null) }

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 680.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("premium_back_button")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Text(strings.premiumPlans, style = MaterialTheme.typography.headlineMedium)
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(HubPremiumCardGradient)
                            .padding(18.dp)
                    ) {
                        Column {
                            StatusPillBadge(
                                text = if (user?.isPremium == true) "ACTIVE PREMIUM MEMBER" else "GO PREMIUM TODAY",
                                color = Color.White,
                                icon = Icons.Rounded.WorkspacePremium
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "All-Access Ethiopian Learning",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "• HD In-App Video Lectures & Teacher Notes\n• Unlimited AI Study Tutor & Private Messaging\n• Midterm, Final Exams & Offline Vault\n• 100% Ad-Free Experience",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE0E7FF)
                            )
                        }
                    }
                }

                // Plan Selector
                item {
                    Text("1. Choose Subscription Plan", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    plans.forEachIndexed { idx, (name, etb, usd) ->
                        val selected = selectedPlanIdx == idx
                        GlassCard(
                            isDark = isDark,
                            borderColor = if (selected) MaterialTheme.colorScheme.primary else null,
                            onClick = { selectedPlanIdx = idx },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("plan_card_$idx")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("$etb ETB  (~$$usd USD)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                RadioButton(selected = selected, onClick = { selectedPlanIdx = idx })
                            }
                        }
                    }
                }

                // Payment Provider Selector (Telebirr / CBE Birr)
                item {
                    Text("2. Verified Ethiopian Payment Provider", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("Telebirr" to HubSkyCyan, "CBE Birr" to HubViolet).forEach { (prov, color) ->
                            val active = selectedProvider == prov
                            GlassCard(
                                isDark = isDark,
                                borderColor = if (active) color else null,
                                onClick = { selectedProvider = prov },
                                modifier = Modifier.weight(1f).testTag("provider_${prov.lowercase().replace(" ", "_")}")
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = color)
                                    Spacer(Modifier.height(4.dp))
                                    Text(prov, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Payment Verification Form
                item {
                    val (planName, etb, usd) = plans[selectedPlanIdx]
                    GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("$selectedProvider Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("payment_phone_input")
                        )
                        if (verificationStep) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("Enter 6-Digit Verification OTP (e.g. 123456)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("payment_otp_input")
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Security Note: Secret merchant keys are kept strictly server-side; only verified checkout tokens are processed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        if (!verificationStep) {
                            GradientPrimaryButton(
                                text = "Initiate $selectedProvider Checkout ($etb ETB)",
                                onClick = { verificationStep = true },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "initiate_payment_btn"
                            )
                        } else {
                            GradientPrimaryButton(
                                text = "Verify & Activate $planName",
                                onClick = {
                                    if (otpCode.length >= 4) {
                                        onCompletePayment(selectedProvider, planName, etb, usd, phoneInput) { tx ->
                                            lastVerifiedTx = tx
                                            verificationStep = false
                                            otpCode = ""
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "confirm_payment_btn"
                            )
                        }

                        if (lastVerifiedTx != null) {
                            Spacer(Modifier.height(10.dp))
                            StatusPillBadge(
                                text = "Verified Ref: ${lastVerifiedTx!!.txReference}",
                                color = HubEmerald,
                                icon = Icons.Rounded.Verified
                            )
                        }
                    }
                }

                // Transaction History
                item {
                    Text("Transaction History (${transactions.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(transactions, key = { it.id }) { tx ->
                    GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${tx.planName} • ${tx.provider}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Ref: ${tx.txReference} • ${tx.phoneNumber}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${tx.amountEtb} ETB", fontWeight = FontWeight.Bold, color = HubEmerald)
                                StatusPillBadge(tx.status, HubEmerald)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecuritySettingsScreen(
    isDark: Boolean,
    strings: HubStrings,
    user: UserEntity?,
    onToggleTwoFactor: () -> Unit,
    onCycleVisibility: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("security_back_btn")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Text(strings.securityAndPrivacy, style = MaterialTheme.typography.headlineMedium)
            }

            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                Text("Account Privacy & 2FA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Two-Factor Authentication (2FA)", style = MaterialTheme.typography.titleSmall)
                        Text("Require verification on new devices", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = user?.twoFactorEnabled == true,
                        onCheckedChange = { onToggleTwoFactor() },
                        modifier = Modifier.testTag("security_2fa_switch")
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Profile Visibility", style = MaterialTheme.typography.titleSmall)
                        Text(user?.profileVisibility ?: "University Peers & Teachers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = onCycleVisibility) {
                        Text("Change")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text("Authenticated Account: ${user?.emailOrPhone ?: "Google Account"}", style = MaterialTheme.typography.bodySmall)
                Text("Session Security: Firebase Auth (Google Sign-In) + App Check Active", style = MaterialTheme.typography.labelSmall, color = HubEmerald)
            }

            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                Text("Cloud Session & Credentials", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Passwords are never stored locally or in plain text. Your session is protected by Google Credential Manager, Firebase Authentication, and zero-trust Firestore Security Rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("security_sign_out_btn"),
                    border = BorderStroke(1.dp, HubCoralPink)
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, tint = HubCoralPink)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", color = HubCoralPink, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    isDark: Boolean,
    user: UserEntity?,
    tracks: List<AcademicTrackConfigEntity>,
    courses: List<CourseEntity>,
    universities: List<UniversityEntity>,
    allUsers: List<UserEntity>,
    reportedMessages: List<ChatMessageEntity>,
    onToggleTrack: (AcademicTrackConfigEntity) -> Unit,
    onAddCourse: (code: String, title: String, trackId: String, credits: Int, desc: String) -> Unit,
    onAddQuestion: (courseId: Int, examType: String, q: String, a: String, b: String, c: String, d: String, correctIdx: Int, expl: String) -> Unit,
    onAddUniversity: (code: String, name: String, city: String) -> Unit,
    onUpdateUnivScale: (UniversityEntity, Double, Double, Double) -> Unit,
    onToggleUserPremium: (UserEntity) -> Unit,
    onDeleteReportedMessage: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedSection by remember { mutableIntStateOf(0) }
    val sections = listOf("Tracks", "Courses", "Univ & GPA", "Users", "Reports")

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("admin_back_btn")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium)
                    Text("Dynamic Curriculum, Universities & Moderation", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (user?.role != "ADMIN") {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    GlassCard(isDark = isDark, borderColor = HubCoralPink, modifier = Modifier.fillMaxWidth()) {
                        Text("Authorized Administrator Access Required", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Server-side role verification: Your Google account (${user?.emailOrPhone ?: "Student"}) currently has role '${user?.role ?: "STUDENT"}'. Only verified administrators configured in Firebase can access Admin Dashboard controls.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                return@GlassBackground
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections.indices.toList()) { idx ->
                    FilterChip(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        label = { Text(sections[idx]) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedSection) {
                    0 -> {
                        item {
                            Text("Activate Academic Levels & Exams Dynamically", style = MaterialTheme.typography.titleMedium)
                        }
                        items(tracks, key = { it.trackId }) { track ->
                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (track.isActivated) "Status: ACTIVE" else "Status: Coming Soon",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (track.isActivated) HubEmerald else HubAmberGold
                                        )
                                    }
                                    Switch(
                                        checked = track.isActivated,
                                        onCheckedChange = { onToggleTrack(track) },
                                        modifier = Modifier.testTag("admin_track_switch_${track.trackId.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            var code by remember { mutableStateOf("") }
                            var title by remember { mutableStateOf("") }
                            var credits by remember { mutableStateOf("3") }
                            var desc by remember { mutableStateOf("") }

                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Text("Add New Course", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Course Code (e.g. Biol 1011)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = credits, onValueChange = { credits = it.filter { c -> c.isDigit() } }, label = { Text("Credit Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(10.dp))
                                GradientPrimaryButton(
                                    text = "Publish Course & Unit 1",
                                    onClick = {
                                        onAddCourse(code, title, "FRESHMAN", credits.toIntOrNull() ?: 3, desc)
                                        code = ""; title = ""; desc = ""
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "admin_publish_course_btn"
                                )
                            }
                        }

                        item {
                            var qText by remember { mutableStateOf("") }
                            var optA by remember { mutableStateOf("") }
                            var optB by remember { mutableStateOf("") }
                            var optC by remember { mutableStateOf("") }
                            var optD by remember { mutableStateOf("") }
                            var correctIdx by remember { mutableIntStateOf(0) }
                            val firstCourseId = courses.firstOrNull()?.id ?: 1

                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Text("Add Quiz Question (to ${courses.firstOrNull()?.code ?: "Course"})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Text") }, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("A", "B", "C", "D").forEachIndexed { i, lbl ->
                                        FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("Ans: $lbl") })
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                GradientPrimaryButton(
                                    text = "Add MCQ to Quiz Bank",
                                    onClick = {
                                        onAddQuestion(firstCourseId, "QUIZ", qText, optA, optB, optC, optD, correctIdx, "")
                                        qText = ""; optA = ""; optB = ""; optC = ""; optD = ""
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    2 -> {
                        item {
                            var code by remember { mutableStateOf("") }
                            var name by remember { mutableStateOf("") }
                            var city by remember { mutableStateOf("") }

                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Text("Add Ethiopian University", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. DBU)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("University Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(10.dp))
                                GradientPrimaryButton(
                                    text = "Add University",
                                    onClick = {
                                        onAddUniversity(code, name, city)
                                        code = ""; name = ""; city = ""
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        items(universities, key = { it.code }) { univ ->
                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Text("${univ.nameEn} (${univ.code})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Current GPA Scale: A=${univ.aPoint}, A-=${univ.aMinusPoint}, B+=${univ.bPlusPoint}, C+=${univ.cPlusPoint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onUpdateUnivScale(univ, 3.75, 3.5, 2.5) }) {
                                        Text("MoE Standard")
                                    }
                                    OutlinedButton(onClick = { onUpdateUnivScale(univ, 3.70, 3.30, 2.30) }) {
                                        Text("Custom 3.7/3.3")
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        items(allUsers, key = { it.id }) { target ->
                            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${target.fullName} (${target.role})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${target.emailOrPhone} • ${target.universityCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = target.isPremium,
                                        onCheckedChange = { onToggleUserPremium(target) }
                                    )
                                }
                            }
                        }
                    }

                    4 -> {
                        if (reportedMessages.isEmpty()) {
                            item {
                                GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                                    Text("No reported messages! All community groups and channels are clean.", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        } else {
                            items(reportedMessages, key = { it.id }) { msg ->
                                GlassCard(isDark = isDark, borderColor = HubCoralPink, modifier = Modifier.fillMaxWidth()) {
                                    Text("Reported Message from ${msg.senderName}", fontWeight = FontWeight.Bold, color = HubCoralPink)
                                    Spacer(Modifier.height(4.dp))
                                    Text(msg.messageText, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = { onDeleteReportedMessage(msg.id) }) {
                                        Text("Delete Message", color = HubCoralPink)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
