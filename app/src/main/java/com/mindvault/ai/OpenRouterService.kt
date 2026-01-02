package com.mindvault.ai

import com.mindvault.ai.models.OpenRouterRequest
import com.mindvault.ai.models.OpenRouterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * OpenRouter API Service Interface
 * Uses Anthropic-compatible Messages API endpoint
 * Base URL: https://openrouter.ai/api
 */
interface OpenRouterService {
    
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Header("Authorization") authorization: String,
        @Header("HTTP-Referer") httpReferer: String? = null,
        @Header("X-Title") xTitle: String? = null,
        @Body request: OpenRouterRequest
    ): Response<OpenRouterResponse>
}

