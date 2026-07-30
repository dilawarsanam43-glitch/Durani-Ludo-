package com.durani.aipi.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Thin wrapper over Facebook's official Graph API (https://graph.facebook.com).
 * Every call here corresponds to a documented, publicly available Graph API endpoint —
 * no private/internal endpoints, no scraping, no bypassing of rate limits.
 * Base URL should be configured to https://graph.facebook.com/v19.0/ (or current version).
 */
interface FacebookGraphApiService {

    @GET("me/accounts")
    suspend fun getManagedPages(@Query("access_token") userAccessToken: String): PagesResponse

    @GET("{pageId}/insights")
    suspend fun getPageInsights(
        @Path("pageId") pageId: String,
        @Query("metric") metrics: String, // e.g. "page_impressions,page_engaged_users"
        @Query("access_token") pageAccessToken: String
    ): InsightsResponse

    @POST("{pageId}/feed")
    suspend fun publishTextPost(
        @Path("pageId") pageId: String,
        @Body body: TextPostRequest
    ): PublishResponse

    @POST("{pageId}/photos")
    suspend fun publishPhoto(
        @Path("pageId") pageId: String,
        @Body body: PhotoPostRequest
    ): PublishResponse

    @POST("{pageId}/videos")
    suspend fun publishVideo(
        @Path("pageId") pageId: String,
        @Body body: VideoPostRequest
    ): PublishResponse
}

/** Backend service that fronts the AI content-generation model (captions, hashtags, etc). */
interface AiContentApiService {
    @POST("v1/generate/caption")
    suspend fun generateCaption(@Body request: AiPromptRequest): AiTextResponse

    @POST("v1/generate/hashtags")
    suspend fun generateHashtags(@Body request: AiPromptRequest): AiTextListResponse

    @POST("v1/generate/rewrite")
    suspend fun rewritePost(@Body request: AiPromptRequest): AiTextResponse

    @POST("v1/generate/translate")
    suspend fun translatePost(@Body request: AiTranslateRequest): AiTextResponse

    @POST("v1/generate/ideas")
    suspend fun generateIdeas(@Body request: AiPromptRequest): AiTextListResponse

    @POST("v1/generate/image-description")
    suspend fun generateImageDescription(@Body request: AiImageRequest): AiTextResponse

    @POST("v1/generate/video-title")
    suspend fun generateVideoTitle(@Body request: AiPromptRequest): AiTextResponse

    @POST("v1/generate/seo-post")
    suspend fun generateSeoPost(@Body request: AiPromptRequest): AiTextResponse

    @POST("v1/chat")
    suspend fun chat(@Body request: AiChatRequest): AiChatResponse

    @POST("v1/recommendations")
    suspend fun getRecommendations(@Body request: AiInsightsRequest): AiRecommendationsResponse
}

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiGenerateContentRequest
    ): GeminiGenerateContentResponse
}

@Serializable
data class GeminiGenerateContentRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@Serializable
data class GeminiContent(
    val parts: List<GeminiPart>
)

@Serializable
data class GeminiPart(
    val text: String? = null
)

@Serializable
data class GeminiGenerateContentResponse(
    val candidates: List<GeminiCandidate>? = null
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null
)

@Serializable data class PagesResponse(val data: List<PageDto> = emptyList())
@Serializable data class PageDto(val id: String, val name: String, val access_token: String, val picture: PicWrapper? = null)
@Serializable data class PicWrapper(val data: PicData)
@Serializable data class PicData(val url: String)

@Serializable data class InsightsResponse(val data: List<InsightMetricDto> = emptyList())
@Serializable data class InsightMetricDto(val name: String, val values: List<InsightValueDto>)
@Serializable data class InsightValueDto(val value: Long)

@Serializable data class TextPostRequest(val message: String, val access_token: String)
@Serializable data class PhotoPostRequest(val url: String, val caption: String, val access_token: String)
@Serializable data class VideoPostRequest(val file_url: String, val description: String, val access_token: String)
@Serializable data class PublishResponse(val id: String)

@Serializable data class AiPromptRequest(val topic: String, val tone: String = "engaging", val language: String = "en")
@Serializable data class AiTranslateRequest(val text: String, val targetLanguage: String)
@Serializable data class AiImageRequest(val imageUrl: String)
@Serializable data class AiChatRequest(val message: String, val conversationId: String)
@Serializable data class AiInsightsRequest(val pageId: String)

@Serializable data class AiTextResponse(val text: String)
@Serializable data class AiTextListResponse(val items: List<String>)
@Serializable data class AiChatResponse(val reply: String, val suggestedAction: AiSuggestedAction? = null)
@Serializable data class AiSuggestedAction(val type: String, val payload: String)
@Serializable data class AiRecommendationsResponse(val recommendations: List<AiRecommendationDto>)
@Serializable data class AiRecommendationDto(val title: String, val description: String)
