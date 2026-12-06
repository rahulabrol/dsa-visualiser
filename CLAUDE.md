# CLAUDE.md — Visualiser

A free, open-source, offline-first app for **learning and practising computer science by watching
it run step by step**. The app is named **Visualiser** (not "DSA Visualiser"): DSA is the first
course, and system design, databases, AOSP and others will follow, so keep app-level names, copy
and architecture topic-neutral. Course content may say DSA. Kotlin Multiplatform + Compose Multiplatform, one codebase for
Android, iOS and Web (Wasm/JS). Target audience: every student on any device, including cheap
Android phones on slow or no internet. See `docs/ROADMAP.md` for the plan.

## Non-negotiable product rules

1. **Free forever, no paywall, no ads, no tracking.** No analytics/ads SDKs. Any telemetry must be
   opt-in, anonymous, and documented in the README.
2. **Offline-first.** Every learning and practice feature must work with zero network. The app must
   never require login. The `server` module is optional and must never be on the critical path.
3. **Cheap devices first.** minSdk 24, must stay smooth on a 2 GB RAM phone at 360dp width.
   Release APK budget: **< 15 MB** (check size on every release).
4. **Accessible and translatable.** No hard-coded user-visible strings (use Compose resources
   `composeResources/values/strings.xml`). Never rely on colour alone (pair colour with a label,
   shape or pattern); use a colour-blind-safe palette. Every interactive element gets a content
   description. Respect the system font scale and dark mode.

## Commands

Use **JDK 17** (`export JAVA_HOME=/opt/homebrew/opt/openjdk@17`). Android Studio's bundled JDK 25
is too new for Gradle 8.14.

```shell
./gradlew :composeApp:assembleDebug             # Android debug APK -> composeApp/build/outputs/apk/debug/
./gradlew :composeApp:assembleRelease           # Android release APK (needs signing config)
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Web (Wasm) dev server
./gradlew :composeApp:wasmJsBrowserDistribution     # Static web build for GitHub Pages
./gradlew :shared:allTests                      # All shared (algorithm) tests, all platforms
./gradlew :shared:jvmTest                       # Fastest test loop for algorithm work
./gradlew :server:run                           # Optional Ktor server
```
iOS: open `iosApp/` in Xcode and run.

Before saying a change is done, run `./gradlew :shared:jvmTest` (algorithm changes) and
`./gradlew :composeApp:assembleDebug` (UI changes) and report the result.

## Architecture

**Read `docs/ARCHITECTURE.md` before adding a screen, algorithm, lesson or dependency.** It
defines the layers (domain in `shared`, data and presentation in `composeApp`), the feature
pattern (State + Actions + stateless Screen + ViewModel), navigation, storage, the lesson
format and the testing rules.

```
shared/      Pure Kotlin, NO Compose, NO platform APIs (except expect/actual in platform dirs).
  commonMain/.../core/        Step/trace model, Algorithm interface, complexity metadata
  commonMain/.../algorithms/  One package per topic: sorting, searching, linkedlist, stack,
                              queue, tree, heap, graph, dp, string, ...
  commonMain/.../practice/    Quiz/“predict the next step” logic, scoring, progress models
composeApp/  All UI. commonMain holds screens, visualiser renderers, player controls, theme.
             Platform dirs only hold entry points (MainActivity, MainViewController, main.kt).
server/      Optional. Nothing in the app may depend on it being reachable.
iosApp/      Xcode shell around ComposeApp framework. Keep Swift code minimal.
```

### Core idea: algorithms emit a trace, UI replays it
- Every algorithm is a **pure function** `input -> List<Step>` (or `Sequence<Step>`), where each
  `Step` is an immutable snapshot/diff (e.g. `Compare(i, j)`, `Swap(i, j)`, `Visit(node)`,
  `SetCell(r, c, v)`) plus a short explanation key (a string resource id, not English text) and
  the current pseudocode line number.
- The UI never runs the algorithm itself. It only plays back steps: play/pause, step forward/back,
  speed, scrub. Stepping back must be possible, so steps must be replayable from any index.
- Practice mode reuses the same trace: hide step N+1 and ask the learner to predict it.
- Each algorithm also exposes metadata: name key, category, time/space complexity (best/avg/worst),
  stability, pseudocode lines, and default sample input.

## Code rules

- Kotlin official code style (`kotlin.code.style=official`). Immutable data (`data class`,
  `val`, `List`) in `shared`. No global mutable state.
- Algorithms in `shared/commonMain` must not import `androidx.*`, `java.*`, `platform.*` or
  Compose. Use only Kotlin stdlib (+ kotlinx libs that support all targets).
- **Every algorithm needs tests** in `shared/src/commonTest`:
  - result correctness against a reference (e.g. `sorted()` for sorts) on random inputs,
    empty input, single element, duplicates, already sorted, reverse sorted;
  - the trace replays to the final result;
  - a step-count cap so huge inputs can't freeze the UI (inputs are bounded, e.g. arrays ≤ 64).
- UI: state hoisting + `ViewModel` (lifecycle-viewmodel-compose). Composables are stateless where
  possible and have `@Preview`. Animations via Compose animation APIs; target 60 fps, no work on
  the main thread beyond rendering.
- New dependencies must support **all** targets (android, ios, js, wasmJs) or live in a platform
  source set. Prefer no dependency over a heavy one. Add versions only via
  `gradle/libs.versions.toml`.
- Package / applicationId is `com.rahulabrol.dsa.visualiser`. Never change it: the Android
  `applicationId` cannot change after the first Play Store release.
- Delete template leftovers (`Greeting`, "Click me!") when real screens replace them.

## Content rules
- Explanations must be correct and short (one sentence per step). Pseudocode must match the
  implementation line for line.
- Text lives in string resources so it can be translated. Never concatenate translated strings;
  use format arguments.

## Git, releases and secrets
- Branch from `main`; small focused commits; conventional prefixes (`feat:`, `fix:`, `docs:`,
  `test:`, `chore:`, `ci:`).
- **Never commit:** `local.properties`, keystores (`*.jks`, `*.keystore`), `google-services.json`
  with real keys, `.idea/`, `build/`, `.gradle/`, `.kotlin/`.
- **APKs/AABs and web bundles are not committed to git.** They are built by CI and attached to
  GitHub Releases (APK) / deployed to GitHub Pages (web). Signing keys come from GitHub Actions
  secrets only.
- Bump `versionCode` and `versionName` in `composeApp/build.gradle.kts` for every release.
