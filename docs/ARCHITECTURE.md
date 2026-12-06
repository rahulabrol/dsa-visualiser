# Architecture

How Visualiser is built, and the rules that keep it that way. Read this before adding
a screen, an algorithm, a lesson or a dependency. `CLAUDE.md` has the product rules (free,
offline-first, cheap devices, accessible); this file explains how the code follows them.

## 1. The big picture

```
┌──────────────────────────── composeApp (UI, all platforms) ─────────────────────────────┐
│  App.kt + AppContainer ── navigation/Navigator (back stack)                              │
│     │                                                                                     │
│     ├─ feature screens:  roadmap · plan · today · topic · lesson · visualiser             │
│     │      stateless Composable(State, Actions)  ←  ViewModel (StateFlow)                 │
│     ├─ components:       ui (shared widgets) · player · visualiser (bars, motion) · theme │
│     └─ data:             StudyStore (settings) · LessonContent (bundled files)            │
└───────────────────────────────────────────┬──────────────────────────────────────────────┘
                                            │ depends on (never the other way)
┌───────────────────────────────── shared (pure Kotlin) ──────────────────────────────────┐
│  core        trace engine: Step, Trace, Algorithm, ArrayState                             │
│  algorithms  BubbleSort, … + AlgorithmCatalog                                             │
│  study       Curriculum, DsaCurriculum, PlanGenerator, PlanCodec, TopicProgress           │
│  content     LessonDoc + LessonParser (the lesson format)                                 │
└──────────────────────────────────────────────────────────────────────────────────────────┘
server/   optional Ktor server; nothing in the app calls it.
iosApp/   Xcode shell that hosts the ComposeApp framework.
```

There are three layers, and dependencies only point downwards:

| Layer | Where | Allowed to use | Never |
|---|---|---|---|
| **Domain** | `shared/commonMain` | Kotlin stdlib | Compose, `androidx.*`, `java.*`, platform APIs, I/O, clocks, randomness without a seed |
| **Data** | `composeApp/.../data` | domain, multiplatform libraries (settings, resources) | UI code |
| **Presentation** | `composeApp/.../<feature>`, `ui`, `player`, `visualiser`, `theme` | domain, data interfaces | business rules (those go in `shared`) |

**Rule of thumb:** if it can be tested without a screen, it belongs in `shared`. Topic
progress, plan generation, plan saving and lesson parsing all live there for that reason.

## 2. Domain (`shared`)

### 2.1 Trace engine (`core`, `algorithms`)
Every algorithm is a pure function `input -> Trace<S>`. A `Trace` is the initial state plus a
list of `Step`s. Each step holds an `Action` (a diff that can be applied, e.g. `Swap(i, j)`), an
`Explanation(key, args)` (a string resource name, never English text) and the pseudocode line
it belongs to. `Trace` keeps a snapshot every 32 steps, so `stateAt(i)` is cheap in both
directions. Traces are capped at `MAX_STEPS` and inputs at `ArrayLimits.MAX_SIZE`, so no input
can freeze the UI.

Array algorithms use `ArrayAction`s: `Compare`, `Swap`, `Move` (take one element out and insert
it elsewhere, as a merge does), `Set`, `Point` (move pointers only) and `MarkSorted`; counting sort adds a helper `counts` array
(`ShowCounts`, `Count`, `Place`), drawn as a row of boxes under the bars. `AlgorithmInfo.values`
narrows the allowed input values (counting sort takes 0–9); random and typed input respect it. Elements
keep an id as they travel, so the UI animates the same block to its new place. Mark an index
sorted only when it is in its final position (insertion sort marks nothing until the end).
Every sorting algorithm subclasses `SortingContract`, which also checks stability when
`AlgorithmInfo.stable` is true.

`AlgorithmCatalog` lists every visualiser by id. Curriculum topics (`Topic.visualiser`) and
lesson `::visual` blocks refer to these ids, and tests check that they exist.

