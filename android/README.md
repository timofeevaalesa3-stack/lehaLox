# FluGram Android

Initial Android app shell for FluGram. It currently contains the Telegram-inspired navigation UI, Russian/English selector, profile placeholder, and classic/NFT gift categories.

This build is a UI prototype only. Authentication, real-time messaging, media uploads, groups/channels and gift transactions still require backend integration.

## Build
Open this folder in Android Studio or run:
`gradle assembleDebug`

GitHub Actions workflow builds a debug APK on pushes to the `flugram-android` branch and publishes it as the `FluGram-APK` workflow artifact.
