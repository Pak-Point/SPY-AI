# STONIC AI

Android-native personal voice assistant starter. This repository replaces the previous SPY-AI prototype.

## Current foundation
- Kotlin + Jetpack Compose Android app
- Foreground microphone service with a persistent notification
- Runtime microphone and notification permission requests
- Urdu (Pakistan) speech recognition intent
- Assistant UI foundation for chat, voice and settings

## Important Android limitation
Android restricts background microphone access. The user must grant microphone permission and start listening while the app is visible. The foreground service shows a persistent notification. Always-on wake-word detection is a later phase and requires a dedicated low-power implementation and device testing; it is not claimed by this starter.

## Build
Open this repository in Android Studio (Hedgehog or newer) or run the included GitHub Actions workflow. The workflow builds a debug APK.

Package: `com.pakpoint.stonic`
