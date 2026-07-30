package com.durani.aipi.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.durani.aipi.data.local.dao.MediaDao
import com.durani.aipi.data.repository.AiRepository
import com.durani.aipi.data.repository.FacebookRepository
import com.durani.aipi.data.repository.ScheduleRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull

private const val MAX_RETRIES = 3

@HiltWorker
class PostPublishWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val scheduleRepository: ScheduleRepository,
    private val facebookRepository: FacebookRepository,
    private val aiRepository: AiRepository,
    private val mediaDao: MediaDao
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // 1. Process due scheduled posts
        val duePosts = scheduleRepository.getDuePosts()
            .filter { it.scheduledTimeMillis <= System.currentTimeMillis() }

        var anyFailure = false

        for (post in duePosts) {
            val fullText = if (post.hashtags.isNotEmpty()) {
                "${post.caption}\n\n${post.hashtags.joinToString(" ")}"
            } else post.caption

            val publishResult = if (!post.mediaUri.isNullOrBlank()) {
                if (post.mediaUri.contains("video", ignoreCase = true) || post.mediaUri.endsWith(".mp4", ignoreCase = true)) {
                    facebookRepository.publishVideo(post.pageId, post.mediaUri, fullText)
                } else {
                    facebookRepository.publishPhoto(post.pageId, post.mediaUri, fullText)
                }
            } else {
                facebookRepository.publishText(post.pageId, fullText)
            }

            if (publishResult.isSuccess) {
                scheduleRepository.markPublished(post.id)
            } else {
                anyFailure = true
                if (post.retryCount < MAX_RETRIES) {
                    scheduleRepository.markFailedAndRetry(post.id, post.retryCount + 1)
                }
            }
        }

        // 2. Process Daily Auto-Post for pages with auto-post enabled
        val allPages = facebookRepository.getAllPages()
        val mediaList = mediaDao.observeAll().firstOrNull() ?: emptyList()

        for (page in allPages) {
            if (page.isAutoPostEnabled) {
                val captionRes = aiRepository.generateCaption(page.autoPostNiche, "engaging")
                val hashtagRes = aiRepository.generateHashtags(page.autoPostNiche)
                val aiCaption = captionRes.getOrDefault("✨ Daily Insights on ${page.autoPostNiche}")
                val aiHashtags = hashtagRes.getOrDefault(listOf("#DailyUpdate", "#DuraniAI", "#FacebookPage")).joinToString(" ")
                val postMessage = "$aiCaption\n\n$aiHashtags"

                // Pick next gallery media item if present
                val availableMedia = mediaList.firstOrNull()
                if (availableMedia != null && availableMedia.localUri.isNotBlank()) {
                    val isVideo = availableMedia.type == "VIDEO" || availableMedia.localUri.contains("video", ignoreCase = true) || availableMedia.localUri.endsWith(".mp4", ignoreCase = true)
                    val fullCaption = if (availableMedia.caption.isNotBlank()) "${availableMedia.caption}\n\n$postMessage" else postMessage
                    if (isVideo) {
                        facebookRepository.publishVideo(page.pageId, availableMedia.localUri, fullCaption)
                    } else {
                        facebookRepository.publishPhoto(page.pageId, availableMedia.localUri, fullCaption)
                    }
                } else {
                    // Fallback to text auto-post with AI generated caption
                    facebookRepository.publishText(page.pageId, postMessage)
                }
            }
        }

        return if (anyFailure) Result.retry() else Result.success()
    }
}

/** Receives silent/data FCM messages used to nudge publish checks and deliver status pushes. */
class PostPublishFcmService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }
}