### 2.2 Study engine (`study`)
- `Curriculum` → `StudyUnit` → `Topic` → `Lesson` (THEORY, VISUAL, PRACTICE, PROBLEM), each with
  a `Tier` (CORE < STANDARD < ADVANCED < EXTRA). `DsaCurriculum` is the real course.
  **Lesson ids are permanent:** saved progress refers to them.
- `PlanGenerator.generate(curriculum, options, done)` returns a deterministic `StudyPlan`. It
  works in day offsets plus the start weekday, so it needs no date library. `reschedule(...)`
  re-plans from today without repeating finished work.
- `PlanCodec` saves a plan as versioned plain text. Bump `DsaCurriculum.VERSION` when lesson
  ids change, and old saves are rebuilt instead of crashing.
- `TopicProgress` groups a topic's lessons into Learn / Watch / Practise / Solve with done and
  in-plan flags.

### 2.3 Content (`content`)
`LessonParser.parse(text)` turns a lesson file into a `LessonDoc` (title plus cards of
`Block`s). It **never throws**: it returns the document plus a list of `ParseIssue`s with line
numbers. The app shows whatever parsed; the tests require zero issues. See §6 for the format.
`ProblemParser.parse(text)` does the same for a problem file, giving a `ProblemDoc` (statement,
examples, hints, approach, one solution per language, complexity). `Rating` is the learner's
self-assessment after a problem.

## 3. Data (`composeApp/.../data`)

| Interface | Production | Tests and previews | Stores |
|---|---|---|---|
| `StudyStore` | `SettingsStudyStore` (SharedPreferences / NSUserDefaults / localStorage via multiplatform-settings) | `MemoryStudyStore` | plan text, start date, done ids, problem ratings, solution language |
| `LessonContent` | `BundledLessonContent` (`composeResources/files/content`) | `InMemoryLessonContent` | read-only lessons and problems |

- Everything is on the device. There are no network calls and no accounts.
- Done ids are kept separately from the plan, so making a new plan never loses progress.
- Lessons load through `Res.readBytes` and are parsed off the main thread.
- A missing translation falls back to English.

## 4. Presentation (`composeApp`)

### 4.1 Feature pattern
Each feature package (`roadmap`, `plan`, `today`, `topic`, `lesson`, `visualiser`) follows the
same shape:

```kotlin
// 1. State: an immutable data class (or sealed interface for loading states)
sealed interface LessonUiState { Loading; Ready(doc); Missing; Failed }

// 2. ViewModel: owns the state as StateFlow, takes its dependencies through the constructor
class LessonViewModel(lessonId, content: LessonContent, language) : ViewModel()

// 3. Actions: a plain class of callbacks
class LessonActions(val finish: () -> Unit, val back: () -> Unit)

// 4. Screen: stateless, draws the State, reports through Actions, has a @Preview
@Composable fun LessonReaderScreen(state: LessonUiState, done: Boolean, actions: LessonActions)
```

- Screens never create ViewModels or touch data. `App.kt` connects them.
- Only short-lived visual state stays in the composable: which tab or card is showing,
  whether a unit is expanded. Anything that must survive a restart goes through a ViewModel
  into a store.
- **Features don't import other features.** Shared widgets go in `ui/` (e.g. `formatDate`,
  `taskIcon`); visualiser parts (`ArrayBars`, `ExplanationCard`,
  `PlayerControls`) live in `visualiser/` and `player/` so a lesson can embed them.
- App-wide study state (plan, done ids, readable lessons, set-up previews) lives in one
  `StudyViewModel`, because Roadmap, Today, Topic and the lesson reader all read it.

