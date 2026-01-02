# 🚀 Quick Start Guide - MindVault with OpenRouter

Get your app running in 5 minutes!

## Step 1: Get Your OpenRouter API Key

1. Go to [https://openrouter.ai](https://openrouter.ai)
2. Sign up or log in
3. Navigate to [API Keys](https://openrouter.ai/keys)
4. Create a new API key (starts with `sk-or-v1-`)

## Step 2: Configure API Key

Open `local.properties` in the project root and add:

```properties
OPENROUTER_API_KEY=sk-or-v1-your-actual-key-here
```

**Important**: `local.properties` is gitignored - your key won't be committed!

## Step 3: Sync & Build

1. In Android Studio: **File → Sync Project with Gradle Files**
2. **Build → Clean Project**
3. **Build → Rebuild Project**

## Step 4: Run the App

1. Connect your Android device or start an emulator
2. Click **Run** (green play button)
3. Sign in with Google
4. Try the AI features!

## Testing the Integration

### Test Journal Analysis
1. Go to **Journal** tab
2. Write an entry like: "Today was amazing! I finished my project and felt really accomplished."
3. Click **Save & Analyze**
4. You should see AI-powered mood analysis

### Test Finance Categorization
1. Go to **Finance** tab
2. Add a transaction: Description: "Uber ride to airport", Amount: "25.50"
3. Click **Add Transaction**
4. It should auto-categorize as "Transportation 🚗"

### Test Chat
1. Go to **Chat** tab
2. Type: "Hello, how can you help me?"
3. You should get an AI response

## Troubleshooting

### "Network error: Invalid API key"
- Check your API key in `local.properties`
- Ensure it starts with `sk-or-v1-`
- Sync Gradle and rebuild

### "Network error: Rate limit exceeded"
- You've hit OpenRouter's rate limit
- Wait a few minutes or upgrade your plan

### App crashes on startup
- Check Logcat for errors
- Ensure all dependencies are synced
- Clean and rebuild

### API not working but no errors
- Check your OpenRouter account has credits
- Verify internet connection
- Check Logcat for API responses (in debug mode)

## What's Next?

- Read [OPENROUTER_SETUP.md](OPENROUTER_SETUP.md) for detailed configuration
- Customize the model in `OpenRouterClient.kt`
- Monitor usage at [OpenRouter Dashboard](https://openrouter.ai/activity)

## Need Help?

- **OpenRouter Docs**: [https://openrouter.ai/docs](https://openrouter.ai/docs)
- **Claude Code Integration**: [https://openrouter.ai/docs/guides/guides/claude-code-integration](https://openrouter.ai/docs/guides/guides/claude-code-integration)
- **Check Logcat**: View → Tool Windows → Logcat (filter by "OpenRouterAIEngine")

---

**Ready?** Add your API key and start building! 🎉

