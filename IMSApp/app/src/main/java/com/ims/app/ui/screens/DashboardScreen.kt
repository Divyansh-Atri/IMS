package com.ims.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.UserRole
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiStatCard
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    currentUser: SessionUser,
    onOpenAttendance: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenResults: () -> Unit,
    onOpenNoticeBoard: () -> Unit,
    onOpenLeaveManagement: () -> Unit,
    onOpenInstituteOps: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTimeTable: () -> Unit = {},
    onOpenStudentList: () -> Unit = {},
    onLogout: () -> Unit,
    vm: DashboardViewModel = viewModel()
) {
    val modules = vm.filteredModulesForRole(currentUser.role)
    val visibleModules = modules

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
            .dismissKeyboardOnTap()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF1B1C22), Color(0xFF11162F))),
                            RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val roleText = when (currentUser.role) {
                            UserRole.ADMIN -> "Administrator"
                            UserRole.TEACHER -> "Teacher"
                            UserRole.STUDENT -> "Student"
                            UserRole.PARENT -> "Parent"
                        }
                        val emoji = when (currentUser.role) {
                            UserRole.ADMIN -> "👨‍💼"
                            UserRole.TEACHER -> "👩‍🏫"
                            UserRole.STUDENT -> "🎓"
                            UserRole.PARENT -> "👨‍👩‍👧"
                        }
                        
                        Text(
                            text = "Welcome back,",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                        Text(
                            text = "${currentUser.name} $emoji",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextHigh
                        )
                        Text(
                            text = roleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted.copy(alpha = 0.8f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(Color(0xFF6F7087), RoundedCornerShape(99.dp))
                            .clickable { onOpenSettings() }
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = currentUser.name.firstOrNull()?.uppercase() ?: "A",
                            color = TextHigh,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = vm.searchQuery,
                    onValueChange = vm::updateSearch,
                    label = { Text("Search students, modules...") },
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
                Text("Dashboard Overview", color = TextMuted, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HiFiStatCard(value = "${vm.studentCount}", label = "Students", valueColor = Color(0xFF7A7D96), modifier = Modifier.weight(1f))
                    HiFiStatCard(value = "86", label = "Faculty", valueColor = Color(0xFF59BDF5), modifier = Modifier.weight(1f))
                    HiFiStatCard(value = "94%", label = "Present", valueColor = Color(0xFF3BD08E), modifier = Modifier.weight(1f))
                }
            }

            // Admin-specific categories
            if (currentUser.role == UserRole.ADMIN) {
                item {
                    Text("Core Management", color = TextMuted, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            item {
                Text("Modules", color = TextMuted, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            items(visibleModules.chunked(3)) { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { module ->
                        val icon = when (module.title) {
                            "Attendance Reports", "Mark Attendance", "My Attendance", "Attendance Report" -> "☑"
                            "Examinations", "Create Exams", "My Exams" -> "📋"
                            "Grade Results", "My Results", "Child Performance" -> "🧾"
                            "Notice Board", "School Notices" -> "💬"
                            "Review Leave", "Apply Leave", "Approve Leave" -> "🗓"
                            "Settings" -> "👤"
                            "Institute Operations" -> "🏛"
                            "Time Table", "My Schedule", "Class Schedule" -> "🗕"
                            "Student Management" -> "👥"
                            "User Management" -> "👤"
                            "Human Resources" -> "🏢"
                            "Finance", "Fee Payment" -> "💰"
                            "News Management" -> "📰"
                            "My Classes" -> "🏫"
                            "Teacher Messaging", "Student Messaging", "Parent Messaging" -> "✉"
                            "My Assignments" -> "📝"
                            else -> "⬢"
                        }
                        val onClick: () -> Unit = when (module.title) {
                            // Admin
                            "Attendance Reports" -> onOpenAttendance
                            "Examinations" -> onOpenExams
                            "Grade Results" -> onOpenResults
                            "Notice Board" -> onOpenNoticeBoard
                            "Review Leave" -> onOpenLeaveManagement
                            "Settings" -> onOpenSettings
                            "Institute Operations" -> onOpenInstituteOps
                            "Time Table" -> onOpenTimeTable
                            "Student Management" -> onOpenStudentList
                            "User Management" -> onOpenStudentList
                            // Teacher
                            "Mark Attendance" -> onOpenAttendance
                            "My Classes" -> onOpenAttendance
                            "Create Exams" -> onOpenExams
                            "My Schedule" -> onOpenTimeTable
                            // Student
                            "My Attendance" -> onOpenAttendance
                            "My Results" -> onOpenResults
                            "My Exams" -> onOpenExams
                            "Apply Leave" -> onOpenLeaveManagement
                            "Class Schedule" -> onOpenTimeTable
                            // Parent
                            "Child Performance" -> onOpenResults
                            "Attendance Report" -> onOpenAttendance
                            "Approve Leave" -> onOpenLeaveManagement
                            "School Notices" -> onOpenNoticeBoard
                            else -> ({})
                        }
                        HiFiCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onClick() },
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = icon,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = module.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextHigh
                                )
                            }
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item {
                Text("Latest News", color = TextMuted, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            items(vm.latestNews.take(4)) { news ->
                HiFiCard(shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = "• $news",
                        modifier = Modifier.padding(12.dp),
                        color = TextHigh,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

        }


        HiFiBottomTabBar(
            selected = "home",
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = {},
            onAttend = onOpenAttendance,
            onExams = onOpenExams,
            onProfile = onOpenSettings
        )
    }
}
