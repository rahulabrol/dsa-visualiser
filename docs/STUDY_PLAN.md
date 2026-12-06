# Study path: product plan

Turn the app from "a set of visualisers" into **a course a student can follow from day one to
interview-ready**, at their own pace, offline, for free.

```
Home: DSA roadmap  ->  Pick a duration  ->  Today's plan  ->  Topic
(see the whole map)    (1 / 3 / 6 / 12      (what to do     (Learn -> Watch -> Practise -> Solve)
                        months)              today)
```

## 1. User journey

1. **First launch: the roadmap.** A vertical path of units (Foundations → Arrays → … → Dynamic
   programming), each a node showing its topics and estimated hours. The learner can explore it
   freely before committing to anything. No login, no sign-up.
2. **"Start studying" → choose a duration.**
   | Plan | Pace | Who it's for | What's included (measured, see below) |
   |---|---|---|---|
   | 1 month | ~2 h/day, every day | Interview soon, revising | 33 core topics, ~50 must-do problems |
   | 3 months | ~1.5 h/day | Placement season | 55 core + standard topics, ~115 problems |
   | 6 months | ~1 h/day | Steady learner (recommended) | 63 topics (all but extras), ~140 problems |
   | 1 year | ~45 min/day | Beginner, alongside college | All 70 topics, ~215 problems |
   | Custom (later) | They choose days/week and minutes/day | Anyone | Fitted to their time |

   **1 month needs every day.** On weekdays only it is ~20 study days, which can't hold the core
   at 2 h/day. The generator reports this instead of hiding it, and the setup screen should
   explain it and suggest every day or 3 months.

   Two quick questions follow: **study days** (every day / weekdays only) and **start date**
   (today by default). The app shows a preview, e.g. "6 months · 1 h a day · 24 topics ·
   180 problems · ends 3 Jun", before the learner confirms.
3. **Today screen** (the new home once a plan exists): today's 2–4 tasks with time estimates, a
   progress ring for the week, and a "continue where you left off" button. Missed a day? Tasks
   roll forward and the end date moves. There is no guilt messaging and no lost streaks; the app
   shows "You're 2 days behind. Catch up this weekend, or move the end date."
4. **A topic** (e.g. *Arrays → Two pointers*) always has the same four steps, in order:
   1. **Learn**: short theory cards (one idea per card) with diagrams and *inline live
      visualisers* (our existing player, embedded).
   2. **Watch**: the full visualiser for the topic's algorithms, with pseudocode.
   3. **Practise**: quick checks the app can grade offline: *predict the next step*, complexity
      MCQs, dry-run exercises ("fill in the array after pass 2").
   4. **Solve**: coding problems, from easy to medium to hard, each with a statement, examples,
      progressive hints, an explained approach and solutions in several languages.
5. **Revision** is built into the plan with spaced repetition: problems the learner found hard
   come back after 1, 3, 7 and 21 days. Every unit ends with a **unit test** (timed mixed quiz).
6. **Progress**: per-unit completion, problems solved by difficulty and pattern, time studied.
   All stored on the device.

## 2. Curriculum

Ordered so that each unit only needs earlier ones. **Tier** decides which plans include a topic:
`C` = core (all plans), `S` = standard (3 months and up), `A` = advanced (6 months and up),
`X` = extra (1 year only).

