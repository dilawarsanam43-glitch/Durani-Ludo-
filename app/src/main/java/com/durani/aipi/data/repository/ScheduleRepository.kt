package com.durani.aipi.data.repository

import com.durani.aipi.data.local.dao.ScheduledPostDao
import com.durani.aipi.data.local.entity.ScheduledPostEntity
import com.durani.aipi.domain.model.PostStatus
import com.durani.aipi.domain.model.Recurrence
import com.durani.aipi.domain.model.ScheduledPost
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepository @Inject constructor(
    private val dao: ScheduledPostDao
) {
    fun observeQueue(): Flow<List<ScheduledPost>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun schedulePost(post: ScheduledPost) {
        dao.upsert(post.toEntity())
    }

    suspend fun markPublished(id: String) = dao.updateStatus(id, PostStatus.PUBLISHED.name, 0)

    suspend fun markFailedAndRetry(id: String, retryCount: Int) =
        dao.updateStatus(id, PostStatus.QUEUED.name, retryCount)

    suspend fun getDuePosts(): List<ScheduledPost> =
        dao.getByStatus(PostStatus.SCHEDULED.name).map { it.toDomain() }

    suspend fun cancel(id: String) = dao.delete(id)
}

private fun ScheduledPostEntity.toDomain() = ScheduledPost(
    id = id,
    pageId = pageId,
    mediaItemId = mediaItemId,
    mediaUri = mediaUri,
    caption = caption,
    hashtags = if (hashtags.isBlank()) emptyList() else hashtags.split(","),
    scheduledTimeMillis = scheduledTimeMillis,
    status = PostStatus.valueOf(status),
    retryCount = retryCount,
    recurrence = Recurrence.valueOf(recurrence)
)

private fun ScheduledPost.toEntity() = ScheduledPostEntity(
    id = id,
    pageId = pageId,
    mediaItemId = mediaItemId,
    mediaUri = mediaUri,
    caption = caption,
    hashtags = hashtags.joinToString(","),
    scheduledTimeMillis = scheduledTimeMillis,
    status = status.name,
    retryCount = retryCount,
    recurrence = recurrence.name
)
