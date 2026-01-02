package com.mindvault.ai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class LocalAIEngine(private val context: Context) {

    // Simulates on-device AI processing without actually uploading data
    // In production, you'd use TensorFlow Lite models here
    
    suspend fun analyzeJournalEntry(entry: String): String = withContext(Dispatchers.Default) {
        // Analyze mood patterns
        val sentiment = analyzeSentiment(entry)
        val keywords = extractKeywords(entry)
        
        buildString {
            append("✨ AI Analysis (On-Device)\n\n")
            append("Mood: ${sentiment.mood}\n")
            append("Sentiment Score: ${sentiment.score}/10\n\n")
            
            if (keywords.isNotEmpty()) {
                append("Key Themes: ${keywords.joinToString(", ")}\n\n")
            }
            
            append("Insights:\n")
            append(generateInsights(sentiment, keywords))
        }
    }

    suspend fun categorizeTransaction(text: String): TransactionCategory = withContext(Dispatchers.Default) {
        val lower = text.lowercase()
        
        when {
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

    suspend fun generateChatResponse(message: String, history: List<String>): String = withContext(Dispatchers.Default) {
        val lower = message.lowercase()
        
        when {
            lower.contains("hello") || lower.contains("hi") -> 
                "Hey there! 👋 I'm your privacy-first AI assistant. Everything we discuss stays on your device. How can I help you today?"
            
            lower.contains("how") && lower.contains("work") -> 
                "I run completely on your device using lightweight AI models. No data leaves your phone - everything is processed locally for maximum privacy! 🔒"
            
            lower.contains("privacy") || lower.contains("secure") -> 
                "Your privacy is my top priority! All AI processing happens on-device. I don't send any data to the cloud. Your conversations, journals, and financial data never leave your phone. 🛡️"
            
            lower.contains("mood") || lower.contains("feeling") -> 
                "I can help you track and understand your mood patterns through journaling. Try the Journal tab to log your thoughts, and I'll provide insights about your emotional trends over time. 📊"
            
            lower.contains("finance") || lower.contains("money") || lower.contains("spending") -> 
                "Check out the Finance tab! I can help you analyze SMS bank notifications and categorize your spending - all processed locally on your device. 💳"
            
            lower.contains("feature") -> 
                "I have 3 main features:\n\n1. 📔 Journal - Track your mood and get AI insights\n2. 💰 Finance - Analyze spending from SMS notifications\n3. 💬 Chat - Ask me anything (all private!)\n\nWhat would you like to explore?"
            
            lower.contains("thank") -> 
                "You're welcome! Remember, I'm always here to help - and everything stays private. 😊"
            
            else -> 
                "I understand you're asking about: \"$message\"\n\nAs an on-device AI, I can help you with:\n• Journaling and mood analysis\n• Financial tracking\n• General questions about the app\n\nWhat would you like to know more about? 🤔"
        }
    }

    private fun analyzeSentiment(text: String): Sentiment {
        val positive = listOf("happy", "great", "awesome", "wonderful", "excited", "love", "joy", "peaceful", "grateful", "blessed")
        val negative = listOf("sad", "angry", "frustrated", "tired", "anxious", "worried", "stressed", "upset", "bad", "hate")
        
        val lower = text.lowercase()
        var score = 5.0 // Neutral
        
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