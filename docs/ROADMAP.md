# Roadmap: DSA Visualiser

**Goal:** a free app that anyone, anywhere, can use to learn DSA by watching algorithms run step by
step and then practising them. It should work on a cheap phone, offline, in their own language.

## Where we are (review, Dec 2026)

| Area | State |
|---|---|
| Stack | Kotlin 2.3, Compose Multiplatform 1.10, AGP 8.11, Ktor 3.3. Modern and fine. |
| Targets | Android (minSdk 24), iOS (arm64 + sim), Web (Wasm + JS), Ktor server |
| Features | Trace engine, step player and animated array visualiser (named pointers, choreographed swaps, gliding code highlight), running bubble sort |
| Tests | Trace engine + reusable sorting contract (empty, duplicates, random, replay, step cap) |
| Git / CI / license | GitHub, Apache-2.0, CI on PRs, release workflow on `v*` tags |
| Release | `isMinifyEnabled = false`, no signing config, versionCode 1 |
| Package | Renamed to `com.rahulabrol.dsa.visualiser` |

## Why this stack can serve billions for free
- **Zero running cost:** everything runs on the device. Web build = static files on GitHub Pages.
  APKs come from GitHub Releases (later also F-Droid and Play Store). No backend is needed.
- **One codebase** reaches Android, iOS and the browser (Chromebooks, school PCs).
- **Low-end friendly:** minSdk 24 covers about 98% of active Android devices. Add R8 shrinking to keep the APK small.

## Phases

### Phase 0: Foundation (now)
- [x] `git init`, add LICENSE (Apache-2.0), push to GitHub
- [x] CLAUDE.md rules, README
- [ ] CONTRIBUTING.md
- [x] Package name fixed (`visualiser`)
- [x] GitHub Actions: run tests and build a debug APK on every PR. On a `v*` tag, build a signed
      release APK, attach it to the GitHub Release, and deploy the Wasm build to GitHub Pages
- [x] Turn on R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) for release

### Phase 1: Engine and first visualiser (MVP)
- [x] `shared/core`: `Step` model, `Algorithm` interface, metadata (complexity, pseudocode)
- [x] Step player in `composeApp`: play/pause, step forward/back, speed, scrubber
- [x] Array bar renderer and pseudocode panel that highlights the current line
- [ ] Sorting: ~~bubble~~ (done), selection, insertion, merge, quick, heap, counting
- [ ] Custom input (type an array or randomise) with size limits
- [ ] Home screen: topic list → algorithm → visualiser
- **Ship v0.1:** APK on GitHub Releases plus a web link

### Phase 2: Linear structures and searching
- [ ] Linear/binary search, two pointers, sliding window, prefix sums
- [ ] Stack, queue, deque, linked list (insert/delete/reverse/cycle detection)
- [ ] Hashing (chaining and open addressing)

### Phase 3: Non-linear structures
- [ ] Binary tree traversals, BST insert/delete/search, AVL rotations
- [ ] Heap / priority queue, trie, union-find
- [ ] Graphs: BFS, DFS, Dijkstra, topological sort, MST (Kruskal/Prim), with an editable graph canvas
- [ ] DP table visualiser: fibonacci, knapsack, LCS, edit distance, coin change
- [ ] Recursion tree and backtracking (N-Queens, subsets)

### Phase 4: Practice (the "practising DSA" part)
- [ ] **Predict the next step:** pause the trace and ask which elements get swapped or visited next
- [ ] Complexity quizzes and "which algorithm is this?" challenges
- [ ] Dry-run exercises: the learner fills in the DP table or traversal order and the app checks it
- [ ] Local progress, streaks and spaced repetition (stored on device, no account)
- [ ] Problem sets mapped to common interview patterns

### Phase 5: Reach and scale
- [ ] Translations (Hindi, Spanish, Portuguese, Bengali, Indonesian, Arabic, ...) via community
- [ ] Accessibility pass: TalkBack/VoiceOver narration of each step, colour-blind palette
- [ ] PWA (installable and offline) for the web build
- [ ] Distribution: Play Store, F-Droid, App Store
- [ ] Contributor guide so the community can add algorithms through a simple template
- [ ] Optional, later: opt-in sync and shared challenge links. Only if it can stay free to run.

## Definition of done for each new algorithm
1. Pure implementation in `shared` that emits a `Step` trace
2. Tests: correctness, edge cases, and a check that the trace replays to the result
3. Metadata: complexity, pseudocode, explanations in string resources
4. Works in the visualiser on Android and Web at 360dp width
5. At least one practice question
