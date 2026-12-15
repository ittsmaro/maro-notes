# Maro Notes

A notes app for Android built with Kotlin and Jetpack Compose, designed to feel like Apple Notes:
grouped inset lists, large titles, hairline separators, spring animations and a yellow accent.

Everything is stored on the device. No account, no sync, no server.

## Status

| Stage | Scope | State |
| --- | --- | --- |
| 1 | Project, folders, notes list, create/edit, local storage, light/dark themes, app icon | done |
| 2 | Block editor: title, text, checklist, image, animation polish | next |
| 3 | Instant search, pinning, tags, smart folders | planned |
| 4 | Tables and attachments | planned |
| 5 | Biometric note lock | planned |
| 6 | Home screen widget, share sheet target | planned |
| 7 | Arabic UI and full RTL | planned |

## Build

Requirements: JDK 17, Android SDK 35, Gradle 8.9.

```bash
gradle :app:assembleRelease
```

The release build is signed with a local keystore. Set `MARO_KEYSTORE`, `MARO_STORE_PASS`,
`MARO_KEY_ALIAS` and `MARO_KEY_PASS` to sign with your own key.

## Architecture

- `data/` — `Note`, `Block`, `Folder` models (kotlinx.serialization), `NotesRepository`
  (atomic JSON file store in the app's private storage), `SettingsStore`.
- `ui/theme/` — colours, typography (Inter), light and dark palettes, accent colours.
- `ui/components/` — top bar, search field, inset group, separators, FAB, icon set.
- `ui/screens/` — folders, notes list, editor, settings, recently deleted.
- `ui/Strings.kt` — UI copy in English (Arabic is added in stage 7).

## Screenshots

See `docs/screenshots/`.

## Licenses

All text is set in **IBM Plex**: Plex Sans for Latin and Plex Sans Arabic for Arabic, both
licensed under the SIL Open Font License 1.1. The license texts are in
`licenses/`.
