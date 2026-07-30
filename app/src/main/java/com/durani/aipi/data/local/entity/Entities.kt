package com.durani.aipi.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "facebook_pages")
data class FacebookPageEntity(
    @PrimaryKey val pageId: String,
    val pageName: String,
    val pageAccessToken: String,
    val category: String = "General Page",
    val isAutoPostEnabled: Boolean = false,
    val autoPostNiche: String = "Motivational Quotes",
    val autoPostTime: String = "09:00",
    val avatarUrl: String? = null,
    val isDefault: Boolean = false
)

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey val id: String,
    val localUri: String,
    val type: String,
    val folder: String,
    val caption: String,
    val hashtags: String, // comma-separated
    val createdAt: Long
)

@Entity(tableName = "scheduled_posts")
data class ScheduledPostEntity(
    @PrimaryKey val id: String,
    val pageId: String,
    val mediaItemId: String?,
    val mediaUri: String? = null,
    val caption: String,
    val hashtags: String,
    val scheduledTimeMillis: Long,
    val status: String,
    val retryCount: Int,
    val recurrence: String
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val role: String,
    val content: String,
    val timestamp: Long
)

@Entity(tableName = "cached_insights")
data class CachedInsightsEntity(
    @PrimaryKey val pageId: String,
    val reach: Long,
    val engagement: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val periodLabel: String,
    val fetchedAt: Long
)

