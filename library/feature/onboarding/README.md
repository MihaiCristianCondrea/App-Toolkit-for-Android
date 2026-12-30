# `:library:feature:onboarding` Logic Graph

## Purpose

Owns the multi-page onboarding flow of a first launch, including theme choice and completion persistence. It is a start screen of the shell, drawn before its tabs, and follows the startup screen of [`:library:feature:startup`](../startup/README.md).

## Owns

- `onboardingScreen()`, which registers `OnboardingScreen` as a page without a title and offers it as a start screen (`startScreens`).
- `OnboardingScreen`, with `OnboardingScreenContent` in the same file, `OnboardingViewModel`, its state (`OnboardingUiState`, `OnboardingCompletion`) and `OnboardingEvent`. The screen asks for consent on each resume and calls `enterShell()` once completion is saved.
- `onboardingModule`, which binds `OnboardingPreferencesDataSource`, `OnboardingRepository`, `OnboardingPagesRepository`, `OnboardingViewModel`, and `OnboardingThemeViewModel`.
- `ui/features/theme` (`ThemeOnboardingPageTab`, `OnboardingThemeViewModel`, `OnboardingThemeUiState`, `OnboardingThemeEvent`, and `AmoledModeToggleCard`): the theme page reads the stored theme preferences and the seasonal unlock, and saves each choice through `ThemePreferencesRepository`. Its theme mode and palette choices are `ThemeModePicker` and `ThemePalettePicker` from `:library:core:ui`, the same ones the theme settings page shows; only the title, subtitle and AMOLED card are this page's own.
- The host extension contracts. `OnboardingPagesDataSource` is the data side: an immutable `OnboardingPages` snapshot of the pages in order, as `OnboardingPage` values (`Info` with a key and string and drawable resource ids, or `Custom` with a key). `OnboardingPageContents` is the UI side: one `OnboardingPageContent` per custom page key.
- `OnboardingPagesRepository` and `DefaultOnboardingPagesRepository`, which the ViewModel reads the pages through. It is separate from `OnboardingRepository`: page configuration and completion persistence have different sources and change for different reasons.
- `DefaultOnboardingRepository` and the onboarding preference sources in `data/local`.
- Controls and the default and finish pages.

## Does not own

