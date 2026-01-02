package com.mindvault.ai

import android.content.Context
import android.util.Log
import com.mindvault.ai.models.Message
import com.mindvault.ai.models.OpenRouterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/**
 * OpenRouter AI Engine - Production-ready implementation
 * Replaces LocalAIEngine with OpenRouter API integration
 * 
 * Uses OpenRouter's Anthropic-compatible API endpoint
 * Base URL: https://openrouter.ai/api
 * 
 * API Key should be set in local.properties as: OPENROUTER_API_KEY=your_key_here
 */
class OpenRouterAIEngine(private val context: Context) {
    
    private val service = OpenRouterClient.getService(context)
    private val apiKey = ApiKeyManager.getApiKey(context)
    private val defaultModel = OpenRouterClient.getDefaultModel()
    
    companion object {
        private const val TAG = "OpenRouterAIEngine"
    }
    
    /**
     * Analyze journal entry and provide mood insights
     */
    suspend fun analyzeJournalEntry(entry: String): String = withContext(Dispatchers.IO) {
        if (apiKey.isNullOrBlank()) {
            return@withContext getFallbackJournalAnalysis(entry)
        }
        
        val systemPrompt = """You are a privacy-first mental health AI assistant. Analyze the following journal entry and provide:
1. Mood assessment (Very Positive, Positive, Neutral, Negative, Very Negative)
2. Sentiment score (1-10)
3. Key themes detected
4. Helpful insights and recommendations

Keep the response concise, empathetic, and actionable. Format it clearly with emojis."""
        
        val userPrompt = "Analyze this journal entry:\n\n$entry"
        
        try {
            val response = callOpenRouter(
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                maxTokens = 500
            )
            
            if (response.isNullOrBlank()) {
                getFallbackJournalAnalysis(entry)
            } else {
                "✨ AI Analysis (OpenRouter)\n\n$response"
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing journal entry", e)
            getFallbackJournalAnalysis(entry)
        }
    }
    
    /**
     * Categorize transaction from description
     */
    suspend fun categorizeTransaction(text: String): TransactionCategory = withContext(Dispatchers.IO) {
        if (apiKey.isNullOrBlank()) {
            return@withContext getFallbackCategory(text)
        }
        
        val systemPrompt = """You are a financial AI assistant. Categorize the following transaction description into one of these categories:
- Transportation (🚗)
- Food & Dining (🍔)
- Shopping (🛍️)
- Entertainment (🎬)
- Utilities (💡)
- Healthcare (⚕️)
- Income (💰)
- Other (📝)

Respond with ONLY the category name and emoji in format: "CategoryName 🚗" """
        
        try {
            val response = callOpenRouter(
                systemPrompt = systemPrompt,
                userPrompt = "Categorize: $text",
                maxTokens = 50,
                temperature = 0.3
            )
            
            if (response.isNullOrBlank()) {
                getFallbackCategory(text)
            } else {
                parseCategory(response)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error categorizing transaction", e)
            getFallbackCategory(text)
        }
    }
    
    /**
     * Generate chat response with conversation history
     */
    suspend fun generateChatResponse(message: String, history: List<String>): String = withContext(Dispatchers.IO) {
        if (apiKey.isNullOrBlank()) {
            return@withContext getFallbackChatResponse(message)
        }
        
        val systemPrompt = """You are a privacy-first AI assistant for MindVault app. 
You help users with:
- Journaling and mood analysis
- Financial tracking and categorization
- General questions about the app

Keep responses friendly, concise, and helpful. Use emojis appropriately. Remember that all data is processed securely."""
        
        val messages = mutableListOf<Message>()
        messages.add(Message("system", systemPrompt))
        
        // Add conversation history (alternating user/assistant)
        history.forEachIndexed { index, msg ->
            val role = if (index % 2 == 0) "user" else "assistant"
            messages.add(Message(role, msg))
        }
        
        // Add current user message
        messages.add(Message("user", message))
        
        try {
            val response = callOpenRouter(
                messages = messages,
                maxTokens = 500
            )
            
            if (response.isNullOrBlank()) {
                getFallbackChatResponse(message)
            } else {
                response
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating chat response", e)
            getFallbackChatResponse(message)
        }
    }
    
    /**
     * Core method to call OpenRouter API
     */
    private suspend fun callOpenRouter(
        systemPrompt: String? = null,
        userPrompt: String? = null,
        messages: List<Message>? = null,
        maxTokens: Int = 500,
        temperature: Double = 0.7
    ): String? {
        if (apiKey.isNullOrBlank()) {
            throw IllegalStateException("OpenRouter API key not configured")
        }
        
        val requestMessages = mutableListOf<Message>()
        
        if (systemPrompt != null) {
            requestMessages.add(Message("system", systemPrompt))
        }
        
        if (messages != null) {
            requestMessages.addAll(messages)
        } else if (userPrompt != null) {
            requestMessages.add(Message("user", userPrompt))
        }
        
        val request = OpenRouterRequest(
            model = defaultModel,
            messages = requestMessages,
            maxTokens = maxTokens,
            temperature = temperature
        )
        
        try {
            val response = service.chatCompletion(
                authorization = "Bearer $apiKey",
                request = request
            )
            
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.error != null) {
                    Log.e(TAG, "OpenRouter API error: ${body.error.message}")
                    return null
                }
                
                val content = body?.choices?.firstOrNull()?.message?.content
                return content?.trim()
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "OpenRouter API error: ${response.code()} - $errorBody")
                
                when (response.code()) {
                    401 -> throw IOException("Invalid API key. Please check your OpenRouter API key.")
                    429 -> throw IOException("Rate limit exceeded. Please try again later.")
                    500, 502, 503 -> throw IOException("OpenRouter service temporarily unavailable. Please try again.")
                    else -> throw IOException("API request failed: ${response.code()}")
                }
            }
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP exception", e)
            throw IOException("Network error: ${e.message}")
        } catch (e: IOException) {
            Log.e(TAG, "IO exception", e)
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error", e)
            throw IOException("Unexpected error: ${e.message}")
        }
    }
    
