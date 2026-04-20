package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.ims.app.data.model.UserRole
import com.ims.app.data.repository.FakeImsRepository
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.AppSession
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted

@Composable
fun RoleLoginScreen(
    onLoginSuccess: () -> Unit
) {
    val repository = remember { FakeImsRepository() }
    val latestNews = remember { repository.getDashboardNews().take(4) }

    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var name by remember { mutableStateOf("") }
    var rollNo by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(selectedRole) {
        if (selectedRole == UserRole.STUDENT) {
            username = name
            password = rollNo
        }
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
            .dismissKeyboardOnTap()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("9:41", color = TextHigh, style = MaterialTheme.typography.bodySmall)
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFF1F3F9E), Color(0xFF2367D8))), RoundedCornerShape(28.dp))
                            .padding(horizontal = 22.dp, vertical = 20.dp)
                    ) {
                        Text("IMS", color = TextHigh, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Text("Institute Management System", color = TextMuted)
                }
            }

            item {
                HiFiCard {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Welcome Back", style = MaterialTheme.typography.headlineLarge, color = TextHigh)
                        Text("Sign in to continue", color = TextMuted)

                        if (selectedRole == UserRole.STUDENT) {
                            Text("Student Name", color = TextMuted)
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    name = it
                                    username = it
                                },
                                placeholder = { Text("student name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )

                            Text("Roll Number", color = TextMuted)
                            OutlinedTextField(
                                value = rollNo,
                                onValueChange = {
                                    rollNo = it
                                    password = it
                                },
                                placeholder = { Text("roll no") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                        } else {
                            Text("Email Address", color = TextMuted)
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                placeholder = { Text("admin@ims.edu") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )

                            Text("Password", color = TextMuted)
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = { Text("••••••••") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                        }

                        Text("Role", color = TextMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            UserRole.entries.forEach { role ->
                                val selected = selectedRole == role
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (selected) Color(0xFF2159C9) else NightSurfaceAlt,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(vertical = 10.dp)
                                        .clickable {
                                            selectedRole = role
                                            message = ""
                                        }
                                ) {
                                    Text(role.name.lowercase().replaceFirstChar { it.uppercase() }, color = if (selected) TextHigh else TextMuted, modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
                                }
                            }
                        }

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
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Sign In  →", color = TextHigh)
                        }
                        Text("Forgot password?", color = TextMuted, modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally))
                    }
                }
            }

            item {
                Text(
                    text = "Role-based access · Secure login",
                    color = TextMuted,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            item {
                HiFiCard {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Latest News", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                        latestNews.forEach { news ->
                            Text("• ${news.title} (${news.postedOn})", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        message = ""
                        name = ""
                        rollNo = ""
                        username = ""
                        password = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Clear Form", color = TextHigh)
                }
            }

            if (message.isNotBlank()) {
                item {
                    HiFiCard(containerColor = Color(0xFFF5575C).copy(alpha = 0.14f)) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(12.dp),
                            color = TextHigh
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
