# LIBA AI APK

Minimal Android Kotlin WebView wrapper for the LIBA AI Streamlit app.

## Configure the live URL

Before installing the APK, replace `REPLACE_WITH_YOUR_EXACT_STREAMLIT_URL` in `MainActivity.kt` with the deployed Streamlit HTTPS URL.

## Build

Push to `main`. GitHub Actions runs `./gradlew assembleDebug` and publishes the `LIBA-AI-debug-apk` artifact.
