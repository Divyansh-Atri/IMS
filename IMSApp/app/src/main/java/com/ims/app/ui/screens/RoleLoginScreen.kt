package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.AppSession
import com.ims.app.ui.session.SessionUser

@Composable
fun RoleLoginScreen(
    onLoginSuccess: () -> Unit
) {
    val repository = remember { FakeImsRepository() }

    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var name by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .dismissKeyboardOnTap(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Select Role", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = {
                                    selectedRole = role
                                    message = ""
                                },
                                label = { Text(role.name) }
                            )
                        }
                    }
                }
            }
        }

        if (selectedRole == UserRole.STUDENT) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = rollNo,
                    onValueChange = { rollNo = it },
                    label = { Text("Roll Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        } else {
            item {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        item {
            Text(
                text = when (selectedRole) {
                    UserRole.ADMIN -> "Admin demo: username admin, password admin123"
                    UserRole.TEACHER -> "Teacher demo: teacher1 ... teacher10, password same as username"
                    UserRole.STUDENT -> "Student demo: enter exact student name and roll number"
                    UserRole.PARENT -> repository.getParentLoginHint()
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (selectedRole == UserRole.PARENT) {
            item {
                val preview = repository.getParentCredentialsPreview().joinToString("\n")
                Text(
                    text = if (preview.isBlank()) "No parent mappings available." else preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Button(
                onClick = {
                    when (selectedRole) {
                        UserRole.ADMIN -> {
                            if (username.trim().lowercase() == "admin" && password == "admin123") {
                                AppSession.currentUser = SessionUser(role = UserRole.ADMIN, name = "Administrator", username = "admin")
                                onLoginSuccess()
                            } else {
                                message = "Invalid admin credentials."
                            }
                        }

                        UserRole.TEACHER -> {
                            val normalized = username.trim().lowercase()
                            val teacherRegex = Regex("teacher(10|[1-9])")
                            if (teacherRegex.matches(normalized) && password.trim().lowercase() == normalized) {
                                AppSession.currentUser = SessionUser(role = UserRole.TEACHER, name = normalized.replaceFirstChar { it.uppercase() }, username = normalized)
                                onLoginSuccess()
                            } else {
                                message = "Use teacher1 to teacher10 with password same as username."
                            }
                        }

                        UserRole.STUDENT -> {
                            val found = repository.findStudentByNameAndRoll(name = name, rollNo = rollNo)
                            if (found != null) {
                                AppSession.currentUser = SessionUser(role = UserRole.STUDENT, name = found.name, rollNo = found.rollNo)
                                onLoginSuccess()
                            } else {
                                message = "Student not found. Check name and roll number."
                            }
                        }

                        UserRole.PARENT -> {
                            if (repository.isParentCredentialValid(username, password)) {
                                val parentUsername = username.trim().lowercase()
                                val ward = repository.getParentMappedStudent(parentUsername)
                                if (ward != null) {
                                    AppSession.currentUser = SessionUser(
                                        role = UserRole.PARENT,
                                        name = "Parent of ${ward.name}",
                                        rollNo = ward.rollNo,
                                        username = parentUsername
                                    )
                                    onLoginSuccess()
                                } else {
                                    message = "No ward is mapped to this parent account."
                                }
                            } else {
                                message = "Use parent1 to parent10 with password same as username."
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue")
            }
        }

        if (message.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
                ) {
                    Text(message, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}
