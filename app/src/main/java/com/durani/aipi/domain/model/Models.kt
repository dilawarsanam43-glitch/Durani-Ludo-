package com.durani.aipi.domain.model

import kotlinx.serialization.Serializable

/** A Facebook Page the user manages and has granted publishing permission for. */
data class FacebookPageConnection(
    val pageId: String,
    val pageName: String,
    val pageAccessToken: String, // stored encrypted, never logged
    val profilePictureUrl: String?,
    val canPublish: Boolean
)

/**
 * Represents the user's personal Facebook profile connection.
 * Per Meta policy, personal profiles cannot be posted to automatically via API —
 * this is read-only / informational only (e.g. displaying the connected identity),
 * and [canAutoPost] is always false.
 */
data class FacebookProfileConnection(
    val profileId: String,
    val name: String,
    val profilePictureUrl: String?,
    val canAutoPost: Boolean = false
)

enum class MediaType { PHOTO, VIDEO, TEXT }

data class MediaItem(
    val id: String,
    val localUri: String,
    val type: MediaType,
    val folder: String = "Uncategorized",
    val caption: String = "",
    val hashtags: List<String> = emptyList(),
    val createdAt: Long
)

enum class PostStatus { DRAFT, QUEUED, SCHEDULED, PUBLISHING, PUBLISHED, FAILED }

data class ScheduledPost(
    val id: String,
    val pageId: String,
    val mediaItemId: String?,
    val mediaUri: String? = null,
    val caption: String,
    val hashtags: List<String>,
    val scheduledTimeMillis: Long,
    val status: PostStatus,
    val retryCount: Int = 0,
    val recurrence: Recurrence = Recurrence.NONE
)

enum class Recurrence { NONE, ONCE, DAILY, WEEKLY, MONTHLY }

data class ChatMessage(
    val id: String,
    val role: Role,
    val content: String,
    val timestamp: Long
) {
    enum class Role { USER, ASSISTANT }
}

@Serializable
data class PageInsights(
    val pageId: String,
    val reach: Long,
    val engagement: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val periodLabel: String
)

data class AiRecommendation(
    val title: String,
    val description: String
)
