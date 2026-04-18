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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    onBack: () -> Unit,
    onOpenReport: () -> Unit,
    viewModel: AttendanceViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredEntries = viewModel.entries.filter {
        val query = searchQuery.trim()
        query.isBlank() ||
            it.student.name.contains(query, ignoreCase = true) ||
            it.student.rollNo.contains(query, ignoreCase = true)
    }

    val presentCount = viewModel.presentCount
    val absentCount = viewModel.absentCount
    val leaveCount = viewModel.leaveCount

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Batch: CSE-4A | Date: 2026-04-17", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Total: ${viewModel.entries.size} | Present: $presentCount | Absent: $absentCount | Leave: $leaveCount",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search by name or roll no") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filteredEntries, key = { it.student.id }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "${entry.student.name} (${entry.student.rollNo})",
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AttendanceStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = entry.status == status,
                                    onClick = { viewModel.updateStatus(entry.student.id, status) },
                                    label = { Text(status.name) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = entry.remarks,
                            onValueChange = { viewModel.updateRemarks(entry.student.id, it) },
                            label = { Text("Remarks") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item {
                    Text(
                        "No students found for \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = viewModel::saveAttendance, modifier = Modifier.weight(1f)) {
                        Text("Save Attendance")
                    }
                    Button(onClick = onOpenReport, modifier = Modifier.weight(1f)) {
                        Text("Daily Report")
                    }
                }
            }

            if (viewModel.saveMessage.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
                    ) {
                        Text(viewModel.saveMessage, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to Dashboard")
                }
            }
        }
    }
}
