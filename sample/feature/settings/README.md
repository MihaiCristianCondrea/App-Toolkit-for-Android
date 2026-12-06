# `:sample:feature:settings` Logic Graph

## Purpose

The sample's root settings rows, supplied to the Toolkit's settings page, and the sample's styled
settings screen.

## Owns

- `AppSettingsLocalDataSource` in `data/local`, the `SettingsLocalDataSource` that lists the root
  settings categories, each row's key, title, summary and Toolkit page key, and the action key of
  the notifications row.
- `AppSettingsScreen` in `ui`, which draws the Toolkit's `SettingsScreen` with the sample's icon and
  colors for each row and handles the notifications action by opening the system's notification
  settings. When that page is missing, the row opens the Toolkit's privacy page instead.
- `SettingsConstants` in `data/constants`, the stable keys of those rows and of the notifications
  action, which the data source defines and `AppSettingsScreen` matches.

## Does not own

- The settings pages themselves, owned by
  [`:library:feature:settings`](../../../library/feature/settings/README.md) and the feature modules
  that register the keys the rows open.
- Startup, display, and About metadata providers, owned by the separate sample features.
- The About page, which `:sample:app` registers as the Toolkit's own `AboutScreen`.
- Toolkit module ordering and the graph, owned by [`:sample:app`](../../app/README.md), which
  registers `AppSettingsScreen` with `settingsScreen { AppSettingsScreen() }`.
- The startup-screen choices, composed by `:sample:app`, which is the only module that may name
  every top-level destination.

## Depends on

- [`:library:apptoolkit`](../../../library/apptoolkit/README.md) for the settings contracts and
  screen.

## Used by

- `:sample:app`, which loads `settingsModule` after the Toolkit's modules and registers
  `AppSettingsScreen` in its graph.

## Flow chart

```mermaid
flowchart TD
    App[":sample:app"] --> Module[settingsModule]
    Module --> Source[AppSettingsLocalDataSource]
    Source --> Repo[Toolkit SettingsRepository]
    App --> Graph["settingsScreen { AppSettingsScreen() }"]
    Graph --> Screen[AppSettingsScreen]
    Screen -->|styles and onAction| Toolkit[Toolkit SettingsScreen]
    Repo --> Toolkit
```

## Architectural decisions

- Feature providers stay with their owning sample feature. Settings, startup, display, and about
  are separated now so each area can expand without putting feature code back into core.
- The rows are metadata in the data layer; their icons, colors and action handling stay in the UI.
  The data source names the notifications action by key, and `AppSettingsScreen` runs it.
- The About version-tap unlock, which showed the debug pages in release builds, was removed with
  `AboutSettingsScreen`, `AboutSettingsViewModel`, `ShowcaseUnlockRepository` and the
  `:sample:core:datastore` module that stored its flag. The debug pages are registered only in
  debug builds.

## Public contracts

- `settingsModule`, `AppSettingsLocalDataSource`, `AppSettingsScreen`, `SettingsConstants`.
