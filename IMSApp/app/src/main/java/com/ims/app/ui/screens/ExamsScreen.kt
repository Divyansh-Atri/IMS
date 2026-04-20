package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.DatePickerInputField
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.ExamsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    viewModel: ExamsViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.refreshData()
    }

    val showCreate = remember { mutableStateOf(false) }
    val showDetail = remember { mutableStateOf(false) }
    val selectedFilter = remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = showDetail.value) {
        showDetail.value = false
    }
    BackHandler(enabled = showCreate.value && !showDetail.value) {
        viewModel.cancelEditing()
        showCreate.value = false
    }
    BackHandler(enabled = !showCreate.value && !showDetail.value) {
        onBack()
    }

    Box(
        modifier = Modifier
            .background(NightBackground)
            .fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (showCreate.value) {
                    HiFiTopBar(
                        title = if (viewModel.editingExamId == null) "Create Exam" else "Edit Exam",
                        showBack = true,
                        onBack = {
                            viewModel.cancelEditing()
                            showCreate.value = false
                        }
                    )
                } else if (showDetail.value) {
                    HiFiTopBar(
                        title = "Exam Details & Results",
                        showBack = true,
                        onBack = { showDetail.value = false }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF1B1C22), Color(0xFF11162F))),
                                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                            )
                            .padding(16.dp)
                    ) {
                        Text("Examinations", color = TextHigh, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .background(Color(0xFF6F7087), RoundedCornerShape(12.dp))
                                .clickable { showCreate.value = true }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text("+ Add", color = TextHigh, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 2.dp))
                        }
                    }
                }
            }

            // ─── EXAM LIST ───
            if (!showCreate.value && !showDetail.value) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search exams...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NightSurfaceAlt,
                            unfocusedContainerColor = NightSurfaceAlt,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = TextHigh,
                            unfocusedTextColor = TextHigh
                        )
                    )
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        listOf("All", "Upcoming", "Ongoing", "Done").forEach { filter ->
                            HiFiPill(filter, selectedFilter.value == filter) {
                                selectedFilter.value = filter
                            }
                        }
                    }
                }

                val sourceExams = viewModel.exams
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

                val filteredExams = sourceExams.filter { exam ->
                    val matchesQuery = exam.title.contains(searchQuery, ignoreCase = true) ||
                        exam.type.contains(searchQuery, ignoreCase = true)
                    val status = examStatus(exam.date, today)
                    val matchesFilter = when (selectedFilter.value) {
                        "All" -> true
                        else -> selectedFilter.value.equals(status, ignoreCase = true)
                    }
                    matchesQuery && matchesFilter
                }

                items(filteredExams, key = { it.id }) { exam ->
                    val badgeLabel = examStatus(exam.date, today)
                    val badgeColor = when (badgeLabel) {
                        "Upcoming" -> Color(0xFFF3C845)
                        "Ongoing" -> Color(0xFF59BDF5)
                        else -> Color(0xFF3FD090)
                    }
                    HiFiCard(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(exam.title, color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Box(modifier = Modifier.background(badgeColor.copy(alpha = 0.2f), RoundedCornerShape(99.dp)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(badgeLabel, color = badgeColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text("${exam.type}  ·  ${exam.date}", color = TextMuted)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionPill("View / Results", Modifier.weight(2f)) {
                                    viewModel.selectExam(exam.id)
                                    showDetail.value = true
                                }
                                ActionPill("Edit", Modifier.weight(1f)) {
                                    viewModel.startEditingExam(exam.id)
                                    showCreate.value = true
                                }
                            }
                        }
                    }
                }
            }

            // ─── EXAM DETAIL & RESULTS PANEL ───
            if (showDetail.value && viewModel.selectedExamId != null) {
                val selectedExam = viewModel.exams.firstOrNull { it.id == viewModel.selectedExamId }

                if (selectedExam != null) {
                    val examStudents = viewModel.studentsForSelectedExam()
                    val examCourseName = viewModel.selectedExamCourseName()

                    // Exam info
                    item {
                        HiFiCard(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(selectedExam.title, color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("${selectedExam.type}  ·  ${selectedExam.date}", color = TextMuted)
                                if (examCourseName.isNotBlank()) {
                                    Text("Course: $examCourseName", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Components: ${selectedExam.components.joinToString { "${it.name} (${it.maxMarks}m, ${it.weightage}%)" }}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    // Grade Ranges section
                    item {
                        HiFiCard(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Grade Ranges", color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                                if (viewModel.gradeRanges.isNotEmpty()) {
                                    viewModel.gradeRanges.forEachIndexed { index, range ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${range.grade}: ${range.minPercent}% – ${range.maxPercent}%", color = TextMuted)
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFF25863).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                                    .clickable { viewModel.removeGradeRange(index) }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text("✕", color = Color(0xFFF25863), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                } else {
                                    Text("No grade ranges defined yet. Add ranges below.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = viewModel.gradeLabel,
                                        onValueChange = { viewModel.gradeLabel = it },
                                        label = { Text("Grade") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = viewModel.gradeMinPercent,
                                        onValueChange = { viewModel.gradeMinPercent = it.filter { c -> c.isDigit() } },
                                        label = { Text("Min%") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = viewModel.gradeMaxPercent,
                                        onValueChange = { viewModel.gradeMaxPercent = it.filter { c -> c.isDigit() } },
                                        label = { Text("Max%") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.addGradeRange() }, modifier = Modifier.weight(1f)) {
                                        Text("Add Range", color = TextHigh)
                                    }
                                    Button(onClick = { viewModel.saveGradeRanges() }, modifier = Modifier.weight(1f)) {
                                        Text("Save Ranges", color = TextHigh)
                                    }
                                }
                            }
                        }
                    }

                    // Student marks entry
                    item {
                        HiFiCard(shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Enter Student Marks", color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("Enter marks for students in ${selectedExam.type}.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    items(examStudents, key = { it.id }) { student ->
                        val marks = viewModel.marksByStudentId[student.id].orEmpty()
                        HiFiCard(shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${student.name} (${student.rollNo})", color = TextHigh, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    selectedExam.components.forEachIndexed { idx, component ->
                                        OutlinedTextField(
                                            value = marks.getOrElse(idx) { "" },
                                            onValueChange = { viewModel.updateStudentComponentMark(student.id, idx, it) },
                                            label = { Text("${component.name} (/${component.maxMarks})", style = MaterialTheme.typography.bodySmall) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Publish button
                    item {
                        Button(
                            onClick = { viewModel.publishResults() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Publish Results", color = TextHigh)
                        }
                    }

                    // Published results display
                    if (viewModel.publishedResults.isNotEmpty()) {
                        item {
                            HiFiCard(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Published Results (${viewModel.publishedResults.size} students)", color = TextHigh, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        items(viewModel.publishedResults, key = { "${it.examId}-${it.student.id}" }) { result ->
                            val pass = result.grade != "F"
                            HiFiCard(shape = RoundedCornerShape(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(result.student.name, color = TextHigh, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium)
                                    Text(result.student.rollNo, color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                    Text("${result.percentage}%", color = if (pass) Color(0xFF3FD090) else Color(0xFFF5575C), modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                    Text(result.grade, color = TextHigh, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    Box(modifier = Modifier.weight(1f).background(if (pass) Color(0xFF183D31) else Color(0xFF43212A), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                        Text(if (pass) "Pass" else "Fail", color = if (pass) Color(0xFF3FD090) else Color(0xFFF57A86), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ─── CREATE/EDIT EXAM FORM ───
            if (showCreate.value) {
                item {
                    CreateField(
                        label = "Exam Title",
                        value = viewModel.title,
                        onValueChange = { viewModel.title = it },
                        readOnly = viewModel.editingExamId != null
                    )
                }
                item {
                    // Batch selector (stored in exam.type field)
                    var showBatchDrop by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Batch", color = TextMuted, fontWeight = FontWeight.SemiBold)
                        Box {
                            OutlinedTextField(
                                value = viewModel.type.ifBlank { "Select Batch" },
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                            DropdownMenu(expanded = showBatchDrop, onDismissRequest = { showBatchDrop = false }) {
                                viewModel.batches.forEach { batch ->
                                    DropdownMenuItem(
                                        text = { Text(batch.name) },
                                        onClick = {
                                            viewModel.type = batch.name
                                            showBatchDrop = false
                                        }
                                    )
                                }
                            }
                            Box(modifier = Modifier.matchParentSize().clickable { showBatchDrop = true })
                        }
                    }
                }
                item {
                    // Subject/component selector from repository
                    var showSubjectDrop by remember { mutableStateOf(false) }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Subject / Component", color = TextMuted, fontWeight = FontWeight.SemiBold)
                        Box {
                            OutlinedTextField(
                                value = viewModel.componentName.ifBlank { "Select Subject" },
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                            DropdownMenu(expanded = showSubjectDrop, onDismissRequest = { showSubjectDrop = false }) {
                                viewModel.subjects.forEach { subject ->
                                    DropdownMenuItem(
                                        text = { Text(subject.name) },
                                        onClick = {
                                            viewModel.componentName = subject.name
                                            showSubjectDrop = false
                                        }
                                    )
                                }
                            }
                            Box(modifier = Modifier.matchParentSize().clickable { showSubjectDrop = true })
                        }
                    }
                }
                item {
                    DatePickerInputField(
                        value = viewModel.date,
                        label = "Exam Date",
                        onDateSelected = { viewModel.date = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        focusedContainerColor = NightSurfaceAlt,
                        unfocusedContainerColor = NightSurfaceAlt,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextHigh,
                        unfocusedTextColor = TextHigh
                    )
                }
                item {
                    CreateField(
                        label = "Total Marks",
                        value = viewModel.componentMaxMarks,
                        onValueChange = { viewModel.componentMaxMarks = it }
                    )
                }
                item {
                    CreateField(
                        label = "Weightage (%)",
                        value = viewModel.componentWeightage,
                        onValueChange = { viewModel.componentWeightage = it }
                    )
                }
                item {
                    CreateField(
                        label = "Duration",
                        value = "3 hours",
                        onValueChange = {}
                    )
                }
                item {
                    Button(onClick = {
                        if (viewModel.componentName.isNotBlank() && viewModel.componentMaxMarks.isNotBlank() && viewModel.componentWeightage.isNotBlank()) {
                            viewModel.addComponent()
                        }
                        val saved = viewModel.saveExamDraft()
                        if (saved) {
                            showCreate.value = false
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (viewModel.editingExamId == null) "Create Exam" else "Save Changes", color = TextHigh)
                    }
                }
            }

            if (viewModel.publishMessage.isNotBlank()) {
                item {
                    HiFiCard(containerColor = Color(0xFF38D18C).copy(alpha = 0.15f)) {
                        Text(viewModel.publishMessage, modifier = Modifier.padding(12.dp), color = TextHigh)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        HiFiBottomTabBar(
            selected = "exams",
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = onOpenHome,
            onAttend = onOpenAttendance,
            onExams = {},
            onProfile = onOpenProfile
        )
    }
}

private fun examStatus(examDate: String, today: String): String {
    return when {
        examDate > today -> "Upcoming"
        examDate < today -> "Done"
        else -> "Ongoing"
    }
}

@Composable
private fun ActionPill(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(Color(0xFF1A1F3B), RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
        Text(text, modifier = Modifier.align(Alignment.Center), color = TextMuted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    readOnly: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = TextMuted, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = NightSurfaceAlt,
                unfocusedContainerColor = NightSurfaceAlt,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = TextHigh,
                unfocusedTextColor = TextHigh
            )
        )
    }
}
