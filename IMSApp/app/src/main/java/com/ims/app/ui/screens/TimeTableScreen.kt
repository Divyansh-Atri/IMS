package com.ims.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.UserRole
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.TimeTableViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeTableScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: TimeTableViewModel = viewModel()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D83FB).copy(alpha = 0.24f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HiFiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Time Table", color = TextHigh, style = MaterialTheme.typography.headlineLarge)
                        Text("Manage class schedules and timetables", color = TextMuted)
                        TextButton(onClick = onBack) {
                            Text("Back to Dashboard", color = TextHigh)
                        }
                    }
                }
            }

            if (currentUser.role == UserRole.ADMIN) {
                item {
                    var subject by remember { mutableStateOf("") }
                    var teacher by remember { mutableStateOf("") }
                    var className by remember { mutableStateOf("") }
                    var dayOfWeek by remember { mutableStateOf("Monday") }
                    var startTime by remember { mutableStateOf("09:00") }
                    var endTime by remember { mutableStateOf("10:00") }
                    var showDayMenu by remember { mutableStateOf(false) }

                    HiFiCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add Class Schedule", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                            
                            OutlinedTextField(
                                value = subject,
                                onValueChange = { subject = it },
                                label = { Text("Subject") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                            
                            OutlinedTextField(
                                value = teacher,
                                onValueChange = { teacher = it },
                                label = { Text("Teacher") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                            
                            OutlinedTextField(
                                value = className,
                                onValueChange = { className = it },
                                label = { Text("Class") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                            
                            Box {
                                Button(
                                    onClick = { showDayMenu = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = NightSurfaceAlt,
                                        contentColor = TextHigh
                                    )
                                ) {
                                    Text("Day: $dayOfWeek")
                                }
                                
                                DropdownMenu(
                                    expanded = showDayMenu,
                                    onDismissRequest = { showDayMenu = false }
                                ) {
                                    listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday").forEach { day ->
                                        DropdownMenuItem(
                                            text = { Text(day) },
                                            onClick = {
                                                dayOfWeek = day
                                                showDayMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = startTime,
                                    onValueChange = { startTime = it },
                                    label = { Text("Start Time") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = NightSurfaceAlt,
                                        unfocusedContainerColor = NightSurfaceAlt,
                                        focusedTextColor = TextHigh,
                                        unfocusedTextColor = TextHigh
                                    )
                                )
                                
                                OutlinedTextField(
                                    value = endTime,
                                    onValueChange = { endTime = it },
                                    label = { Text("End Time") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = NightSurfaceAlt,
                                        unfocusedContainerColor = NightSurfaceAlt,
                                        focusedTextColor = TextHigh,
                                        unfocusedTextColor = TextHigh
                                    )
                                )
                            }
                            
                            Button(
                                onClick = {
                                    if (subject.isNotBlank() && teacher.isNotBlank() && className.isNotBlank()) {
                                        viewModel.addTimeTableEntry(subject, teacher, className, dayOfWeek, startTime, endTime)
                                        subject = ""
                                        teacher = ""
                                        className = ""
                                        dayOfWeek = "Monday"
                                        startTime = "09:00"
                                        endTime = "10:00"
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add Schedule")
                            }
                        }
                    }
                }
            }

            val timeTableEntries = when (currentUser.role) {
                UserRole.ADMIN -> viewModel.allTimeTableEntries
                UserRole.TEACHER -> viewModel.getTeacherTimeTable(currentUser.name)
                UserRole.STUDENT, UserRole.PARENT -> viewModel.getStudentTimeTable()
            }

            items(timeTableEntries.groupBy { it.dayOfWeek }.toList()) { (day, entries) ->
                HiFiCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(day, color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        entries.forEach { entry ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = NightSurfaceAlt)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(entry.subject, color = TextHigh, fontWeight = FontWeight.Medium)
                                        Text("${entry.startTime} - ${entry.endTime}", color = TextMuted)
                                    }
                                    Text("Teacher: ${entry.teacher}", color = TextMuted)
                                    Text("Class: ${entry.className}", color = TextMuted)
                                    if (currentUser.role == UserRole.ADMIN) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { viewModel.deleteTimeTableEntry(entry.id) },
                                                modifier = Modifier.weight(1f),
                                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFE74C3C)
                                                )
                                            ) {
                                                Text("Delete")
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

        HiFiBottomTabBar(
            selected = "timetable",
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = onOpenHome,
            onAttend = onOpenAttendance,
            onExams = onOpenExams,
            onProfile = onOpenProfile
        )
    }
}
