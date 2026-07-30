package com.durani.aipi.ui.screens.media

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.durani.aipi.data.local.entity.MediaItemEntity
import com.durani.aipi.ui.components.GlassCard
import com.durani.aipi.ui.components.NeonButton
import com.durani.aipi.ui.theme.NeonBlue
import com.durani.aipi.ui.theme.NeonPurple

@Composable
fun MediaScreen(
    viewModel: MediaViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val mediaList by viewModel.mediaItems.collectAsState(initial = emptyList())
    val isGenerating by viewModel.isGenerating.collectAsState()

    var showAiDialog by remember { mutableStateOf(false) }
    var aiPromptInput by remember { mutableStateOf("") }
    var showUploadDetailsDialog by remember { mutableStateOf(false) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var mediaTitle by remember { mutableStateOf("") }
    var mediaCaption by remember { mutableStateOf("") }
    var mediaHashtags by remember { mutableStateOf("") }

    // System photo picker
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            showUploadDetailsDialog = true
        }
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.durani.aipi.ui.components.DuraniHeaderBar(
                        subtitle = "Gallery & Auto-Post Media Queue",
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedButton(
                        onClick = { showAiDialog = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = NeonPurple)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("AI Poster", color = NeonPurple)
                    }
                }
            }

            item {
                GlassCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Media Assets & Content Studio",
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonBlue
                        )
                        Text(
                            text = "Pick photos & videos from your phone or generate AI posters to publish or schedule for your Facebook Pages.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            if (mediaList.isEmpty()) {
                item {
                    GlassCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Your Media Library is Empty",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap '+' below to add photos/videos from gallery or generate AI posters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            } else {
                items(mediaList, key = { it.id }) { item ->
                    MediaCard(
                        item = item,
                        onDelete = { viewModel.deleteMedia(item.id) },
                        onSchedule = {
                            viewModel.quickScheduleMedia(item, "")
                            Toast.makeText(context, "Added to Scheduled Queue!", Toast.LENGTH_SHORT).show()
                        },
                        onCopyCaption = {
                            clipboardManager.setText(AnnotatedString("${item.caption}\n\n${item.hashtags}"))
                            Toast.makeText(context, "Caption copied!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        FloatingActionButton(
            onClick = { pickerLauncher.launch("*/*") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = NeonBlue
        ) {
            Icon(Icons.Default.Add, contentDescription = "Upload", tint = MaterialTheme.colorScheme.background)
        }

        if (showUploadDetailsDialog && selectedUri != null) {
            AlertDialog(
                onDismissRequest = { showUploadDetailsDialog = false },
                title = { Text("Add Media Details") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = mediaTitle,
                            onValueChange = { mediaTitle = it },
                            label = { Text("Title / Short Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mediaCaption,
                            onValueChange = { mediaCaption = it },
                            label = { Text("Post Caption") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = mediaHashtags,
                            onValueChange = { mediaHashtags = it },
                            label = { Text("Hashtags (e.g. #DuraniAI #Tech)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedUri?.let { uri ->
                                viewModel.addLocalMedia(context, uri, mediaTitle, mediaCaption, mediaHashtags, "Gallery")
                            }
                            showUploadDetailsDialog = false
                            selectedUri = null
                        }
                    ) {
                        Text("Save Media")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showUploadDetailsDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showAiDialog) {
            AlertDialog(
                onDismissRequest = { showAiDialog = false },
                title = { Text("Generate AI Poster & Content") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Describe your post topic or niche and Durani AI will create artwork, caption, and hashtags.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = aiPromptInput,
                            onValueChange = { aiPromptInput = it },
                            label = { Text("Topic (e.g. Motivational Monday, Tech Product)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isGenerating) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = NeonPurple)
                                Text("Durani AI is crafting content...")
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !isGenerating && aiPromptInput.isNotBlank(),
                        onClick = {
                            viewModel.generateAiPoster(aiPromptInput, "AI Studio")
                            showAiDialog = false
                            aiPromptInput = ""
                        }
                    ) {
                        Text("Generate AI Media")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAiDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun MediaCard(
    item: MediaItemEntity,
    onDelete: () -> Unit,
    onSchedule: () -> Unit,
    onCopyCaption: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (item.localUri.startsWith("http") || item.localUri.startsWith("content")) {
                    AsyncImage(
                        model = item.localUri,
                        contentDescription = item.caption,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = if (item.type == "VIDEO") Icons.Default.Videocam else Icons.Default.Image,
                        contentDescription = item.type,
                        tint = NeonBlue,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonPurple.copy(alpha = 0.8f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = item.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.caption.ifBlank { "Untitled Media Item" },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (item.hashtags.isNotBlank()) {
                Text(
                    text = item.hashtags,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonBlue,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCopyCaption) {
                    Text("Copy Caption", style = MaterialTheme.typography.labelSmall)
                }

                Row {
                    IconButton(onClick = onSchedule) {
                        Icon(Icons.Default.Schedule, contentDescription = "Schedule", tint = NeonPurple)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