    /**
     * Fallback methods when API is unavailable
     */
    private fun getFallbackJournalAnalysis(entry: String): String {
        val sentiment = analyzeSentiment(entry)
        val keywords = extractKeywords(entry)
        
        return buildString {
            append("✨ AI Analysis (Fallback Mode)\n\n")
            append("Mood: ${sentiment.mood}\n")
            append("Sentiment Score: ${sentiment.score}/10\n\n")
            
            if (keywords.isNotEmpty()) {
                append("Key Themes: ${keywords.joinToString(", ")}\n\n")
            }
            
            append("Insights:\n")
            append(generateInsights(sentiment, keywords))
            append("\n\n⚠️ Note: Configure OpenRouter API key for enhanced AI analysis")
        }
    }
    
    private fun getFallbackCategory(text: String): TransactionCategory {
        val lower = text.lowercase()
        
        return when {
            lower.contains("uber") || lower.contains("ola") || lower.contains("transport") -> 
                TransactionCategory("Transportation", "🚗")
            lower.contains("swiggy") || lower.contains("zomato") || lower.contains("restaurant") -> 
                TransactionCategory("Food & Dining", "🍔")
            lower.contains("amazon") || lower.contains("flipkart") || lower.contains("shopping") -> 
                TransactionCategory("Shopping", "🛍️")
            lower.contains("netflix") || lower.contains("spotify") || lower.contains("subscription") -> 
                TransactionCategory("Entertainment", "🎬")
            lower.contains("electricity") || lower.contains("water") || lower.contains("rent") -> 
                TransactionCategory("Utilities", "💡")
            lower.contains("medical") || lower.contains("pharmacy") || lower.contains("hospital") -> 
                TransactionCategory("Healthcare", "⚕️")
            lower.contains("salary") || lower.contains("credited") -> 
                TransactionCategory("Income", "💰")
            else -> TransactionCategory("Other", "📝")
        }
    }
    
