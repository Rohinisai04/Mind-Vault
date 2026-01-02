package com.mindvault.ai

import android.content.Context
import com.google.gson.GsonBuilder
import com.mindvault.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * OpenRouter API Client Factory
 * Creates Retrofit instance configured for OpenRouter API
 */
object OpenRouterClient {
    
    private const val BASE_URL = "https://openrouter.ai/api/"
    
    // Default model - can be overridden via environment variables
    // Using Claude Sonnet as default (OpenRouter maps this automatically)
    private const val DEFAULT_MODEL = "anthropic/claude-3.5-sonnet"
    
    private var retrofit: Retrofit? = null
    
    fun getService(context: Context): OpenRouterService {
        if (retrofit == null) {
            retrofit = createRetrofit(context)
        }
        return retrofit!!.create(OpenRouterService::class.java)
    }
    
    private fun createRetrofit(context: Context): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        
        val gson = GsonBuilder()
            .setLenient()
            .create()
        
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    fun getDefaultModel(): String {
        return DEFAULT_MODEL
    }
}

