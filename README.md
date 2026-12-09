# Rahul AI — Android source project

A native Kotlin + Jetpack Compose starter app with a premium dark chat UI and two selectable providers:
- Gemini Developer API (gemini-2.5-flash)
- OpenAI Responses API (gpt-4.1-mini)

## Open and build
1. Open this project folder in Android Studio.
2. Allow Gradle sync to complete.
3. Select Build > Build Bundle(s) / APK(s) > Build APK(s).

Package: com.rahulraj.rahulai

## Add API keys
Install the app, tap the gear icon, and enter your own Gemini and OpenAI API keys. The app stores entered values encrypted using Android Keystore-backed AES/GCM storage.

## Important security and billing notes
- API usage is billed/limited by the provider account and is not included with ChatGPT or Gemini app subscriptions.
- This starter calls both providers directly from the Android app. Encryption at rest does not prevent a determined attacker from extracting a key at runtime from a modified/rooted device. Do not distribute this build publicly with personal API keys.
- For a public release, route OpenAI requests through your own authenticated backend and protect Gemini with Firebase AI Logic + App Check or an appropriately secured backend.
- Never commit API keys or google-services.json secrets/configuration to a public repository.
- Chat history is currently held in app memory and clears when the app process is closed. Persistent history, streaming output, voice, image uploads, and a backend are not included in this starter.

## GitHub Actions APK build
Open the repository Actions tab. The workflow named Build Rahul AI APK runs on each push and uploads a debug APK artifact when successful. Download the artifact ZIP and extract app-debug.apk.
A signed release APK for Play Store distribution requires a separate signing setup.
