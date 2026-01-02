# OpenRouter API Setup Guide

This guide will help you configure the OpenRouter API integration for MindVault.

## Prerequisites

1. **OpenRouter Account**: Sign up at [https://openrouter.ai](https://openrouter.ai)
2. **API Key**: Get your API key from [https://openrouter.ai/keys](https://openrouter.ai/keys)

## Configuration Methods

### Method 1: Using local.properties (Recommended for Development)

1. Open `local.properties` file in the project root directory
2. Add your OpenRouter API key:
   ```properties
   OPENROUTER_API_KEY=sk-or-v1-your-api-key-here
   ```
3. Sync Gradle in Android Studio (File → Sync Project with Gradle Files)
4. Rebuild the project

**Note**: `local.properties` is already in `.gitignore`, so your API key won't be committed to version control.

### Method 2: Using BuildConfig (For Production)

The API key is automatically read from `local.properties` during build and added to `BuildConfig`. This is the recommended approach.

### Method 3: Runtime Configuration (Future Feature)

You can also configure the API key at runtime through the app settings (if you implement a settings screen).

## Verification

After configuring your API key:

1. Build and run the app
2. Try using any AI feature (Journal analysis, Finance categorization, or Chat)
3. Check the Logcat for any API errors
4. If the API key is invalid, you'll see an error toast message

## Default Model

The app uses `anthropic/claude-3.5-sonnet` by default. You can change this in `OpenRouterClient.kt`:

```kotlin
private const val DEFAULT_MODEL = "anthropic/claude-3.5-sonnet"
```

### Supported Models

OpenRouter supports many models. Some recommended options:

- **Claude Models**: `anthropic/claude-3.5-sonnet`, `anthropic/claude-3-opus`
- **OpenAI Models**: `openai/gpt-4`, `openai/gpt-3.5-turbo`
- **Specialized**: `minimax/minimax-m2:exacto` (for coding tasks)

**Important**: Ensure the model supports tool use if you plan to extend functionality. See [OpenRouter Models](https://openrouter.ai/models?supported_parameters=tools) for the full list.

## API Endpoint

The app uses OpenRouter's Anthropic-compatible endpoint:
- **Base URL**: `https://openrouter.ai/api`
- **Endpoint**: `/v1/chat/completions`

This follows the Anthropic Messages API format, as documented in the [OpenRouter Claude Code Integration Guide](https://openrouter.ai/docs/guides/guides/claude-code-integration).

## Error Handling

The app includes comprehensive error handling:

- **401 Unauthorized**: Invalid API key
- **429 Too Many Requests**: Rate limit exceeded
- **500/502/503**: Service temporarily unavailable
- **Network Errors**: Connection issues

All errors fall back to local pattern matching if the API is unavailable, ensuring the app remains functional.

## Privacy Note

While using OpenRouter API, your data is sent to OpenRouter's servers for processing. For maximum privacy:

1. Review OpenRouter's [Privacy Policy](https://openrouter.ai/privacy)
2. Consider using models that support on-device processing for sensitive data
3. The app includes fallback local processing when API is unavailable

## Troubleshooting

### API Key Not Working

1. Verify the key is correct (starts with `sk-or-v1-`)
2. Check your OpenRouter account has credits
3. Ensure the key has proper permissions
4. Check Logcat for detailed error messages

### Network Errors

1. Verify internet connection
2. Check if OpenRouter API is accessible: [https://openrouter.ai/api/health](https://openrouter.ai/api/health)
3. Review network security config in `network_security_config.xml`

### Build Errors

1. Ensure `buildConfig = true` in `build.gradle.kts`
2. Sync Gradle files
3. Clean and rebuild project (Build → Clean Project, then Build → Rebuild Project)

## Cost Considerations

OpenRouter charges per token usage. Monitor your usage at:
- [OpenRouter Dashboard](https://openrouter.ai/activity)
- [OpenRouter Pricing](https://openrouter.ai/models)

The app uses reasonable defaults:
- Max tokens: 500 for most requests
- Temperature: 0.7 (balanced creativity)
- Journal analysis: 500 tokens
- Transaction categorization: 50 tokens
- Chat responses: 500 tokens

## Support

For issues related to:
- **OpenRouter API**: Check [OpenRouter Documentation](https://openrouter.ai/docs)
- **App Integration**: Review the code in `OpenRouterAIEngine.kt`
- **Configuration**: See this guide

---

**Ready to use?** Add your API key to `local.properties` and start building! 🚀

