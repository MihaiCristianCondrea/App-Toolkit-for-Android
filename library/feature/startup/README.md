# `:library:feature:startup` Logic Graph

## Purpose

Owns the startup screen, the first start screen of a first launch: it asks for the host's runtime
permissions and the consent form, then hands over to onboarding. It is a start screen of the
shell, drawn before its tabs.

## Owns

- `startupScreen()`, which registers `StartupScreen` as a page without a title and offers it as a
  start screen (`startScreens`).
- `StartupScreen`, with `StartupScreenContent` in the same file, `StartupViewModel`, its state
  (`StartupUiState`, `ConsentRequestStatus`) and `StartupEvent`. The screen asks for the
  permissions and consent on resume and hands over with `continueStart(OnboardingScreen)`.
- `StartupPermissions`, the fixed host configuration for runtime permission requests.
- The permission check behind the request: `PermissionStatusDataSource` with its
  `PackageManagerPermissionStatusDataSource` default, which reads `PermissionStatus` values, and
  `StartupPermissionsRepository` with `DefaultStartupPermissionsRepository`, which filters the
  configuration by them.
- `startupModule`, which binds the empty default configuration, the permission data source and
  repository, and the ViewModel.
- The startup illustration and animation, and the welcome, agree, learn more and terms strings, in
  every supported locale.

## Does not own

- Deciding whether the first launch runs. The app starts on `StartupScreen` from
  `ShellHost(resolveStart = ...)` while its startup flag is set; see [Using it](#using-it).
- The onboarding pages that follow, owned by [`:library:feature:onboarding`](../onboarding/README.md).
  This module opens `OnboardingScreen` by key and does not depend on it.
- The app's permission policy and manifest declarations, owned by the host app.
- Consent SDK orchestration, owned by `:library:integration:consent`.

## Depends on

- `:library:core:system` for the host package lookup.

- `:library:core:common` and `:library:core:ui` for shared contracts, error handling and UI. The
  welcome page's privacy policy link comes from `LegalLinks`.
- [`:library:navigation`](../../navigation/README.md) for the keys, the graph builder and the
  shell navigator.
- [`:library:integration:consent`](../../integration/consent/README.md) for `ConsentRepository`,
  which the ViewModel asks with a `ConsentHost` built from the activity.
- Lottie, for the welcome animation.
- No other feature module.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `startupScreen()` from
  `toolkitScreens()` and loads `startupModule` through `appToolkitModules`.
- [`:sample:app`](../../../sample/app/README.md), which declares the notification permission for startup.

## Using it

Startup requests no runtime permissions by default. To request permissions, declare them in the
app manifest and bind `StartupPermissions` in an app Koin module loaded after the Toolkit modules.

```kotlin
single { StartupPermissions(permissions = listOf(Manifest.permission.POST_NOTIFICATIONS)) }
```

```kotlin
ShellHost(
    graph = graph,
    resolveStart = { if (dataStore.startup.first()) StartupScreen else startKeyFor(storedTab) },
    onReady = { keepSplashVisible = false },
)
```

The screen has no shell under it, so back leaves the app. Continuing replaces it with
`OnboardingScreen`, whose completion enters the shell; the next launch then resolves past
`StartupScreen`.

## Flow chart

```mermaid
flowchart TD
    Host[ShellHost resolveStart] -->|startup flag set| Startup[StartupScreen]
    Host -->|otherwise| Tabs[Shell tabs]
    Startup -->|first resume| Permissions[Filter and launch the StartupPermissions request]
    Startup -->|each resume: RequestConsent host| VM[StartupViewModel]
    VM --> Consent[ConsentRepository: consent form]
    Consent -->|answer, failure or 15 s timeout| Settled[ConsentRequestStatus.Settled]
    Settled -->|Agree shown| Startup
    Startup -->|Agree: continueStart| Onboarding[OnboardingScreen, feature:onboarding]
```

## Architectural decisions

- Startup owns permission requests and consent. The host can replace startup and onboarding
  independently.
- A start screen, not an activity: consent and permission requests go through
  `LocalActivity.current`.
- The permission check is data, not a UI effect. `PackageManagerPermissionStatusDataSource` reads
  each configured permission's declaration, grant and protection level on `dispatchers.io`, with
  no deprecated API (it reads the manifest through `getPackageInfoCompat` from `:library:core:system`).
  `DefaultStartupPermissionsRepository` keeps the permissions that are declared, not granted and
  runtime permissions on the device, in request order. A host can bind its own
  `PermissionStatusDataSource` or `StartupPermissionsRepository`.
- The ViewModel runs the check once, on the first `CheckPermissions`, and puts the result in
  `StartupUiState.permissionRequest`. The launcher belongs to the composition: the screen launches
  the request and answers `PermissionsRequested`, which clears it. Rotation and the resume after a
  permission dialog do not ask again, because the ViewModel outlives them.
- Consent is asked for on each resume until it has settled. The ViewModel runs the request with
  the `ConsentHost` the screen sends, for that request only, and ignores later requests once
  consent has settled.
- Consent settles on any answer, on a failure, and after 15 seconds without one. This is the app's
  first screen and Agree is its only way forward, so a round trip that never reports back must not
  keep the person on a spinner. Its status reads `loading` until then and `success` after; neither
  is sent as `screen_state`, which reports only errors and empty screens.
- Each answer to Android's permission prompt is reported as `permission_request`, with the
  permission's short name and `granted` or `denied`, read from the prompt's own result.
- Agree is a callback from the content; the screen navigates with `continueStart(OnboardingScreen)`.
- On large screens the content keeps to a column at most 640dp wide, centred, as onboarding's
  pages do.

## Public contracts

- `startupScreen()`, `startupModule`, `StartupPermissions`, and `StartupScreen()`.
- `StartupViewModel(consentRepository, startupPermissionsRepository, telemetryRepository)`, with
  `StartupUiState`, `ConsentRequestStatus` and `StartupEvent`.
- `PermissionStatusDataSource`, `PackageManagerPermissionStatusDataSource`, `PermissionStatus`,
  `StartupPermissionsRepository` and `DefaultStartupPermissionsRepository`.

## Internal implementations

- `StartupScreenContent` and the welcome layout.

## Current risks

- The app decides when the first launch runs. An app that forgets the `resolveStart` check never
  shows startup, and one that never clears its startup flag shows it on every launch.
- Handing over by key means an app that registers `StartupScreen` without `OnboardingScreen` sends
  the person to a key the graph does not know.
- The ViewModel waits for the suspend `ConsentRepository.requestConsent()` call, which completes
  or throws. Its 15-second limit bounds this screen's wait, not the shared UMP round trip owned by
  the repository.
