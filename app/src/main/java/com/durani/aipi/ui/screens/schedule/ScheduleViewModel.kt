package com.durani.aipi.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.durani.aipi.data.local.entity.FacebookPageEntity
import com.durani.aipi.data.local.entity.ScheduledPostEntity
import com.durani.aipi.data.repository.FacebookRepository
import com.durani.aipi.data.repository.ScheduleRepository
import com.durani.aipi.domain.model.PostStatus
import com.durani.aipi.domain.model.Recurrence
import com.durani.aipi.domain.model.ScheduledPost
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
    private val facebookRepository: FacebookRepository
) : ViewModel() {

    val queue: Flow<List<ScheduledPost>> = scheduleRepository.observeQueue()
    val pages: Flow<List<FacebookPageEntity>> = facebookRepository.observeAllPages()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing

    fun createScheduledPost(
        pageId: String,
        caption: String,
        hashtags: String,
        mediaUri: String?,
        delayHours: Long,
        recurrence: Recurrence
    ) {
        viewModelScope.launch {
            val post = ScheduledPost(
                id = UUID.randomUUID().toString(),
                pageId = pageId,
                mediaItemId = null,
                caption = caption,
                hashtags = if (hashtags.isBlank()) emptyList() else hashtags.split(" "),
                scheduledTimeMillis = System.currentTimeMillis() + (delayHours * 3600_000),
                status = PostStatus.QUEUED,
                retryCount = 0,
                recurrence = recurrence
            )
            scheduleRepository.schedulePost(post)
        }
    }

    fun updatePageAutoPostSettings(pageId: String, enabled: Boolean, niche: String, time: String) {
        viewModelScope.launch {
            facebookRepository.updateAutoPostSettings(pageId, enabled, niche, time)
        }
    }

    fun publishNow(post: ScheduledPost) {
        viewModelScope.launch {
            _isPublishing.value = true
            val result = facebookRepository.publishText(post.pageId, "${post.caption}\n\n${post.hashtags.joinToString(" ")}")
            if (result.isSuccess) {
                scheduleRepository.markPublished(post.id)
            }
            _isPublishing.value = false
        }
    }

    fun cancelPost(id: String) {
        viewModelScope.launch {
            scheduleRepository.cancel(id)
        }
    }
}
