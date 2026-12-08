package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.GpaCourseEntryEntity
import com.example.data.local.UniversityEntity
import com.example.domain.HubStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun GpaCalculatorScreen(
    isDark: Boolean,
    strings: HubStrings,
    entries: List<GpaCourseEntryEntity>,
    activeUniversity: UniversityEntity?,
    gradePointLookup: (String, UniversityEntity?) -> Double,
    onSaveEntry: (id: Int, semester: String, courseName: String, credits: Int, letterGrade: String) -> Unit,
    onDeleteEntry: (Int) -> Unit,
    onSelectUniversityClick: () -> Unit
) {
    val semesters = remember(entries) {
        val existing = entries.map { it.semesterName }.distinct()
        if (existing.isEmpty()) listOf("Year 1 • Semester I") else existing
    }
    var selectedSemester by remember(semesters) { mutableStateOf(semesters.first()) }
    var customSemesters by remember { mutableStateOf(emptyList<String>()) }
    val allSemesters = remember(semesters, customSemesters) { (semesters + customSemesters).distinct() }

    var editingEntry by remember { mutableStateOf<GpaCourseEntryEntity?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }

    val semesterEntries = remember(entries, selectedSemester) {
        entries.filter { it.semesterName == selectedSemester }
    }

    val semesterCredits = semesterEntries.sumOf { it.creditHours }
    val semesterPoints = semesterEntries.sumOf { it.creditHours * gradePointLookup(it.letterGrade, activeUniversity) }
    val semesterGpa = if (semesterCredits > 0) semesterPoints / semesterCredits else 0.0

    val totalCredits = entries.sumOf { it.creditHours }
    val totalPoints = entries.sumOf { it.creditHours * gradePointLookup(it.letterGrade, activeUniversity) }
    val cgpa = if (totalCredits > 0) totalPoints / totalCredits else 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // CGPA & Semester GPA Summary Card
        item {
            GlassCard(
                isDark = isDark,
                borderColor = HubEmerald.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPillBadge(text = strings.freeGpaCalculator, color = HubEmerald, icon = Icons.Rounded.Calculate)
                    TextButton(onClick = onSelectUniversityClick) {
                        Text("${activeUniversity?.code ?: "AAU"} Scale", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Semester GPA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            String.format(Locale.US, "%.2f", semesterGpa),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("$semesterCredits Cr.Hr", style = MaterialTheme.typography.labelSmall)
                    }
                    VerticalDivider(modifier = Modifier.height(60.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Cumulative (CGPA)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            String.format(Locale.US, "%.2f", cgpa),
                            style = MaterialTheme.typography.displayMedium,
                            color = HubEmerald
                        )
                        Text("$totalCredits Total Cr.Hr", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Semester Selector Tabs + Add Semester
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allSemesters) { sem ->
                    FilterChip(
                        selected = selectedSemester == sem,
                        onClick = { selectedSemester = sem },
                        label = { Text(sem) }
                    )
                }
                item {
                    AssistChip(
                        onClick = {
                            val nextNum = allSemesters.size + 1
                            val newSem = "Year ${(nextNum + 1) / 2} • Semester ${if (nextNum % 2 == 1) "I" else "II"}"
                            customSemesters = customSemesters + newSem
                            selectedSemester = newSem
                        },
                        label = { Text("+ Semester") }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Courses in $selectedSemester", style = MaterialTheme.typography.titleMedium)
                FilledTonalButton(
                    onClick = {
                        editingEntry = null
                        showAddEditDialog = true
                    },
                    modifier = Modifier.testTag("add_gpa_course_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Course")
                }
            }
        }

        if (semesterEntries.isEmpty()) {
            item {
                GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No courses added to $selectedSemester yet. Tap '+ Add Course' to calculate your GPA.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(semesterEntries, key = { it.id }) { entry ->
                val pts = gradePointLookup(entry.letterGrade, activeUniversity)
                GlassCard(
                    isDark = isDark,
                    onClick = {
                        editingEntry = entry
                        showAddEditDialog = true
                    },
                    modifier = Modifier.fillMaxWidth().testTag("gpa_entry_${entry.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                entry.letterGrade,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.courseName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${entry.creditHours} Cr.Hr • ${String.format(Locale.US, "%.2f", pts)} pts (${String.format(Locale.US, "%.2f", pts * entry.creditHours)} quality pts)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteEntry(entry.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete course", tint = HubCoralPink)
                        }
                    }
                }
            }
        }

        // Calculation History Breakdown Across All Semesters
        item {
            Spacer(Modifier.height(6.dp))
            Text("Semester Calculation History", style = MaterialTheme.typography.titleMedium)
        }
        items(allSemesters) { sem ->
            val list = entries.filter { it.semesterName == sem }
            val cr = list.sumOf { it.creditHours }
            val qp = list.sumOf { it.creditHours * gradePointLookup(it.letterGrade, activeUniversity) }
            val gpa = if (cr > 0) qp / cr else 0.0
            GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(sem, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${list.size} courses • $cr Credit Hours", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPillBadge(
                        text = "GPA ${String.format(Locale.US, "%.2f", gpa)}",
                        color = if (gpa >= 3.5) HubEmerald else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showAddEditDialog) {
        var courseName by remember(editingEntry) { mutableStateOf(editingEntry?.courseName ?: "") }
        var creditsText by remember(editingEntry) { mutableStateOf((editingEntry?.creditHours ?: 3).toString()) }
        var selectedGrade by remember(editingEntry) { mutableStateOf(editingEntry?.letterGrade ?: "A") }
        val grades = listOf("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D", "F")

        AlertDialog(
            onDismissRequest = { showAddEditDialog = false },
            title = { Text(if (editingEntry == null) "Add Course Grade" else "Edit Course Grade") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = courseName,
                        onValueChange = { courseName = it },
                        label = { Text("Course Name (e.g. Math 1011)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("gpa_course_name_input")
                    )
                    OutlinedTextField(
                        value = creditsText,
                        onValueChange = { creditsText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Credit Hours (1–10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("gpa_credits_input")
                    )
                    Text("Letter Grade", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(grades) { g ->
                            FilterChip(
                                selected = selectedGrade == g,
                                onClick = { selectedGrade = g },
                                label = { Text(g) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cr = creditsText.toIntOrNull() ?: 3
                        if (courseName.isNotBlank()) {
                            onSaveEntry(editingEntry?.id ?: 0, selectedSemester, courseName, cr, selectedGrade)
                            showAddEditDialog = false
                        }
                    },
                    modifier = Modifier.testTag("gpa_save_btn")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
