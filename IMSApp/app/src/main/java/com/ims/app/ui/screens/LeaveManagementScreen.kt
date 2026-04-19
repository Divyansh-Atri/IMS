package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.LeaveRequestStatus
import com.ims.app.ui.components.DatePickerInputField
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.LeaveManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveManagementScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    viewModel: LeaveManagementViewModel = viewModel()
) {
    LaunchedEffect(currentUser) {
        viewModel.loadRequests(currentUser)
    }

    val canReview = viewModel.canReview(currentUser.role)
    val sectionTitle = if (canReview) "Leave Requests" else "Apply for Leave"
    var showCreateForm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D83FB).copy(alpha = 0.20f),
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                HiFiTopBar(title = "Leave Management", showBack = true, onBack = onBack)
            }

            item {
                Text(
                    text = sectionTitle,
                    color = TextMuted,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (!canReview) {
                item {
                    HiFiCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("My Leave Requests", color = TextHigh, fontWeight = FontWeight.SemiBold)
                            Button(
                                onClick = { showCreateForm = !showCreateForm },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showCreateForm) Color(0xFF26396D) else Color(0xFF2159C9),
                                    contentColor = TextHigh
                                )
                            ) {
                                Text(if (showCreateForm) "Close" else "Add Leave", color = TextHigh)
                            }
                        }
                    }
                }

                if (showCreateForm) {
                    item {
                        HiFiCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF4D83FB).copy(alpha = 0.24f),
                                                Color(0xFF56D7C7).copy(alpha = 0.16f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Create Leave Request", fontWeight = FontWeight.SemiBold, color = TextHigh)
                                DatePickerInputField(
                                    value = viewModel.fromDate,
                                    onDateSelected = { viewModel.fromDate = it },
                                    label = "From Date",
                                    modifier = Modifier.fillMaxWidth(),
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedBorderColor = Color(0xFF4D83FB),
                                    unfocusedBorderColor = Color(0xFF2B3250),
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                                DatePickerInputField(
                                    value = viewModel.toDate,
                                    onDateSelected = { viewModel.toDate = it },
                                    label = "To Date",
                                    modifier = Modifier.fillMaxWidth(),
                                    focusedContainerColor = NightSurfaceAlt,
                                    unfocusedContainerColor = NightSurfaceAlt,
                                    focusedBorderColor = Color(0xFF4D83FB),
                                    unfocusedBorderColor = Color(0xFF2B3250),
                                    focusedTextColor = TextHigh,
                                    unfocusedTextColor = TextHigh
                                )
                                OutlinedTextField(
                                    value = viewModel.reason,
                                    onValueChange = { viewModel.reason = it },
                                    label = { Text("Reason", color = TextMuted) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = NightSurfaceAlt,
                                        unfocusedContainerColor = NightSurfaceAlt,
                                        focusedTextColor = TextHigh,
                                        unfocusedTextColor = TextHigh,
                                        focusedBorderColor = Color(0xFF4D83FB),
                                        unfocusedBorderColor = Color(0xFF2B3250),
                                        focusedLabelColor = TextMuted,
                                        unfocusedLabelColor = TextMuted
                                    )
                                )
                                Button(
                                    onClick = {
                                        viewModel.submitLeaveRequest(currentUser)
                                        if (viewModel.message == "Leave request submitted.") {
                                            showCreateForm = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2159C9),
                                        contentColor = TextHigh
                                    )
                                ) {
                                    Text("Create Request", color = TextHigh)
                                }
                            }
                        }
                    }
                }
            }

            if (viewModel.message.isNotBlank()) {
                item {
                    HiFiCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Color(0xFFF3C845).copy(alpha = 0.15f)
                    ) {
                        Text(
                            viewModel.message,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextHigh
                        )
                    }
                }
            }

            items(viewModel.requests, key = { it.id }) { request ->
                HiFiCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "${request.student.name} (${request.student.rollNo})",
                            fontWeight = FontWeight.SemiBold,
                            color = TextHigh
                        )
                        Text("${request.fromDate} to ${request.toDate}", color = TextMuted)
                        Text("Reason: ${request.reason}", color = TextMuted)
                        Text(
                            "Status: ${request.status.name}${request.reviewedBy?.let { " by $it" } ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = when (request.status) {
                                LeaveRequestStatus.APPROVED -> Color(0xFF3FD090)
                                LeaveRequestStatus.REJECTED -> Color(0xFFF25863)
                                LeaveRequestStatus.PENDING -> Color(0xFFF3C845)
                            }
                        )

                        if (canReview && request.status == LeaveRequestStatus.PENDING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.approveRequest(request.id, currentUser) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF2159C9),
                                        contentColor = TextHigh
                                    )
                                ) {
                                    Text("Approve", color = TextHigh)
                                }
                                Button(
                                    onClick = { viewModel.rejectRequest(request.id, currentUser) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF3A0E14),
                                        contentColor = Color(0xFFFF8A87)
                                    )
                                ) {
                                    Text("Reject", color = Color(0xFFFF8A87))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF26396D),
                        contentColor = TextHigh
                    )
                ) {
                    Text("Back to Dashboard", color = TextHigh)
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
