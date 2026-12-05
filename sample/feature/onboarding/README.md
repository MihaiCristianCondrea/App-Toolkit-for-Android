# `:sample:feature:onboarding` Logic Graph

## Purpose

Handles the application's first-launch onboarding experience by providing specific pages and
completion logic to the App Toolkit's onboarding infrastructure.

## Owns

- `appOnboardingPages`, the `OnboardingPages` value in `config` holding five pages: Welcome, Theme, Quick Settings, telemetry
  usage and diagnostics consent, and Finish. Welcome and Quick Settings are `OnboardingPage.Info`
  pages with string and drawable resource ids; the other three are `OnboardingPage.Custom` keys.
- `appOnboardingPageContents`, the `OnboardingPageContents` that draw the three custom pages: the
  theme page, `TelemetryOnboardingPage` and `FinishOnboardingPage`. The last two receive the
  pager's selection state, so the consent dialog opens only when its page is selected.
  Consent choices also remain available in Settings under Security and Privacy.
- Stable onboarding page identifiers in `data/constants`, used by both the pages and the renderers.
- Onboarding-specific strings, keys, and the Welcome and Quick Settings icon drawables.
- `onboardingModule`, which binds `appOnboardingPages` as the host `OnboardingPages` and binds
  `appOnboardingPageContents`.

## Depends on

- [`:library:apptoolkit`](../../../library/apptoolkit/README.md) for the core onboarding UI and
  logic.

## Used by

- `:sample:app` as a feature dependency.

## Flow chart

```mermaid
flowchart TD
    App[":sample:app"] -->|initializes Koin| Module[onboardingModule]
    Module --> Source[appOnboardingPages]
    Module --> Contents[appOnboardingPageContents]
    App -->|resolveStart: startup flag set| Start[StartupScreen, then OnboardingScreen]
    Start --> Screen[OnboardingScreen]
    Screen --> ViewModel[OnboardingViewModel]
    ViewModel -->|OnboardingPages| Source
    Source -->|holds| Pages[List of OnboardingPage]
    Screen -->|Custom page key| Contents
    Screen -->|finished| Enter[enterShell: the app's start tab]
```

## Architectural decisions

- The `config` package holds the page list as a static value, and `data/constants` holds the page
  keys. Persistence and the repositories are owned by `:library:feature:onboarding`; this module
  supplies the pages and their renderers, and the DI composition.
- **Completion stays in the Toolkit**: finishing onboarding enters the shell in the same activity,
  so the host supplies pages only and knows nothing of `:sample:app`.
- **Toolkit Integration**: the sample app supplies the page data and the custom page renderers to a
  generic library feature via Koin injection. The page data holds resource ids and keys only; a
  test checks that every custom key has a renderer.

## Migration notes

The five-page sample flow includes the telemetry consent page immediately before Finish.
`appOnboardingPages` lists the `3.0.0-pre30` name `TelemetryOnboardingPage`, rendered by `appOnboardingPageContents` and replacing
`FirebaseOnboardingPage` without an alias. The page keeps the stable `crashlytics_options` key
and passes the pager's `isSelected` value. Consent behavior remains owned by diagnostics.
See the [3.0.0 migration guide](../../../docs/migration/3.0.0.md#telemetry-onboarding-page-300-pre30).
