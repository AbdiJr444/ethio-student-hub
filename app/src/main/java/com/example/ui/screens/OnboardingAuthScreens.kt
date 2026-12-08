package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UniversityEntity
import com.example.domain.AppLanguage
import com.example.domain.HubStrings
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun LanguageSelectScreen(
    isDark: Boolean,
    currentLanguage: AppLanguage,
    strings: HubStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(20.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("language_back_button").size(48.dp)
                ) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(strings.selectLanguage, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        strings.choosePreferredLanguage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            AppLanguage.entries.forEach { lang ->
                val selected = lang == currentLanguage
                GlassCard(
                    isDark = isDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("language_option_${lang.code.lowercase()}"),
                    borderColor = if (selected) MaterialTheme.colorScheme.primary else null,
                    onClick = { onSelectLanguage(lang) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(lang.flagEmoji, fontSize = 28.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(lang.nativeName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                lang.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Not selected",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            GradientPrimaryButton(
                text = strings.getStarted,
                onClick = onContinue,
                icon = Icons.Rounded.ArrowForward,
                modifier = Modifier.fillMaxWidth(),
                testTag = "language_continue_button"
            )
        }
    }
}

@Composable
fun UniversitySelectScreen(
    isDark: Boolean,
    currentLanguage: AppLanguage,
    universities: List<UniversityEntity>,
    selectedCode: String,
    onSelectUniversity: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var search by remember { mutableStateOf("") }
    val filtered = remember(universities, search) {
        if (search.isBlank()) universities
        else universities.filter {
            it.nameEn.contains(search, ignoreCase = true) ||
                it.code.contains(search, ignoreCase = true) ||
                it.city.contains(search, ignoreCase = true)
        }
    }

    GlassBackground(isDark = isDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp)
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("univ_back_button")) {
                    Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Back")
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Ethiopian Universities", style = MaterialTheme.typography.headlineMedium)
                    Text("Select your university & GPA grading scale", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search AAU, Jimma, Bahir Dar, ASTU...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("univ_search_input")
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.code }) { univ ->
                    val isSelected = univ.code == selectedCode
                    val displayName = when (currentLanguage) {
                        AppLanguage.AMHARIC -> univ.nameAm.ifBlank { univ.nameEn }
                        AppLanguage.OROMO -> univ.nameOm.ifBlank { univ.nameEn }
                        AppLanguage.ENGLISH -> univ.nameEn
                    }
                    GlassCard(
                        isDark = isDark,
                        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else null,
                        onClick = {
                            onSelectUniversity(univ.code)
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("univ_card_${univ.code.lowercase()}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(univ.code, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${univ.city} • ${univ.studentCountLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
