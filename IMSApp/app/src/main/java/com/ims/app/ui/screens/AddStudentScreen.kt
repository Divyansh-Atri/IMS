package com.ims.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.ims.app.ui.viewmodel.AddStudentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: AddStudentViewModel = viewModel()
) {
    var name by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var selectedBatchId by remember { mutableStateOf("") }
    var showBatchMenu by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    val context = LocalContext.current
    val selectedBatch = viewModel.batches.firstOrNull { it.id == selectedBatchId }
    val selectedCourse = viewModel.courses.firstOrNull { it.id == selectedBatch?.courseId }?.name.orEmpty()

    LaunchedEffect(Unit) {
        viewModel.refreshData()
    }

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
                        Text("Add New Student", color = TextHigh, style = MaterialTheme.typography.headlineLarge)
                        Text("Register a new student in the system", color = TextMuted)
                        TextButton(onClick = onBack) {
                            Text("Back to Dashboard", color = TextHigh)
                        }
                    }
                }
            }

            // Only Admin and Teacher can add students
            if (currentUser.role == UserRole.ADMIN || currentUser.role == UserRole.TEACHER) {
                item {
                    HiFiCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Student Information", color = TextHigh, style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name *") },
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
                                value = rollNo,
                                onValueChange = { rollNo = it },
                                label = { Text("Roll Number *") },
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
                                    onClick = { showBatchMenu = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = NightSurfaceAlt,
                                        contentColor = TextHigh
                                    )
                                ) {
                                    Text(
                                        "Batch: ${selectedBatch?.name ?: "Select Batch"}",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                androidx.compose.material3.DropdownMenu(
                                    expanded = showBatchMenu,
                                    onDismissRequest = { showBatchMenu = false }
                                ) {
                                    viewModel.batches.forEach { batch ->
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = { Text(batch.name) },
                                            onClick = {
                                                selectedBatchId = batch.id
                                                showBatchMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Box {
                                Button(
                                    onClick = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = NightSurfaceAlt,
                                        contentColor = TextHigh
                                    )
                                ) {
                                    Text("Course: ${selectedCourse.ifBlank { "Select Batch First" }}")
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = { Text("Phone") },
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
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email") },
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

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    if (name.isNotBlank() && rollNo.isNotBlank() && selectedBatchId.isNotBlank()) {
                                        val success = viewModel.addStudent(
                                            name = name.trim(),
                                            rollNo = rollNo.trim(),
                                            batchId = selectedBatchId,
                                            phone = phone.trim(),
                                            email = email.trim()
                                        )

                                        if (success) {
                                            Toast.makeText(context, "Student Added Successfully!", Toast.LENGTH_SHORT).show()
                                            name = ""
                                            rollNo = ""
                                            selectedBatchId = ""
                                            phone = ""
                                            email = ""
                                        } else {
                                            Toast.makeText(context, viewModel.operationError.ifBlank { "Could not add student" }, Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Student")
                            }
                        }
                    }
                }
            } else {
                item {
                    HiFiCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Access Restricted", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                            Text("Only Admin and Teacher accounts can add new students.", color = TextMuted)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                                Text("Go Back")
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
