# GameShelf
Your Personal Gaming Library

An Android app (Kotlin + Jetpack Compose) for keeping your games in one place:
tap a game to see its picture, full details and synopsis, track what you are
playing, finished, or want to play, and keep playtime in sync automatically
for installed Android games.

## Build

```bash
./gradlew :app:assembleDebug
```

Requires JDK 17 and the Android SDK (compileSdk 35).

## Structure

- `core/model` — game data model
- `core/data` — local storage, backup, stats
- `core/platform` — installed-games scan and playtime tracking
- `core/settings` — settings, themes, language
- `feature/` — screens (library, details, wishlist, stats, settings)
