# iOS — My Android Experience

iOS is a phone-first Android launcher project. The name means **my OS**; it is not Apple's iOS and does not replace Android firmware.

## First milestone
- Native Kotlin Android app.
- Android home-screen role.
- Discovers installed launchable apps and opens them.
- Dark blue visual foundation with a compact island placeholder.
- GitHub Actions builds and uploads a debug APK artifact.

## Build requirements
JDK 17, Android SDK Platform 35, and Gradle 8.9.

Run: gradle --no-daemon :app:assembleDebug

APK output: app/build/outputs/apk/debug/app-debug.apk

## Safety
This milestone does not unlock the bootloader, flash partitions, root the phone, or modify Android firmware. Sensitive capabilities such as notification access, microphone, and overlays will be added only with clear user permission and separate testing.

## Roadmap
1. Launcher foundation and build verification.
2. Home layout, dock, folders, search, and settings.
3. Dynamic Island with permission-gated notifications and media state.
4. Voice assistant and AI service integration with secure credentials.
5. Performance, accessibility, and Realme C55 testing.
