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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ims.app.data.model.Notice
import com.ims.app.data.model.NoticePriority
import com.ims.app.data.model.SmsAudience
import com.ims.app.ui.components.HiFiCard
import com.ims.app.ui.components.HiFiPill
import com.ims.app.ui.components.HiFiTopBar
import com.ims.app.ui.components.dismissKeyboardOnTap
import com.ims.app.ui.session.SessionUser
import com.ims.app.ui.theme.NightBackground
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NightBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF6F7BFA).copy(alpha = 0.15f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .dismissKeyboardOnTap(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ─── HEADER ───
            item {
                HiFiTopBar(title = "Notice Board", showBack = true, onBack = onBack)
            }

            // ─── STATS BANNER ───
            item {
                HiFiCard(shape = RoundedCornerShape(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${viewModel.notices.size}",
                                color = Color(0xFF5E9CFA),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Notices", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${viewModel.notices.count { it.priority == NoticePriority.HIGH }}",
                                color = Color(0xFFF5575C),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Urgent", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${viewModel.smsAlerts.size}",
                                color = Color(0xFF3FD090),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text("SMS Sent", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // ─── POST NOTICE (Admin / Teacher only) ───
            if (canPost) {
                item {
                    HiFiCard(shape = RoundedCornerShape(16.dp)) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "📢  Post New Notice",
                                color = TextHigh,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            OutlinedTextField(
                                value = viewModel.title,
                                onValueChange = { viewModel.title = it },
                                label = { Text("Notice Title") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = viewModel.description,
                                onValueChange = { viewModel.description = it },
                                label = { Text("Description") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                maxLines = 5
                            )
                            OutlinedTextField(
                                value = viewModel.target,
                                onValueChange = { viewModel.target = it },
                                label = { Text("Target Audience (All / Students / Parents)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Text("Priority", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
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
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2D62FF),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Post Notice")
                            }
                        }
                    }
                }
            }

            // ─── STATUS MESSAGE ───
            if (viewModel.message.isNotBlank()) {
                item {
                    HiFiCard(
                        shape = RoundedCornerShape(12.dp),
                        containerColor = Color(0xFF1D4A38)
                    ) {
                        Text(
                            viewModel.message,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBDF5D5)
                        )
                    }
                }
            }

            // ─── NOTICES SECTION ───
            if (viewModel.notices.isNotEmpty()) {
                item {
                    Text(
                        "Announcements",
                        color = TextMuted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (viewModel.notices.isEmpty()) {
                item {
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Text(
                            "No notices posted yet.",
                            modifier = Modifier.padding(16.dp),
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            items(viewModel.notices, key = { it.id }) { notice ->
                NoticeCard(
                    notice = notice,
                    canDelete = canPost,
                    onDelete = { viewModel.deleteNotice(notice.id) }
                )
            }

            // ─── SMS NOTIFICATIONS SECTION ───
            if (viewModel.smsAlerts.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "SMS Notifications",
                        color = TextMuted,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                items(viewModel.smsAlerts, key = { it.id }) { alert ->
                    HiFiCard(shape = RoundedCornerShape(14.dp)) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("📩", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        when (alert.audience) {
                                            SmsAudience.ALL -> "All Students & Parents"
                                            SmsAudience.SINGLE_ROLL -> "Student ${alert.audienceValue}"
                                            SmsAudience.CATEGORY -> "Category ${alert.audienceValue}"
                                            SmsAudience.BATCH -> "Batch ${alert.audienceValue}"
                                        },
                                        color = TextHigh,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            Color(0xFF3FD090).copy(alpha = 0.15f),
                                            RoundedCornerShape(99.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "${alert.recipientsCount} sent",
                                        color = Color(0xFF3FD090),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                alert.message,
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                alert.sentOn,
                                color = TextMuted.copy(alpha = 0.6f),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun NoticeCard(
    notice: Notice,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val priorityColor = when (notice.priority) {
        NoticePriority.HIGH -> Color(0xFFF5575C)
        NoticePriority.MEDIUM -> Color(0xFFF3C845)
        NoticePriority.LOW -> Color(0xFF3FD090)
    }

    HiFiCard(shape = RoundedCornerShape(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Priority accent bar
            Box(
                modifier = Modifier
                    .height(120.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(priorityColor, priorityColor.copy(alpha = 0.3f))
                        ),
                        RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
                    )
                    .padding(horizontal = 3.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        notice.title,
                        color = TextHigh,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                priorityColor.copy(alpha = 0.15f),
                                RoundedCornerShape(99.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            notice.priority.name,
                            color = priorityColor,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    notice.description,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "By ${notice.postedBy}  ·  ${notice.postedOn}  ·  ${notice.target}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted.copy(alpha = 0.7f)
                    )
                    if (canDelete) {
                        TextButton(onClick = onDelete) {
                            Text(
                                "Delete",
                                color = Color(0xFFF5575C),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
