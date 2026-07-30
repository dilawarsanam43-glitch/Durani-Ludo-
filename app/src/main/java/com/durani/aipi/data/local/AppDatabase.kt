package com.durani.aipi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.durani.aipi.data.local.dao.ChatDao
import com.durani.aipi.data.local.dao.FacebookPageDao
import com.durani.aipi.data.local.dao.InsightsDao
import com.durani.aipi.data.local.dao.MediaDao
import com.durani.aipi.data.local.dao.ScheduledPostDao
import com.durani.aipi.data.local.entity.CachedInsightsEntity
import com.durani.aipi.data.local.entity.ChatMessageEntity
import com.durani.aipi.data.local.entity.FacebookPageEntity
import com.durani.aipi.data.local.entity.MediaItemEntity
import com.durani.aipi.data.local.entity.ScheduledPostEntity

@Database(
    entities = [
        FacebookPageEntity::class,
        MediaItemEntity::class,
        ScheduledPostEntity::class,
        ChatMessageEntity::class,
        CachedInsightsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun facebookPageDao(): FacebookPageDao
    abstract fun mediaDao(): MediaDao
    abstract fun scheduledPostDao(): ScheduledPostDao
    abstract fun chatDao(): ChatDao
    abstract fun insightsDao(): InsightsDao

    companion object {
        const val DATABASE_NAME = "durani_ai_pi.db"
    }
}