### 4.2 Navigation
`navigation/Navigator` is a small back stack of `Screen` values. Three are tabs (`Today`,
`Roadmap`, `Progress`, shown in `TabBar`); the rest are pushed on top (`Setup`,
`CourseRoadmap`, `Topic`, `Lesson`, `Problem`, `Visualiser`). `Welcome` is the root on a fresh
install only (`StudyViewModel.showWelcome`: never welcomed, no plan, nothing done); its buttons
switch to a tab, so it never stays in the stack. The Roadmap tab lists every
roadmap in `shared`'s `RoadmapCatalog`, grouped skill-based and role-based; one with a
`Curriculum` pushes `CourseRoadmap(id)`, the rest show as coming soon. To add a roadmap, add it
to the catalog with its `roadmap_<id>_title`, `_summary` and `_short` strings (a test checks
they exist), and give it a `Curriculum` once its content is ready. Back on a tab root other than Today goes to Today, then
leaves the app. `NavHost` plays the moves: push slides in from the right, pop reverses it, a
tab switch cross-fades. It drives a `SeekableTransitionState` from `PredictiveBackHandler`, so
the Android back gesture previews the screen underneath; iOS swipe-back and the browser's back
use the same handler. `Screen.Tabs` is a getter, not a stored list: a stored list built while
the interface initialises holds `null` for the object being initialised. A
navigation library is deliberately not used, to keep the APK small. Revisit if deep links or
many more screens arrive.

### 4.3 Design kit (`theme/`, `ui/Design.kt`)
One brand look on every platform (like coding-practice sites), with native behaviour: the
platform's back gesture, haptics, system font scale and dark mode.
- `theme/Theme.kt`: a full Material 3 colour scheme for light and dark (cool grey background,
  white cards, one blue accent), `AppTheme.colors` for difficulty and success colours
  (Okabe–Ito based, colour-blind safe), Inter typography and the shape scale.
- `ui/Design.kt`: build screens from these, not raw Material widgets: `AppScaffold` (large
  collapsing title on tab roots, pinned bar with a title that fades in on detail screens),
  `AppCard`, `SectionHeader`, `Badge`/`DifficultyBadge`/`TierPill`, `PrimaryButton`/
  `TonalButton`/`SecondaryButton`, `ChoiceChip`, `ProgressBar`/`ProgressRing`, `DoneToggle`,
  `EmptyState`, `IconText`, `rememberHaptics()` and the `Space` constants.
- Icons are Material Symbols Rounded converted to vector XML in
  `composeResources/drawable/ic_*.xml` (`_fill1` = filled variant). Add only icons you use.
  Fonts are Inter subsets (four static weights) in `composeResources/font/`. Licences are
  credited in the README.

### 4.4 Dependency injection
`AppContainer` builds the stores and content source by hand. There is no DI framework, for the
same reason. `App(container)` takes it as a parameter, so a test or preview can pass fakes.

### 4.5 UI rules (from CLAUDE.md, applied)
- **Text:** every user-visible string is in `composeResources/values/strings.xml`. Use format
  arguments; never join translated pieces. Domain code emits keys, and `textOf(key)` resolves
  them. `StringKeysTest` checks that every key exists.
- **Colour:** never the only signal. Selected chips get a tick, finished tabs get a tick, tiers
  are words, the current card dot is wider, and callouts are labelled ("Tip").
- **Touch:** targets are at least 48dp. Every control has a content description or a
  meaningful label.
- **Layout:** design at 360dp first. Content is capped at 640dp on wide screens
  (`contentWidth()`). Tabs scroll instead of truncating.
- **Motion:** Compose animation APIs only; visualiser curves live in `visualiser/Motion.kt`.

## 5. How data flows: three examples

**Opening the app.** `App` creates `StudyViewModel(store, content)`. That loads the plan
(`PlanCodec.decode`), the start date and the done ids, then reads `files/content/index.txt` in
the background to learn which lessons are readable. The `Navigator` always starts on `Today`, which shows the plan if there
is a plan; without one it shows an empty state that leads to set-up.

**Ticking a task.** `TodayScreen` calls `actions.toggleDone(id)`, `StudyViewModel` saves the
new done set to the store, the state updates, and every screen that reads it recomposes.

