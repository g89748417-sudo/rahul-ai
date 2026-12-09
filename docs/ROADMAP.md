# Rahul AI — implementation roadmap

## Stage 1 — Premium Android foundation
- [x] Native Kotlin + Jetpack Compose project.
- [x] Dark premium chat shell.
- [x] OpenAI and Gemini provider selection.
- [x] Encrypted local API-key settings.
- [x] Home-screen entry cards for image, files, video, and voice modules.
- [ ] Build verification after the latest UI commit.

## Stage 2 — Chat foundation
- [ ] Streaming responses and cancel generation.
- [ ] Persist chat sessions and message history.
- [ ] Conversation search, rename, delete, export, and share.
- [ ] Model picker with provider capability metadata.
- [ ] Backend proxy and account/rate-limit handling.

## Stage 3 — File and image understanding
- [ ] Android Photo Picker and document picker.
- [ ] Upload progress, previews, retry, and remove.
- [ ] PDF, text, and supported office-file extraction.
- [ ] Image understanding through the selected provider.
- [ ] Document Q&A with clear file-size/type limits.

## Stage 4 — Image studio
- [ ] Text-to-image using a supported image provider.
- [ ] Image editing where supported.
- [ ] Generation history and saved outputs.
- [ ] Quality/aspect-ratio controls and provider-specific limits.

## Stage 5 — Video studio
- [ ] Provider capability checks for text-to-video and image-to-video.
- [ ] Async generation jobs with status polling.
- [ ] 1080p option only when the selected provider/model supports it.
- [ ] Quota and cost confirmation before generation.
- [ ] Video preview, save, and share.

## Stage 6 — Voice
- [ ] Speech recognition and text-to-speech.
- [ ] Voice conversation UI.
- [ ] Permission handling and audio lifecycle.
- [ ] Live audio only through a provider that supports it.

## Stage 7 — Release readiness
- [ ] Backend security review and abuse prevention.
- [ ] Privacy policy, data controls, and deletion flows.
- [ ] Automated tests and crash reporting.
- [ ] Signed release APK and Play Store preparation.

A feature is marked complete only after its real provider flow is implemented and tested. UI entry cards alone do not mean the feature is operational.