| # | Unit | Topics (tier) | Visualisers (have / planned) |
|---|---|---|---|
| 0 | Foundations | How to use this course (C), Big-O & complexity (C), Recursion basics (C), Maths for DSA: modulo, GCD, primes (S) | complexity growth chart, call stack |
| 1 | Arrays | Linear arrays & memory (C), Traversal/insert/delete (C), Prefix sums (C), Two pointers (C), Sliding window (C), Kadane's algorithm (S), 2-D arrays & matrices (S), Difference arrays (A) | array cells, pointers ✔ |
| 2 | Searching | Linear search (C), Binary search (C), Binary search on answer (S), Search in rotated array (S) | binary search range |
| 3 | Sorting | Bubble ✔ (C), Selection (C), Insertion (C), Merge (C), Quick (C), Counting (S), Heap sort (A, after Heaps) | bars ✔ |
| 4 | Strings | Basics & immutability (C), Palindromes & reversal (C), Frequency counting (C), Pattern matching naive (S), KMP / Z (A), Rabin–Karp (X) | character cells |
| 5 | Hashing | Hash maps & sets (C), Collisions: chaining / open addressing (S), Classic patterns: two-sum, anagrams (C) | bucket table |
| 6 | Linked lists | Singly (C), Doubly (S), Reverse (C), Fast & slow pointers / cycle (C), Merge lists (S) | node-and-arrow |
| 7 | Stacks & queues | Stack (C), Queue & circular queue (C), Deque (S), Monotonic stack (S), Monotonic queue (A) | stack/queue |
| 8 | Recursion & backtracking | Recursion tree (C), Subsets & permutations (S), N-Queens (A), Sudoku (X) | recursion tree |
| 9 | Trees | Binary trees & traversals (C), BST (C), Height/diameter/LCA (S), Balanced trees / AVL (X) | tree |
| 10 | Heaps | Heap & priority queue (C), Top-K problems (S), Median of stream (A) | heap tree + array |
| 11 | Graphs | Representation (C), BFS (C), DFS (C), Topological sort (S), Dijkstra (S), Union-find (S), MST (A), Bellman-Ford / Floyd (X) | editable graph |
| 12 | Greedy | Activity selection, intervals (S), Huffman (X) | intervals |
| 13 | Dynamic programming | 1-D DP (C), 2-D DP / grids (S), Knapsack (S), LCS / edit distance (A), DP on trees/bitmask (X) | DP table |
| 14 | Advanced | Tries (A), Segment tree / Fenwick (X), Bit manipulation (S) | trie, tree |

Each topic is written with problems for its own tier and every higher tier (about 10 for a core
topic), so there is always more to practise than a plan can schedule. A plan takes the most
important problems that fit its time, and every topic keeps at least one. The numbers in the
table above are measured with a realistic copy of this curriculum by `PlanReportTest`. Rerun it
whenever presets or content change, and update the table.

## 3. How a plan is generated

A pure function in `shared` (no UI and no platform code), so it's fully unit-tested:

```
generatePlan(curriculum, PlanOptions(duration, studyDays, dailyMinutes, startDate)) -> StudyPlan
```

1. **Select** lessons whose tier is allowed for the duration. If even core content doesn't fit,
   say so honestly ("1 month needs ~2 h/day for the core topics") and never silently drop core.
2. **Order** them topologically by prerequisites (curriculum order already respects this).
3. **Pack** them into study days by minutes, never splitting a lesson, and keeping a topic's
   Learn → Watch → Practise → Solve order.
4. **Reserve** ~10 % of days as buffer/catch-up, one revision slot per week, and a unit-test day
   at the end of each unit.
5. **Trim** to fit: if there's too little time, drop the lowest-priority *problems* first (each
   problem has a priority), then `X` and `A` topics, and tell the learner what was left out.
6. **Reschedule** when days are missed or the duration changes. Completed work is kept and
   only the remaining tasks are re-packed from today.

Tests: every core lesson is present, prerequisites come first, no day exceeds its budget, the
same input gives the same plan, rescheduling never loses completed work, and edge cases
(weekdays-only, start on a Sunday, a 1-month plan with heavy content) are handled.

## 4. Content model

Content is **data, not code**, so contributors can add topics without touching Kotlin, and so it
can be translated.

```
Curriculum
 └─ Unit(id, titleKey, topics)
     └─ Topic(id, titleKey, tier, prerequisites, minutes)
         ├─ Lesson(kind = THEORY | VISUAL | PRACTICE | PROBLEM | REVISION, id, minutes, tier)
         └─ Problem(id, titleKey, difficulty, patterns, priority, statement, examples,
                    constraints, hints[], approach, solutions{lang -> code}, complexity,
                    visualiserId?, dryRun?)
```

- **Files:** `composeApp/src/commonMain/composeResources/files/content/<locale>/…`, using one
  small Markdown-like file per lesson or problem, with a fallback to `en` when a translation is
  missing.
- **Format:** a deliberately tiny Markdown subset (headings, paragraphs, lists, code blocks,
  callouts) plus one custom block, `::visual{algo=bubble_sort input=5,1,4,2}`, which embeds a
  live mini-visualiser. A small parser in `shared` handles it, so no Markdown library is needed.