**Reading a lesson.** On the Topic's Learn tab, "Start reading" pushes `Screen.Lesson(id)`.
`App` makes a `LessonViewModel`, which calls `BundledLessonContent.lesson(id, language)`: read
the file, fall back to English, then parse. The reader pages through the cards. Each `::visual`
block runs its own `PlayerViewModel` started on the lesson's input. "Finish and mark done"
calls `StudyViewModel.markDone(id)` and pops back to the topic.

## 6. Writing lessons

Lessons are data, not code. A contributor can add or translate one without touching Kotlin.

**Where:** `composeApp/src/commonMain/composeResources/files/content/<language>/<lesson id>.md`,
for example `en/bubble.theory.md`. The id must be a lesson in `DsaCurriculum`. Add every English
lesson id to `files/content/index.txt`, which is how the app knows a lesson exists without
opening it.

**Format** (a tiny Markdown subset, parsed in `shared` with no library):

````markdown
# Lesson title                     ← first line, required

## Heading                         ← also ### for a smaller heading
A paragraph, joined across lines until a blank line, with **bold**, *italic* and `code`.
Use \* for a literal star.

- bullet item
1. numbered item

```                                ← fenced code, kept exactly as written
for i from 0 to n - 2
```

:::tip                             ← also :::note and :::warning; no cards inside
One short, useful aside.
:::

::visual{algo=bubble_sort input=5,1,4,2}   ← a live visualiser; no spaces in input

::diagram{name=growth}             ← a drawn figure: growth or topic_steps (DiagramKind)

---                                ← starts the next card
````

A new diagram is a `DiagramKind` entry in `shared` plus a composable in
`ui/blocks/Diagrams.kt`. Its labels come from string resources, and it must read without colour
(dash patterns, names next to lines, a content description).

**Content rules**
- One idea per card, and roughly a sentence per point.
- Original wording and examples only.
- Pseudocode must match the algorithm's pseudocode line for line.
- Choose `::visual` inputs that show the point. For example, put the largest value first if
  the card says "watch it travel right".

**Problems** (lesson ids ending `.p1`, `.p2`, …) use the same inline syntax inside sections.
Each section starts with a directive line and runs to the next one:

````markdown
# Pair with a given sum
::problem{difficulty=easy}          ← easy, medium or hard
::statement
What to solve, in a paragraph or two.
::example                           ← one or more; blank lines between Input/Output lines
**Input:** `a = [1, 3]`
::constraints                       ← optional
- 2 ≤ n ≤ 10^5                      ← write 10^5: superscripts like 10⁵ don't render on web
::hint                              ← one or more, from a nudge to almost the answer
Smallest useful nudge.
::approach
The full idea, with a :::warning for the classic bug.
::solution{lang=cpp}                ← one code block each, for cpp, java, python, in that order
```
code
```
::complexity{time=O(n) space=O(1)}
````

Every solution must be correct: `ProblemSolutionsTest` holds a Kotlin version of each problem,
checked against its examples and a brute force.

**Translations** go in `<language>/` with the same file names. They must keep the same number
of cards and the same `::visual` blocks. Anything missing falls back to English.

**Checks:** `shared/src/jvmTest/.../ContentFilesTest` reads every file and fails on:
- any parse issue;
- an unknown lesson id;
- an unknown visualiser or invalid input;
- an index that doesn't match the English files;
- a translation that drifts from the English cards or visuals;
- a problem without exactly the C++, Java and Python solutions, or a translation that changes
  its hints, examples or solutions.

`StringsFileTest` also rejects `\'` in `strings.xml` (Compose resources show the backslash) and
superscript characters that the web font can't draw. Gradle reruns both whenever
`composeResources` changes.

## 7. Testing

