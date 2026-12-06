# `:library:feature:permissions` Logic Graph

## Purpose

Displays the permissions Android reports for the host's installed manifest, including requests
merged from libraries.

## Owns

- `PermissionCatalogLocalDataSource`, in `data/local`, reads the host package and resolves
  permission metadata through `PackageManager` on `DispatcherProvider.io`.
- `PermissionsRepository` and `DefaultPermissionsRepository`, in `data/repositories`, expose the
  catalogue as `Permission` values from `data/models`, including entries whose metadata Android
  cannot resolve.
- `PermissionsViewModel` loads the catalogue into `Loadable` and handles retry.
- `PermissionsScreen` renders grouped, descriptive rows. Normal and runtime permissions have their
  existing localized headings. Other protection levels and unresolved permissions appear under
  the localized Other permissions heading.
- `permissionsScreen()` registers the page as `PaneRole.None`, so it stacks above the privacy page.

## Host requirements

`appToolkitModules` installs `permissionsModule`. Hosts assembling a partial graph also load it.
To render a host-built catalogue, pass a `SettingsConfig` to `PermissionsScreenContent`.

## Depends on

- `:library:core:system` for the package lookup and `:library:core:common` for the dispatcher.
- `:library:core:telemetry` and `:library:core:ui` for screen reporting and rendering.
- `:library:navigation` for the destination key and registration.
- `:library:feature:settings`, the shared settings capability, for the `SettingsConfig` rows the
  catalogue is drawn as.

## Flow chart

```mermaid
flowchart TD
    Manifest[Installed host manifest] --> Manager[PackageManager]
    Manager --> Source[PermissionCatalogLocalDataSource]
    Source --> Repo[DefaultPermissionsRepository]
    Repo --> VM[PermissionsViewModel]
    VM --> Screen[PermissionsScreen]
    Screen --> Mapper[toPermissionSettingsConfig]
    Mapper --> Rows[PermissionsScreenContent]
```

## Architectural decisions

- The catalogue excludes Android's implicit compatibility permissions. Toolkit translations resolve
  in Compose when the UI locale changes. For other entries, the mapper uses the platform label and
  description when available and falls back to the fully qualified name.
- `ScreenHost` keeps the existing `Permissions` screen-view identity. `ScreenStateHandler` displays
  loading, empty and retryable failure states.
- This is an informational page. Android's current grant state and runtime requests belong to
  the platform and the host's permission flows.

## Public contracts

- `PermissionsScreen`, `PermissionsScreenContent` and `permissionsScreen()`.
- `permissionsModule`, `PermissionsRepository`, `Permission`, `PermissionsViewModel`,
  `PermissionsUiState` and `PermissionsEvent`.
