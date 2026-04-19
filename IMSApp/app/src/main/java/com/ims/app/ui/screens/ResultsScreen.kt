package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.ResultsViewModel

@Composable
fun ResultsScreen(
    currentUser: SessionUser?,
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    viewModel: ResultsViewModel = viewModel()
) {
    LaunchedEffect(currentUser) {
        viewModel.loadResults(currentUser)
    }

    val first = viewModel.results.firstOrNull()
    val avgScore = if (viewModel.results.isEmpty()) 0.0 else viewModel.results.map { it.percentage }.average()
    val highest = viewModel.results.maxOfOrNull { it.percentage } ?: 0
    val lowest = viewModel.results.minOfOrNull { it.percentage } ?: 0
    val passRate = if (viewModel.results.isEmpty()) 0 else (viewModel.results.count { it.grade != "F" } * 100 / viewModel.results.size)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                HiFiTopBar(title = "Exam Results", showBack = true, onBack = onBack)
            }

            if (first != null) {
                item {
                    HiFiCard(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${first.examTitle} - CS Batch A", color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("${first.examId}  ·  Total: ${first.maxTotalMarks} marks", color = TextMuted)
                            Text("${passRate}% Pass Rate", color = Color(0xFF3FD090), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Kpi("${"%.1f".format(avgScore)}", "Avg Score", Color(0xFF7A7D96), Modifier.weight(1f))
                        Kpi("$highest", "Highest", Color(0xFF3FD090), Modifier.weight(1f))
                        Kpi("$lowest", "Lowest", Color(0xFFF5575C), Modifier.weight(1f))
                        Kpi("${passRate}%", "Pass Rate", Color(0xFFF3C845), Modifier.weight(1f))
                    }
                }

                item {
                    HiFiCard(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Grade Distribution", color = TextMuted)
                            GradeBar("A+", 8, Color(0xFF56D7C7))
                            GradeBar("A", 14, Color(0xFF5E9CFA))
                            GradeBar("B+", 20, Color(0xFF7E67FA))
                            GradeBar("B", 12, Color(0xFFF3C845))
                            GradeBar("C", 6, Color(0xFFF5575C))
                        }
                    }
                }

                item {
                    HiFiCard(shape = RoundedCornerShape(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text("Name", color = TextMuted, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
                            Text("Roll", color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text("Marks", color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text("Grade", color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Text("Status", color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            items(viewModel.results, key = { "${it.examId}-${it.student.id}" }) { result ->
                val pass = result.grade != "F"
                HiFiCard(shape = RoundedCornerShape(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(result.student.name, color = TextHigh, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium)
                        Text(result.student.rollNo, color = TextMuted, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        Text("${result.percentage}", color = if (pass) Color(0xFF3FD090) else Color(0xFFF5575C), modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text(result.grade, color = TextHigh, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        Box(modifier = Modifier.weight(1f).background(if (pass) Color(0xFF183D31) else Color(0xFF43212A), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(if (pass) "Pass" else "Fail", color = if (pass) Color(0xFF3FD090) else Color(0xFFF57A86), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (viewModel.results.isEmpty()) {
                item {
                    HiFiCard {
                        Text(viewModel.message, modifier = Modifier.padding(12.dp), color = TextMuted)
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
private fun Kpi(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    HiFiCard(modifier = modifier, shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(value, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun GradeBar(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = TextMuted, modifier = Modifier.width(26.dp))
        Box(
            modifier = Modifier
                .height(12.dp)
                .weight(1f)
                .background(color.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
        )
        Text(count.toString(), color = TextMuted)
    }
}
