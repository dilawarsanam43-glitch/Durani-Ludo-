package com.durani.aipi.di

import android.content.Context
import androidx.room.Room
import com.durani.aipi.data.local.AppDatabase
import com.durani.aipi.data.local.dao.ChatDao
import com.durani.aipi.data.local.dao.InsightsDao
import com.durani.aipi.data.local.dao.MediaDao
import com.durani.aipi.data.local.dao.ScheduledPostDao
import com.durani.aipi.data.remote.AiContentApiService
import com.durani.aipi.data.remote.FacebookGraphApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Named
import javax.inject.Singleton
import okhttp3.MediaType.Companion.toMediaType

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val FACEBOOK_GRAPH_BASE_URL = "https://graph.facebook.com/v19.0/"
    private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"

    private val json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC // never log request/response bodies containing tokens
        }
        return OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    @Provides
    @Singleton
    @Named("facebook")
    fun provideFacebookRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(FACEBOOK_GRAPH_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    @Named("gemini")
    fun provideGeminiRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(GEMINI_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideFacebookApiService(@Named("facebook") retrofit: Retrofit): FacebookGraphApiService =
        retrofit.create(FacebookGraphApiService::class.java)

    @Provides
    @Singleton
    fun provideGeminiApiService(@Named("gemini") retrofit: Retrofit): com.durani.aipi.data.remote.GeminiApiService =
        retrofit.create(com.durani.aipi.data.remote.GeminiApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideFacebookPageDao(db: AppDatabase): com.durani.aipi.data.local.dao.FacebookPageDao = db.facebookPageDao()
    @Provides fun provideMediaDao(db: AppDatabase): MediaDao = db.mediaDao()
    @Provides fun provideScheduledPostDao(db: AppDatabase): ScheduledPostDao = db.scheduledPostDao()
    @Provides fun provideChatDao(db: AppDatabase): ChatDao = db.chatDao()
    @Provides fun provideInsightsDao(db: AppDatabase): InsightsDao = db.insightsDao()
}
