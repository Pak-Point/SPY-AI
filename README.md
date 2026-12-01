# STONIC AI

Android-native personal voice assistant starter, maintained in the **SPY-AI** repository.

## Implemented foundation
- Kotlin + Jetpack Compose Android app
- Foreground microphone service with persistent notification
- Runtime microphone and notification permission requests
- Urdu (Pakistan) speech recognition using Android SpeechRecognizer
- Basic spoken commands: open camera, open settings, greeting, stop listening
- Urdu text-to-speech replies
- GitHub Actions workflow to build a debug APK

## Important Android limitation
The user must grant microphone permission and start the listening service while the app is visible. Android displays a persistent notification while the microphone foreground service is active. Speech recognition may rely on the device's speech service and internet connection. This is not an always-on wake-word engine; "Hey Stonic" detection is a later phase requiring a low-power implementation and device testing.

## Build
Open in Android Studio or run the included GitHub Actions workflow. The workflow uploads a debug APK artifact.

Package: `com.pakpoint.stonic`