| What | Where | Run |
|---|---|---|
| Algorithms, trace replay, step caps | `shared/commonTest` | `./gradlew :shared:jvmTest` (fast) or `:shared:allTests` |
| Plan generator, codec, curriculum, topic progress | `shared/commonTest` | same |
| Lesson and problem parsers | `shared/commonTest` | same |
| Shipped lesson and problem files, problem solutions, strings.xml | `shared/jvmTest` | `:shared:jvmTest` |
| ViewModels (player, study, lesson, problem), stored settings, string keys, motion curves | `composeApp/commonTest` | `./gradlew :composeApp:testDebugUnitTest` |
| Optional server | `server/src/test` | `./gradlew :server:test` |

- ViewModel tests use `Dispatchers.setMain(UnconfinedTestDispatcher())` and pass fakes:
  `MemoryStudyStore`, `InMemoryLessonContent`, a fixed `clock`, and `background =
  Dispatchers.Main`.
- **Check on a device too.** JVM tests can't catch platform differences. For example, Android's
  ICU regex rejects an unescaped `}` that the JVM accepts. Escape regex metacharacters, and open
  a lesson on Android (and web) after parser changes.
- Before calling a change done: `:shared:jvmTest`, `:composeApp:testDebugUnitTest` and
  `:composeApp:assembleDebug`. For multiplatform changes, also compile
  `:composeApp:compileKotlinWasmJs` and `:composeApp:compileKotlinIosSimulatorArm64`.

## 8. Recipes

**Add an algorithm**
1. Write it in `shared/.../algorithms/<topic>/` as a pure `Algorithm`.
2. Put explanation keys and pseudocode lines in `strings.xml`.
3. Register it in `AlgorithmCatalog`.
4. Set `visualiser = "<id>"` on its topic in `DsaCurriculum`.
5. Add tests using `SortingContract` (or an equivalent).

**Add or translate a lesson or problem:** follow §6, add its id to `index.txt`, then run
`:shared:jvmTest`. For a problem, also add its Kotlin version to `ProblemSolutionsTest`.

**Add a screen**
1. Create a new package with `State` + `Actions` + a stateless `Screen` with a `@Preview`, and
   a ViewModel if it loads or owns data.
2. Add a `Screen` case to `Navigator`.
3. Connect it in `App.kt`.
4. Put its strings in `strings.xml`.

**Add stored data:** add it to the `StudyStore` interface and both implementations. Version the
format if old saves could misread it.

**Add a dependency:**
1. It must support android, ios, js and wasmJs, or live in a platform source set.
2. Add it through `gradle/libs.versions.toml`.
3. Check the release APK stays under 15 MB.
4. Prefer no dependency over a heavy one.

## 9. Decisions

| Decision | Why | Revisit when |
|---|---|---|
| Algorithms emit traces; the UI only replays | Stepping back, scrubbing and practice ("predict the next step") all come for free | never |
| One brand look on all platforms, native behaviour (back gesture, haptics) | Learners switch devices; one design is cheaper to build and test | a platform's users report it feels foreign |
| Inter and Material Symbols bundled as subsets | Same look offline everywhere; about 300 KB of fonts | APK budget gets tight |
| Own back stack, no navigation library | Few screens; smaller APK | deep links or 10+ screens |
| Hand-wired `AppContainer`, no DI framework | Small graph; readable; smaller APK | many more dependencies |
| Plan saved as versioned text (`PlanCodec`) | No serialization library; easy to debug | export/import needs a richer format |
| Lessons as a Markdown subset with our own parser | No library on any target; translators edit text files | the format needs tables or images |
| Day offsets in the generator; dates only in the UI | Pure and deterministic; easy to test | never |
| Problem help revealed in stages (hints, approach, code) and self-rated | Learners take only the help they need; honest ratings drive revision | revision days are built |
| Solutions in C++, Java and Python | The languages most used in placements; fewer languages, fewer bugs | learners ask for another |
| `index.txt` lists the readable lessons | Knowing which lessons exist needs no file reads; a test keeps it in sync | content is generated by a build step |
