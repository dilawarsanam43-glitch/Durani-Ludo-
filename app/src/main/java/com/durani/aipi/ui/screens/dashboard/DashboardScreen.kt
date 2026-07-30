package com.durani.aipi.ui.screens.dashboard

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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.durani.aipi.data.local.entity.FacebookPageEntity
import com.durani.aipi.navigation.Screen
import com.durani.aipi.ui.components.GlassCard
import com.durani.aipi.ui.components.NeonButton
import com.durani.aipi.ui.theme.NeonBlue
import com.durani.aipi.ui.theme.NeonPurple

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val pagesList by viewModel.pagesList.collectAsState(initial = emptyList())

    var showQuickPostDialog by remember { mutableStateOf(false) }
    var quickPostPageId by remember { mutableStateOf("") }
    var quickPostText by remember { mutableStateOf("") }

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
                    subtitle = "Facebook Hub & AI Studio",
                    onSettingsClick = { onNavigate(Screen.Settings.route) }
                )
            }

            item {
                GlassCard {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Connected Pages (${pagesList.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = NeonPurple
                            )

                            OutlinedButton(
                                onClick = { onNavigate(Screen.Login.route) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Page", tint = NeonBlue)
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Add Page", color = NeonBlue)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        if (pagesList.isEmpty()) {
                            Text(
                                text = "No Facebook pages connected. Tap 'Add Page' or go to Login to connect your pages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            items(pagesList, key = { it.pageId }) { page ->
                PageItemCard(
                    page = page,
                    onPublishClick = {
                        quickPostPageId = page.pageId
                        showQuickPostDialog = true
                    },
                    onRemoveClick = {
                        viewModel.removePage(page.pageId)
                        Toast.makeText(context, "Removed page ${page.pageName}", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardActionCard(
                        icon = Icons.Default.Chat,
                        label = "AI Chat",
                        onClick = { onNavigate(Screen.Chat.route) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardActionCard(
                        icon = Icons.Default.Image,
                        label = "Media Library",
                        onClick = { onNavigate(Screen.Media.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DashboardActionCard(
                        icon = Icons.Default.Schedule,
                        label = "Auto-Schedule",
                        onClick = { onNavigate(Screen.Schedule.route) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardActionCard(
                        icon = Icons.Default.TrendingUp,
                        label = "Analytics",
                        onClick = { onNavigate(Screen.Analytics.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        if (showQuickPostDialog) {
            AlertDialog(
                onDismissRequest = { showQuickPostDialog = false },
                title = { Text("Instant Post to Page") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Publish a text update directly to your Facebook Page.")
                        OutlinedTextField(
                            value = quickPostText,
                            onValueChange = { quickPostText = it },
                            label = { Text("What's on your mind?") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = quickPostText.isNotBlank(),
                        onClick = {
                            viewModel.publishInstantPost(quickPostPageId, quickPostText)
                            Toast.makeText(context, "Published to Facebook Page!", Toast.LENGTH_SHORT).show()
                            showQuickPostDialog = false
                            quickPostText = ""
                        }
                    ) {
                        Text("Publish Now")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showQuickPostDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun PageItemCard(
    page: FacebookPageEntity,
    onPublishClick: () -> Unit,
    onRemoveClick: () -> Unit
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = page.pageName,
                        style = MaterialTheme.typography.titleLarge,
                        color = NeonBlue
                    )
                    Text(
                        text = "ID: ${page.pageId} • Category: ${page.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                IconButton(onClick = onRemoveClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove Page", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (page.isAutoPostEnabled) "🤖 Auto-Post ON (${page.autoPostNiche})" else "Auto-Post OFF",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (page.isAutoPostEnabled) NeonPurple else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )

                OutlinedButton(
                    onClick = onPublishClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Publish, contentDescription = "Publish", tint = NeonBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Post Now", color = NeonBlue, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun DashboardActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onClick) {
                Icon(icon, contentDescription = label, tint = NeonPurple, modifier = Modifier.padding(8.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
        }
    }
}
