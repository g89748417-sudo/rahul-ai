# Rahul AI — Android architecture

## Current foundation
- Native Android app using Kotlin and Jetpack Compose.
- Provider selector for OpenAI and Gemini.
- Encrypted local API-key storage using Android Keystore-backed AES/GCM.
- GitHub Actions builds a debug APK on pushes to main.

## Target modular structure

```
app/src/main/java/com/rahulraj/rahulai/
  app/
    RahulAiApp.kt
    navigation/
    theme/
  core/
    network/
    security/
    storage/
    common/
  data/
    chat/
    files/
    generation/
    voice/
  domain/
    model/
    repository/
    usecase/
  feature/
    chat/
    image/
    video/
    files/
    voice/
    settings/
```

The existing starter is currently concentrated in MainActivity.kt. Refactor into these packages incrementally, keeping the working chat and API-key settings intact.

## Provider routing
- OpenAI adapter: text and supported multimodal endpoints.
- Gemini adapter: text, supported image understanding/generation, and video generation where enabled for the selected account/model.
- A provider capability registry must check model availability before displaying an action as enabled.
- A backend proxy is required before public distribution. Never embed server secrets in the APK.

## Security
- Keep API credentials encrypted at rest during the prototype.
- For production, authenticate users on a backend, apply per-user quotas, rate limits, abuse controls, and provider-key isolation.
- Use Android Photo Picker / Storage Access Framework for user-selected media and request only necessary access.
- Store uploaded media privately and delete it according to user-controlled retention settings.

## Cost model
- Hybrid usage: free/local options where practical, plus clearly disclosed provider-paid usage.
- Show estimated provider/model and possible cost before expensive image/video jobs.
- 1080p is a requested output target, not a guaranteed capability. The provider, model, region, account eligibility, duration, and quota determine available resolution and limits.
