# SpotWise 📍

An Android app for discovering study places around you: cafes, libraries, workspaces and clubs, shown on an interactive map.

> Built as a learning project with Kotlin and Jetpack Compose.

## Features

- 🗺️ Interactive map with a marker for every place (MapLibre)
- 🔎 Search by name or category
- 🏷️ Filter places by category (cafe, library, workspace, club)
- ❤️ Save places to a favorites list
- 📄 Details screen for each place, with its photo, address and description
- 📍 Uses your location to show where you are on the map
- 💾 Works offline for place data: the app ships with a local database of 20 places in Mansoura, Egypt

## Screens

| Screen | Purpose |
|--------|---------|
| Welcome | Intro screen when the app opens |
| Login | Login UI (demo screen, no real authentication yet) |
| Home | Map, search bar and category filters |
| Place details | Information about the selected place |
| Favorites | The places you saved |
| Profile | User profile page |

## Tech stack

| Area | Technology |
|------|------------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Local database | Room (SQLite), pre-filled from `spotwise_seed.db` |
| Maps | MapLibre Android SDK |
| Location | Google Play Services Location |
| Async | Kotlin Coroutines |
| Build | Gradle (Kotlin DSL), KSP |

Minimum Android version: **7.0 (API 24)**.

## Project structure

```
app/src/main/java/com/example/spotwise/
├── MainActivity.kt          # map, search, category filter
├── WelcomeActivity.kt
├── LoginActivity.kt
├── ProfileActivity.kt
├── SpotWiseBottomBar.kt     # bottom navigation
├── FavoritesActivity/
├── data/                    # Room database, DAO, repository, map markers
└── ui/theme/                # colors, typography, theme
app/src/main/assets/         # seed database and place images
```

## Getting started

1. Install [Android Studio](https://developer.android.com/studio).
2. Clone the repository:
   ```bash
   git clone https://github.com/walidmohamed0309-hash/SpotWise.git
   ```
3. Open the project in Android Studio and wait for Gradle sync to finish.
4. Run the app on an emulator or a real device.

## Roadmap

- [ ] Real login and sign-up
- [ ] Add more cities and places
- [ ] Add screenshots to this README
- [ ] Ratings and reviews

## Author

**Walid Mohamed**, Computer Science student. [GitHub profile](https://github.com/walidmohamed0309-hash)
