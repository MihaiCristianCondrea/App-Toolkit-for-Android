# `:library:feature:advanced` Logic Graph

## Purpose

Owns the advanced settings page: the bug report entry, opening Android's app storage settings, and the developer
options entry once it is unlocked.

## Owns

- Feature event builders and their bounded keys in `ui/analytics`; screens only report events.
- `AdvancedSettingsScreen`, which wires the ViewModel, tracking, messages, the issue reporter sheet
  and navigation, and `AdvancedSettingsScreenContent`, the stateless list of rows.
- `AdvancedSettingsViewModel`, `AdvancedSettingsUiState` and `AdvancedSettingsEvent`.
- `advancedSettingsScreen()`, the registration of `AdvancedSettingsScreen` as a detail of the settings
  list, and `advancedSettingsModule`.
- Its Storage & cache row in the settings search, `AdvancedSettingsSearchDataSource` in
  `data/local`, a `SettingsSearchDataSource` bound as `advanced`.
- The page's localized strings.

## Does not own

- The issue reporter sheet. It is the `IssueReporterSheet` contract of `:library:core:ui`, bound by
  `:library:feature:issuereporter`.
- The developer options page, owned by [`:library:feature:developer`](../developer/README.md). This
  page opens `DeveloperOptionsScreen` by key.
- The easter egg unlock, stored by `SeasonalThemeRepository` in `:library:core:datastore` and
  recorded by [`:library:feature:about`](../about/README.md).
- The settings list whose row opens this page, owned by
  [`:library:feature:settings`](../settings/README.md).

## Host requirements

The assembled Toolkit graph provides the standard settings bindings. Bind `IssueReporterSheet`
to enable bug reporting. With no sheet binding, Advanced Settings omits the bug report category.

## Depends on

- `:library:core:common` and `:library:core:ui` for diagnostics, error handling, and presentation.
- [`:library:core:datastore`](../../core/datastore/README.md) for `SeasonalThemeRepository`, which
  stores the developer options unlock.
- [`:library:navigation`](../../navigation/README.md) for the route keys and shell graph builder.
- `:library:feature:settings`, the shared settings capability, for `SettingsSearchDataSource`.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `advancedSettingsScreen()` from
  `toolkitScreens()` and assembles `advancedSettingsModule`.

## Flow chart

```mermaid
flowchart TD
    Entry["advancedSettingsScreen(): AdvancedSettingsScreen"] --> Screen["AdvancedSettingsScreen"]
    Screen --> Host["ScreenHost"]
    Host --> Content["AdvancedSettingsScreenContent"]
    Content -->|"Bug report action"| Sheet["IssueReporterSheet from Koin"]
    Content -->|"Storage & cache"| Settings["Android Storage & cache or App info"]
    Content -->|"Developer options action"| Developer["DeveloperOptionsScreen"]
    Unlock["SeasonalThemeRepository"] --> Transformer["toDeveloperOptionsUnlocked()"]
    Transformer --> VM
    VM -->|"AdvancedSettingsUiState and messages"| Host
    Host -->|"ObserveDeveloperOptions on retry"| VM
```

## Architectural decisions

- The Storage & cache row opens Android's storage settings using `Context.openAppStorageSettings()`.
  The direct AOSP action is optional; the helper falls back to the app's App info page. The OS
  owns storage statistics, cache deletion and any confirmation. The Toolkit never deletes files
  for this action. The existing preference-view event records the tap with the
  `storage_and_cache` key, not the result of a storage operation.
- The page is on `core.ui.screen`. Its rows are available immediately, and the ViewModel only
  observes the developer options unlock state.
- The bug report row shows the `IssueReporterSheet` resolved from Koin with `getOrNull`. When no
  module binds one, the error reporting category is left out. The sheet's visibility is saved, so a
  rotation does not close it.
- The developer options row is hidden until the About screen's version easter egg is found. The
  ViewModel takes that as a `Flow<Boolean>` (`developerOptionsUnlocked`). The transformer in
  `ui/transformers/` reads `SeasonalThemeRepository`'s unlock, the same flag that keeps the seasonal themes all year,
  so one discovery unlocks both. A failed read keeps the last known unlock state. The error
  snackbar offers Try again when the failure is retryable.
- There is no domain layer: the ViewModel observes the unlock state and holds no reusable business rule.

## Public contracts

- `AdvancedSettingsScreen`, `advancedSettingsScreen()`, `AdvancedSettingsViewModel`,
  `AdvancedSettingsUiState`, `AdvancedSettingsEvent` and `advancedSettingsModule`. `AdvancedSettingsScreenContent` is
  internal.

## Internal implementations

- The unlock transformer projects `SeasonalThemeRepository` state into developer options visibility.

## Current risks

The direct storage Settings action is AOSP-specific and may be absent on OEM devices. The public
App info action is the fallback; when neither launches, the screen shows an error.
`AdvancedSettingsViewModelTest` covers developer options visibility and retry behavior.
