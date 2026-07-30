package com.durani.aipi.ui.screens.schedule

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.durani.aipi.domain.model.PostStatus
import com.durani.aipi.domain.model.Recurrence
import com.durani.aipi.domain.model.ScheduledPost
import com.durani.aipi.ui.components.GlassCard
import com.durani.aipi.ui.theme.NeonBlue
import com.durani.aipi.ui.theme.NeonPurple
import com.durani.aipi.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val queueList by viewModel.queue.collectAsState(initial = emptyList())
    val pagesList by viewModel.pages.collectAsState(initial = emptyList())

    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedPageId by remember { mutableStateOf(pagesList.firstOrNull()?.pageId ?: "") }
    var captionInput by remember { mutableStateOf("") }
    var hashtagsInput by remember { mutableStateOf("") }
    var delayHoursInput by remember { mutableStateOf("1") }
    var selectedRecurrence by remember { mutableStateOf(Recurrence.ONCE) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                com.durani.aipi.ui.components.DuraniHeaderBar(
                    subtitle = "Automated Daily Post Scheduler"
                )
            }

            // Daily Auto-Post Settings Card
            item {
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "🤖 Daily AI Auto-Pilot",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NeonPurple
                                )
                                Text(
                                    text = "Automatically generate & publish daily posts for your Facebook pages.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            }
                        }

                        if (pagesList.isEmpty()) {
                            Text(
                                text = "Connect a Facebook Page on the Dashboard to activate Daily Auto-Post.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonBlue
                            )
                        } else {
                            pagesList.forEach { page ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = page.pageName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = NeonBlue
                                            )
                                            Text(
                                                text = "Niche: ${page.autoPostNiche} • Time: ${page.autoPostTime}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                            )
                                        }

                                        Switch(
                                            checked = page.isAutoPostEnabled,
                                            onCheckedChange = { enabled ->
                                                viewModel.updatePageAutoPostSettings(
                                                    pageId = page.pageId,
                                                    enabled = enabled,
                                                    niche = page.autoPostNiche,
                                                    time = page.autoPostTime
                                                )
                                                Toast.makeText(
                                                    context,
                                                    if (enabled) "Daily Auto-Post Enabled!" else "Daily Auto-Post Disabled",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Scheduled Post Queue (${queueList.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (queueList.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = "No scheduled posts in queue. Tap '+' below to create your first scheduled post or auto-sequence.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                items(queueList, key = { it.id }) { post ->
                    ScheduledPostCard(
                        post = post,
                        onPublishNow = { viewModel.publishNow(post) },
                        onCancel = { viewModel.cancelPost(post.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = NeonPurple
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Scheduled Post", tint = MaterialTheme.colorScheme.onPrimary)
        }

        if (showCreateDialog) {
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = { Text("Schedule Facebook Post") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = captionInput,
                            onValueChange = { captionInput = it },
                            label = { Text("Post Caption / Content") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )

                        OutlinedTextField(
                            value = hashtagsInput,
                            onValueChange = { hashtagsInput = it },
                            label = { Text("Hashtags (e.g. #DuraniAI #Tech)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = delayHoursInput,
                            onValueChange = { delayHoursInput = it },
                            label = { Text("Publish Delay in Hours (e.g. 1, 24)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Recurrence:", style = MaterialTheme.typography.bodyMedium)
                            TextButton(
                                onClick = {
                                    selectedRecurrence = when (selectedRecurrence) {
                                        Recurrence.ONCE -> Recurrence.DAILY
                                        Recurrence.DAILY -> Recurrence.WEEKLY
                                        Recurrence.WEEKLY -> Recurrence.MONTHLY
                                        else -> Recurrence.ONCE
                                    }
                                }
                            ) {
                                Text(selectedRecurrence.name, color = NeonPurple)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = captionInput.isNotBlank(),
                        onClick = {
                            val targetPage = selectedPageId.ifBlank { pagesList.firstOrNull()?.pageId ?: "1092837482" }
                            val delay = delayHoursInput.toLongOrNull() ?: 1L
                            viewModel.createScheduledPost(
                                pageId = targetPage,
                                caption = captionInput,
                                hashtags = hashtagsInput,
                                mediaUri = null,
                                delayHours = delay,
                                recurrence = selectedRecurrence
                            )
                            showCreateDialog = false
                            captionInput = ""
                            hashtagsInput = ""
                        }
                    ) {
                        Text("Add to Schedule")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ScheduledPostCard(
    post: ScheduledPost,
    onPublishNow: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (post.status) {
                                PostStatus.PUBLISHED -> SuccessGreen.copy(alpha = 0.8f)
                                PostStatus.QUEUED -> NeonBlue.copy(alpha = 0.8f)
                                else -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = post.status.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Autorenew, contentDescription = "Recurrence", tint = NeonPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = post.recurrence.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (post.hashtags.isNotEmpty()) {
                Text(
                    text = post.hashtags.joinToString(" "),
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonBlue,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Target Page ID: ${post.pageId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )

                Row {
                    if (post.status == PostStatus.QUEUED) {
                        IconButton(onClick = onPublishNow) {
                            Icon(Icons.Default.Publish, contentDescription = "Publish Now", tint = SuccessGreen)
                        }
                    }
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