    private fun getFallbackChatResponse(message: String): String {
        val lower = message.lowercase()
        
        return when {
            lower.contains("hello") || lower.contains("hi") -> 
                "Hey there! 👋 I'm your privacy-first AI assistant powered by OpenRouter. How can I help you today?"
            
            lower.contains("api") || lower.contains("key") -> 
                "To use full AI features, please configure your OpenRouter API key in local.properties as: OPENROUTER_API_KEY=your_key_here"
            
            lower.contains("privacy") || lower.contains("secure") -> 
                "Your privacy is important! While using OpenRouter API, your data is processed securely. For maximum privacy, ensure you trust OpenRouter's privacy policy."
            
            else -> 
                "I'm here to help! Configure your OpenRouter API key for enhanced AI capabilities. Currently running in fallback mode."
        }
    }
    
    private fun parseCategory(response: String): TransactionCategory {
        val trimmed = response.trim()
        val parts = trimmed.split(" ")
        if (parts.size >= 2) {
            val emoji = parts.last()
            val name = parts.dropLast(1).joinToString(" ")
            return TransactionCategory(name, emoji)
        }
        return TransactionCategory("Other", "📝")
    }
    
    // Fallback sentiment analysis (same as LocalAIEngine)
    private fun analyzeSentiment(text: String): Sentiment {
        val positive = listOf("happy", "great", "awesome", "wonderful", "excited", "love", "joy", "peaceful", "grateful", "blessed")
        val negative = listOf("sad", "angry", "frustrated", "tired", "anxious", "worried", "stressed", "upset", "bad", "hate")
        
        val lower = text.lowercase()
        var score = 5.0
        
        positive.forEach { if (lower.contains(it)) score += 0.5 }
        negative.forEach { if (lower.contains(it)) score -= 0.5 }
        
        score = score.coerceIn(1.0, 10.0)
        
        val mood = when {
            score >= 7.5 -> "Very Positive 😊"
            score >= 6.0 -> "Positive 🙂"
            score >= 4.5 -> "Neutral 😐"
            score >= 3.0 -> "Negative 😔"
            else -> "Very Negative 😢"
        }
        
        return Sentiment(mood, score)
    }
    
    private fun extractKeywords(text: String): List<String> {
        val keywords = mutableSetOf<String>()
        val lower = text.lowercase()
        
        val themes = mapOf(
            "work" to listOf("work", "job", "office", "meeting", "project", "deadline"),
            "relationships" to listOf("friend", "family", "relationship", "love", "partner"),
            "health" to listOf("health", "exercise", "workout", "sleep", "tired", "energy"),
            "stress" to listOf("stress", "anxiety", "worried", "pressure", "overwhelmed"),
            "achievement" to listOf("achievement", "success", "accomplished", "proud", "goal")
        )
        
        themes.forEach { (theme, words) ->
            if (words.any { lower.contains(it) }) {
                keywords.add(theme)
            }
        }
        
        return keywords.toList()
    }
    
    private fun generateInsights(sentiment: Sentiment, keywords: List<String>): String {
        return buildString {
            if (sentiment.score > 7) {
                append("• You're experiencing positive emotions! Keep doing what makes you happy.\n")
            } else if (sentiment.score < 4) {
                append("• It seems you're going through a tough time. Remember, it's okay to feel this way.\n")
            }
            
            if ("stress" in keywords) {
                append("• Consider stress management techniques like deep breathing or short walks.\n")
            }
            
            if ("work" in keywords) {
                append("• Work-life balance is important. Don't forget to take breaks!\n")
            }
            
            append("• Continue journaling regularly to track your emotional patterns over time.")
        }
    }
    
    data class Sentiment(val mood: String, val score: Double)
    data class TransactionCategory(val name: String, val emoji: String)
}

