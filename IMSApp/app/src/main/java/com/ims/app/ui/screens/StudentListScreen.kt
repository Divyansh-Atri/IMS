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
import com.ims.app.ui.viewmodel.StudentListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenProfile: () -> Unit,
    onAddStudent: () -> Unit = {},
    viewModel: StudentListViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterBy by remember { mutableStateOf("all") }
    var showFilterMenu by remember { mutableStateOf(false) }
    val availableFilters = viewModel.getAvailableFilters()
    val selectedFilterLabel = availableFilters.firstOrNull { it.value == filterBy }?.label ?: "All"

    val students = viewModel.getFilteredStudents(currentUser, searchQuery, filterBy)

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
                        Text("Student Management", color = TextHigh, style = MaterialTheme.typography.headlineLarge)
                        Text("View and manage student records", color = TextMuted)
                        TextButton(onClick = onBack) {
                            Text("Back to Dashboard", color = TextHigh)
                        }
                    }
                }
            }

            // Search and Filter
            item {
                HiFiCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search students...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = NightSurfaceAlt,
                                unfocusedContainerColor = NightSurfaceAlt,
                                focusedTextColor = TextHigh,
                                unfocusedTextColor = TextHigh
                            )
                        )

                        // Filter options based on role
                        if (currentUser.role == UserRole.ADMIN || currentUser.role == UserRole.TEACHER) {
                            Box {
                                Button(
                                    onClick = { showFilterMenu = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = NightSurfaceAlt,
                                        contentColor = TextHigh
                                    )
                                ) {
                                    Text("Filter: $selectedFilterLabel")
                                }
                                
                                androidx.compose.material3.DropdownMenu(
                                    expanded = showFilterMenu,
                                    onDismissRequest = { showFilterMenu = false }
                                ) {
                                    availableFilters.forEach { filter ->
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = { Text(filter.label) },
                                            onClick = {
                                                filterBy = filter.value
                                                showFilterMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Add Student button for Admin and Teacher
                        if (currentUser.role == UserRole.ADMIN || currentUser.role == UserRole.TEACHER) {
                            Button(
                                onClick = onAddStudent,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add New Student")
                            }
                        }
                    }
                }
            }

            // Role-based header
            item {
                HiFiCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        when (currentUser.role) {
                            UserRole.ADMIN -> {
                                Text("All Students (${students.size})", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                                Text("Full student database access", color = TextMuted)
                            }
                            UserRole.TEACHER -> {
                                Text("My Students (${students.size})", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                                Text("Students assigned to your classes", color = TextMuted)
                            }
                            UserRole.STUDENT -> {
                                Text("My Information", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                                Text("Your personal academic information", color = TextMuted)
                            }
                            UserRole.PARENT -> {
                                Text("My Child's Information", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                                Text("Your child's academic progress", color = TextMuted)
                            }
                        }
                    }
                }
            }

            // Student list with role-based visibility
            items(students) { student ->
                HiFiCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Basic info visible to all roles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(student.name, color = TextHigh, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("Roll No: ${student.rollNo}", color = TextMuted)
                            }
                        }

                        // Role-based additional information
                        when (currentUser.role) {
                            UserRole.ADMIN -> {
                                // Admin sees everything
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Batch: ${student.batch}", color = TextMuted)
                                Text("Course: ${student.course}", color = TextMuted)
                                Text("Phone: ${student.phone.ifBlank { "Not provided" }}", color = TextMuted)
                                Text("Email: ${student.email.ifBlank { "Not provided" }}", color = TextMuted)
                                Text("Enrolled: ${student.enrolledDate}", color = TextMuted)
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.editStudent(student.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Edit")
                                    }
                                    Button(
                                        onClick = { viewModel.deleteStudent(student.id) },
                                        modifier = Modifier.weight(1f),
                                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFE74C3C)
                                        )
                                    ) {
                                        Text("Delete")
                                    }
                                }
                            }
                            
                            UserRole.TEACHER -> {
                                // Teacher sees academic info only
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Batch: ${student.batch}", color = TextMuted)
                                Text("Course: ${student.course}", color = TextMuted)
                                Text("Enrolled: ${student.enrolledDate}", color = TextMuted)
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { viewModel.viewStudentDetails(student.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("View Details")
                                }
                            }
                            
                            UserRole.STUDENT -> {
                                // Student sees only their own info
                                if (student.rollNo == currentUser.rollNo) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Batch: ${student.batch}", color = TextMuted)
                                    Text("Course: ${student.course}", color = TextMuted)
                                    Text("Enrolled: ${student.enrolledDate}", color = TextMuted)
                                }
                            }
                            
                            UserRole.PARENT -> {
                                // Parent sees their child's academic info
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Batch: ${student.batch}", color = TextMuted)
                                Text("Course: ${student.course}", color = TextMuted)
                                Text("Enrolled: ${student.enrolledDate}", color = TextMuted)
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { viewModel.viewStudentProgress(student.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("View Progress")
                                }
                            }
                        }
                    }
                }
            }
        }

        HiFiBottomTabBar(
            selected = "profile",
            modifier = Modifier.align(Alignment.BottomCenter),
            onHome = onOpenHome,
            onAttend = onOpenAttendance,
            onExams = onOpenExams,
            onProfile = onOpenProfile
        )
    }
}
