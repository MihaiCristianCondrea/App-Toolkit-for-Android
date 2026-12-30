# `:library:feature:permissions` Logic Graph

## Purpose

Displays the permissions Android reports for the host's installed manifest, including requests merged from libraries.

## Owns

- `PermissionCatalogLocalDataSource`, in `data/local`, reads the host package and resolves permission metadata through `PackageManager` on `DispatcherProvider.io`.
- `PermissionsRepository` and `DefaultPermissionsRepository`, in `data/repositories`, expose the catalogue as `Permission` values from `data/models`, including entries whose metadata Android cannot resolve.
- `PermissionLinks`, in `data/models`, holds the web page that explains each permission, with defaults the host can change. See [Permission links](#permission-links).
- `PermissionsViewModel` loads the catalogue into `Loadable` and handles retry.
- `PermissionsScreen` renders grouped, descriptive rows. Normal and runtime permissions have their existing localized headings. Other protection levels and unresolved permissions appear under the localized Other permissions heading.
- `permissionsScreen()` registers the page as `PaneRole.None`, so it stacks above the privacy page.
- `PermissionsActivity` and `PermissionInfoScreen` (`ui/views/screens`), the page Android's permission manager and privacy dashboard open from the information icon beside the app. See [Permission usage](#permission-usage).
- The activity's manifest registration and its window theme, `PermissionsActivityTheme`.

## Host requirements

`appToolkitModules` installs `permissionsModule`. Hosts assembling a partial graph also load it. To render a host-built catalogue, pass a `SettingsConfig` to `PermissionsScreenContent`.

## Permission links

A tap on a permission opens a web page that explains it.

| Permission                                                                                | Page                                                   |
|-------------------------------------------------------------------------------------------|--------------------------------------------------------|
| `android.permission.*`                                                                    | Its entry in the Android reference                     |
| Billing, license check, advertising ID, push messages and install referrer of Google Play | The documentation of the service                       |
| Any other                                                                                 | None: the row can't be tapped until the host names one |

A host changes them by binding its own `PermissionLinks`, by full permission name. Its pages win over the defaults, and `null` takes a page away:

```kotlin
single {
    PermissionLinks(
        links = mapOf(
            Manifest.permission.READ_CONTACTS to "https://example.com/why-contacts",
            Manifest.permission.WAKE_LOCK to null,
        ),
    )
}
```

## Permission usage

Android's permission manager (from each permission's page) and its privacy dashboard show an information icon beside an app that declares an activity for `VIEW_PERMISSION_USAGE` and `VIEW_PERMISSION_USAGE_FOR_PERIOD`, protected by `START_VIEW_PERMISSION_USAGE`. This module's manifest declares `PermissionsActivity` for both, so every app that includes the module, and every app built on `:library:apptoolkit`, gets the icon without declaring anything. Tapping it opens `PermissionInfoScreen`: the same catalogue as `PermissionsScreen`, under a large top app bar with a back arrow.

- **Only the system can open it.** `START_VIEW_PERMISSION_USAGE` is held by the permission controller alone, which is why the activity may be exported.
- **It opens over the system's settings.** It is a second activity on purpose: routing the intent to the app's own activity would bring the app's task forward (for a `singleTask` activity, push the page onto whatever the person had open) and back would stay in the app. Its empty `taskAffinity` keeps it out of the app's task even when the caller starts a new one. The back arrow and system back both finish it.
- **It needs no shell.** It draws one page under `AppTheme`, edge to edge, and resolves only `permissionsModule` and the appearance and telemetry bindings every Toolkit app has. Its own window theme, `PermissionsActivityTheme`, lets a host use a different app theme.

An app that wants its own screen removes this one and declares its own:

```xml
<activity
    android:name="com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsActivity"
    tools:node="remove" />
```

`PermissionsActivityTest` resolves both actions to the activity under Robolectric, checks its protection, theme and task affinity, and launches it to check the page and both ways back.

## Depends on

- `:library:core:system` for the package lookup and `:library:core:common` for the dispatcher.
- `:library:core:telemetry` and `:library:core:ui` for screen reporting and rendering, and `:library:core:designsystem` (through `:library:core:ui`) for `AppTheme` and the theme's font.
- AndroidX AppCompat, so the activity applies the per-app language before Android 13.
- `:library:navigation` for the destination key and registration.
- `:library:feature:settings`, the shared settings capability, for the `SettingsConfig` rows the catalogue is drawn as.

## Flow chart

```mermaid
flowchart TD
    Manifest[Installed host manifest] --> Manager[PackageManager]
    Manager --> Source[PermissionCatalogLocalDataSource]
    Source --> Repo[DefaultPermissionsRepository]
    Links[PermissionLinks] --> Repo
    Repo --> VM[PermissionsViewModel]
    VM --> Screen[PermissionsScreen]
    Screen --> Mapper[toPermissionSettingsConfig]
    Mapper --> Rows[PermissionsScreenContent]
    Rows --> Browser[Web page of a permission]
    System[Permission manager or privacy dashboard] --> Activity[PermissionsActivity]
    Activity --> Info[PermissionInfoScreen]
    VM --> Info
    Info --> Mapper
```

## Architectural decisions

- The catalogue excludes Android's implicit compatibility permissions. Toolkit translations resolve in Compose when the UI locale changes. For other entries, the mapper uses the platform label and description when available and falls back to the fully qualified name.
- `ScreenHost` keeps the existing `Permissions` screen-view identity. `ScreenStateHandler` displays loading, empty and retryable failure states.
- This is an informational page. Android's current grant state and runtime requests belong to the platform and the host's permission flows.

## Public contracts

- `PermissionsScreen`, `PermissionsScreenContent` and `permissionsScreen()`.
- `PermissionsActivity`, `PermissionInfoScreen` and the `PermissionsActivityTheme` style.
- `permissionsModule`, `PermissionsRepository`, `Permission`, `PermissionLinks`, `PermissionsViewModel`, `PermissionsUiState` and `PermissionsEvent`.
