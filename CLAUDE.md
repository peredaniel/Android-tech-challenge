# CLAUDE.md

Guidance for working in this repository. It is the Android version of **Sing Along!**, an iOS app that already exists: [iOS-tech-challenge](https://github.com/peredaniel/iOS-tech-challenge) (locally at `../iOS-tech-challenge`). Read that repo's `README.md` (design reasoning) and `CLAUDE.md` (architecture and pitfalls) before making design decisions here.

## Project

**Sing Along!** (Gradle project `SingAlong`) searches the iTunes Search API for music videos by artist, song or album, groups the results by artist (an alphabetical list with a horizontal rail of tracks per artist) and plays a video preview on a details screen with no controls.

The Android app must **behave the same** as the iOS app and follow the **same architecture and process**, but be written the way Android code is normally written. Don't port Swift idioms literally: when Android has its own convention, follow it and say so in the README.

Both apps are portfolio pieces. Clean architecture, good tests, CI and a readable history of small pull requests matter as much as a working app.

## Current status (December 2026)

The app is built one branch at a time, and each branch is merged into `develop` through a PR. Done so far:
0. ✅ Repository setup: `develop` created from `main` and pushed. `main` stays the default branch.
1. ✅ `documentation/claude-md`: this file, and a tidier `.gitignore` (only the shared `.idea/` files are committed).
2. ✅ `tooling/project-setup`: `rootProject.name = "SingAlong"`, `applicationId`/`namespace` `com.prietomartinez.techchallenge`, Gradle 9.9.4, Kotlin 2.4.21, Java 21, up-to-date libraries, Hilt with KSP (`SingAlongApplication` + `@AndroidEntryPoint` `MainActivity`), and a theme with the iOS system colours. `MainActivity` shows a placeholder until the home screen lands.
3. ✅ `tooling/github-actions`: CI on GitHub Actions (`.github/workflows/ci.yml`): build, Android Lint and unit tests on `ubuntu-latest` with JDK 21.
4. ✅ `refactor/code-style`: ktlint 1.8 through Spotless (`.editorconfig`, `android_studio` style), Android Lint with warnings as errors, and a style check as the first CI step.
5. ✅ `feature/search-service`: `SearchResponse`, the Retrofit `SearchApi`, `SearchService`/`DefaultSearchService` with `SearchServiceException`, the Hilt `ConfigurationModule`/`NetworkModule`/`ServiceModule`, and MockWebServer tests.
6. ✅ `feature/search-repository`: domain `Artist`/`Track`, the `SearchResponse.Result` mappers, `SearchRepository`/`DefaultSearchRepository` bound by `RepositoryModule`, and tests with `FakeSearchService` and the iOS fixtures.
7. ✅ `feature/home-view-model`: `HomeViewModel` with `HomeUiState`/`HomeContent` and `SearchScope`, and its tests on virtual time. (The planned `feature/home-screen` was split in two, to keep the PRs small.)
8. ✅ `feature/home-screen`: the home UI (search field, scopes, states, rails, cards, error dialog) with Coil, the track placeholder, the adaptive launcher icon and the portrait lock, with the row and card models and their tests.

9. ✅ `feature/track-details`: type-safe navigation, the details screen and its ViewModel, the Media3 player, rotation and full screen in landscape, and the details tests (route, UI state and ViewModel).
10. ✅ `testing/snapshot-tests`: Roborazzi snapshots of the home screen, the card, the row and the details screen (the iOS images), recorded in `app/src/test/snapshots` and verified in CI.
11. ✅ `testing/ui-tests`: the 23 iOS UI tests as instrumented Compose tests, against a MockWebServer on the device with Hilt's `@TestInstallIn`, plus an emulator job in CI.
12. ✅ `tooling/coverage-reports`: JaCoCo measures the unit and snapshot tests (about 84 % of lines) and the UI tests (about 96 %), and Coveralls merges the two (about 99 % of lines together). Kover was tried first and dropped: it can't measure the instrumented tests, and one tool counts both the same way.
13. ✅ `documentation/readme`: the README, written like the iOS one: getting started, the specification, the architecture, where Android differs from iOS, the tests, the libraries, the tools, the branching strategy and the table of pull requests. Its screenshots are snapshot images from `app/src/test/snapshots`, so they change when the snapshots are recorded again.

14. ✅ The release PR #14, `develop -> main`: the first release of the app. `main` has its merge commit, which `develop` doesn't; their files are the same.
15. ✅ `documentation/claude-md-release`: this status, after the release.

The plan is complete. Possible next steps, each one a branch of its own if the user wants it:
- Move the snapshot tests to Compose's `v2` test rule (`androidx.compose.ui.test.junit4.v2.createComposeRule`): the current `createComposeRule` is deprecated since Compose 1.13. The `v2` APIs queue coroutines on a `StandardTestDispatcher` instead of running them at once, so check the snapshots still match.
- Kotlin 2.5, once a Hilt release supports its metadata (see Gotchas), and ktlint 2, once Spotless can run it.

Update this section in every branch (a final `Update CLAUDE.md after …` commit is fine).

## Decisions (confirmed with the user)

- Gradle `rootProject.name` is `SingAlong`. The launcher label (`app_name`) is `Sing Along!`.
- `applicationId` and `namespace` are `com.prietomartinez.techchallenge`: the iOS bundle id `com.prieto-martinez.tech-challenge` without the hyphens, which Android doesn't allow.
- Kotlin, Jetpack Compose (Material 3) and Hilt.
- Snapshot tests use **Roborazzi** (JVM, Robolectric, no emulator).
- The scope selector (`Artist` / `Song` / `Album`) is **always visible**, unlike iOS, where the scope bar appears only while the search field is focused. The field is focused on appear anyway, so this differs little from iOS.
- **No fastlane.** The iOS repo needs it because `xcodebuild` is verbose; Gradle tasks are enough here.

## Specification

This is the source of truth for behavior. It matches the iOS app.

### Network

- `GET {baseUrl}/search?term=<term>&media=musicVideo&entity=musicVideo&attribute=<scope>&limit=200`
  - `baseUrl` is `https://itunes.apple.com`.
  - `attribute` is `artistTerm`, `songTerm` or `albumTerm`.
  - iOS replaces spaces in the term with `+`. Retrofit encodes them as `%20`, which the API accepts too.
- Response: `{ "resultCount": Int, "results": [Result] }`. The fields used from each `Result` are `artistId` (Int), `artistName`, `trackId` (Int), `trackName`, `artworkUrl100`, `previewUrl` (**optional**), `primaryGenreName`, `country` and `releaseDate` (ISO 8601, e.g. `2013-03-29T07:00:00Z`). Ignore unknown keys.
- Errors have their own types, matching the iOS `SearchServiceError`: unexpected status code (any non-2xx, with the code) and parsing error. Network errors pass through unchanged. **Cancellation is never an error.** iOS also has `invalidURL` and `invalidQueryParameters`; on Android, Retrofit is built by Hilt, so an invalid base URL fails at launch instead (the user's choice), and Retrofit can't build an invalid query.

### Domain

- `Artist(id, name, tracks)`, equal by id. `Track(id, artist, name, previewUrl, artworkUrl, genre, country, releaseDate)`, equal by id.
- The repository has three use cases, `searchMusicVideos(artist|song|album)` on iOS, `searchMusicVideosByArtist|BySong|ByAlbum` here (Kotlin can't overload three `(String)` functions by parameter name). It:
  - **drops results with no `previewUrl`**,
  - groups the rest by `artistId`, keeping the order in which each artist first appears.
- The home ViewModel sorts artists **alphabetically by name**. Each artist's rail shows its tracks **newest first**.

### Home screen (portrait only)

- Title `Sing Along!`.
- The search field's placeholder is `Type in to search...`. The field is **always visible**, and it is **focused with the keyboard up** whenever the screen appears, including on back navigation.
- Three scopes, in this order: `Artist` (the default), `Song`, `Album`.
- Searches run as the user types:
  - Typing searches 0.5 s after the last keystroke, and only for the last term.
  - Changing the scope searches **at once**.
  - Each new search **cancels the one in flight**, including its HTTP request.
  - Clearing the term goes back to the welcome message.
- Content states:
  - **Welcome**: `Search for your favorite artists, songs or albums and sing along!` + blank line + `🎵`, in the secondary colour, centred.
  - **No matches**: `No matches found for your search:` / `'<term>'` / blank line / `🤯`, centred. Never an alert.
  - **Results**: a vertical list of artists. Each artist has a bold name and a **horizontal rail of track cards**.
  - **Error**: a dialog titled `Something went wrong`, with the message `An error occurred while executing your search. Please try again later.` and a single `Ok` button. The previous results stay on screen.
- A small progress indicator shows while a search runs. Scrolling or tapping the list hides the keyboard.
- Track card (about 132 dp wide):
  - 108 dp artwork with 5 dp rounded corners and a local placeholder while it loads or if it fails,
  - the track name on one line,
  - the release date as `MMM dd, yyyy` in the secondary colour,
  - a 10 dp rounded card with a light shadow.
- Tapping a card opens the details screen.

### Details screen (can rotate)

- In portrait:
  - the video at the top, full width, **16:9**, on black,
  - below it, a box with a 60 dp artwork, the track name and the artist name,
  - then `Genre: <genre>`, `Country: <country>` and `Release date: <MMMM dd, yyyy>`.
- The top bar shows the track name.
- The video **autoplays with no controls at all** and stops when it ends (no loop). A white spinner shows until playback starts.
- With no preview URL, the player area shows `This video preview is not available.`
- In landscape, the video fills the screen on black, and the system bars and the top bar are hidden. **Rotating must not restart playback.**
- Leaving the screen stops the video and puts the app back to portrait-only.

### Assets

- The track placeholder comes from `iOS-tech-challenge/SingAlong/Assets.xcassets/track-placeholder.imageset/`.
- The launcher icon is an adaptive icon based on `iOS-tech-challenge/SingAlong/Assets.xcassets/AppIcon.appiconset/music_icon_1024.png`.

## Stack (as of this branch)

- Gradle 9.9.4 (wrapper), AGP 9.5.3, Kotlin 2.4.21, KSP 2.3.16. Every version is in the catalog, `gradle/libs.versions.toml`.
- Java 21 everywhere: `kotlin { jvmToolchain(21) }` for the app, and the Gradle daemon (`gradle/gradle-daemon-jvm.properties`). The foojay resolver downloads a JDK 21 when the machine lacks one.
- compileSdk 37.2 (`release(37) { minorApiLevel = 2 }`: Compose 1.13 needs the 37.1 APIs or later), targetSdk 37, minSdk 28.
- Compose BOM 2026.12.00 (Compose 1.13, Material 3), `activity-compose` 1.13.1, `core-ktx` 1.20.0, `lifecycle` 2.11.1.
- Hilt 2.61 with KSP: `SingAlongApplication` (`@HiltAndroidApp`) and `MainActivity` (`@AndroidEntryPoint`).
- Code style: Spotless 8.12.0 running ktlint 1.8.0; Android Lint from AGP (see Conventions).
- Networking: Retrofit 3.0.0 with its kotlinx.serialization converter, OkHttp 5.5.1, kotlinx.serialization 1.13.0 (`org.jetbrains.kotlin.plugin.serialization`), kotlinx.coroutines 1.11.0.
- `lifecycle-viewmodel` 2.11.1 (`ViewModel`, `viewModelScope`), with `@HiltViewModel`; `lifecycle-runtime-compose` 2.11.1 (`collectAsStateWithLifecycle`) and `androidx.hilt:hilt-lifecycle-viewmodel-compose` 1.4.0 (`hiltViewModel()`).
- Images: Coil 3.7.0 (`coil-compose`, `coil-network-okhttp`). Coil is built with Kotlin 2.5 and brings `kotlin-stdlib` 2.5.0 at runtime. That needs no workaround: only Hilt's processor reads Kotlin metadata, and it doesn't read Coil's.
- Navigation Compose 2.10.2, with type-safe `@Serializable` routes.
- Video: Media3 1.11.2 (`media3-exoplayer`, and `media3-ui-compose` for `ContentFrame`). Media3's Compose UI is marked `@UnstableApi`, so `TrackPlayer` opts in with `androidx.annotation.OptIn(UnstableApi::class)`: it's the official way to show a player in Compose.
- Coverage: JaCoCo 0.8.16, through Gradle's `jacoco` plugin (`toolVersion`, for the unit tests and the reports) and AGP's `testCoverage.jacocoVersion` (for the instrumented tests).
- Snapshots: Roborazzi 1.84.0 (`roborazzi`, `roborazzi-compose`, `roborazzi-junit-rule`, and its Gradle plugin) on Robolectric 4.18.1, which runs API 37 on the JVM.
- Tests: MockK 1.14.13 (for Media3's `Player`, an interface too big for a hand-written fake), `lifecycle-viewmodel-testing` 2.11.1 (`viewModelScenario`, which clears the ViewModel on `close()`), JUnit 4.13.2, `kotlin-test` (`assertFailsWith`…), kotlinx-coroutines-test, OkHttp MockWebServer (`mockwebserver3`), AndroidX Test (`ext-junit` 1.3.0, `runner` 1.7.0, Espresso 3.7.0), Compose UI test, UI Automator 2.4.1 (rotating the device in the UI tests), `hilt-android-testing` 2.61.
- Theme (`ui/theme/`): a fixed Material 3 scheme built from UIKit's system colours (system blue, grays, backgrounds, secondary label), light and dark. **Dynamic colour is off**: the app looks the same on every device, like the iOS app, and the snapshots stay deterministic. The XML window theme has a `values-night` variant, so dark mode doesn't flash white at launch.

When adding or updating a dependency, use the latest **stable** version and look it up (Google Maven / Maven Central `maven-metadata.xml`): don't trust versions from memory. The exception is a version held back for compatibility, like Kotlin (see Gotchas): prefer the newest version that works without workarounds.

How each part of the iOS app maps to Android (the plan from the brief, now built):

| Concern | iOS | Android |
| --- | --- | --- |
| UI | SwiftUI | Compose + Material 3: `SearchBar`, a `SegmentedButton` row for the scopes, `LazyColumn` with a `LazyRow` per artist, `AlertDialog` |
| Navigation | `NavigationStack` | Navigation Compose with type-safe routes. The details route carries the track's fields, so no cache is needed and the screen survives process death. |
| State | `@Observable` `@MainActor` view model | `ViewModel` + `StateFlow` of a UI state (`Welcome` / `NoMatches(term)` / `Results(artists)`) plus loading and error flags, collected with `collectAsStateWithLifecycle` |
| Concurrency | async/await, Swift 6 strict concurrency | Coroutines in `viewModelScope`. Keep the current search `Job` and cancel it, debouncing with `delay(500)`, or use a `Flow` with `debounce`/`mapLatest`. Dispatchers are injected so tests control time. |
| Networking | `URLSession`, `JSONDecoder` | Retrofit + OkHttp + kotlinx.serialization (`ignoreUnknownKeys = true`) |
| Images | `AsyncImage` | Coil 3 `AsyncImage` with placeholder and error images |
| Video | `AVPlayerViewController`, no controls | Media3 ExoPlayer with no controller (`useController = false` or Media3's Compose UI), owned by the details ViewModel (or kept across configuration changes) so rotating doesn't restart it |
| DI | Constructor injection, config JSON | Hilt: `@HiltViewModel`, with modules for `baseUrl`, OkHttp, Retrofit and the service/repository bindings. Interfaces (`SearchService`, `SearchRepository`) are bound so tests can swap them. |
| Config | `AppConfiguration_<env>.json` | `baseUrl` provided by a Hilt module; UI tests replace it with `@TestInstallIn` to point at the mock server |
| Orientation | `OrientationController` + `AppDelegate` | A single activity locked to portrait. The details screen sets `requestedOrientation` in a `DisposableEffect` and restores it on dispose. |
| Snapshots | SnapshotTesting | Roborazzi |
| UI tests | XCUITest + Swifter | Instrumented Compose UI tests with `HiltAndroidRule` and OkHttp MockWebServer |
| Style | SwiftFormat | ktlint (official Kotlin/Android style) through Spotless, plus Android Lint, with an `.editorconfig` |
| Coverage | `xccov` → LCOV → Coveralls | JaCoCo XML (unit and UI tests) → Coveralls |

## Architecture

MVVM with Android Clean Architecture service and repository layers, like the iOS app, under `com.prietomartinez.techchallenge`. Packages mirror the iOS folders:
- `service/`: the network layer.
  - `SearchService` (interface, the iOS `SearchServiceType`) and `DefaultSearchService`, which calls the Retrofit `SearchApi` and turns `HttpException` into `SearchServiceException.UnexpectedStatusCode` and `SerializationException` into `ParsingError`. It catches nothing else: `IOException`s pass through, and so does `CancellationException`, so a cancelled search is never an error. Cancelling the coroutine cancels the OkHttp call (Retrofit's `suspend` support).
  - `service/model/SearchResponse`: the `@Serializable` API model. `previewUrl` is optional, `releaseDate` stays a string (the mappers parse it), and the ids are `Long` (iOS `Int` is 64-bit too).
  - The service takes the term as it is: Retrofit encodes spaces as `%20`. iOS replaces them with `+` by hand, which Retrofit would send as `%2B`. The API accepts both.
- `di/`: Hilt modules, all in `SingletonComponent`.
  - `ConfigurationModule` provides the `@BaseUrl` string (`https://itunes.apple.com/`, with the trailing slash Retrofit needs). It's on its own so that UI tests can replace it with `@TestInstallIn`.
  - `NetworkModule` provides `Json` (`ignoreUnknownKeys`), `OkHttpClient`, `Retrofit` and `SearchApi`. Its functions are plain, so tests call them to get the real configuration.
  - `ServiceModule` binds `SearchService` to `DefaultSearchService`.
- `model/`: the domain models.
  - `Artist(id, name, tracks)` and `Track(id, artist, name, previewUrl, artworkUrl, genre, country, releaseDate)` are plain classes that are equal by `id` (a data class would compare every property). A track's `artist` has no tracks.
  - `previewUrl` is nullable (iOS uses `""`); the repository only returns tracks that have one, and the details screen shows its message for `null`. `artworkUrl` is never missing in the API.
  - `releaseDate` is a `java.time.Instant` (iOS keeps a `Double` of seconds); one that can't be parsed becomes `Instant.EPOCH`, as iOS uses 0.
  - No `Comparable` and no `fallback` instances as on iOS: the home ViewModel sorts with `sortedBy`, and the tests build the iOS fallback track themselves (`TestData.fallbackTrack`).
- `repository/`: the data layer above the service.
  - `SearchRepository` (the iOS `SearchRepositoryType`) and `DefaultSearchRepository`, which searches with `media`/`entity` `musicVideo`, `limit` 200 and the scope's `attribute` (`artistTerm`, `songTerm`, `albumTerm`). It drops the results with no `previewUrl` and groups the rest with `groupBy { artistId }`, which keeps the order in which each artist first appears. Errors pass through.
  - `SearchResultMappers.kt`: `SearchResponse.Result.toArtist()`/`toTrack()`, the iOS `Artist+Mapper`/`Track+Mapper`. They live in the data layer, so `model/` doesn't depend on the API model.
- `di/RepositoryModule` binds `SearchRepository` to `DefaultSearchRepository`.
- `ui/home/`: the home screen.
  - `HomeViewModel` (`@HiltViewModel`, the iOS `@Observable` `HomeViewModel`) exposes a `StateFlow<HomeUiState>`: the term, the `SearchScope` (`ARTIST`, `SONG`, `ALBUM`), the `HomeContent` (`Welcome`, `NoMatches(term)`, `Results(artists)`) and the `isLoading`/`isShowingError` flags. The UI calls `onSearchTermChange`, `onSearchScopeChange` and `onErrorDismissed`.
  - Searching: each change cancels `searchJob` and launches a new one in `viewModelScope` that waits `SEARCH_DELAY` (500 ms) after a term change, or nothing after a scope change. An empty term shows `Welcome` without calling the repository. Results are sorted with `sortedBy { it.name }`; none gives `NoMatches(term)`. A `CancellationException` is rethrown, never shown; any other error logs a warning and sets `isShowingError`, keeping the previous content.
  - No dispatcher is injected: `viewModelScope` runs on `Dispatchers.Main`, which tests replace (see Gotchas), and the repository is main-safe (Retrofit's `suspend` calls don't block).
  - Unlike iOS, `HomeViewModel` doesn't create the details screen's view model: Hilt does, from the navigation route.
  - `HomeRoute` is its navigation route.
- `ui/components/`: the iOS `Components` folder.
  - `SearchResultCardModel(artworkUrl, name, releaseDate)`: built from a `Track`, with the date formatted as `MMM dd, yyyy` in a given `Locale` and `ZoneId` (the device's by default, fixed in tests). A blank artwork URL becomes `null`.
  - `SearchResultRowModel(name, tracks)`: built from an `Artist`, with the tracks newest first.
  - `SearchResultCard` (132 dp wide, 108 dp artwork with 5 dp corners, a 10 dp rounded surface with a light gray shadow, merged semantics so it reads as one element), `SearchResultRow` (bold name and a `LazyRow` keyed by track id) and `ArtworkImage` (Coil `AsyncImage` with `R.drawable.track_placeholder` as placeholder, error and fallback).
- `ui/home/HomeScreen.kt`: a stateful `HomeScreen` (collects the ViewModel's state) over a stateless one that takes the state and callbacks, which the snapshot tests render.
  - The top bar is a centred `Sing Along!` title (with the loading indicator as its action), the search field and a `SingleChoiceSegmentedButtonRow` with the scopes.
  - The search field is an `OutlinedTextField` with a pill shape, a search icon and a clear button, not Material 3's `SearchBar`: `SearchBar` expands into a full-screen search when focused, and this field is focused all the time. A `LaunchedEffect` waits for the window to have focus, then focuses it and shows the keyboard (the keyboard doesn't open before the window has focus).
  - Scrolling or touching the results list clears the focus, which hides the keyboard.
  - `HomeTestTags`: `welcomeLabel`, `emptyResponseLabel` (as on iOS), `searchField`, `loadingIndicator`, `resultsList`.
- `ui/SingAlongNavHost.kt`: the iOS `NavigationStack`, which `MainActivity` shows. Tapping a card navigates to `track.toDetailsRoute()` only while the home entry is resumed, and the back button uses `dropUnlessResumed`, so double taps don't open two screens or pop twice.
- `ui/trackdetails/`: the iOS `Track details` folder.
  - `TrackDetailsRoute`: a `@Serializable` route with the track's name, artist name, artwork and preview URLs (`null` when blank), genre, country and release date (epoch seconds). Passing the fields, rather than an id and a cache of the results, keeps the screen working after process death. `Track.toDetailsRoute()` builds it.
  - `TrackDetailsUiState`: the iOS `TrackDetailsViewModelType`, built from the route, with the date as `MMMM dd, yyyy` in a given `Locale` and `ZoneId`. Snapshot tests build it directly, like the iOS `MockTrackDetailsViewModel`.
  - `TrackDetailsViewModel` uses Hilt assisted injection (`@HiltViewModel(assistedFactory = …)`, with the route as `@Assisted`); the screen gets it with `hiltViewModel<TrackDetailsViewModel, TrackDetailsViewModel.Factory> { it.create(route) }`. It owns the `Player`, so rotating (which recreates the activity) doesn't restart the video, and releases it in `onCleared`. `isPlaybackStarted` turns true the first time the player plays and stays true. `onStop` pauses the video and `onStart` resumes it only if it was playing, called from a `LifecycleStartEffect`, so the video pauses in the background.
  - `TrackDetailsScreen`: stateful (view model, lifecycle, rotation) over stateless (`state`, `player`, `isPlaybackStarted`, `onBack`). In portrait: a `TopAppBar` with the track name and a back button, the player at 16:9, and the scrolling information (a box with the 60 dp artwork, the track and artist names, then genre, country and release date). In landscape (`LocalConfiguration.orientation`): the player alone, filling the screen, with the system bars hidden (`WindowInsetsControllerCompat`, shown again by a swipe).
  - Rotation: a `DisposableEffect` sets `SCREEN_ORIENTATION_USER` (follows the sensor unless the user locked the rotation, never upside down, like iOS `.allButUpsideDown`), and restores portrait on dispose, unless `activity.isChangingConfigurations`: the requested orientation survives the activity being recreated.
- `ui/trackplayer/`: the iOS `Track player` folder.
  - `TrackPlayerFactory` (the iOS `TrackPlayerViewModel`) creates a player for a preview URL. `ExoTrackPlayerFactory` builds an ExoPlayer that handles audio focus and headphones being unplugged, sets the media item and `playWhenReady`, and prepares it. `di/PlayerModule` binds it.
  - `TrackPlayer`: black, with Media3's `ContentFrame` (no controls, `ContentScale.Fit`), a white spinner until playback starts, or `This video preview is not available.` with no preview URL. `player` can be `null` (snapshots), which shows the spinner. `TrackPlayerTestTags`: `trackPlayer`, `trackPlayerLoadingIndicator`. `TrackDetailsTestTags.INFORMATION` is `trackInformation`.

Update this section as the feature branches land.

## Tests (port the iOS suite)

Same layers and scenarios as iOS. The iOS test names are a checklist:
- **Service** (iOS `SearchServiceTests` with `MockURLProtocol`) → OkHttp **MockWebServer**: requests the right path and query; decodes the response; throws on non-2xx; throws a parsing error on an invalid body; passes network errors through; fails on an invalid base URL.
- **Repository** (iOS `SearchRepositoryTests`, fake service with JSON fixtures). For each scope: an empty term gives an empty result; a single artist; multiple artists; an error. Also test the artist and track mappers.
- **Home ViewModel** (iOS `HomeViewModelTests`, fake repository) → `kotlinx-coroutines-test` (`runTest`, virtual time), and Turbine if it helps: initial welcome; artist, song and album searches; results sorted by name; typing quickly only searches for the last term; a scope change searches immediately; no matches; clearing the term shows the welcome message; an error shows the dialog and keeps the previous results; the details state for a track.
- **Small models**: card (date format, fallback track), row (tracks newest first, no tracks) and details (public API).
- **Snapshots** (Roborazzi), matching the iOS images:
  - Home: initial, multiple results, multiple results in dark mode, a single result, no results.
  - Card: valid, valid in dark mode, fallback.
  - Row: no tracks, one track, multiple tracks, multiple tracks in dark mode.
  - Details: no URLs, artwork only, preview only, both, both in dark mode, both in landscape, long strings.
  - Use a fixed device config (a Pixel-size phone), a fixed time zone and locale, and **no network**: images come from fakes or show the placeholder.
  - Done: `testing/SnapshotTest` is the base class (the iOS `SnapshotHelpers`). It runs on Robolectric with native graphics, as a Pixel 10 (`w411dp-h923dp`, 420 dpi), `en-US` and UTC, with `assertScreenSnapshot` (the whole window) and `assertComponentSnapshot` (a component at its natural size, in a `Surface`). Dark mode and landscape are `@Config(qualifiers = "+night")` and `"+land"` on the test. `TestData.mockArtist`/`mockTrack`/`fallbackTrack` port the iOS `Artist.generateArtist`, `Track.generateMock` and `Track.fallback`; the home snapshots get their artists from `DefaultSearchRepository` over `FakeSearchService` (the iOS fixtures). The images are `app/src/test/snapshots/<test class>.<test method>.png`.
- **UI tests** (iOS XCUITest + Swifter, 23 tests) → instrumented Compose UI tests with `HiltAndroidRule` and MockWebServer serving the iOS stubs. Port every scenario in `iOS-tech-challenge/SingAlongUITests/Source/Tests/`:
  - the app launches,
  - navigation when searching by artist, album and song,
  - scrolling vertically and horizontally,
  - empty responses for each scope,
  - error and retry for each scope,
  - dismissing the keyboard for each scope, with one result and with many,
  - every scope change: artist→song, artist→album, album→song, album→artist, song→artist, song→album.
  - Done, in `app/src/androidTest/` (`uitests/ApplicationUiTest`, `NavigationUiTest`, `SearchUiTest`, one test per iOS test, same names without the `test` prefix):
    - `testing/HiltTestRunner` (the `testInstrumentationRunner`) runs them in `HiltTestApplication`, and `testing/TestConfigurationModule` replaces `ConfigurationModule` with `@TestInstallIn`, pointing the app at the mock server.
    - `testing/SearchServerRule` (the iOS `MockServer`) runs a `MockWebServer` on the device. Its `Dispatcher` serves the `SearchStub` stubbed for the request's decoded `term` and `attribute`, and a 404 for anything else. `SearchStub.Artist.beatles`, `SearchStub.Song.emptyResponse("Jackson")`… mirror the iOS `SearchStub`, with the responses read from `assets/SearchResponses.json` by route (`artistTerm/Beatles`, `emptyResponse`, `errorResponse`).
    - The iOS server matches stubs by path only, so any stub answers every search (that's how its "empty response" stub for the term `""` answers `Jackson`, and its album error stub answers every scope). Here stubs match the term and scope, which also checks that the app searches the selected scope. The iOS tests stub an empty response before selecting a scope; the app never searches for an empty term, so these don't.
    - `testing/UiTest` is the base class (the iOS `BaseUITestCase`): rules in order Hilt, the server, en-US and UTC (the instrumentation runs in the app's process, so `Locale`/`TimeZone.setDefault` reach the app, as iOS pins `en_US`), the device's rotation (reset after each test), then `createAndroidComposeRule<MainActivity>()`. Its helpers wait up to 5 s, as iOS does.
    - The keyboard check (`assertKeyboardDismissed`) waits for the search field to lose its focus, which is what hides the keyboard, and for the IME insets to be hidden.
    - Rotation uses UI Automator (`setOrientationLandscape`, which locks the display's rotation, like turning the phone), not `requestedOrientation`, which the details screen sets itself.
- **Fixtures**:
  - Unit tests: copy them from `iOS-tech-challenge/SingAlongTests/Resources/` (`Beatles_artistTerm.json`, `Jackson_*.json`, `Rebirth_albumTerm.json`, `Lady Madonna_songTerm.json`, `EmptyResponse_*.json`).
  - UI tests: reuse `iOS-tech-challenge/SingAlongUITests/Source/Server responses/SearchResponses.json`. Its top-level keys are `emptyResponse`, `errorResponse`, `albumTerm`, `artistTerm` and `songTerm`; each scope key holds responses keyed by term (`Beatles`, `Jackson`, `Rebirth`, `Lady Madonna`…). The stub routes are in `SingAlongUITests/Source/HttpStubs/SearchStub.swift`.

## Build and test

```sh
./gradlew spotlessCheck              # code style (spotlessApply fixes it)
./gradlew assembleDebug              # build
./gradlew testDebugUnitTest          # unit tests (snapshot tests run, but compare nothing)
./gradlew verifyRoborazziDebug       # unit tests, comparing the snapshots with app/src/test/snapshots
./gradlew jacocoUnitTestReport       # unit tests, with their coverage in app/build/reports/jacoco/
./gradlew connectedDebugAndroidTest jacocoUiTestReport  # UI tests, with their coverage
./gradlew connectedDebugAndroidTest jacocoReport        # both, with their merged coverage
./gradlew recordRoborazziDebug       # unit tests, recording the snapshots again
./gradlew lintDebug                  # Android Lint (report in app/build/reports/)
./gradlew connectedDebugAndroidTest  # instrumented tests (needs a device or emulator)
```

Locally, the AVD `Pixel_10` (API 37) runs the instrumented tests: `$ANDROID_HOME/emulator/emulator -avd Pixel_10`. The SDK is at `sdk.dir` in `local.properties` (`~/Library/Android/sdk`); `ANDROID_HOME` may not be set in Claude's shell. One test class: `./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.prietomartinez.techchallenge.uitests.SearchUiTest`. The 23 tests take about 1 min 40 s on the AVD.

After a change to the UI, run `recordRoborazziDebug`, look at the changed images (`git diff --stat app/src/test/snapshots`, then open them) and commit them with the change. A failed `verifyRoborazziDebug` leaves `<name>_actual.png` and `<name>_compare.png` in `app/build/outputs/roborazzi/`.

**Coverage** is measured by JaCoCo, in three report tasks (`app/build/reports/jacoco/<task>/`, HTML and XML) that share `coverageOf()` in `app/build.gradle.kts` and leave out the same generated code, `generatedClasses` (what Hilt and Dagger generate, `Hilt_*`, `*_Factory`, `*_Provide*Factory`, `*_MembersInjector`, `*_HiltModules`, `hilt_aggregated_deps`, `dagger.hilt.internal.*.codegen`…, the Compose compiler's `ComposableSingletons` and `BuildConfig`). The app's own code all counts, Compose UI and Hilt modules included.
- `jacocoUnitTestReport` runs `testDebugUnitTest` and reports its coverage. Gradle's `jacoco` plugin runs every test task with the JaCoCo agent (`app/build/jacoco/testDebugUnitTest.exec`), so AGP's `enableUnitTestCoverage` isn't needed. The agent has `isIncludeNoLocationClasses = true` (Robolectric loads the app's classes in its own class loader, which JaCoCo would skip) and excludes `jdk.internal.*`.
- `jacocoUiTestReport` reports the last `connectedDebugAndroidTest`, without running it: `enableAndroidTestCoverage` in the debug build type instruments the debug APK, and the tests write `app/build/outputs/code_coverage/debugAndroidTest/connected/<device>/coverage_data/coverage.ec`. AGP's own `createDebugAndroidTestCoverageReport` can't leave out generated classes, so it isn't used.
- `jacocoReport` merges both (the unit tests, which it runs, and the last UI test run): the figure Coveralls shows, locally.
- The reports read the classes from `intermediates/classes/debug/transformDebugClassesWithAsm/dirs` (after Hilt's bytecode transform, before JaCoCo instruments the APK): the coverage data only matches those, so the plain compiler output would show `MainActivity` and the application as uncovered. They depend on that task explicitly; Gradle fails the build otherwise.
- Coveralls counts branches with lines, so its figure is lower than the line coverage: the Compose compiler adds branches to every composable (for skipping and default arguments), most of which no test runs.

Update this section as tooling lands.

**CI** (`.github/workflows/ci.yml`) runs on pull requests and on pushes to `develop` and `main` (and by hand, `workflow_dispatch`). It has two jobs, which run in parallel on `ubuntu-latest` with Temurin JDK 21.

`Build and test`:
- runs `spotlessCheck` first, then `assembleDebug`, `lintDebug` and `verifyRoborazziDebug jacocoUnitTestReport` (the unit tests, the snapshots and the coverage report, in one build so that the tests run once), as separate steps so a failure shows where it happened;
- uploads the coverage to Coveralls with `coverallsapp/github-action` (`format: jacoco`, and `base-path: app/src/main/java`, so Coveralls finds the sources), as the `unit-tests` part of a parallel build (`parallel: true`). It has `fail-on-error: false`: a Coveralls outage, or the repo not being enabled there, doesn't fail CI. The user enables the repo on coveralls.io; the job's `GITHUB_TOKEN` is enough after that;
- caches Gradle with `gradle/actions/setup-gradle`, which also validates the wrapper jar. Only runs on `develop` and `main` write the cache; other branches read it;
- cancels superseded runs of the same branch (`concurrency`);
- uploads `app/build/reports`, `app/build/test-results` and `app/build/outputs/roborazzi` (the snapshot diffs) as the `reports` artifact when it fails.

`UI tests`:
- enables KVM, builds the app and its tests, then runs `connectedDebugAndroidTest jacocoUiTestReport` on an emulator started by `reactivecircus/android-emulator-runner` (API 37.2, the `google_atd` image made for tests, `x86_64`, the `pixel_6` profile, animations off);
- uploads the UI test coverage to Coveralls, as the `ui-tests` part of the parallel build;
- uploads `app/build/reports/androidTests` and `app/build/outputs/androidTest-results` (with logcat) as the `ui-test-reports` artifact when it fails.
- API 37 system images are named after the minor version (`system-images;android-37.2;google_atd;x86_64`), so `api-level` is `37.2`, not `37`.

`Coverage` waits for both, then tells Coveralls the build is complete (`parallel-finished: true`), so that it merges the two parts line by line. It runs even if a test job failed (`if: !cancelled()`), and `carryforward` reuses the last value of a part that's missing.

compileSdk 37.2 isn't always preinstalled on the runner: AGP downloads it (the runner has the SDK licences accepted).

The README's CI and Coveralls badges show `main`, which CI runs on when a release is merged. It also has min SDK and Kotlin badges: update them if those change.

## Gotchas

- AGP 9 compiles Kotlin itself (no `org.jetbrains.kotlin.android` plugin in the app module) and only depends on KGP 2.2.10. The root build file declares `kotlin-android` with `apply false` so that KGP 2.4.21 is on the classpath: keep it, and keep the Compose compiler plugin on the same `kotlin` version.
- **Kotlin stays on 2.4.x** although 2.5.0 is out: Hilt 2.61's processor reads Kotlin metadata through `kotlin-metadata-jvm` 2.3.21, which supports metadata up to 2.4 only ("Provided Metadata instance has version 2.5.0"). Overriding that library on the KSP classpath works, but the user chose the conventional fix: stay on 2.4.x until a Hilt release supports Kotlin 2.5. Don't add the override.
- **ktlint stays on 1.x**: ktlint 2.0 moved to new Maven coordinates (`io.github.ktlint.core`), and Spotless 8.12 can only run 1.x. Move to ktlint 2 when Spotless supports it.
- **No Compose ktlint rules** (`io.nlopez.compose.rules`): with their rule set loaded through Spotless's `customRuleSets`, ktlint ignores the `.editorconfig` settings (trailing commas were removed, for example), and the fix would be repeating `.editorconfig` in a Gradle override. Android Lint already runs the Compose checks that ship inside the Compose libraries (`ModifierParameter`, `ComposableNaming`…). Their 0.7.0 release also needs ktlint 2: 0.6.10 is the last one for ktlint 1.x.
- A running Gradle daemon keeps the `.editorconfig` that ktlint read first: after editing it, run `./gradlew --stop` before `spotlessCheck`, or the old rules still apply.
- From targetSdk 36, Android ignores orientation locks on large screens (smallest width ≥ 600 dp). The portrait-only home screen rotates there. That's expected: document it, don't fight it.
- UI tests: match MockWebServer requests in a `Dispatcher` by **decoded query parameters**, not by the raw URL. Retrofit encodes spaces as `%20`, while iOS sends `+`.
- Cleartext traffic to `localhost` (the mock server) needs a network security config, in debug and test builds only: `app/src/debug/AndroidManifest.xml` adds `res/xml/network_security_config.xml`, which allows it for `localhost` and `127.0.0.1` only. Release builds keep Android's HTTPS-only default.
- UI tests: a rail composes only the cards on screen, so `tapTrack(name, artist)` scrolls the artist's rail to the card (`performScrollToNode`) before tapping it. On iOS, `Help!` happens to be on screen: it's tied on date with three other Beatles tracks, and the two platforms order ties differently.
- UI tests: text matchers also match the search field's text, so the helpers that tap exclude it (`!hasSetTextAction()`).
- `DefaultSearchServiceTest` builds the real Retrofit from `NetworkModule`, pointed at `MockWebServer.url("/")`. Network errors use `SocketEffect.CloseSocket()` on request start. The cancellation test stalls the response (`SocketEffect.Stall`), starts the search with `CoroutineStart.UNDISPATCHED` (no experimental `runCurrent()`), and checks the OkHttp call was cancelled with an `EventListener`.
- ViewModel tests use `testing/MainDispatcherRule`, which sets `Dispatchers.Main` to a `StandardTestDispatcher`; `runTest` shares its scheduler, so the 500 ms debounce runs on virtual time (`advanceTimeBy`, `runCurrent`, `advanceUntilIdle`, which need `@OptIn(ExperimentalCoroutinesApi::class)`). `testing/FakeSearchRepository` ports the iOS `MockSearchRepository` ("error" fails, "nothing" is empty, otherwise 5/1/3 artists for artist/song/album, named in reverse order so that sorting is tested), and takes a `responseDelay` to test loading and cancellation. `testing/TestData` builds artists and tracks.
- Lint suppressions, each for a spec requirement: the portrait lock (`LockedOrientationActivity`, `DiscouragedApi`, in the manifest), `Ok` (`ButtonCase`, `Typos`) and the `...` placeholder (`TypographyEllipsis`) in `strings.xml`, and `IconLauncherShape` for the launcher art in `app/lint.xml` (lint wants a transparent foreground; ours is the opaque iOS icon, inset 18% on a white background).
- The launcher icon is adaptive: a white background colour, the iOS icon (`drawable-nodpi/ic_launcher_art.png`, 432 px) as foreground, and a black silhouette of the note (`ic_launcher_monochrome_art.png`) for themed icons. The track placeholder is in `drawable-mdpi` to `drawable-xxhdpi` (the iOS 1x, 2x and 3x images, plus a resized hdpi one).
- The theme sets `secondaryContainer` to a light system blue, so the selected scope is blue like the iOS scope bar instead of Material's default purple.
- `viewModelScenario` creates the ViewModel lazily, on the first read of `scenario.viewModel`: read it before `close()`, or `onCleared` never runs.
- When a preview has ended, rotating shows black: the new surface gets no frame from a finished player. iOS keeps the last frame. It's minor and left as is.
- The first time the details screen hides the system bars, Android shows its own "Viewing full screen" hint. That's system behaviour.
- Snapshot tests:
  - `assertComponentSnapshot` wraps the component in a `Surface`: in the app, the `Scaffold` sets the text colour (`LocalContentColor`), and without it text is black, so invisible in dark mode.
  - The Compose clock is stopped (`mainClock.autoAdvance = false`) and moved 500 ms, so the spinners are always caught at the same frame.
  - Coil is replaced, in `SnapshotTest`, by an `ImageLoader` with `serviceLoaderEnabled(false)` (an extension function in Coil 3: import `coil3.serviceLoaderEnabled`). It has no network fetcher, so every remote image fails at once and shows the placeholder, as on iOS.
  - The home search field is focused, so its cursor shows; with the clock stopped, it's always drawn.
  - Robolectric's native graphics prints many `HWUI … Davey!` lines while the tests run: noise, not errors.
  - The file names come from the `roborazzi.record.namingStrategy` system property (`testClassAndMethod`), set on the test task in `app/build.gradle.kts`: a Gradle property doesn't reach the tests.
  - The images are recorded on macOS and verified on Linux in CI. Robolectric should render the same on both; if CI disagrees, take the `_actual.png` images from the `reports` artifact.
  - `unitTests.isIncludeAndroidResources = true` is needed by Robolectric.
- `testOptions.unitTests.isReturnDefaultValues = true`: Android APIs like `android.util.Log` return defaults in JVM unit tests instead of throwing "Method … not mocked".
- JSON fixtures, copied from the iOS unit tests, live in `app/src/test/resources/` and are read with `testing/Fixtures.read("Beatles_artistTerm")`. `testing/FakeSearchService` works like the iOS `MockSearchService`: it serves `<term>_<attribute>.json` (`EmptyResponse_<attribute>.json` for `""`), throws `ParsingError` when there's no fixture, records every search, and can serve a `response` of the test's own. `Jackson_songTerm.json` has 8 results without a preview, which the repository drops (32 → 24 tracks).
- Keep test tags and labels stable, like the iOS identifiers: `welcomeLabel`, `emptyResponseLabel`, the placeholder text, the scope labels, the artist names, the cards labelled with the track name, and `Country: USA` / `Genre: Rock` on the details screen.
- `.gitignore` commits only the shared `.idea/` files (`codeStyles/`, `inspectionProfiles/`, `vcs.xml`, `.idea/.gitignore`). Everything else under `.idea/` is per user or regenerated on Gradle sync.

## Conventions and process

- **Code style**: the Android Kotlin style guide, as ktlint's `android_studio` code style implements it, which matches Android Studio's formatter (`kotlin.code.style=official`). The rules live in `.editorconfig`: 4-space indentation, 120-column lines, and trailing commas allowed (the Kotlin coding conventions recommend them). Android Studio reads `.editorconfig` too.
  - Fix: `./gradlew spotlessApply` before committing. Check only: `./gradlew spotlessCheck`, which CI runs first and which fails on any violation.
  - Spotless also checks the Gradle scripts (`*.gradle.kts`) and trims trailing whitespace and adds the final newline in Markdown, TOML, YAML, `.gitignore` and `.editorconfig`.
  - **Android Lint** (`./gradlew lintDebug`) treats warnings as errors. The checks that look up new releases online (`AndroidGradlePluginVersion`, `GradleDependency`, `NewerVersionAvailable`) are disabled: their result changes when a library is released, not when the repo changes, and some versions are held back on purpose.
- **Branching**: a GitFlow variant. `main` gets releases and stays the default branch (like `master` on iOS). `develop` is the integration branch. Use **one branch per task**, named by topic: `documentation/`, `feature/`, `frameworks/`, `refactor/`, `reskin/`, `testing/`, `tooling/`. Every branch merges into `develop` through a PR. `develop` → `main` happens through a release PR titled `develop -> main`. **Never delete branches**, remote or local: they are part of the portfolio history.
- **One branch at a time**: finish the branch (code, tests, this file's status, local build and tests green), then stop and report to the user. Wait for a go-ahead before starting the next one. **Ask before pushing or opening a PR.** The user merges; Claude never merges.
- **Small PRs**: one concern each, small enough to review in a few minutes. From the CI branch on, every PR needs green CI before it's merged.
- **PRs**: always open them with an explicit `--base develop` (GitHub would otherwise target `main`).
  - Title: `[Topic] Short title`, with the topic being the branch folder in title case: `[Documentation]`, `[Feature]`, `[Frameworks]`, `[Refactor]`, `[Re-skin]`, `[Testing]` or `[Tooling]`.
  - Body: first-person plural, opening with "We …", usually followed by "In particular:" and `*` bullets. See iOS PRs #20 onwards for examples.
- **Commits**: short imperative sentences ending with a period (e.g. `Add the search service.`). End commit messages and PR bodies with the attribution lines the harness specifies.
- **README**: written like the iOS README. It explains the reasoning (architecture, DI, concurrency, UI, tests, tools, branching), states the spec, lists the PRs in a table, links to the iOS repo, notes where Android conventions differ from iOS, and says the work was done with Claude Code.
- Never put the user's email or other personal details in files, commits or requests to external services.
