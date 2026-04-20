package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.data.model.UserRole
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    currentUser: SessionUser? = null,
    onBack: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenExams: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    viewModel: AttendanceViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.refreshData()
    }

    val batchOptions = remember(viewModel.batches) { listOf("All Batches") + viewModel.batches.map { it.name } }
    val subjectOptions = remember(viewModel.subjects) { viewModel.subjects.map { it.name } }

    val selectedBatch = remember { mutableStateOf("All Batches") }
    val selectedSubject = remember(subjectOptions) { mutableStateOf(subjectOptions.firstOrNull() ?: "Data Structures") }
    val selectedDate = remember { mutableStateOf("Apr 19") }
    var showBatchMenu by remember { mutableStateOf(false) }
    var showSubjectMenu by remember { mutableStateOf(false) }
    val isReadOnlyView = currentUser?.role == UserRole.STUDENT || currentUser?.role == UserRole.PARENT
    val viewTitle = when (currentUser?.role) {
        UserRole.PARENT -> "Child Attendance"
        UserRole.STUDENT -> "My Attendance"
        else -> "Mark Attendance"
    }

    val filteredEntries = remember(viewModel.entries, selectedBatch.value, viewModel.batches) {
        if (selectedBatch.value == "All Batches") {
            viewModel.entries
        } else {
            val batch = viewModel.batches.firstOrNull { it.name == selectedBatch.value }
            if (batch != null) {
                viewModel.entries.filter { entry -> entry.student.id in batch.studentIds }
            } else {
                viewModel.entries.filter { it.student.batch == selectedBatch.value }
            }
        }
    }

    val viewerEntry = remember(viewModel.entries, currentUser?.rollNo) {
        val rollNo = currentUser?.rollNo
        if (rollNo.isNullOrBlank()) null else viewModel.entries.firstOrNull { it.student.rollNo == rollNo }
    }
    val totalStudents = viewModel.entries.size
    val presentStudents = viewModel.entries.count { it.status == AttendanceStatus.PRESENT }
    val absentStudents = viewModel.entries.count { it.status == AttendanceStatus.ABSENT }
    val leaveStudents = viewModel.entries.count { it.status == AttendanceStatus.LEAVE }
    val classAttendanceRate = if (totalStudents == 0) 0 else (presentStudents * 100 / totalStudents)
    val subjectWiseAttendance = viewModel.getSubjectAttendanceForRoll(currentUser?.rollNo, subjectOptions)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                HiFiTopBar(title = viewTitle, showBack = true, onBack = onBack)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AttendanceStatCard("$totalStudents", "Total", Color(0xFF7A7D96), Modifier.weight(1f))
                    AttendanceStatCard("$presentStudents", "Present", Color(0xFF3FD090), Modifier.weight(1f))
                    AttendanceStatCard("$absentStudents", "Absent", Color(0xFFF25863), Modifier.weight(1f))
                    AttendanceStatCard("$leaveStudents", "Leave", Color(0xFFF3C845), Modifier.weight(1f))
                }
            }

            item {
                HiFiCard(shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Class Attendance Rate", color = TextMuted)
                        Text("$classAttendanceRate%", color = Color(0xFF56D7C7), fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (!isReadOnlyView) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) {
                            HiFiPill(text = "${selectedBatch.value}  ▾", selected = false) { showBatchMenu = true }
                            DropdownMenu(expanded = showBatchMenu, onDismissRequest = { showBatchMenu = false }) {
                                batchOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedBatch.value = option
                                            showBatchMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            HiFiPill(text = "${selectedSubject.value}  ▾", selected = false) { showSubjectMenu = true }
                            DropdownMenu(expanded = showSubjectMenu, onDismissRequest = { showSubjectMenu = false }) {
                                subjectOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            selectedSubject.value = option
                                            showSubjectMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        HiFiPill(text = "📅 ${selectedDate.value}", selected = false, modifier = Modifier.weight(1f))
                    }
                }

                item {
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mark All:", color = TextMuted, modifier = Modifier.weight(1f))
                            HiFiPill(text = "Present", selected = false, onClick = { viewModel.markAll(AttendanceStatus.PRESENT, filteredEntries.map { it.student.id }.toSet()) })
                            HiFiPill(text = "Absent", selected = false, onClick = { viewModel.markAll(AttendanceStatus.ABSENT, filteredEntries.map { it.student.id }.toSet()) })
                            HiFiPill(text = "Leave", selected = false, onClick = { viewModel.markAll(AttendanceStatus.LEAVE, filteredEntries.map { it.student.id }.toSet()) })
                        }
                    }
                }
            }

            if (isReadOnlyView) {
                item {
                    val status = viewerEntry?.status
                    val statusColor = when (status) {
                        AttendanceStatus.PRESENT -> Color(0xFF3FD090)
                        AttendanceStatus.ABSENT -> Color(0xFFF25863)
                        AttendanceStatus.LEAVE -> Color(0xFFF3C845)
                        null -> TextMuted
                    }

                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = viewerEntry?.student?.name ?: (currentUser?.name ?: "Student"),
                                color = TextHigh,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = viewerEntry?.student?.rollNo ?: (currentUser?.rollNo ?: ""),
                                color = TextMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Status: ${status?.name ?: "NOT MARKED"}",
                                color = statusColor,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!viewerEntry?.remarks.isNullOrBlank()) {
                                Text(
                                    text = "Remarks: ${viewerEntry?.remarks}",
                                    color = TextMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                item {
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Subject-wise Attendance", color = TextHigh, fontWeight = FontWeight.SemiBold)
                            subjectWiseAttendance.forEach { summary ->
                                SubjectAttendanceRow(
                                    subject = summary.subject,
                                    percentage = summary.attendancePercentage,
                                    status = summary.status,
                                    detail = "P:${summary.presentCount} A:${summary.absentCount} L:${summary.leaveCount}"
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredEntries, key = { it.student.id }) { entry ->
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF26396D), RoundedCornerShape(99.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(entry.student.name.firstOrNull()?.uppercase() ?: "S", color = Color(0xFF7A8AB5), fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text(entry.student.name, color = TextHigh, fontWeight = FontWeight.SemiBold)
                                    Text(entry.student.rollNo, color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AttendanceChip("P", entry.status == AttendanceStatus.PRESENT, Color(0xFF3FD090)) { viewModel.updateStatus(entry.student.id, AttendanceStatus.PRESENT) }
                                AttendanceChip("A", entry.status == AttendanceStatus.ABSENT, Color(0xFFF25863)) { viewModel.updateStatus(entry.student.id, AttendanceStatus.ABSENT) }
                                AttendanceChip("L", entry.status == AttendanceStatus.LEAVE, Color(0xFFF3C845)) { viewModel.updateStatus(entry.student.id, AttendanceStatus.LEAVE) }
                            }
                        }
                    }
                }
            }

            if (!isReadOnlyView) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.saveAttendance(selectedSubject.value) }, modifier = Modifier.weight(1f)) {
                            Text("Save Attendance", color = TextHigh)
                        }
                        Button(onClick = onOpenReport, modifier = Modifier.weight(1f)) {
                            Text("View Report", color = TextHigh)
                        }
                    }
                }
            }

            if (!isReadOnlyView && viewModel.saveMessage.isNotBlank()) {
                item {
                    HiFiCard(containerColor = Color(0xFF38D18C).copy(alpha = 0.15f)) {
                        Text(
                            viewModel.saveMessage,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextHigh
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        HiFiBottomTabBar(
            selected = "attend",
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = onOpenHome,
            onAttend = {},
            onExams = onOpenExams,
            onProfile = onOpenProfile
        )
    }
}

@Composable
private fun AttendanceStatCard(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    HiFiCard(modifier = modifier, shape = RoundedCornerShape(12.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, color = valueColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SubjectAttendanceRow(
    subject: String,
    percentage: Int,
    status: AttendanceStatus,
    detail: String
) {
    val statusColor = when (status) {
        AttendanceStatus.PRESENT -> Color(0xFF3FD090)
        AttendanceStatus.ABSENT -> Color(0xFFF25863)
        AttendanceStatus.LEAVE -> Color(0xFFF3C845)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(subject, color = TextMuted)
            Text(detail, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
        Text("$percentage%", color = TextHigh, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier
                .padding(start = 8.dp)
                .background(statusColor.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(status.name, color = statusColor, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AttendanceChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(if (selected) selectedColor else Color(0xFF1A1F3B), RoundedCornerShape(8.dp))
            .padding(horizontal = 11.dp, vertical = 7.dp)
            .clickable { onClick() }
    ) {
        Text(label, color = if (selected) Color(0xFF081116) else TextMuted, fontWeight = FontWeight.SemiBold)
    }
}
