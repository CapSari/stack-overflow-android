# Stack — Stack Overflow Search (Android)

###  [**Download the APK**](https://github.com/CapSari/stack-overflow-android/raw/main/dist/stack-overflow-search-debug.apk)

A native Android app for searching Stack Overflow questions and reading the
full question with all of its answers. Built as a senior Android take-home
assignment, with an emphasis on clean architecture, testability, and a
polished UI that adapts to light/dark theme and scales across device sizes.

## Screenshots

| | Light | Dark |
|---|---|---|
| **Splash** | ![](docs/screenshots/light_00_splash.png) | — |
| **Search — empty state** | ![](docs/screenshots/light_01_search_empty.png) | ![](docs/screenshots/dark_01_search_empty.png) |
| **Search — recent history** | ![](docs/screenshots/light_01b_search_history.png) | ![](docs/screenshots/dark_01b_search_history.png) |
| **Search — loading (skeleton)** | ![](docs/screenshots/light_02b_skeleton_loading.png) | — |
| **Search — results** | ![](docs/screenshots/light_02_search_results.png) | ![](docs/screenshots/dark_02_search_results.png) |
| **Question detail** | ![](docs/screenshots/light_03_detail.png) | ![](docs/screenshots/dark_03_detail.png) |
| **Question detail — answers** | ![](docs/screenshots/light_04_detail_answers.png) | ![](docs/screenshots/dark_04_detail_answers.png) |

*(The "recent history" screenshots show entries recorded while live-typing —
`Java`, `JavaS`, `JavaSc`... — a real, unedited capture of the debounced
auto-search-and-record pipeline described below, not staged data.)*

## What it does

- **Search** Stack Overflow questions by keyword/phrase. Results start
  appearing automatically once you type more than 3 characters (debounced,
  cancels stale in-flight requests), or you can submit explicitly with the
  keyboard's search action.
- **Recent searches**, backed by Room, shown on the empty search state with
  per-item removal and a "Clear all" action, plus quick-search suggestion
  chips for common topics.
