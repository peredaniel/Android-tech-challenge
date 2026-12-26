# Android Tech Challenge

[![CI](https://github.com/peredaniel/Android-tech-challenge/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/peredaniel/Android-tech-challenge/actions/workflows/ci.yml)
[![Coverage Status](https://coveralls.io/repos/github/peredaniel/Android-tech-challenge/badge.svg?branch=main)](https://coveralls.io/github/peredaniel/Android-tech-challenge?branch=main)
[![Android 9.0+](https://img.shields.io/badge/Android-9.0%2B%20(API%2028)-green.svg)](https://developer.android.com/about/versions/pie)
[![Kotlin 2.4](https://img.shields.io/badge/Kotlin-2.4-purple.svg)](https://kotlinlang.org)

This is the Android version of *Sing Along!*, an app that searches the iTunes Search API for music videos by artist, song or album and plays their previews. The iOS app came first: it's in [iOS-tech-challenge](https://github.com/peredaniel/iOS-tech-challenge), whose README explains the original challenge and the reasoning behind the design.

The Android app **behaves the same** as the iOS app and follows the **same architecture and process**: MVVM with service and repository layers, the same tests (unit, snapshot and UI), CI on every pull request, coverage reports, and a history of small pull requests. It's written the way Android code is normally written, though, not as a literal port of the Swift code: where Android has its own convention, we followed it, and the [Android and iOS](#android-and-ios) section lists where the two apps differ and why.

The app was built in December 2026 with the help of [Claude Code](https://claude.com/claude-code) (see [Working with Claude Code](#working-with-claude-code)).

<p>
  <img src="app/src/test/snapshots/HomeScreenSnapshotTest.searchByArtistMultipleResults.png" width="260" alt="The home screen, with the results of a search for Jackson">
  <img src="app/src/test/snapshots/HomeScreenSnapshotTest.searchByArtistMultipleResultsDarkMode.png" width="260" alt="The same results in dark mode">
  <img src="app/src/test/snapshots/TrackDetailsScreenSnapshotTest.withBothUrls.png" width="260" alt="The details screen of a track">
</p>

*The images are the app's own snapshot tests (see [Snapshot tests](#snapshot-tests)): artwork shows the placeholder, since the tests load nothing from the network.*

## Table of contents

- [Getting started](#getting-started)
- [Specification](#specification)
- [Architecture](#architecture)
  * [Service and repository layers](#service-and-repository-layers)
  * [Model-View-ViewModel](#model-view-viewmodel)
  * [Concurrency](#concurrency)
  * [User interface and navigation](#user-interface-and-navigation)
  * [Video playback](#video-playback)
  * [Dependency injection](#dependency-injection)
- [Android and iOS](#android-and-ios)
- [Tests](#tests)
  * [Unit tests](#unit-tests)
  * [Snapshot tests](#snapshot-tests)
  * [UI tests](#ui-tests)
- [Libraries](#libraries)
- [Tools](#tools)
  * [Code style](#code-style)
  * [Continuous integration](#continuous-integration)
  * [Code coverage](#code-coverage)
- [Branching strategy](#branching-strategy)
- [Pull requests](#pull-requests)
- [Working with Claude Code](#working-with-claude-code)

## Getting started

Open the project in Android Studio and run the `app` configuration. Gradle needs a JDK 21: if the machine doesn't have one, the build downloads it (the Foojay toolchain resolver).

From the command line:

```sh
./gradlew assembleDebug                                    # build
./gradlew spotlessCheck lintDebug                          # code style and Android Lint
./gradlew verifyRoborazziDebug                             # unit and snapshot tests
./gradlew connectedDebugAndroidTest                        # UI tests, on a device or emulator
./gradlew connectedDebugAndroidTest jacocoReport           # every test, with the merged coverage
```

`./gradlew spotlessApply` fixes the code style, and `./gradlew recordRoborazziDebug` records the snapshots again after a change to the UI.

## Specification

The specification is the iOS app's, which in turn answers the original challenge: *users should be able to search content by artist name and enjoy it while singing, the results should look modern, and usability matters*.

- **Home screen** (portrait only):
  - A search field (`Type in to search...`), always visible, and focused with the keyboard up whenever the screen appears, including when going back to it.
  - Three scopes: `Artist` (the default), `Song` and `Album`.
  - Searches run as the user types, 0.5 seconds after the last keystroke and only for the last term; changing the scope searches at once. Each search cancels the one in flight, including its HTTP request.
  - The results are grouped by artist, in alphabetical order, with a horizontal rail of track cards per artist, newest first. Each card shows the artwork, the track name and the release date.
  - A welcome message before searching, a message (not an alert) when nothing matches, and an error dialog with a single `Ok` button, which keeps the previous results on screen.
  - Scrolling or tapping the results hides the keyboard.
- **Details screen** (can rotate):
  - The video preview at the top, 16:9, which plays at once, with no controls, and stops when it ends. A spinner shows until it starts, and a message replaces it when the track has no preview.
  - The artwork, track and artist names, genre, country and release date.
  - In landscape, the video fills the screen and the system bars hide. Rotating doesn't restart the video.
  - Leaving the screen stops the video and locks the app to portrait again.

The app uses the endpoint `https://itunes.apple.com/search?term=<term>&media=musicVideo&entity=musicVideo&attribute=<artistTerm|songTerm|albumTerm>&limit=200`, and drops the results that have no preview.

## Architecture

The app follows the architecture of the iOS app: **Model-View-ViewModel**, with the **service and repository layers** of Android's Clean Architecture. The packages under `com.prietomartinez.techchallenge` mirror the iOS folders: `service`, `repository`, `model`, `di` and `ui`.

### Service and repository layers

- **Service** (`service/`): `SearchService` and its implementation `DefaultSearchService` call the API through a [Retrofit](https://square.github.io/retrofit/) interface, `SearchApi`, and decode the response, `SearchResponse`, with kotlinx.serialization. A non-2xx response becomes `SearchServiceException.UnexpectedStatusCode`, and a body that can't be decoded becomes `SearchServiceException.ParsingError`. Network errors pass through unchanged, and a cancelled search is never an error.
- **Repository** (`repository/`): `SearchRepository` and `DefaultSearchRepository` hold the three use cases, `searchMusicVideosByArtist`, `searchMusicVideosBySong` and `searchMusicVideosByAlbum`. They call the service, drop the results with no preview, and map the rest to the **domain models**, `Artist` and `Track` (`model/`), grouped by artist in the order in which each artist first appears.

Both layers are interfaces, so tests replace them with fakes. Every call is a `suspend` function.

### Model-View-ViewModel

Each screen has a `ViewModel` that exposes its state as a `StateFlow`, and a composable that collects it and sends the user's actions back:
- `HomeScreen` and `HomeViewModel`: the search. Its `HomeUiState` holds the term, the scope, the content (`Welcome`, `NoMatches` or `Results`) and the loading and error flags.
- `TrackDetailsScreen` and `TrackDetailsViewModel`: the details of a track, and its video player.
- `SearchResultRow` and `SearchResultCard`, with their models `SearchResultRowModel` and `SearchResultCardModel`: an artist's rail, and a track in it.

Each screen is a stateful composable, which gets its `ViewModel` from Hilt, over a stateless one that only takes the state and callbacks. The snapshot tests render the stateless ones.

### Concurrency

Searches run in **coroutines**, in the `ViewModel`'s `viewModelScope`. Each change of the term or the scope cancels the search job in flight and starts a new one, which waits 0.5 seconds first after a term change; Retrofit's `suspend` functions cancel the HTTP request along with the coroutine. This matches the iOS app's async/await, with a `Job` where iOS has a `Task`. The unit tests control the delay with the virtual time of kotlinx-coroutines-test.

### User interface and navigation

The user interface is written in **Jetpack Compose** with Material 3, in a single activity. The colours are UIKit's system colours, in light and dark, so the app looks the same as on iOS; dynamic colour is off on purpose, so it also looks the same on every Android device.

**Navigation Compose** moves between the two screens with type-safe routes. The details route carries the fields of the track it shows, rather than an id to look up, so the screen needs no cache of the results and still works when Android recreates the app after killing it in the background.

### Video playback

The details screen plays the preview with **Media3 ExoPlayer**, shown with Media3's Compose `ContentFrame`, without controls. The `TrackDetailsViewModel` owns the player, so rotating the screen (which recreates the activity) doesn't restart the video, and releases it when the screen goes away. The video pauses when the app goes to the background, and goes on when it comes back.

### Dependency injection

Dependencies are injected with **Hilt**. Modules in `di/` provide the base URL, the OkHttp client, Retrofit and the API, and bind the service, the repository and the video player factory to their interfaces. The details `ViewModel` uses Hilt's assisted injection to receive its route. The base URL has a module of its own, so that the UI tests can replace it with `@TestInstallIn` and point the app at a mock server.

## Android and iOS

Both apps behave the same, but where Android has its own way of doing something, we followed it:

| | iOS | Android |
| --- | --- | --- |
| Search field | The native search bar, with the scope bar under it while it's focused | A text field with a row of segmented buttons for the scopes, which is always visible. Material 3's `SearchBar` expands into a full-screen search when it's focused, and this field is focused all the time. |
| Navigation | `NavigationStack` with the details view model built by the home view model | Navigation Compose with a type-safe route that carries the track, and the details `ViewModel` built by Hilt from the route |
| Video player | `AVPlayerViewController`, kept alive by the view | ExoPlayer owned by the `ViewModel`, which survives the activity being recreated on rotation |
| Rotation | An orientation controller in the app delegate | One activity locked to portrait, which the details screen unlocks while it's shown (it follows the user's rotation lock, and never turns upside down, as on iOS). Android ignores the lock on tablets and foldables, so the home screen rotates there. |
| Configuration | A JSON file per environment | A Hilt module, which the UI tests replace |
| Invalid base URL | A `SearchServiceError` | The app fails at launch: Hilt builds Retrofit, which rejects an invalid base URL |
| Missing preview | An empty string | `null` |
| Use case names | `searchMusicVideos(artist:)`, `(song:)` and `(album:)` | `searchMusicVideosByArtist`, `BySong` and `ByAlbum`: Kotlin can't overload three functions that only differ in their parameter's name |
| Spaces in the term | Replaced with `+` | Encoded as `%20` by Retrofit, which the API accepts too |
| Build automation | fastlane, around `xcodebuild` | Gradle tasks: there's no need for fastlane |

## Tests

The tests port the iOS suite, scenario by scenario: **60 unit tests, 19 snapshot tests and 23 UI tests**.

### Unit tests

The unit tests run on the JVM, in `app/src/test`:
- **Service**: `DefaultSearchServiceTest` runs the real Retrofit configuration against OkHttp's MockWebServer, as the iOS tests do with a `URLProtocol`: the request's path and query, decoding, status codes, invalid bodies, network errors and cancellation.
- **Repository**: `DefaultSearchRepositoryTest` uses a fake service that serves the iOS JSON fixtures, for each scope: an empty term, one artist, several artists and an error. The mappers have their own tests.
- **View models**: `HomeViewModelTest` covers the welcome state, the three scopes, sorting, the debounce (typing quickly only searches for the last term), the immediate search on a scope change, no matches, clearing the term, and errors, on virtual time. `TrackDetailsViewModelTest` covers the details and the player's life cycle, with MockK for Media3's `Player`.
- **Small models**: the card's date format, the rail's order, the details' fields and the navigation route.

### Snapshot tests

[Roborazzi](https://github.com/takahirom/roborazzi) renders the screens and components on the JVM, with [Robolectric](https://robolectric.org), and compares them with the reference images in `app/src/test/snapshots`. They match the iOS snapshots one by one:
- **Home**: initial state, several results (light and dark), a single result, no results.
- **Card**: a track (light and dark), the fallback track.
- **Row**: no tracks, one track, several tracks (light and dark).
- **Details**: no URLs, artwork only, preview only, both (light, dark and landscape), and long texts.

Every snapshot uses the same phone (a Pixel 10), locale (en-US) and time zone (UTC). The animation clock is stopped, so that a spinner is always drawn at the same frame, and no image is loaded from the network, so that the artwork always shows the placeholder. Unlike the iOS snapshots, which only match on the simulator they were recorded on, these match on any machine: we record them on macOS, and CI verifies them on Linux.

### UI tests

The UI tests are instrumented Compose tests, in `app/src/androidTest`, which run the whole app on a device or an emulator. They port the 23 iOS UI tests with the same names:
- **ApplicationUiTest**: the app launches to the home screen.
- **NavigationUiTest**: from a search in each scope to the details screen, rotating it to landscape and back, and back to the home screen.
- **SearchUiTest**: results, scrolling horizontally and vertically, empty responses, errors and retries, dismissing the keyboard, searching several times, and every change of scope (artist to song, artist to album, album to song, album to artist, song to artist and song to album).

As the iOS tests use a mock server built on Swifter, these use **OkHttp's MockWebServer**, running on the device, to serve the iOS responses (`SearchResponses.json`). Hilt's `@TestInstallIn` replaces the module that provides the base URL, so that the app calls the mock server, and the debug build allows plain HTTP to `localhost` only. Each stub answers one search term in one scope, so the tests also check that the app searches the selected scope. The tests pin the locale and the time zone, rotate the device with UI Automator, and check that the keyboard goes away by checking that the search field loses its focus.

## Libraries

| Library | Use |
| --- | --- |
| [Jetpack Compose](https://developer.android.com/compose) and Material 3 | The user interface |
| [Navigation Compose](https://developer.android.com/guide/navigation) | Navigation, with type-safe routes |
| [Lifecycle](https://developer.android.com/jetpack/androidx/releases/lifecycle) | `ViewModel` and collecting the state |
| [Hilt](https://dagger.dev/hilt/) | Dependency injection |
| [Retrofit](https://square.github.io/retrofit/), [OkHttp](https://square.github.io/okhttp/) and [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) | The network layer |
| [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) | Concurrency |
| [Coil](https://coil-kt.github.io/coil/) | Loading the artwork |
| [Media3 ExoPlayer](https://developer.android.com/media/media3) | Playing the video previews |
| [MockWebServer](https://github.com/square/okhttp/tree/master/mockwebserver) | The mock server of the service and UI tests |
| [MockK](https://mockk.io) | Mocking Media3's `Player` |
| [Robolectric](https://robolectric.org) and [Roborazzi](https://github.com/takahirom/roborazzi) | Snapshot tests on the JVM |
| [UI Automator](https://developer.android.com/training/testing/other-components/ui-automator) | Rotating the device in the UI tests |

Every library and tool is on its latest stable version, with two exceptions: Kotlin stays on 2.4, because Hilt can't read the metadata of Kotlin 2.5 yet, and ktlint on 1.x, because Spotless can't run ktlint 2 yet.

## Tools

### Code style

The code follows the Android Kotlin style guide, as [ktlint](https://pinterest.github.io/ktlint/) implements it (its `android_studio` style), which matches Android Studio's formatter. [Spotless](https://github.com/diffplug/spotless) runs ktlint: `./gradlew spotlessCheck` reports violations, and `./gradlew spotlessApply` fixes them. The rules live in `.editorconfig`, which Android Studio reads too.

Android Lint runs with warnings as errors, with a few justified exceptions, each one for a requirement of the specification (the portrait lock, for example).

### Continuous integration

A [GitHub Actions workflow](.github/workflows/ci.yml) runs on every pull request to `develop` or `main` and on every push to either branch, with three jobs on Ubuntu runners:
- **Build and test**: checks the code style, builds the app, runs Android Lint, runs the unit and snapshot tests, and uploads their coverage.
- **UI tests**: runs the UI tests on an Android 17 emulator, with hardware acceleration, and uploads their coverage.
- **Coverage**: tells Coveralls that both parts of the coverage are in, so that it merges them.

When a job fails, it uploads its reports: test results, the differing snapshots, and the emulator's log. Branch protection on `develop` and `main` only lets changes in through pull requests, and we merged each one once its checks had passed. The runs are at [github.com/peredaniel/Android-tech-challenge/actions](https://github.com/peredaniel/Android-tech-challenge/actions).

### Code coverage

[JaCoCo](https://www.jacoco.org/jacoco/) measures both the unit and snapshot tests, which run on the JVM, and the UI tests, which run on the emulator. The reports leave out the code that Hilt, Dagger and the Compose compiler generate. CI uploads each report to [Coveralls](https://coveralls.io/github/peredaniel/Android-tech-challenge), which merges them.

Together, the tests cover about 99 % of the lines. Coveralls counts branches too, and shows about 92 %: the Compose compiler adds branches to every composable, most of which no test can reach.

We first measured the unit tests with Kover, the Kotlin team's tool, and moved to JaCoCo for both kinds of test when we added the UI tests: Kover can't measure instrumented tests, and one tool counts both the same way.

## Branching strategy

We used the same variant of [GitFlow](https://datasift.github.io/gitflow/IntroducingGitFlow.html) as in the iOS repository:
- `main` receives the releases and is the default branch, and `develop` is the integration branch.
- Every task has its own branch, named after its topic: `documentation/`, `feature/`, `refactor/`, `testing/` or `tooling/`. Each one is merged into `develop` through a pull request once CI passes, and `develop` is merged into `main` through a release pull request.
- The branches are kept after merging, so that anyone may look at them: [all branches](https://github.com/peredaniel/Android-tech-challenge/branches/all).

## Pull requests

The app was built in the following pull requests, each one small enough to review in a few minutes:

| Pull request | Branch | Changes |
| --- | --- | --- |
| [#1](https://github.com/peredaniel/Android-tech-challenge/pull/1) | `documentation/claude-md` | A `CLAUDE.md` file with the specification, the plan and guidance for AI coding agents. |
| [#2](https://github.com/peredaniel/Android-tech-challenge/pull/2) | `tooling/project-setup` | The project: Gradle, Kotlin, Compose, Hilt and the theme with the iOS colours. |
| [#3](https://github.com/peredaniel/Android-tech-challenge/pull/3) | `tooling/github-actions` | CI with GitHub Actions: build, Android Lint and unit tests. |
| [#4](https://github.com/peredaniel/Android-tech-challenge/pull/4) | `refactor/code-style` | The code style, enforced with ktlint through Spotless, and Android Lint with warnings as errors. |
| [#5](https://github.com/peredaniel/Android-tech-challenge/pull/5) | `feature/search-service` | The service layer, with Retrofit, and its tests. |
| [#6](https://github.com/peredaniel/Android-tech-challenge/pull/6) | `feature/search-repository` | The domain models and the repository layer, and their tests. |
| [#7](https://github.com/peredaniel/Android-tech-challenge/pull/7) | `feature/home-view-model` | The home `ViewModel`, with the debounced, cancellable search, and its tests. |
| [#8](https://github.com/peredaniel/Android-tech-challenge/pull/8) | `feature/home-screen` | The home screen, the track cards and rails, the placeholder and the launcher icon. |
| [#9](https://github.com/peredaniel/Android-tech-challenge/pull/9) | `feature/track-details` | Navigation, the details screen and its `ViewModel`, and the video player. |
| [#10](https://github.com/peredaniel/Android-tech-challenge/pull/10) | `testing/snapshot-tests` | The snapshot tests, with Roborazzi. |
| [#11](https://github.com/peredaniel/Android-tech-challenge/pull/11) | `testing/ui-tests` | The UI tests, with a mock server, and the emulator job in CI. |
| [#12](https://github.com/peredaniel/Android-tech-challenge/pull/12) | `tooling/coverage-reports` | Coverage of every test with JaCoCo, merged in Coveralls. |
| [#13](https://github.com/peredaniel/Android-tech-challenge/pull/13) | `documentation/readme` | This README. |

## Working with Claude Code

The app was built with [Claude Code](https://claude.com/claude-code), an AI coding agent, working one branch at a time: it wrote each branch and its tests, ran them locally and on an emulator, and stopped for a review before every pull request, which we merged once CI passed. The `CLAUDE.md` file guided the work, and still describes the project: the specification, the architecture, the commands to build and test it, and the pitfalls we found along the way.
