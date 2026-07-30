package com.durani.aipi.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.durani.aipi.data.local.entity.CachedInsightsEntity
import com.durani.aipi.data.local.entity.ChatMessageEntity
import com.durani.aipi.data.local.entity.FacebookPageEntity
import com.durani.aipi.data.local.entity.MediaItemEntity
import com.durani.aipi.data.local.entity.ScheduledPostEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FacebookPageDao {
    @Query("SELECT * FROM facebook_pages ORDER BY pageName ASC")
    fun observeAllPages(): Flow<List<FacebookPageEntity>>

    @Query("SELECT * FROM facebook_pages")
    suspend fun getAllPages(): List<FacebookPageEntity>

    @Query("SELECT * FROM facebook_pages WHERE pageId = :pageId LIMIT 1")
    suspend fun getPageById(pageId: String): FacebookPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPage(page: FacebookPageEntity)

    @Query("DELETE FROM facebook_pages WHERE pageId = :pageId")
    suspend fun deletePage(pageId: String)

    @Query("UPDATE facebook_pages SET isAutoPostEnabled = :enabled, autoPostNiche = :niche, autoPostTime = :time WHERE pageId = :pageId")
    suspend fun updateAutoPostSettings(pageId: String, enabled: Boolean, niche: String, time: String)
}

@Dao
interface MediaDao {
    @Query("SELECT * FROM media_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE folder = :folder ORDER BY createdAt DESC")
    fun observeByFolder(folder: String): Flow<List<MediaItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MediaItemEntity)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ScheduledPostDao {
    @Query("SELECT * FROM scheduled_posts ORDER BY scheduledTimeMillis ASC")
    fun observeAll(): Flow<List<ScheduledPostEntity>>

    @Query("SELECT * FROM scheduled_posts WHERE status = :status ORDER BY scheduledTimeMillis ASC")
    suspend fun getByStatus(status: String): List<ScheduledPostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(post: ScheduledPostEntity)

    @Query("UPDATE scheduled_posts SET status = :status, retryCount = :retryCount WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, retryCount: Int)

    @Query("DELETE FROM scheduled_posts WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clear()
}

@Dao
interface InsightsDao {
    @Query("SELECT * FROM cached_insights WHERE pageId = :pageId")
    suspend fun get(pageId: String): CachedInsightsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CachedInsightsEntity)
}