- Tap a result to see the **full question and all of its answers**, sorted
  by Active / Oldest / Votes. Code blocks in question/answer bodies render in
  a real monospace, horizontally-scrollable card — not flattened prose (see
  [HTML rendering](#html-rendering) below).
- **Light / dark theme**, toggled from the search screen's top bar and
  persisted with DataStore; the system status/navigation bars are kept in
  sync with whichever theme is active, independent of the OS setting.
- A branded **splash screen** covers the app's cold-start window and is held
  open until the persisted theme preference has loaded, avoiding both a
  blank flash and a light→dark flicker.
- A **custom "No Internet Connection" dialog** (not a system dialog) appears
  the moment the device goes offline, and every screen has explicit loading,
  error (with Retry), and empty-results states.

## Architecture

Clean Architecture + MVVM, split into layers so each one only depends on the
layer below it (Dependency Inversion):

```
presentation/   Compose UI + ViewModels (StateFlow-driven UI state)
domain/         Models, repository interfaces, use cases — no Android deps
data/           DTOs, Retrofit API, Room DAO, mappers, repository impls
di/             Hilt modules wiring interfaces to implementations
```

```
presentation/
├── search/       Search screen, top bar, hero/empty state, result cards,
│                 skeleton loading, theme toggle, SearchViewModel
├── detail/       Detail screen, answer list, answers skeleton, DetailViewModel
├── components/   Shared composables: HtmlBody (+ htmlbody/ parser), skeleton
│                 primitives, no-network dialog, error/empty states
├── navigation/   Type-safe-ish routes; Question passed to the detail screen
│                 as a serialized nav argument (see below)
└── theme/        Color/Type/Theme, ThemeViewModel

domain/
├── model/        Question, Answer, Owner, SearchHistoryItem, AppResult, ThemeMode
├── repository/   StackOverflowRepository, SearchHistoryRepository,
│                 ThemePreferenceRepository interfaces
└── usecase/      SearchQuestionsUseCase, GetAnswersUseCase,
                  ObserveSearchHistoryUseCase, RecordSearchUseCase, ...

data/
├── remote/       StackExchangeApi (Retrofit) + DTOs
├── local/        Room AppDatabase, SearchHistoryEntity/Dao
├── mapper/       DTO/Entity → domain model mapping
└── repository/   Interface implementations
```

- **SRP** — each use case does one thing; ViewModels only hold UI state and
  delegate to use cases; mappers only translate DTOs/entities to domain
  models.
- **OCP/DIP** — the presentation layer depends on repository *interfaces*
  (`StackOverflowRepository`, `SearchHistoryRepository`,
  `ThemePreferenceRepository`), never their implementations. Swapping a data
  source doesn't touch a ViewModel.
- **ISP** — each repository interface exposes exactly the operations its
  callers need; DTOs/entities are kept separate from domain models so a
  change in the Stack Exchange API response or the Room schema doesn't leak
  into the UI layer.
- **DI** — Hilt provides Retrofit/OkHttp, Room, the repository bindings, and
  a qualified `IoDispatcher`, which is what makes the ViewModel/use
  case/mapper/repository tests possible without touching the network,
  a real database, or the Android framework.

## HTML rendering

Stack Exchange returns question/answer bodies as HTML. `android.text.Html`
has no special handling for `<pre>`/`<code>`, so a naive
`HtmlCompat.fromHtml` call collapses code samples into flowing paragraph
text with all whitespace stripped — unreadable for anything code-heavy.

Instead, `HtmlBodyParser` (Jsoup) parses the body into typed
[`ContentBlock`](app/src/main/java/com/dvesari/stackoverflow/presentation/components/htmlbody/ContentBlock.kt)s
— paragraph, code block, heading, bullet list, blockquote, image — and the
`HtmlBody` composable renders each appropriately: code blocks keep their
original line breaks in a monospace, horizontally-scrollable card; inline
`code` gets a subtle background chip; images load via Coil; links are
tappable via Compose's `LinkAnnotation`.

## Search history & caching

Recent searches are persisted in a local Room database
([`SearchHistoryEntity`](app/src/main/java/com/dvesari/stackoverflow/data/local/SearchHistoryEntity.kt)/[`SearchHistoryDao`](app/src/main/java/com/dvesari/stackoverflow/data/local/SearchHistoryDao.kt)),
not an in-memory list — history survives app restarts and process death.

- **When it's recorded**: every search that actually runs gets recorded,
  whether triggered by the debounced live-search pipeline (see below) or an
  explicit submit/history-tap. There's no separate "only record intentional
  searches" flag — `debounce()` + `distinctUntilChanged()` already collapse
  rapid keystrokes down to whatever query the user paused on, so by the time
  a search reaches `SearchHistoryRepository.record()`, it's a settled query,
  not raw per-keystroke noise.
- **Dedupe on record**: `record(query)` does a case-insensitive delete of any
  existing row with the same text, then inserts fresh with the current
  timestamp — so re-searching something already in your history *moves it to
  the top* instead of creating a duplicate entry. This runs as an explicit
  delete → insert → trim sequence (not a Room `@Upsert`/`OnConflictStrategy`)
  specifically so re-searching bumps the row's timestamp for correct
  ordering. See
  [`SearchHistoryRepositoryImplTest`](app/src/test/java/com/dvesari/stackoverflow/data/SearchHistoryRepositoryImplTest.kt)
  for the ordering guarantee.
- **Capped at 15 entries**: after every insert, the DAO trims anything
  outside the 15 most recent rows, so the table can't grow unbounded.
- **Reactive, not polled**: the UI observes `SearchHistoryDao.observeRecent()`
  as a `Flow`, so the "Recent Searches" card updates live the instant a row
  is inserted, removed, or cleared — no manual refresh needed after tapping
  "Clear" or an item's "×".
- **Debounced live search itself**: typing past 3 characters starts a 450ms
  debounce timer (`SearchViewModel`'s `liveQuery` pipeline); a fresh
  keystroke resets it, and `collectLatest` cancels any still-in-flight
  network call for a now-stale query, so a slow response for an earlier
  partial query can never land after and overwrite the correct, later
  result.

## Design decision: passing the question to the detail screen

The assignment only specifies two endpoints — search and answers — with no
"get question by ID" endpoint. Since the search endpoint already requests
`filter=withbody`, the full question (title, body, tags, owner) is available
right after search. Rather than re-fetching or caching it separately, the
`Question` is serialized to JSON and passed as a navigation argument to the
detail screen, which then only calls the answers endpoint. This keeps the
detail screen's data need to exactly one network call, and keeps navigation
state simple to reason about (no shared/global mutable state, and it
survives process death since nav arguments are restored from the saved
instance state).

**Gotcha worth documenting**: Navigation Compose automatically percent-decodes
a route's string arguments (`Uri.decode` semantics) when it populates the
destination's `SavedStateHandle` — so `decodeQuestion` must not decode the
JSON a second time, or a question body containing a literal `%` breaks. It's
also why `createRoute` encodes spaces as `%20` rather than relying on plain
`URLEncoder.encode`'s `+`: Navigation's decode doesn't turn `+` back into a
space the way `URLDecoder.decode` does. See `DestinationsTest` for coverage.

## Stack

- Kotlin, Jetpack Compose (Material 3), Navigation Compose
- Hilt for dependency injection
- Retrofit + kotlinx.serialization (`filter=withbody` on both endpoints, so
  the question body arrives with the search results and only the answers
  endpoint needs a second call on the detail screen)
- Kotlin Coroutines / Flow (including `debounce`/`collectLatest` for live search)
- Coil for avatar/inline-image loading
- Jsoup for structured HTML parsing (see [HTML rendering](#html-rendering))
- Room — persists search history, exposed reactively via `Flow`
- Jetpack DataStore (Preferences) for persisting the theme choice
- androidx `core-splashscreen` for the branded cold-start splash
- MockK, Turbine, kotlinx-coroutines-test, Truth for unit tests

## Handling errors & connectivity

- `NetworkMonitor` wraps `ConnectivityManager` and exposes both a
  synchronous check (used by the repository to fail fast before hitting the
  network) and a `Flow<Boolean>` (observed by both screens to show the
  custom no-network dialog the moment the device goes offline).
- All repository calls are wrapped in a `safeApiCall` that maps
  `IOException`/`SocketTimeoutException`/`HttpException` into a typed
  `AppError`, so the UI always gets a user-readable message instead of a
  crash or a raw stack trace.
- Each screen has explicit loading (shimmer skeleton), error (with Retry),
  and empty-results states.

## Scalability across devices

- The app is locked to portrait (`android:screenOrientation="portrait"` on
  the activity) per the assignment requirement.
- Layouts use `LazyColumn`/`Compose` with `dp`/`sp` throughout (no fixed
  pixel dimensions), so they scale correctly across phone and tablet screen
  sizes and densities. Card-based lists and `LazyRow`/`contentPadding` for
  horizontally-scrolling content (quick-search chips) avoid clipped edges at
  any width.

## Compose previews

Every screen and reusable component has `@Preview` composables (light and
dark, and the relevant loading/error/empty states) driven by hard-coded
sample data — open any file under `presentation/` in Android Studio's Split
or Design view to see them without running the app or hitting the network.

## Testing

Unit tests cover the layers that don't require Android framework classes:

- `data/DomainMappersTest` — DTO → domain mapping, including null/blank
  fallbacks (e.g. missing owner → "Anonymous").
- `data/SearchHistoryRepositoryImplTest` — the dedupe-then-insert-then-trim
  ordering behind recording a search, with a mocked DAO.
- `domain/SearchQuestionsUseCaseTest`, `domain/GetAnswersUseCaseTest` — input
  validation and repository delegation, with a mocked repository.
- `presentation/SearchViewModelTest` — UI state transitions
  (loading → success/error), the debounced live-search pipeline (fires past
  3 characters, cancels stale queries, records settled searches to history),
  clearing behavior.
- `presentation/DetailViewModelTest` — answer loading and sorting.
- `presentation/navigation/DestinationsTest` — the route encode/decode round
  trip described above.
- `util/DateFormatterTest` — relative/short date formatting.

Run them with:

```bash
./gradlew test
```

## Building & running

Requires Android Studio (Koala+) or the command line with an Android SDK
(`compileSdk`/`targetSdk` 35, `minSdk` 26) configured in `local.properties`:

```properties
sdk.dir=/path/to/Android/sdk
```

```bash
./gradlew assembleDebug
# APK output: app/build/outputs/apk/debug/app-debug.apk
```

To install directly to a connected device/emulator:

```bash
./gradlew installDebug
```

Or from Android Studio: open the project, let Gradle sync, then Run ▶ on any
device/emulator (API 26+).

## API endpoints used

```
Search:  https://api.stackexchange.com/2.2/search/advanced?pagesize=20&order=desc&sort=activity&title={searchtext}&site=stackoverflow&filter=withbody
Answers: https://api.stackexchange.com/2.2/questions/{questionID}/answers?order=desc&sort=activity&site=stackoverflow&filter=withbody
```
