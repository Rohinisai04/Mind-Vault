package com.mindvault.ai.models

import com.google.gson.annotations.SerializedName

/**
 * OpenRouter API Models - Compatible with Anthropic Messages API format
 * Based on: https://openrouter.ai/docs/guides/guides/claude-code-integration
 */

data class OpenRouterRequest(
    @SerializedName("model") val model: String,
    @SerializedName("messages") val messages: List<Message>,
    @SerializedName("max_tokens") val maxTokens: Int = 4096,
    @SerializedName("temperature") val temperature: Double = 0.7
)

data class Message(
    @SerializedName("role") val role: String, // "user" or "assistant" or "system"
    @SerializedName("content") val content: String
)

data class OpenRouterResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("choices") val choices: List<Choice>?,
    @SerializedName("error") val error: ErrorResponse?
)

data class Choice(
    @SerializedName("message") val message: Message?,
    @SerializedName("finish_reason") val finishReason: String?
)

data class ErrorResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("code") val code: Int?
)

