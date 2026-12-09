# Rahul AI — Android source project

Rahul AI is a native Kotlin + Jetpack Compose Android assistant designed to bring multiple AI providers into one premium mobile app.

## Current features
- Premium dark chat interface.
- OpenAI Responses API integration (GPT-4.1 mini).
- Gemini Developer API integration (configured model in source).
- Provider switching.
- API-key settings with Android Keystore-backed AES/GCM encrypted local storage.
- Home-screen entry cards for image generation, file analysis, video generation, and voice chat (roadmap entry points; these modules are not yet connected).

## Build
1. Open the repository in Android Studio.
2. Allow Gradle sync to complete.
3. Select Build > Build Bundle(s) / APK(s) > Build APK(s).

Package: `com.rahulraj.rahulai`

GitHub Actions also builds a debug APK on pushes to `main`. Open the Actions tab, select the latest successful **Build Rahul AI APK** run, and download the `Rahul-AI-debug-APK` artifact.

## API keys and safety
Add your own provider keys in the app Settings. API usage is billed or limited by the provider account and is not included with ChatGPT or Gemini consumer-app subscriptions. Do not publish an APK containing personal keys. Local encryption protects stored values at rest but cannot make direct client-side API keys safe for a public app. A secured backend proxy and per-user authentication are required before public distribution.

## Development plan
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) and [docs/ROADMAP.md](docs/ROADMAP.md). Image, file, video, voice, persistent history, and backend modules are planned stages and should not be treated as working features until implemented and tested.
