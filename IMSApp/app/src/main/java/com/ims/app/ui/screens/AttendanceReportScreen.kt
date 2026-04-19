package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceReportScreen(
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenExams: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    viewModel: AttendanceViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.refreshFromRepository()
    }

    val selectedTab = remember { mutableStateOf("Monthly") }
    val reportRows = viewModel.entries.sortedBy { it.student.rollNo }
    val total = reportRows.size
    val present = reportRows.count { it.status == AttendanceStatus.PRESENT }
    val absent = reportRows.count { it.status == AttendanceStatus.ABSENT }
    val leave = reportRows.count { it.status == AttendanceStatus.LEAVE }

    val statusSummary = listOf(
        StatusSummary("Present", present, Color(0xFF3FD090)),
        StatusSummary("Absent", absent, Color(0xFFF5575C)),
        StatusSummary("Leave", leave, Color(0xFFF3C845))
    ).map {
        val pct = if (total == 0) 0 else ((it.count * 100f) / total).toInt()
        it.copy(pct = pct)
    }

    Box {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HiFiTopBar(title = "Attendance Report", showBack = true, onBack = onBack)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HiFiPill("Daily", selectedTab.value == "Daily", modifier = Modifier.weight(1f)) { selectedTab.value = "Daily" }
                    HiFiPill("Monthly", selectedTab.value == "Monthly", modifier = Modifier.weight(1f)) { selectedTab.value = "Monthly" }
                    HiFiPill("Subject", selectedTab.value == "Subject", modifier = Modifier.weight(1f)) { selectedTab.value = "Subject" }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MiniMetric("$total", "Total", Color(0xFF7A7D96), Modifier.weight(1f))
                    MiniMetric("$present", "Present", Color(0xFF3FD090), Modifier.weight(1f))
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MiniMetric("$absent", "Absent", Color(0xFFF5575C), Modifier.weight(1f))
                    val rightMetricValue = if (selectedTab.value == "Subject") "$leave" else "${if (total == 0) 0 else ((present * 100f) / total).toInt()}%"
                    val rightMetricLabel = if (selectedTab.value == "Subject") "Leave" else "Avg %"
                    MiniMetric(rightMetricValue, rightMetricLabel, Color(0xFFF3C845), Modifier.weight(1f))
                }
            }

            item {
                HiFiCard {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            when (selectedTab.value) {
                                "Daily" -> "Daily Attendance Distribution"
                                "Monthly" -> "Monthly Attendance Distribution"
                                else -> "Status Analytics"
                            },
                            color = TextMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            statusSummary.forEach { status ->
                                SubjectBar(status.label, "${status.pct}%", status.color, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }


            item {
                HiFiCard(shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            if (selectedTab.value == "Subject") "Status" else "Name",
                            color = TextMuted,
                            modifier = Modifier.weight(2f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            if (selectedTab.value == "Subject") "Count" else "P",
                            color = TextMuted,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            if (selectedTab.value == "Subject") "Share" else "A",
                            color = TextMuted,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(if (selectedTab.value == "Subject") "%" else "L", color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (selectedTab.value == "Subject") {
                items(statusSummary, key = { it.label }) { status ->
                    HiFiCard(shape = RoundedCornerShape(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(status.label, color = TextHigh, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium)
                            Text("${status.count}", color = status.color, modifier = Modifier.weight(1f))
                            Text("${status.pct}%", color = TextMuted, modifier = Modifier.weight(1f))
                            Text(
                                "${status.pct}%",
                                color = status.color,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                items(reportRows, key = { it.student.id }) { entry ->
                    val presentValue = if (entry.status == AttendanceStatus.PRESENT) 1 else 0
                    val absentValue = if (entry.status == AttendanceStatus.ABSENT) 1 else 0
                    val leaveValue = if (entry.status == AttendanceStatus.LEAVE) 1 else 0
                    HiFiCard(shape = RoundedCornerShape(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.student.name, color = TextHigh, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium)
                            Text("$presentValue", color = Color(0xFF3FD090), modifier = Modifier.weight(1f))
                            Text("$absentValue", color = Color(0xFFF5575C), modifier = Modifier.weight(1f))
                            Text("$leaveValue", color = Color(0xFFF3C845), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        }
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
            onAttend = onBack,
            onExams = onOpenExams,
            onProfile = onOpenProfile
        )
    }
}

@Composable
private fun MiniMetric(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    HiFiCard(modifier = modifier, shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, color = color, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted)
        }
    }
}

@Composable
private fun SubjectBar(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .height(56.dp)
                .fillMaxWidth()
                .background(color, RoundedCornerShape(8.dp))
        )
        Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

private data class StatusSummary(
    val label: String,
    val count: Int,
    val color: Color,
    val pct: Int = 0
)
