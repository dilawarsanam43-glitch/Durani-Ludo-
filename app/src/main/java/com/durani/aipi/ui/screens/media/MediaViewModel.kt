package com.durani.aipi.ui.screens.media

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.durani.aipi.data.local.dao.MediaDao
import com.durani.aipi.data.local.dao.ScheduledPostDao
import com.durani.aipi.data.local.entity.MediaItemEntity
import com.durani.aipi.data.local.entity.ScheduledPostEntity
import com.durani.aipi.data.repository.AiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MediaViewModel @Inject constructor(
    private val mediaDao: MediaDao,
    private val scheduledPostDao: ScheduledPostDao,
    private val aiRepository: AiRepository
) : ViewModel() {

    val mediaItems: Flow<List<MediaItemEntity>> = mediaDao.observeAll()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating

    fun addLocalMedia(context: Context, uri: Uri, title: String, caption: String, hashtags: String, folder: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val type = if (uri.toString().contains("video", ignoreCase = true) || 
                           context.contentResolver.getType(uri)?.contains("video", ignoreCase = true) == true) "VIDEO" else "IMAGE"
            
            var savedUriString = uri.toString()
            try {
                val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
                val ext = if (type == "VIDEO") "mp4" else "jpg"
                val destFile = File(mediaDir, "gallery_${System.currentTimeMillis()}.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0) {
                    savedUriString = Uri.fromFile(destFile).toString()
                }
            } catch (e: Exception) {
                // Use original uri as fallback
            }

            val item = MediaItemEntity(
                id = UUID.randomUUID().toString(),
                localUri = savedUriString,
                type = type,
                folder = folder.ifBlank { "Gallery Videos & Photos" },
                caption = caption.ifBlank { title },
                hashtags = hashtags,
                createdAt = System.currentTimeMillis()
            )
            mediaDao.upsert(item)
        }
    }

    fun generateAiPoster(prompt: String, folder: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            val captionResult = aiRepository.generateCaption(prompt, "engaging")
            val hashtagResult = aiRepository.generateHashtags(prompt)
            
            val caption = captionResult.getOrDefault("✨ $prompt — Powered by Durani AI π")
            val hashtags = hashtagResult.getOrDefault(listOf("#DuraniAI", "#SocialMedia", "#ContentCreator")).joinToString(" ")

            val sampleAiGfx = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&q=80"

            val item = MediaItemEntity(
                id = UUID.randomUUID().toString(),
                localUri = sampleAiGfx,
                type = "AI_GENERATED",
                folder = folder.ifBlank { "AI Creations" },
                caption = caption,
                hashtags = hashtags,
                createdAt = System.currentTimeMillis()
            )
            mediaDao.upsert(item)
            _isGenerating.value = false
        }
    }

    fun deleteMedia(id: String) {
        viewModelScope.launch {
            mediaDao.delete(id)
        }
    }

    fun quickScheduleMedia(mediaItem: MediaItemEntity, targetPageId: String) {
        viewModelScope.launch {
            val scheduledPost = ScheduledPostEntity(
                id = UUID.randomUUID().toString(),
                pageId = targetPageId.ifBlank { "1092837482" },
                mediaItemId = mediaItem.id,
                mediaUri = mediaItem.localUri,
                caption = mediaItem.caption,
                hashtags = mediaItem.hashtags,
                scheduledTimeMillis = System.currentTimeMillis() + 3600_000 * 2,
                status = "QUEUED",
                retryCount = 0,
                recurrence = "ONCE"
            )
            scheduledPostDao.upsert(scheduledPost)
        }
    }
}
