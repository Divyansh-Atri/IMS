package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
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
import com.ims.app.data.model.Exam
import com.ims.app.data.model.ExamComponent
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.ExamsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    viewModel: ExamsViewModel = viewModel()
) {
    val showCreate = remember { mutableStateOf(false) }
    val selectedFilter = remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = showCreate.value) {
        showCreate.value = false
    }
    BackHandler(enabled = !showCreate.value) {
        onBack()
    }

    Box(
        modifier = Modifier
            .background(NightBackground)
            .fillMaxWidth()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (showCreate.value) {
                    HiFiTopBar(title = "Create Exam", showBack = true, onBack = { showCreate.value = false })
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

            if (!showCreate.value) {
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

                val fallbackExams = listOf(
                    Exam("EX101", "Mid-Semester Exam", "CS Batch A", "2026-04-25", listOf(ExamComponent("Theory", 100, 100))),
                    Exam("EX102", "Unit Test - Maths", "All Batches", "2026-05-02", listOf(ExamComponent("Maths", 50, 100))),
                    Exam("EX103", "Final - Physics", "CS + EC", "2026-05-10", listOf(ExamComponent("Physics", 100, 100))),
                    Exam("EX104", "Lab Practical", "CS Batch B", "2026-03-18", listOf(ExamComponent("Lab", 30, 100)))
                )

                val sourceExams = if (viewModel.exams.isEmpty()) fallbackExams else viewModel.exams
                val filteredExams = sourceExams.filter { exam ->
                    exam.title.contains(searchQuery, ignoreCase = true) ||
                        exam.type.contains(searchQuery, ignoreCase = true)
                }

                items(filteredExams, key = { it.id }) { exam ->
                    val badgeLabel = if (exam.date >= "2026-04-01") "Upcoming" else "Completed"
                    val badgeColor = if (badgeLabel == "Upcoming") Color(0xFFF3C845) else Color(0xFF3FD090)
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
                                ActionPill("View", Modifier.weight(1f)) { viewModel.selectExam(exam.id) }
                                ActionPill("Results", Modifier.weight(1f)) {
                                    viewModel.selectExam(exam.id)
                                    viewModel.publishResults()
                                }
                                ActionPill("Edit", Modifier.weight(1f)) { showCreate.value = true }
                            }
                        }
                    }
                }
            } else {
                item {
                    CreateField("Exam Title", viewModel.title) { viewModel.title = it }
                }
                item {
                    CreateField("Exam Type", viewModel.type) { viewModel.type = it }
                }
                item {
                    CreateField("Batches", "CS-A, CS-B") {}
                }
                item {
                    CreateField("Subjects", viewModel.componentName) { viewModel.componentName = it }
                }
                item {
                    CreateField("Exam Date", viewModel.date) { viewModel.date = it }
                }
                item {
                    CreateField("Total Marks", viewModel.componentMaxMarks) { viewModel.componentMaxMarks = it }
                }
                item {
                    CreateField("Pass Marks", viewModel.componentWeightage) { viewModel.componentWeightage = it }
                }
                item {
                    CreateField("Duration", "3 hours") {}
                }
                item {
                    Button(onClick = {
                        if (viewModel.componentName.isNotBlank() && viewModel.componentMaxMarks.isNotBlank() && viewModel.componentWeightage.isNotBlank()) {
                            viewModel.addComponent()
                        }
                        viewModel.createExam()
                        showCreate.value = false
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Create Exam", color = TextHigh)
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
private fun CreateField(label: String, value: String, onValueChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = TextMuted, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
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
