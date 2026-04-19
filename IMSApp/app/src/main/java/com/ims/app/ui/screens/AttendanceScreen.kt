package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.AttendanceStatus
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    onBack: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenExams: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    viewModel: AttendanceViewModel = viewModel()
) {
    val selectedBatch = remember { mutableStateOf("CS Batch A") }
    val selectedSubject = remember { mutableStateOf("Subject") }
    val selectedDate = remember { mutableStateOf("Apr 19") }

    Box(modifier = Modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                HiFiTopBar(title = "Mark Attendance", showBack = true, onBack = onBack)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    HiFiPill(text = "${selectedBatch.value}  ▾", selected = false, modifier = Modifier.weight(1f))
                    HiFiPill(text = "${selectedSubject.value}  ▾", selected = false, modifier = Modifier.weight(1f))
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
                        HiFiPill(text = "Present", selected = false, onClick = { viewModel.markAll(AttendanceStatus.PRESENT) })
                        HiFiPill(text = "Absent", selected = false, onClick = { viewModel.markAll(AttendanceStatus.ABSENT) })
                        HiFiPill(text = "Leave", selected = false, onClick = { viewModel.markAll(AttendanceStatus.LEAVE) })
                    }
                }
            }

            items(viewModel.entries, key = { it.student.id }) { entry ->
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

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = viewModel::saveAttendance, modifier = Modifier.weight(1f)) {
                        Text("Save Attendance", color = TextHigh)
                    }
                    Button(onClick = onOpenReport, modifier = Modifier.weight(1f)) {
                        Text("View Report", color = TextHigh)
                    }
                }
            }

            if (viewModel.saveMessage.isNotBlank()) {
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
