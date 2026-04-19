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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenHome: () -> Unit = {},
    onOpenAttendance: () -> Unit = {},
    onOpenExams: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: SettingsViewModel = viewModel()
) {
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
                            Text("A", color = TextHigh, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        }
                        Text("Admin Sharma", color = TextHigh, style = MaterialTheme.typography.titleLarge)
                        Text("admin@ims.edu  ·  Administrator", color = TextMuted)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ProfileStat("8", "Modules", Modifier.weight(1f))
                    ProfileStat("142", "Sessions", Modifier.weight(1f))
                    ProfileStat("36", "Reports", Modifier.weight(1f))
                }
            }

            item {
                Text("Account Settings", color = TextMuted, style = MaterialTheme.typography.titleMedium)
            }

            item {
                ProfileAction("👤", "Edit Profile")
            }
            item {
                ProfileAction("🔒", "Change Password")
            }
            item {
                ProfileAction("🌐", "Language & Region")
            }
            item {
                ProfileAction("🔔", "Notifications")
            }

            item {
                Text("Institute Settings", color = TextMuted, style = MaterialTheme.typography.titleMedium)
            }

            item {
                ProfileAction("🏫", "Institute Info")
            }
            item {
                ProfileAction("📋", "Grading System")
            }
            item {
                ProfileAction("🕘", "Time Zone / Currency")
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
