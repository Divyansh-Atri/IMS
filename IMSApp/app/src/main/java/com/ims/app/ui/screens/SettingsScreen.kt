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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.ims.app.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenExams: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: SettingsViewModel = viewModel()
) {
    val initials = currentUser.name.firstOrNull()?.uppercase() ?: "U"
    val roleLabel = currentUser.role.name.lowercase().replaceFirstChar { it.uppercase() }
    val profileMeta = when (currentUser.role) {
        UserRole.ADMIN -> "${currentUser.username ?: "admin@ims.edu"}  ·  Administrator"
        UserRole.TEACHER -> "${currentUser.username ?: "teacher"}  ·  Teacher"
        UserRole.STUDENT -> "${currentUser.rollNo ?: "N/A"}  ·  Student"
        UserRole.PARENT -> "${currentUser.username ?: "parent"}  ·  Parent"
    }

    val roleStats = when (currentUser.role) {
        UserRole.ADMIN -> listOf("8" to "Modules", "142" to "Sessions", "36" to "Reports")
        UserRole.TEACHER -> listOf("5" to "Classes", "78" to "Sessions", "21" to "Reports")
        UserRole.STUDENT -> listOf("6" to "Subjects", "85%" to "Attendance", "4" to "Results")
        UserRole.PARENT -> listOf("1" to "Ward", "85%" to "Attendance", "4" to "Results")
    }

    val accountActions = when (currentUser.role) {
        UserRole.ADMIN -> listOf("👤" to "Edit Profile", "🔒" to "Change Password", "🌐" to "Language & Region", "🔔" to "Notifications")
        UserRole.TEACHER -> listOf("👤" to "Edit Profile", "🔒" to "Change Password", "🌐" to "Language & Region", "🔔" to "Notifications")
        UserRole.STUDENT -> listOf("👤" to "Edit Profile", "🔒" to "Change Password", "🌐" to "Language & Region", "🔔" to "Notifications")
        UserRole.PARENT -> listOf("👤" to "Parent Profile", "🔒" to "Change Password", "🌐" to "Language & Region", "🔔" to "Notifications")
    }

    val instituteActions = when (currentUser.role) {
        UserRole.ADMIN -> listOf(
            "🏫" to "Institute Info", 
            "📋" to "Grading System", 
            "🕘" to "Time Zone / Currency",
            "📅" to "Academic Calendar",
            "💸" to "Fee Structure",
            "📜" to "User Policies"
        )
        UserRole.TEACHER -> listOf(
            "🏫" to "Institute Info", 
            "📋" to "Grading Policy", 
            "�" to "Academic Calendar",
            "📚" to "Class Schedule"
        )
        UserRole.STUDENT -> listOf(
            "🏫" to "Institute Info", 
            "📋" to "Grading Policy", 
            "�" to "Academic Calendar",
            "📚" to "Class Schedule",
            "📝" to "Exam Schedule"
        )
        UserRole.PARENT -> listOf(
            "🏫" to "Institute Info", 
            "📋" to "Grading Policy", 
            "�" to "Academic Calendar",
            "💸" to "Fee Details",
            "📞" to "Contact Info"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D83FB).copy(alpha = 0.26f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFF1B1C22), Color(0xFF11162F))),
                            RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Profile",
                            color = TextHigh,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(Color(0xFF1F3F9E), Color(0xFF2367D8))), CircleShape)
                                .padding(horizontal = 28.dp, vertical = 20.dp)
                        ) {
                            Text(initials, color = TextHigh, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        }
                        Text(currentUser.name, color = TextHigh, style = MaterialTheme.typography.titleLarge)
                        Text(profileMeta, color = TextMuted)
                        Text(roleLabel, color = Color(0xFF56D7C7), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ProfileStat(roleStats[0].first, roleStats[0].second, Modifier.weight(1f))
                    ProfileStat(roleStats[1].first, roleStats[1].second, Modifier.weight(1f))
                    ProfileStat(roleStats[2].first, roleStats[2].second, Modifier.weight(1f))
                }
            }

            item {
                Text("Account Settings", color = TextMuted, style = MaterialTheme.typography.titleMedium)
            }

            accountActions.forEach { (icon, title) ->
                item {
                    ProfileAction(icon, title)
                }
            }

            item {
                Text("Institute Settings", color = TextMuted, style = MaterialTheme.typography.titleMedium)
            }

            instituteActions.forEach { (icon, title) ->
                item {
                    ProfileAction(icon, title)
                }
            }

            item {
                HiFiCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Language & Region", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = viewModel.selectedLanguage,
                            onValueChange = viewModel::updateLanguage,
                            label = { Text("Language") },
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
                            value = viewModel.selectedCountry,
                            onValueChange = viewModel::updateCountry,
                            label = { Text("Country") },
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
                            value = viewModel.selectedCurrency,
                            onValueChange = viewModel::updateCurrency,
                            label = { Text("Currency") },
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
                            var showTimeZoneMenu by remember { mutableStateOf(false) }
                            val commonTimeZones = listOf(
                                "Asia/Kolkata",
                                "America/New_York",
                                "America/Los_Angeles",
                                "Europe/London",
                                "Europe/Paris",
                                "Asia/Tokyo",
                                "Asia/Shanghai",
                                "Australia/Sydney",
                                "America/Chicago",
                                "Europe/Berlin",
                                "Asia/Dubai",
                                "America/Toronto"
                            )
                            
                            Button(
                                onClick = { showTimeZoneMenu = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = NightSurfaceAlt,
                                    contentColor = TextHigh
                                )
                            ) {
                                Text("Time Zone: ${viewModel.selectedTimeZone}")
                            }
                            
                            DropdownMenu(
                                expanded = showTimeZoneMenu,
                                onDismissRequest = { showTimeZoneMenu = false }
                            ) {
                                commonTimeZones.forEach { timeZone ->
                                    DropdownMenuItem(
                                        text = { Text(timeZone) },
                                        onClick = {
                                            viewModel.updateTimeZone(timeZone)
                                            showTimeZoneMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (currentUser.role == UserRole.ADMIN) {
                item {
                    HiFiCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("General Configuration", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = viewModel.selectedGradingPolicy,
                                onValueChange = viewModel::updateGradingPolicy,
                                label = { Text("Grading System") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text("Automatic Unique IDs", color = TextHigh)
                                Switch(
                                    checked = viewModel.autoUniqueIdsEnabled,
                                    onCheckedChange = viewModel::updateAutoUniqueIds
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = viewModel::generateStudentId) {
                                    Text("Generate Student ID")
                                }
                                Text(viewModel.lastGeneratedStudentId, color = TextMuted, modifier = Modifier.padding(top = 12.dp))
                            }
                            OutlinedButton(onClick = viewModel::saveSettings, modifier = Modifier.fillMaxWidth()) {
                                Text("Save Configuration", color = TextHigh)
                            }
                        }
                    }
                }
            }

            item {
                HiFiCard(containerColor = Color(0xFF3A0E14), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "🚪  Log Out",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLogout() }
                            .padding(12.dp),
                        color = Color(0xFFFF615F),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (viewModel.saveMessage.isNotBlank()) {
                item {
                    HiFiCard(containerColor = Color(0xFF38D18C).copy(alpha = 0.16f)) {
                        Text(
                            viewModel.saveMessage,
                            modifier = Modifier.padding(12.dp),
                            color = TextHigh
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Back to Dashboard", color = TextHigh)
                }
            }

            item {
                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        HiFiBottomTabBar(
            selected = "profile",
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
            onHome = onOpenHome,
            onAttend = onOpenAttendance,
            onExams = onOpenExams,
            onProfile = {}
        )
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    HiFiCard(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, color = Color(0xFF7A7D96), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ProfileAction(icon: String, title: String) {
    HiFiCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    // Keep placeholder actions consistent with static hi-fi preview.
                }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(icon)
                Text(title, color = TextHigh, fontWeight = FontWeight.SemiBold)
            }
            Text("›", color = TextMuted)
        }
    }
}