- The startup screen before it, `StartupPermissions` and the permission request, owned by [`:library:feature:startup`](../startup/README.md), which hands over to `OnboardingScreen` by key.
- Deciding whether the first launch runs. The app starts on `StartupScreen` from `ShellHost(resolveStart = ...)` while its startup flag is set; see [Using it](#using-it).
- Host-specific page lists and custom page renderers, owned by `:sample:feature:onboarding`.
- Consent SDK orchestration, owned by `:library:integration:consent`.
- The diagnostics page and the privacy choices dialog it opens, owned by [`:library:feature:diagnostics`](../diagnostics/README.md) (`TelemetryOnboardingPage`) along with the state they read and write. A host lists it as a custom page and binds it in an `OnboardingPageContent`.
- Theme implementation and settings repositories, owned by core design system and DataStore.

## Depends on

- `:library:core:common`, `:library:core:datastore`, and `:library:core:ui` for shared contracts, completion persistence, errors, and UI.
- [`:library:navigation`](../../navigation/README.md) for the keys, the graph builder and the shell navigator.
- [`:library:integration:consent`](../../integration/consent/README.md) for `ConsentRepository`, which the ViewModel asks with a `ConsentHost` built from the activity.
- No other feature module.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `onboardingScreen()` from `toolkitScreens()`, and `:sample:feature:onboarding`, which provides the pages.

## Using it

```kotlin
ShellHost(
    graph = graph,
    resolveStart = { if (dataStore.startup.first()) StartupScreen else startKeyFor(storedTab) },
    onReady = { keepSplashVisible = false },
)
```

The startup screen hands over to onboarding. Neither has the shell under it, so back from either leaves the app. Finishing onboarding writes completion and enters the shell on its start tab; the next launch then resolves past `StartupScreen`.

The host binds `OnboardingPagesDataSource` for the data (keys, string and drawable resource ids) and, when it lists custom pages, `OnboardingPageContents` for their UI, as `:sample:feature:onboarding` does. `onboardingModule` supplies the preference source, repositories, and ViewModel bindings. The screen reads the pages through `OnboardingPagesRepository` and `OnboardingViewModel`:

```kotlin
single<OnboardingPagesDataSource> { AppOnboardingPagesDataSource() }
single { appOnboardingPageContents }
```

`OnboardingPageKeys` in `data/constants` holds the keys of the pages most apps have, so analytics compares the same page across apps. A page only your app has brings its own key.

A custom page without a renderer for its key draws nothing.

## Flow chart

```mermaid
flowchart TD
    Host[ShellHost resolveStart] -->|startup flag set| Startup[StartupScreen page, feature:startup]
    Host -->|otherwise| Tabs[Shell tabs]
    Startup -->|continueStart| Screen[OnboardingScreen]
    Screen -->|each resume: RequestConsent host| VM[OnboardingViewModel]
    VM --> Consent[ConsentRepository]
    VM --> PagesRepo[OnboardingPagesRepository]
    PagesRepo --> PagesSource[Host OnboardingPagesDataSource]
    Screen -->|state.pages| Pages[Ordered pages]
    Pages -->|Custom key| Contents[Host OnboardingPageContents]
    Contents --> Theme[ThemeOnboardingPageTab: OnboardingThemeViewModel]
    Theme --> ThemeRepo[ThemePreferencesRepository]
    Contents --> Diagnostics[TelemetryOnboardingPage from feature:diagnostics]
    Screen -->|Skip or Finish: CompleteOnboarding| VM
    VM --> Completion[OnboardingRepository]
    Completion --> Store[Preferences DataStore]
    VM -->|completion Saved| Screen
    VM -->|save failed| Message[Error message, completion Failed]
    Screen -->|enterShell| Tabs
```

## Architectural decisions

- Start screens, not activities. The first launch runs inside the one activity, so consent and permission requests go through `LocalActivity.current`, and the shell's start is decided once in `resolveStart` instead of by a launcher activity that forwarded to the main one.
- Startup and onboarding are separate modules: startup asks for permissions and consent, while onboarding owns page progress and completion. They meet only at `OnboardingScreen`, a key in `:library:navigation`.
- `OnboardingScreen` owns the ViewModel, tracking, the consent host, navigation, back handling through `ShellBackHandler`, and the snackbar host. `OnboardingScreenContent` renders the pager and reports through `OnboardingEvent`.
- The ViewModel runs the consent request with the `ConsentHost` the screen sends, for that request only, so it keeps no activity once the request ends. A resume restarts a request still waiting.
- Completion is written only after Skip or Finish. Repeated taps while a save is active or after `OnboardingCompletion.Saved` are ignored (`ifIsActive`), and the Skip, Back, and Next/Done controls stay disabled while saving. The ViewModel marks completion `OnboardingCompletion.Saved` in state and the screen enters the shell when it sees that, so a save that ends during a rotation still leaves. The stored flag, `isOnboardingCompleted`, is not used to navigate: it is already true when onboarding is opened again from the developer options.
- The onboarding flow logs `tutorial_begin` on entry and `tutorial_complete` on completion, distinguishing `method = "done"` from `method = "skip"` and including the settled `page_key` and `step_index`. Moving between pages logs `onboarding_step_view` with the page index, stable page key and direction, while skipping and confirmed theme writes record action events under the `Onboarding` screen.
- A failed completion write shows an error message and leaves the pages on screen, since finishing is the only way out. Its status reads `success` while the pages show, `loading` while saving and `error` after a failed save; only the error is sent as `screen_state`.
- Analytics: `tutorial_begin`, `onboarding_step_view` (`step_index`, `page_key`, `direction`) and `tutorial_complete` (`method` = `done` or `skip`). A theme choice on the theme page is a `settings_change` with `screen` = `Onboarding`, under the same keys and values as the Theme screen. Moving back a page or tapping Skip is not reported on its own.
- The screen provides its snackbar host as `LocalPageSnackbarHostState`, so a page's own ViewModel (the theme page, the diagnostics page) shows its messages above the footer.
- The host supplies page data and renderers, but toolkit state holders persist confirmed choices. Presentation callbacks do not write DataStore directly.
- Theme and consent pages use their owning repositories/ViewModels so onboarding does not become a second implementation of settings behavior. The theme page shows the Toolkit's default theme until the stored preferences arrive, logs `theme_customized` only after the DataStore write succeeds, and shows an error message on write failure.
- Both `ThemeOnboardingPageTab` and `FinishOnboardingPage` scroll vertically so controls remain reachable on compact heights and large font scales. `FinishOnboardingPage` accepts an optional `isSelected` flag so the celebration plays only when selected and when system animations are enabled.
- On large screens the pages keep to a column at most 640dp wide, centred, so a tablet shows them at a readable width instead of stretched across the window.

## Public contracts

- `onboardingScreen()` and `onboardingModule`.
- `OnboardingScreen()`, `ThemeOnboardingPageTab()`, `DefaultOnboardingPage`, `FinishOnboardingPage(isSelected = true)`, and `OnboardingFooter(..., enabled = true)`.
- `OnboardingViewModel(onboardingRepository, consentRepository, pagesRepository, telemetryRepository)`, bound by `onboardingModule`, with `OnboardingUiState`, `OnboardingCompletion` and `OnboardingEvent`.
- `OnboardingThemeViewModel`, `OnboardingThemeUiState`, `OnboardingThemeEvent`, `ThemeOnboardingPageTab`, and `AmoledModeToggleCard` in `ui/features/theme`.
- `OnboardingPagesDataSource`, `OnboardingPages`, `OnboardingPage` (`Info`, `Custom`; no `isEnabled`, a data source omits a page), `OnboardingPageContents`, `OnboardingPageContent`, `OnboardingPagesRepository`, `DefaultOnboardingPagesRepository`, `OnboardingRepository` and `DefaultOnboardingRepository`, whose `observeOnboardingCompletion()` and `setOnboardingCompleted()` report storage failures as `StorageException`.

## Internal implementations

- `OnboardingScreenContent`, `ThemeOnboardingPageTabContent`, sibling preview files (`OnboardingScreenPreview`, `ThemeOnboardingPageTabPreview`), operation/setting identifier constants (`OnboardingOperationNames`, `OnboardingThemeSettings`), page ordering and rendering, and celebration state.

## Current risks

- The app decides when the first launch runs. An app that forgets the `resolveStart` check never shows onboarding, and one that never clears its startup flag shows it on every launch.
- The module coordinates consent, persisted theme state and the host's pages; changes require checking several module contracts together.
- `ConsentRepository.requestConsent()` is a suspend call that completes or throws. The ViewModel reports a failure without blocking onboarding, and cancelling its wait does not cancel the shared UMP round trip owned by the repository.

## Preference ownership

The onboarding module registers its own `data/local` source over the shared settings file and `DefaultOnboardingRepository`. The `OnboardingRepository` interface lives here, in `data.repositories`, beside its only implementation. A host reads completion through `:library:apptoolkit`, which exports this module. Hosts no longer duplicate these bindings in their own onboarding module.

## Migration notes

From `3.0.0-pre30`, host providers call `TelemetryOnboardingPage(isSelected)` from `:library:feature:diagnostics` instead of `FirebaseOnboardingPage`. This is a breaking rename without an alias; the onboarding module still owns only the pager, not the consent page. Update imports and calls as shown in the [3.0.0 migration guide](../../../docs/migration/3.0.0.md#telemetry-onboarding-page-300-pre30).

`PageIndicatorDots` in `ui.views.controls` is also removed in `3.0.0-pre30`; `OnboardingFooter` now uses the shared `AospPageIndicator` from `:library:core:ui`.
