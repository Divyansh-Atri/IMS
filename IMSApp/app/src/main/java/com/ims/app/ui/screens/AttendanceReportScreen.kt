package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceReportScreen(
    onBack: () -> Unit,
    viewModel: AttendanceViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.refreshFromRepository()
    }

    val total = viewModel.entries.size
    val present = viewModel.presentCount
    val absent = viewModel.absentCount
    val leave = viewModel.leaveCount

    val absentOrLeave = viewModel.entries.filter {
        it.status == AttendanceStatus.ABSENT || it.status == AttendanceStatus.LEAVE
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Attendance Daily Report") })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Batch CSE-4A Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Total: $total")
                        Text("Present: $present")
                        Text("Absent: $absent")
                        Text("Leave: $leave")
                    }
                }
            }

            item {
                Text(
                    text = "Students Requiring Follow-up",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (absentOrLeave.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f))
                    ) {
                        Text(
                            text = "No absences today. Great attendance!",
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            items(absentOrLeave, key = { it.student.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.student.name, fontWeight = FontWeight.SemiBold)
                            Text(entry.student.rollNo, style = MaterialTheme.typography.bodySmall)
                            if (entry.remarks.isNotBlank()) {
                                Text(
                                    text = "Remark: ${entry.remarks}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Text(
                            text = entry.status.name,
                            fontWeight = FontWeight.SemiBold,
                            color = if (entry.status == AttendanceStatus.ABSENT) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                    }
                }
            }

            item {
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to Attendance")
                }
            }
        }
    }
}
