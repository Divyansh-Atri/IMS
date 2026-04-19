package com.ims.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.Notice
import com.ims.app.data.model.NoticePriority
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightSurface
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted
import com.ims.app.ui.viewmodel.NoticeBoardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeBoardScreen(
    currentUser: SessionUser,
    onBack: () -> Unit,
    viewModel: NoticeBoardViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.loadNotices()
    }

    val canPost = viewModel.canPost(currentUser.role)

    Box {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                HiFiTopBar(title = "Notice Board", showBack = true, onBack = onBack)
            }

            if (canPost) {
                item {
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Post Notice", color = TextHigh, fontWeight = FontWeight.SemiBold)
                            OutlinedTextField(
                                value = viewModel.title,
                                onValueChange = { viewModel.title = it },
                                label = { Text("Title") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = viewModel.description,
                                onValueChange = { viewModel.description = it },
                                label = { Text("Description") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = viewModel.target,
                                onValueChange = { viewModel.target = it },
                                label = { Text("Target (All/Students/Parents)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                NoticePriority.entries.forEach { item ->
                                    HiFiPill(
                                        text = item.name,
                                        selected = item == viewModel.priority,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        viewModel.priority = item
                                    }
                                }
                            }

                            Button(
                                onClick = { viewModel.postNotice(currentUser) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D62FF), contentColor = Color.White)
                            ) {
                                Text("Post Notice")
                            }
                        }
                    }
                }
            }

            if (viewModel.message.isNotBlank()) {
                item {
                    HiFiCard(shape = RoundedCornerShape(12.dp), containerColor = Color(0xFF1D4A38)) {
                        Text(
                            viewModel.message,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBDF5D5)
                        )
                    }
                }
            }

            if (viewModel.notices.isEmpty()) {
                item {
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Text(
                            "No notices yet.",
                            modifier = Modifier.padding(12.dp),
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            items(viewModel.notices, key = { it.id }) { notice ->
                NoticeCard(notice = notice, canPost = canPost, onDelete = { viewModel.deleteNotice(notice.id) })
            }

            item {
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NightSurface, contentColor = TextHigh)
                ) {
                    Text("Back to Dashboard")
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NoticeCard(
    notice: Notice,
    canPost: Boolean,
    onDelete: () -> Unit
) {
    val priorityColor = when (notice.priority) {
        NoticePriority.HIGH -> Color(0xFFF5575C)
        NoticePriority.MEDIUM -> Color(0xFFF3C845)
        NoticePriority.LOW -> Color(0xFF3FD090)
    }

    HiFiCard(shape = RoundedCornerShape(14.dp)) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(notice.title, color = TextHigh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(notice.description, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Priority: ${notice.priority.name} | Target: ${notice.target}",
                style = MaterialTheme.typography.bodySmall,
                color = priorityColor
            )
            Text(
                "Posted by ${notice.postedBy} on ${notice.postedOn}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            if (canPost) {
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A2230), contentColor = Color(0xFFFFA5B1))
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
