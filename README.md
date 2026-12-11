# KMP Query example

A Compose Multiplatform app that shows off [kmp-query](https://github.com/axonpack/kmp-query), a
TanStack Query style library for Kotlin Multiplatform. It runs on Android, iOS, desktop (Windows,
macOS, Linux) and the web, and talks to the free [dummyjson](https://dummyjson.com) API.

**Try it in your browser:** https://abappi19.github.io/Kmp-query-example/

## Screenshots

On a wide window, a sidebar with the list and detail side by side:

| Products | Posts |
|---|---|
| ![Products on desktop](docs/screenshots/desktop-products.png) | ![Posts on desktop](docs/screenshots/desktop-posts.png) |
| **Recipes** | **Cache inspector** |
| ![Recipes on desktop](docs/screenshots/desktop-recipes.png) | ![Cache inspector on desktop](docs/screenshots/desktop-cache.png) |

On a phone, a bottom bar with one pane at a time:

| Products | Users | Post |
|---|---|---|
| <img src="docs/screenshots/phone-products.png" alt="Products on a phone" width="260"> | <img src="docs/screenshots/phone-users.png" alt="Users on a phone" width="260"> | <img src="docs/screenshots/phone-post.png" alt="A post on a phone" width="260"> |

## Download

Every [release](https://github.com/abappi19/Kmp-query-example/releases/latest) has:

| Platform | File | Notes |
|---|---|---|
| Android | `KMP-Query-<version>.apk` | Allow installs from unknown sources. Signed with a debug key, so uninstall the old version before installing a new one. |
| macOS | `KMP.Query-<version>.dmg` | Not notarized: right-click the app and choose Open the first time. |
| Windows | `KMP.Query-<version>.msi` | Not code-signed, so SmartScreen may ask you to confirm. |
| Linux | `kmp-query-example_<version>_amd64.deb` | `sudo apt install ./kmp-query-example_<version>_amd64.deb` |
| Web | `KMP-Query-<version>-web.zip` | Serve the folder with any static server, or use the live site above. |

iOS isn't in the release, because sideloading needs signing. Run it from Xcode (see below).

## What it shows

Five tabs, each using a different part of kmp-query:

- **Products**: infinite scroll, search and category filters with `keepPreviousData`, prefetch
  on hover/press, and optimistic add, edit and delete.
- **Users**: endless list on phones, numbered pages (`« ‹ 1 2 3 › »`) with next-page prefetch on
  wider screens.
- **Posts**: persisted infinite feed, a quote that refetches every 30 seconds, dependent queries,
  and optimistic likes and comments.
- **Recipes**: sorting on the server with `keepPreviousData`, a search that only runs from two
  letters (`enabled`), and `fetchQuery` behind "Surprise me".
- **Cache**: a live look at every cached query, a "Pretend I'm offline" switch, and buttons for
  invalidate, refetch, cancel, reset and clear.

Also:

- **Persisted cache**: queries are saved to disk (multiplatform-settings), so the app opens with
  your last data, even offline.
- **Offline**: fetches and writes pause without a connection and resume when it comes back. Real
  connectivity is detected on every platform.
- **dummyjson doesn't save writes**: the API accepts them and forgets them. Your likes, comments
  and product changes are kept in client-only queries (`LocalStore`, updated with `setQueryData`)
  and laid over every fetch, so they survive refetches and restarts.
- **Adaptive layout**: a bottom bar on phones, a rail on tablets and a sidebar on wide windows,
  with list and detail side by side when there's room (Material 3 adaptive).
- **Images**: Coil 3 with memory and disk caching (disk caching isn't available on the web).

## Project layout

```
shared/src/commonMain/kotlin/.../
  core/       networking, query client and keys, connectivity, design system, navigation
  feature/
    <name>/
      data/          API calls, models, query keys (KeyGroup)
      domain/        queries and mutations (rememberQuery, rememberMutation, ...)
      presentation/  screens and ViewModels (UI state only)
androidApp/   Android entry point
desktopApp/   desktop entry point and installers
webApp/       web entry point (Kotlin/Wasm and Kotlin/JS)
iosApp/       Xcode project
```

## Run it

- Android: `./gradlew :androidApp:installDebug`
- Desktop: `./gradlew :desktopApp:run` (or `:desktopApp:hotRun --auto` for hot reload)
- Web: `./gradlew :webApp:wasmJsBrowserDevelopmentRun` (or `:webApp:jsBrowserDevelopmentRun` for
  older browsers)
- iOS: open [iosApp](./iosApp) in Xcode and run it

## Build what the release ships

```sh
./gradlew :androidApp:assembleRelease                  # androidApp/build/outputs/apk/release/
./gradlew :desktopApp:packageDistributionForCurrentOS  # desktopApp/build/compose/binaries/main/
./gradlew :webApp:wasmJsBrowserDistribution            # webApp/build/dist/wasmJs/productionExecutable/
```

Add `-PappVersion=1.2.3` to set the version (it defaults to 1.0.0). Desktop installers can only
be built on their own OS.

## Tests

- `./gradlew :shared:jvmTest` runs the logic tests (optimistic cache edits, local edits,
  pagination, mouse scrolling).
- `SCREENSHOTS=1 ./gradlew :shared:jvmTest --tests '*Screenshots*'` renders phone, tablet and
  desktop screenshots to `/tmp/kmpq-shots/`.

## Releasing

- **Web**: every push to `main` rebuilds the site and deploys it to GitHub Pages
  ([pages.yml](.github/workflows/pages.yml)).
- **Apps**: push a version tag and [release.yml](.github/workflows/release.yml) builds the APK,
  the macOS, Windows and Linux installers and the web zip, then attaches them to a GitHub release:

  ```sh
  git tag v1.0.0 && git push origin v1.0.0
  ```
