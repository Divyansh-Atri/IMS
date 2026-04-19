package com.ims.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.LeaveRequestStatus
import com.ims.app.ui.components.DatePickerInputField
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.SessionUser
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

    Scaffold(
        topBar = { HiFiTopBar(title = "Leave Management", showBack = true, onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!canReview) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Submit Leave Request", fontWeight = FontWeight.SemiBold)
                            DatePickerInputField(
                                value = viewModel.fromDate,
                                onDateSelected = { viewModel.fromDate = it },
                                label = "From Date",
                                modifier = Modifier.fillMaxWidth(),
                            )
                            DatePickerInputField(
                                value = viewModel.toDate,
                                onDateSelected = { viewModel.toDate = it },
                                label = "To Date",
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = viewModel.reason,
                                onValueChange = { viewModel.reason = it },
                                label = { Text("Reason") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = { viewModel.submitLeaveRequest(currentUser) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Submit")
                            }
                        }
                    }
                }
            }

            if (viewModel.message.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f))
                    ) {
                        Text(
                            viewModel.message,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            items(viewModel.requests, key = { it.id }) { request ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "${request.student.name} (${request.student.rollNo})",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("${request.fromDate} to ${request.toDate}")
                        Text("Reason: ${request.reason}")
                        Text(
                            "Status: ${request.status.name}${request.reviewedBy?.let { " by $it" } ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = when (request.status) {
                                LeaveRequestStatus.APPROVED -> MaterialTheme.colorScheme.primary
                                LeaveRequestStatus.REJECTED -> MaterialTheme.colorScheme.error
                                LeaveRequestStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        if (canReview && request.status == LeaveRequestStatus.PENDING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.approveRequest(request.id, currentUser) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.rejectRequest(request.id, currentUser) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to Dashboard")
                }
            }
        }
    }
}
