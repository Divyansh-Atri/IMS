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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.AdmissionStatus
import com.ims.app.data.model.AdmissionSubmission
import com.ims.app.data.model.GuardianInfo
import com.ims.app.data.model.EmergencyContact
import com.ims.app.data.model.PreviousEducation
import com.ims.app.data.model.UserRole
import com.ims.app.ui.components.HiFiBottomTabBar
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.AdmissionManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionManagementScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: AdmissionManagementViewModel = viewModel()
) {
    val context = LocalContext.current
    val submissions = viewModel.getAdmissionSubmissions()
    
    // Admin approval states
    var selectedSubmission by remember { mutableStateOf<String?>(null) }
    var showApprovalDialog by remember { mutableStateOf(false) }
    var showRejectionDialog by remember { mutableStateOf(false) }
    var rejectionReason by remember { mutableStateOf("") }
    var adminNotes by remember { mutableStateOf("") }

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
                        Text("Admission Management", color = TextHigh, style = MaterialTheme.typography.headlineLarge)
                        Text("Review and manage admission applications", color = TextMuted)
                        TextButton(onClick = onBack) {
                            Text("Back to Dashboard", color = TextHigh)
                        }
                    }
                }
            }

            // Admin-only features
            if (currentUser.role == UserRole.ADMIN) {
                item {
                    HiFiCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Admission Statistics", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${viewModel.getSubmissionsByStatus(AdmissionStatus.SUBMITTED).size}", 
                                        color = Color(0xFF59BDF5), style = MaterialTheme.typography.titleLarge)
                                    Text("Pending", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${viewModel.getSubmissionsByStatus(AdmissionStatus.ADMITTED).size}", 
                                        color = Color(0xFF3BD08E), style = MaterialTheme.typography.titleLarge)
                                    Text("Admitted", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${viewModel.getSubmissionsByStatus(AdmissionStatus.REJECTED).size}", 
                                        color = Color(0xFFE74C3C), style = MaterialTheme.typography.titleLarge)
                                    Text("Rejected", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Pending Applications", color = TextMuted, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }

                items(viewModel.getSubmissionsByStatus(AdmissionStatus.SUBMITTED)) { submission ->
                    HiFiCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(submission.studentName, color = TextHigh, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text("ID: ${submission.uniqueStudentId}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                    Text("Applied: ${submission.submittedOn}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            
                            // Show key details
                            submission.values["email"]?.let { email ->
                                Text("Email: $email", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            submission.values["phone"]?.let { phone ->
                                Text("Phone: $phone", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            submission.values["program"]?.let { program ->
                                Text("Program: $program", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }

                            // Guardian info
                            submission.guardians.firstOrNull()?.let { guardian ->
                                Text("Guardian: ${guardian.name} (${guardian.relationship})", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Action buttons
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { 
                                        selectedSubmission = submission.id
                                        showApprovalDialog = true 
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF3BD08E)
                                    )
                                ) {
                                    Text("Approve")
                                }
                                Button(
                                    onClick = { 
                                        selectedSubmission = submission.id
                                        showRejectionDialog = true 
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFE74C3C)
                                    )
                                ) {
                                    Text("Reject")
                                }
                                Button(
                                    onClick = { 
                                        selectedSubmission = submission.id
                                        // View details action
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("View")
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    HiFiCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Access Restricted", color = TextHigh, style = MaterialTheme.typography.titleMedium)
                            Text("Only administrators can access admission management.", color = TextMuted)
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

    // Approval Dialog
    if (showApprovalDialog && selectedSubmission != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { 
                showApprovalDialog = false
                selectedSubmission = null
                adminNotes = ""
            },
            title = { Text("Approve Application") },
            text = {
                Column {
                    Text("Are you sure you want to approve this application?", color = TextHigh)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = adminNotes,
                        onValueChange = { adminNotes = it },
                        label = { Text("Admin Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NightSurfaceAlt,
                            unfocusedContainerColor = NightSurfaceAlt,
                            focusedTextColor = TextHigh,
                            unfocusedTextColor = TextHigh
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedSubmission?.let { submissionId ->
                            viewModel.updateAdmissionStatus(
                                submissionId = submissionId,
                                status = AdmissionStatus.ADMITTED,
                                reviewedBy = currentUser.name,
                                adminNotes = adminNotes
                            )
                            Toast.makeText(context, "Application approved!", Toast.LENGTH_SHORT).show()
                        }
                        showApprovalDialog = false
                        selectedSubmission = null
                        adminNotes = ""
                    }
                ) {
                    Text("Approve")
                }
            },
            dismissButton = {
                Button(onClick = { 
                    showApprovalDialog = false
                    selectedSubmission = null
                    adminNotes = ""
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Rejection Dialog
    if (showRejectionDialog && selectedSubmission != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { 
                showRejectionDialog = false
                selectedSubmission = null
                rejectionReason = ""
                adminNotes = ""
            },
            title = { Text("Reject Application") },
            text = {
                Column {
                    Text("Please provide a reason for rejection:", color = TextHigh)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        label = { Text("Rejection Reason *") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NightSurfaceAlt,
                            unfocusedContainerColor = NightSurfaceAlt,
                            focusedTextColor = TextHigh,
                            unfocusedTextColor = TextHigh
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = adminNotes,
                        onValueChange = { adminNotes = it },
                        label = { Text("Admin Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NightSurfaceAlt,
                            unfocusedContainerColor = NightSurfaceAlt,
                            focusedTextColor = TextHigh,
                            unfocusedTextColor = TextHigh
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rejectionReason.isNotBlank()) {
                            selectedSubmission?.let { submissionId ->
                                viewModel.updateAdmissionStatus(
                                    submissionId = submissionId,
                                    status = AdmissionStatus.REJECTED,
                                    reviewedBy = currentUser.name,
                                    adminNotes = adminNotes,
                                    rejectionReason = rejectionReason
                                )
                                Toast.makeText(context, "Application rejected!", Toast.LENGTH_SHORT).show()
                            }
                            showRejectionDialog = false
                            selectedSubmission = null
                            rejectionReason = ""
                            adminNotes = ""
                        } else {
                            Toast.makeText(context, "Please provide rejection reason", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE74C3C)
                    )
                ) {
                    Text("Reject")
                }
            },
            dismissButton = {
                Button(onClick = { 
                    showRejectionDialog = false
                    selectedSubmission = null
                    rejectionReason = ""
                    adminNotes = ""
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
