# SYSTEM: ARISE (Solo Leveling Focus & Life-Leveling Android App)

Pure **Kotlin + Jetpack Compose + native `Canvas`** Android project engineered to compile 100% through **Termux + GitHub Actions CI** with zero Android Studio dependency and zero brittle third-party chart libraries.

## Build via GitHub Actions (Recommended from Termux)

1. Push this folder to a GitHub repository:
   ```bash
   git init
   git add .
   git commit -m "Initial SYSTEM: ARISE project"
   git branch -M main
   git remote add origin https://github.com/<your-user>/<your-repo>.git
   git push -u origin main
   ```
2. Open the **Actions** tab on GitHub and download the `system-arise-debug-apk` artifact after **Build Android APK** finishes.

### Optional Signed Release APK
Add these GitHub repository secrets (**Settings → Secrets and variables → Actions**):
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

The workflow automatically builds and uploads `system-arise-release-apk` when `ANDROID_KEYSTORE_BASE64` is configured.

## Stack & Versions
- **Gradle:** 8.7 (auto-bootstrapped in CI via `gradle/actions/setup-gradle@v4`)
- **AGP:** 8.5.2
- **Kotlin / Compose Plugin:** 2.0.0
- **Compose BOM:** 2024.06.00
- **SDK:** `minSdk = 26`, `compileSdk = 34`, `targetSdk = 34`, JDK 17
- **Persistence:** Pure `SharedPreferences` + `org.json` portable backup export/import (no Room/KSP overhead)
