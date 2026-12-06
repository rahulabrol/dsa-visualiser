<p align="center">
  <img src="docs/images/logo.png" width="112" alt="Visualiser logo: a V made of a stroke and three dots">
</p>

<h1 align="center">Visualiser</h1>

A free, open-source app for **learning computer science by watching it run step by step**, then
practising it. The first course is Data Structures & Algorithms; system design, databases, AOSP
and more are planned. It runs on Android, iOS and the web from one Kotlin Multiplatform
codebase, works fully offline, and has no ads, no tracking and no login.

> Status: early development (v0.2.0, Phase 2: study path). See [docs/ROADMAP.md](docs/ROADMAP.md).

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/images/quick-sort.png" width="200" alt="Quick sort visualiser mid-run: bars being swapped, i, j and pivot pointers, the step explained in one sentence and the matching pseudocode line highlighted"><br><sub>Watch it run, step by step</sub></td>
    <td align="center"><img src="docs/images/counting-sort-dark.png" width="200" alt="Counting sort in dark mode, with the count array under the bars"><br><sub>Helper arrays, dark mode</sub></td>
    <td align="center"><img src="docs/images/today.png" width="200" alt="Today screen: day 1 of a 182-day plan with today's tasks"><br><sub>A day-by-day study plan</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/roadmaps.png" width="200" alt="Roadmap tab: skill-based roadmaps (DSA ready; System Design, Databases, Kotlin, Java and more coming soon) and role-based roadmaps coming later"><br><sub>Skill and role roadmaps</sub></td>
    <td align="center"><img src="docs/images/roadmap.png" width="200" alt="DSA roadmap: 15 units from Foundations to dynamic programming"><br><sub>The full DSA roadmap</sub></td>
    <td align="center"><img src="docs/images/progress.png" width="200" alt="Progress screen: streak, study calendar and tasks done"><br><sub>Streak and study calendar</sub></td>
  </tr>
</table>

## Download
- **Android:** grab the latest APK from [Releases](../../releases)
- **Web:** https://rahulabrol.github.io/dsa-visualiser/

## Tech
Kotlin Multiplatform · Compose Multiplatform · targets Android (minSdk 24), iOS, Web (Wasm/JS).

| Module | Purpose |
|---|---|
| [`shared`](shared/src) | Pure-Kotlin algorithms that emit step-by-step traces, plus practice logic |
| [`composeApp`](composeApp/src) | Compose UI shared across Android, iOS and Web |
| [`iosApp`](iosApp) | iOS entry point (Xcode) |
| [`server`](server/src) | Optional Ktor server (the app never depends on it) |

## Build
Requires **JDK 17**.

```shell
./gradlew :composeApp:assembleDebug                 # Android APK
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Web (Wasm)
./gradlew :shared:allTests                          # Tests
```
iOS: open `iosApp/` in Xcode and run.

## Contributing
Contributions are welcome, especially new algorithm visualisations, practice questions and
translations. Please read [CLAUDE.md](CLAUDE.md) for the project rules (architecture, testing,
accessibility) before opening a PR.

## License
[Apache-2.0](LICENSE)

Bundled font: [JetBrains Mono](https://github.com/JetBrains/JetBrainsMono) v2.304, used for
pseudocode. Licensed under the [SIL Open Font License 1.1](docs/licenses/JetBrainsMono-OFL.txt).
It is subset to Latin characters and has ligatures removed, so code reads exactly as typed.

Bundled font: [Inter](https://rsms.me/inter/) 4, used for all other text so the app looks the
same on Android, iOS and the web. Licensed under the
[SIL Open Font License 1.1](docs/licenses/Inter-OFL.txt). It is subset to Latin, punctuation,
arrows and maths symbols, in four static weights.

Icons: [Material Symbols Rounded](https://github.com/google/material-design-icons) by Google,
Apache-2.0, stored as vector drawables in `composeResources/drawable`.