- **Original content only.** Problems are classic patterns *written in our own words with our
  own examples*. We never copy statements from LeetCode, GeeksforGeeks or other sites. Optional
  "also practise on…" links can point to external judges.
- **Correctness:** every solution has a test in `shared/commonTest` (the Kotlin solution is
  run against the examples). Every problem needs a reviewer.

## 5. Coding questions without the internet

Running arbitrary code on a cheap phone, offline, isn't realistic for v1. So:

1. **Solve on paper or in your own editor.** The app gives the statement and examples, then
   progressive hints, then the approach, then the full solution.
2. **Self-assessment** after each problem: *Solved* / *Solved with hints* / *Couldn't solve*.
   This feeds spaced repetition and the progress screen.
3. **Graded offline checks** where possible: dry-run exercises, "what does this code output?",
   choosing the right complexity, and ordering scrambled solution lines (Parsons problems).
4. **Later, optional:** a code runner on web/desktop only (e.g. a JS or Python sandbox in the
   browser). It must never be needed to complete the course.

## 6. Screens

| Screen | Contents |
|---|---|
| Roadmap (home before a plan) | Vertical path of units; tap a unit to see its topics and hours; "Start studying" button |
| Plan setup | Duration cards, study days, start date, preview, confirm |
| Today (home with a plan) | Today's tasks, weekly ring, behind/ahead banner, continue button |
| Unit | Topics with progress, unit test |
| Topic | Learn / Watch / Practise / Solve tabs, done ticks |
| Lesson reader | Swipeable cards, inline visualisers, "mark as done" |
| Problem | Statement, examples, hints (revealed one by one), approach, solution with language tabs, self-rating |
| Progress | Study calendar (start date, studied and missed days, streak), units done, problems by difficulty and pattern, time studied, revision due |
| Settings | Change plan, theme, solution language, reset progress, export/import progress file |

## 7. Technical decisions

- **Navigation:** a small back stack in a ViewModel (`composeApp/.../navigation/Navigator.kt`)
  with Compose's `BackHandler`. Four screens don't need a navigation library; revisit if deep
  links or many more screens arrive.
- **Progress storage:** `multiplatform-settings` (no-arg): SharedPreferences, NSUserDefaults, or
  `localStorage` on web. The plan is saved as plain versioned text by `PlanCodec` in `shared`,
  so no serialization library is needed. Finished lesson ids are kept separately and survive a
  new plan. Export/import comes later.
- **Dates:** `kotlinx-datetime` in the app only. The generator works in day offsets.
- All dependencies support android, ios, js and wasmJs and come from `libs.versions.toml`.
  Debug APK is 12.9 MB.
- **New packages:** `shared/.../study/` (curriculum model, plan generator, spaced repetition),
  `shared/.../content/` (parser), `composeApp/.../roadmap`, `…/plan`, `…/today`, `…/topic`,
  `…/problem`.

## 8. Delivery order

1. **Study-path engine** (`shared`, no UI): curriculum model, plan generator, rescheduling,
   spaced repetition, content parser. All with tests.
2. **Navigation + roadmap + plan setup + today screen**, using placeholder content for units not
   yet written, clearly marked "coming soon" and excluded from plans.
3. **Topic and lesson reader with inline visualisers**, then the problem screen with hints,
   solutions and self-rating.
4. **Unit 0 Foundations + Unit 1 Arrays fully authored** (theory, visualisers, practice, problems).
   **Ship v0.2.**
5. **One unit at a time**, in curriculum order: each unit = content + its visualisers + practice +
   problems + review. Searching and Sorting come next, since their visualisers are the closest
   to done.
6. Unit tests, spaced-repetition revision days, progress screen polish, export/import.

## 9. Open decisions

1. ~~**Solution languages**~~ **Decided:** C++, Java and Python, in that order (most used in
   placements). Kotlin can be added later if learners ask.
2. **Daily-time question:** should plan setup also ask "how much time per day?" (more accurate),
   or keep the four fixed presets (simpler)? Recommendation: presets now, "Custom" later.
3. ~~**Course language**~~ **Decided:** English only. No translations are planned. Text
   still lives in string resources and lesson files (CLAUDE.md rule), so this stays cheap to
   revisit.
4. **Certificates / sharing a finished plan:** nice motivation, but needs care to stay free
   and offline. Recommendation: later, as a locally generated image.
