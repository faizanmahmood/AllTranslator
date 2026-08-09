# All Translator (Kotlin Multiplatform)

Modern rebuild of **Language Translator - Offline** as a Kotlin Multiplatform (KMM) app with Compose Multiplatform UI for Android and iOS.

## Features

| Feature | Android | iOS |
|--------|---------|-----|
| Text translation (100+ languages online) | Yes | Yes |
| Offline text packs (ML Kit) | Yes | Download UI (online fallback) |
| Split conversation mode | Yes | Yes |
| Translation history | Yes | Yes |
| Dictionary (English) | Yes | Yes |
| Voice input / TTS | Yes | Stub |
| Camera / photo OCR | Yes | Planned |
| Onboarding | Yes | Yes |
| Auto / Online / Offline modes | Yes | Yes |

## Architecture

- **UI**: Compose Multiplatform, Material 3, bottom navigation
- **DI**: Koin
- **Network**: Ktor (MyMemory translation API, Free Dictionary API)
- **Offline (Android)**: Google ML Kit Translate
- **OCR (Android)**: ML Kit Text Recognition
- **Persistence**: Multiplatform Settings (history, preferences, downloaded pack markers)

## Run

```bash
./gradlew :androidApp:assembleDebug
```

Android application id: `com.developersol.all.language.translator` (matches Play Store listing).

iOS: open `iosApp` in Xcode and run (shared framework `Shared`).

## Notes

- Voice recognition uses the system speech APIs on Android and typically requires internet for STT.
- Offline translation on Android downloads ML Kit models; use **Offline** tab to download packs.
- For production, consider Google Cloud Translation / Play billing / ads integration from the legacy app.

## Project structure

- `shared/` — common UI, ViewModels, repositories, platform `expect/actual`
- `androidApp/` — Android entry, permissions, camera/gallery launchers
- `iosApp/` — iOS SwiftUI shell
