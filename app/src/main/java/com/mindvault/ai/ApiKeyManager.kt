package com.mindvault.ai

import android.content.Context
import android.content.SharedPreferences
import java.util.Properties
import java.io.File

/**
 * Secure API Key Manager
 * 
 * Priority order:
 * 1. BuildConfig (for production builds)
 * 2. local.properties (for development)
 * 3. SharedPreferences (user-entered key)
 * 
 * For production, set OPENROUTER_API_KEY in local.properties
 * This file is gitignored and won't be committed
 */
object ApiKeyManager {
    
    private const val PREFS_NAME = "mindvault_prefs"
    private const val KEY_API_KEY = "openrouter_api_key"
    
    private var context: Context? = null
    
    /**
     * Initialize with context (call this once at app startup)
     */
    fun init(context: Context) {
        ApiKeyManager.context = context.applicationContext
    }
    
    /**
     * Get OpenRouter API key from various sources
     */
    fun getApiKey(context: Context): String? {
        ApiKeyManager.context = context.applicationContext
        // Priority 1: BuildConfig (set via build.gradle.kts)
        try {
            val buildConfigKey = getBuildConfigApiKey()
            if (!buildConfigKey.isNullOrBlank()) {
                return buildConfigKey
            }
        } catch (e: Exception) {
            // BuildConfig field might not exist
        }
        
        // Priority 2: local.properties (development)
        val localPropsKey = getLocalPropertiesApiKey()
        if (!localPropsKey.isNullOrBlank()) {
            return localPropsKey
        }
        
        // Priority 3: SharedPreferences (user-entered)
        val prefsKey = getSharedPreferencesApiKey(context)
        if (!prefsKey.isNullOrBlank()) {
            return prefsKey
        }
        
        return null
    }
    
    /**
     * Save API key to SharedPreferences (for user-entered keys)
     */
    fun saveApiKey(context: Context, apiKey: String) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_API_KEY, apiKey).apply()
    }
    
    /**
     * Clear API key from SharedPreferences
     */
    fun clearApiKey(context: Context) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_API_KEY).apply()
    }
    
    /**
     * Check if API key is configured
     */
    fun isApiKeyConfigured(context: Context): Boolean {
        return !getApiKey(context).isNullOrBlank()
    }
    
    private fun getBuildConfigApiKey(): String? {
        return try {
            // This will be set in build.gradle.kts if needed
            com.mindvault.BuildConfig.OPENROUTER_API_KEY?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }
    }
    
    private fun getLocalPropertiesApiKey(): String? {
        val ctx = context ?: return null
        return try {
            // Try reading from project root (for development)
            // This is a fallback - BuildConfig should be used instead
            // But we keep this for runtime flexibility
            val projectRoot = File(ctx.filesDir.parentFile?.parentFile?.parentFile, "local.properties")
            if (projectRoot.exists()) {
                val props = Properties()
                props.load(projectRoot.inputStream())
                props.getProperty("OPENROUTER_API_KEY")?.takeIf { it.isNotBlank() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private fun getSharedPreferencesApiKey(context: Context): String? {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_API_KEY, null)?.takeIf { it.isNotBlank() }
    }
}

