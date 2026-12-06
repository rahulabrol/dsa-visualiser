# Roadmap: Visualiser

**Goal:** a free app that anyone, anywhere, can use to learn computer science by watching it run
step by step and then practising it. It should work on a cheap phone, offline, for free. The first
course is DSA; system design, databases, AOSP and more come later (Phase 6).

## Where we are (review, Dec 2026)

| Area | State |
|---|---|
| Stack | Kotlin 2.3, Compose Multiplatform 1.10, AGP 8.11, Ktor 3.3. Modern and fine. |
| Targets | Android (minSdk 24), iOS (arm64 + sim), Web (Wasm + JS), Ktor server |
| Features | Trace engine, step player and animated array visualiser (named pointers, choreographed swaps and moves, gliding code highlight); bubble, selection, insertion, merge, quick and counting sort |
| Tests | Trace engine + reusable sorting contract (empty, duplicates, random, replay, step cap) |
| Git / CI / license | GitHub, Apache-2.0, CI on PRs, release workflow on `v*` tags |
| Release | v0.2.0 on GitHub Releases (signed APK, R8 shrinking, 1.8 MB) and GitHub Pages (web) |
| Package | Renamed to `com.rahulabrol.dsa.visualiser` |

## Why this stack can serve billions for free
- **Zero running cost:** everything runs on the device. Web build = static files on GitHub Pages.
  APKs come from GitHub Releases (later also F-Droid and Play Store). No backend is needed.
- **One codebase** reaches Android, iOS and the browser (Chromebooks, school PCs).
- **Low-end friendly:** minSdk 24 covers about 98% of active Android devices. Add R8 shrinking to keep the APK small.

## Phases

### Phase 0: Foundation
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
- [x] Sorting: bubble, selection, insertion, merge, quick, counting
- [x] Custom input (type an array or randomise) with size limits
- **Ship v0.1:** APK on GitHub Releases plus a web link

### Phase 2: Study path (see [STUDY_PLAN.md](STUDY_PLAN.md))
- [x] Study engine in `shared`: curriculum model, plan generator (1 / 3 / 6 / 12 months),
      trimming, even pacing, rescheduling, with tests
- [x] Content parser (lesson format in `shared/content`, validated by `ContentFilesTest`)
- [ ] Spaced repetition
- [x] Navigation, DSA roadmap home, plan setup (duration, study days, start date), Today screen
- [x] Topic screen: Learn → Watch → Practise → Solve on one page, "Up next", done ticks, extra practice, prerequisites
- [x] Local progress storage (no account)
- [x] Study calendar on Progress: start date, studied days (tick), missed planned days (cross), streak
- [ ] Export/import progress file
- [x] Lesson reader with inline visualisers; first lessons: How to use this course, Big-O, Bubble sort
- [x] Architecture documented in `docs/ARCHITECTURE.md`
- [x] Problem screen: statement, examples, progressive hints, approach, solutions, self-rating
- [x] Roadmap tab listing skill-based and role-based roadmaps (DSA ready, the rest coming soon)
- [x] First-launch welcome, app icon and name "Visualiser", "Up next" card on Today
- [ ] Content: Unit 0 Foundations and Unit 1 Arrays, fully authored
- **Shipped v0.2.0:** the study experience and the full design review. The Unit 0–1 content is
  still to come; finishing it is the next milestone (v0.3).

### Phase 3: Linear units (content + visualisers + practice + problems per unit)
- [ ] Searching: linear, binary search and variants
- [ ] Sorting unit content (uses Phase 1 visualisers)
- [ ] Strings, Hashing (chaining and open addressing)
- [ ] Linked lists, Stacks & queues (incl. monotonic stack)

### Phase 4: Non-linear units
- [ ] Recursion & backtracking (recursion tree, subsets, N-Queens)
- [ ] Trees (traversals, BST, AVL), Heaps / priority queue
- [ ] Graphs with an editable graph canvas: BFS, DFS, topo sort, Dijkstra, union-find, MST
- [ ] Greedy, Dynamic programming (DP table visualiser), Advanced (tries, segment trees, bits)
- [ ] Unit tests and revision weeks across all units

### Phase 5: Reach and scale
- English only (decided Dec 2026); no translations planned
- [ ] Accessibility pass: TalkBack/VoiceOver narration of each step, colour-blind palette
- [ ] PWA (installable and offline) for the web build
- [ ] Distribution: Play Store, F-Droid, App Store
- [ ] Contributor guide so the community can add algorithms through a simple template
- [ ] Optional, later: opt-in sync and shared challenge links. Only if it can stay free to run.
- [ ] **Lesson updates without an app release** (proposed Dec 2026). Lessons stay Markdown in
      this repo. On merge to `main`, CI publishes them to GitHub Pages with a `manifest.json`
      (content version, minimum app version, file hashes). The app keeps the bundled lessons as
      the offline fallback, checks the manifest in the background at most once a day, downloads
      only changed files, verifies hashes, and caches them on the device; it reads cache first,
      then bundled. Settings switch "Download lesson updates" (Wi-Fi only optional); README notes
      that it fetches files from GitHub Pages and sends nothing about the user. Chosen over
      Firebase: free with no account, works on Android/iOS/Web, ~0 MB added, no Google Play
      services needed, and every lesson is checked by CI in a PR before it goes live.
- [ ] **Profiles and onboarding** (decided Dec 2026). Login is never required.
  - Step 1, local profiles on one device: "Who's studying?" on launch; each profile has its own
    name, avatar colour, plan, progress, streak and settings. Offline, no account, no server.
    Existing users' data becomes the first profile, with nothing lost.
  - Onboarding extends the first-launch welcome: your name and colour, what you want to learn
    (DSA now, more courses later), then plan setup.
  - Step 2, later and optional: sign in per profile only to back up progress and continue on
    another device. Needs a backend with Web support (Supabase preferred over Firebase SDKs),
    a privacy policy, account deletion and Play Store data-safety answers.

### Phase 6: More courses
- [ ] Make the app course-neutral: a course picker, with DSA as the first course
- [ ] System design, databases, AOSP and other courses, each with its own visualisers
- [ ] Keep one engine: every course emits traces the same player replays

## Definition of done for each new algorithm
1. Pure implementation in `shared` that emits a `Step` trace
2. Tests: correctness, edge cases, and a check that the trace replays to the result
3. Metadata: complexity, pseudocode, explanations in string resources
4. Works in the visualiser on Android and Web at 360dp width
5. At least one practice question

## Definition of done for each new topic
1. Theory cards (one idea per card) with at least one inline visualiser
2. Practice checks the app can grade offline (predict-next-step, MCQ or dry-run)
3. Problems for every tier, in our own words, each with hints, approach, solutions and a tested
   reference solution
4. Tier and minutes set so plan generation includes it correctly
5. Reviewed for correctness by a second person
