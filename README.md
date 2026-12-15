# Maro Notes

A notes app for Android, in the spirit of Apple Notes. Package `maro.notes`.

Kotlin with Jetpack Compose, Android only. Everything stays on the device: no account, no sync, no
server. English first, with Arabic (Fusha) as an option and full right-to-left support.

## Status

Under construction. The first build is not out yet; this repository holds the project page until
the first APK lands in a release.

## Where the downloads will be

Every stage ships as a signed APK attached to a release on this repository. The page at
`https://ittsmaro.github.io/maro-notes/` reads the newest release on its own, so it always points at
the latest build without being edited.

## Build (once the source is here)

- JDK 17
- Android SDK with platform 34 and build-tools 34.0.0
- Gradle 8.7, or the wrapper (`./gradlew`)
- `./gradlew :app:assembleDebug` for a debug build

The release keystore is not in this repository and never will be.
