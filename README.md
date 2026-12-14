# GameShelf
Your Personal Gaming Library

An Android app (Kotlin + Jetpack Compose) for keeping your games in one place,
Arabic RTL by default: tap a game to see its cover, full details and synopsis,
track what you are playing, finished, want to play, or paused, rate games,
keep notes and manual playtime, and browse animated gaming themes.

## Current state

- Room database (v1) with a safe one-time migration from the old
  SharedPreferences JSON library; the old data is kept in place as a fallback.
- Three tabs: مكتبتي (library with a «كمّل لعب» strip, search and filters),
  عايز ألعبها (wishlist), إحصائياتي (stats). Settings open from the gear icon.
- Rich game details page: cover-derived colors, synopsis, genres,
  developer/publisher, Metacritic/RAWG ratings and screenshots when present
  in the stored data, plus your status, rating, notes and playtime.
- Manual add/edit with cover URL preview, JSON export/import
  (`schemaVersion` 1, old backups still importable), Android backup rules.
- Six animated theme worlds (neon, cyber grid, crimson, matrix, retro
  arcade, synthwave) that respect the system reduced-motion setting.

Planned next, in separate PRs: RAWG search by name (covers and metadata),
automatic playtime sync for installed Android games, and an explicit
installed-games scan with review before import.

## Build

```bash
./gradlew :app:assembleDebug
```

Requires JDK 17 and the Android SDK (compileSdk 35).

## Structure

- `core/model` — game model, statuses, platforms, legacy conversion rules
- `core/data` — Room database, repository, legacy migration, backup, stats
- `core/settings` — settings store, theme engine, Arabic labels, RTL
- `navigation` — routes and the three-tab shell
- `feature/` — library, editor, details, stats, settings screens
