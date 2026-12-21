# Board Game Companion

[![Latest release](https://img.shields.io/github/v/release/ozarski/BoardGameCompanion?include_prereleases&label=release&style=flat-square)](https://github.com/ozarski/BoardGameCompanion/releases/latest)
![Platform](https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)

A local-first Android score tracker for board game nights. Create your players
and game types, define custom scoring categories, keep score with a live
scoreboard, resume an unfinished game later, and look back at every game you
have played — all offline, with no account and no network access.

Built with Carcassonne-style scoring in mind, but game types and point
categories are fully configurable, so it works for any game you can score
with points.

## Screenshots

<table>
  <tr>
    <td align="center"><img width="220" src="https://github.com/user-attachments/assets/fe2f7498-f4c0-4ad2-9005-7d3537d42c48" alt="Game types"><br><sub><b>Game types</b></sub></td>
    <td align="center"><img width="220" src="https://github.com/user-attachments/assets/333d5530-c6e6-42b2-a6f7-c74899ab589b" alt="Add player"><br><sub><b>Add player</b></sub></td>
    <td align="center"><img width="220" src="https://github.com/user-attachments/assets/5156b56d-c244-4170-9605-67ce9e4c011a" alt="Players"><br><sub><b>Players</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img width="220" src="https://github.com/user-attachments/assets/d4c0d5e5-94bc-4a05-80a6-6844418d5cff" alt="Live scoring"><br><sub><b>Live scoring</b></sub></td>
    <td align="center"><img width="220" src="https://github.com/user-attachments/assets/28be433f-49f4-4646-b53e-e622d683f957" alt="Final results"><br><sub><b>Final results</b></sub></td>
    <td align="center"><img width="220" src="https://github.com/user-attachments/assets/e6585696-4879-48e7-b349-e622136de2de" alt="Game history"><br><sub><b>Game history</b></sub></td>
  </tr>
</table>

## Features

- **Players** — give every player a name, a colour and an icon from a library
  of 4,000+ board-game icons.
- **Game types** — create your own game types, each with custom scoring
  categories ("point types") that have their own name, colour and icon.
- **Live scoring** — pick the players for a game and tap a player's stack on
  the animated scoreboard to add or subtract points for the selected category.
- **Resume unfinished games** — your current game is saved locally as you score.
  If you leave the app, the next visit offers to continue where you left off or
  start a new game.
- **Safe scoring** — adjustments are kept per category and a player's total
  never drops below zero.
- **Results** — a podium for the top three and the full standings for larger
  groups, with each player's total score.
- **Game history** — every finished game is saved with its date, type, players
  and totals, newest first. Long-press a game to delete it.
- **Offline and private** — everything lives in a local Room database. The app
  requests no network permission and has no accounts, ads or tracking.

## How it works

1. Add your **players** and give each one an icon and colour.
2. Create a **game type** and the **point categories** you score for it.
3. Start a game, pick who is playing, and tap the scoreboard to add or subtract
   points as the game goes on. Scores are saved as you play, so you can leave
   and resume the unfinished game later.
4. Finish the game to see the results — it is saved to your history automatically.

## Download

Grab the latest beta APK from the
[Releases page](https://github.com/ozarski/BoardGameCompanion/releases/latest)
and install it on a device running **Android 10 (API 29) or newer**. You may
need to allow installing apps from unknown sources.

## Building from source

Requirements:

- Android Studio (a version that supports AGP 9.5)
- JDK 17 or newer (JDK 21 recommended)
- Android SDK Platform 37

```bash
git clone https://github.com/ozarski/BoardGameCompanion.git
cd BoardGameCompanion
./gradlew assembleDebug        # build
./gradlew installDebug         # build and install on a connected device
./gradlew testDebugUnitTest    # run the unit test suite
```

The icon catalogs used by the picker are generated at build time from the
sources in [`tools/game-icons/`](tools/game-icons/) by the `generateIconSets`
Gradle task — no extra setup is needed.

### Release signing

To build or install a release build locally with your own keystore, copy
[`keystore.properties.example`](keystore.properties.example) to
`keystore.properties` in the repository root and fill in your values:

```properties
storeFile=/absolute/path/to/your-release.keystore
storePassword=your-keystore-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

`keystore.properties` is git-ignored, and relative `storeFile` paths are
resolved from the repository root. After that, `./gradlew assembleRelease` —
or selecting the `release` build variant in Android Studio and pressing **Run**
— signs with your release key. Without the file (or the CI environment
variables), release builds fall back to the debug signing config.

Note that Android Studio's **Generate Signed App Bundle / APK** wizard signs
with whatever keystore you choose in its dialog, independently of this Gradle
configuration.

## Automated builds

Every push to `main` triggers the
[`Build signed release APK`](.github/workflows/build-release.yml) workflow. It
runs the unit test suite, builds a signed release APK, and uploads the APK
together with the R8 mapping file as a GitHub Actions artifact (kept for 30
days). The workflow can also be started manually from the Actions tab.

Signing credentials are provided through the `RELEASE_KEYSTORE_BASE64`,
`RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD`
repository secrets. Locally, the same values can be supplied through a
git-ignored `keystore.properties` file instead; without either, release builds
fall back to the debug signing config.

## Tech stack

| Area | Used |
| --- | --- |
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM/MVI (`MviViewModel`), Kotlin Coroutines + Flow |
| Dependency injection | Hilt |
| Persistence | Room |
| Code generation | KSP |
| Build | Gradle 9.7.1, Android Gradle Plugin 9.5.3 |

`minSdk` 29 · `targetSdk` 37

## Project structure

```
app/src/main/java/com/ozarski/boardgamecompanion/
├── core/      # small utilities and startup tasks
├── data/      # Room entities, DAOs and repository implementations
├── di/        # Hilt modules and the Application class
├── domain/    # models and repository interfaces
├── feature/   # screen ViewModels and MVI contracts
├── mvicore/   # minimal MVI base ViewModel
└── ui/        # Compose screens, reusable components and theme
tools/game-icons/  # icon sources, catalog data and licence
```

## Icons and credits

The icons used by the picker come from [game-icons.net](https://game-icons.net)
and were created by Andymeneely, Aussiesim, Carl Olsen, Caro Asercion,
Cathelineau, Catsu, Darkzaitzev, Delapouite, Faithtoken, Felbrigg,
Generalace135, Guard13007, Heavenly Dog, Irongamer, John Colburn, John Redman,
Kier Heyl, Lorc, Lord Berandas, Lucasms, Pepijn Poolman, Pierre Leducq,
Priorblue, Quoting, Rihlsul, Sbed, Seregacthtuf, Skoll, Sparker, Spencerdub,
Starseeker, Various Artists, Viscious Speed, Willdabeast, Zajkonur and
Zeromancer.

They are licensed under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/).
The icons are imported as Android vector drawables and exposed through two
catalogs generated during the build:

- `CuratedIcons` — a hand-picked set with labels, tags and categories
- `AllIcons` — every imported game icon

Catalog data, the source-to-drawable manifest and the full licence text live in
[`tools/game-icons/`](tools/game-icons/). 

## Contributing

This is a small hobby project, but issues and pull requests are welcome. If you
are planning a larger change, please open an issue first so we can discuss it.
