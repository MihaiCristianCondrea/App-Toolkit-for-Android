# `:library:apptoolkit` Logic Graph

## Purpose

Acts as the host-facing entry point and composition root for reusable AppToolkit features. It assembles
Koin modules and the Toolkit's pages of the shell graph while re-exporting the toolkit modules
through Gradle `api` dependencies.

## Owns

- `appToolkitModules`, the single entry point returning the toolkit's whole Koin graph. Its
  `defaultAdsEnabled` argument controls the fresh-install default; stored choices take priority.
- `appToolkitFoundationModules`, `appToolkitFeatureModules`, and `appToolkitSettingsModules`, the
  granular lists `appToolkitModules` composes.
- `toolkitGraph { }` and `ShellGraphBuilder.toolkitScreens()`, which register the Toolkit's pages in
  an app's shell graph. See [Navigation](#navigation).
- `toolkitFooter(onShowUpdates)`, the drawer footer every Toolkit app ends with. See
  [The drawer's footer](#the-drawers-footer).
- `PermissionUsageActivity` and `permissionUsageGraph()`: the screen Android opens from the
  information icon beside the app. See [Permission usage](#permission-usage).
- Host-to-library composition using `AppToolkitHostBuildConfig` and overridable host bindings
  (`LegalLinks`, `StartupPermissions`, `ApplicationStartup`, `StartupDestinations`,
  `SettingsLocalDataSource`, `SettingsSearchDataSource`, and `OnboardingPagesDataSource`).
- Common host defaults contributed through manifest/resource merging: the AppCompat application
  theme, RTL/window behavior, backup and data-extraction rules, locale configuration resource,
  splash resources, shared colors, and host identity fallbacks.

## Does not own

- Feature screens, repositories, use cases, or SDK implementations; those stay in their
  feature/core/integration modules.
- Host application startup, app-specific routes, providers, and business logic, owned by `:sample`.
- Host identity and policy overrides such as the application class, icons, label, locale list,
  AdMob application ID, or any explicit replacement for a toolkit default.

## Depends on

- `:library:core:common`, `:library:core:system`, `:library:core:telemetry`, `:library:core:datastore`, `:library:core:network`, `:library:core:ui`,
  `:library:core:designsystem`, `:library:navigation` and `:library:shell` to assemble common
  infrastructure, UI contracts and the shell.
- Every `:library:feature` module to provision toolkit ViewModels and repositories and to call each
  feature's page registration.
- `:library:integration:ads`, `:library:integration:billing`, `:library:integration:consent`,
  `:library:integration:firebase`, `:library:integration:gms`, `:library:integration:review`, and `:library:integration:update`
  to connect SDK implementations.

All dependencies are exported with `api`, making this a convenience module rather than an isolation
boundary.

## Used by

- `:sample`, which loads the assembled DI modules and builds its graph with `toolkitGraph { }`.

## Flow chart

```mermaid
flowchart TD
    Host[Host application] --> Config[AppToolkitHostBuildConfig]
    Host --> Extensions[Host config and extension bindings]
    Config --> Modules[appToolkitModules]
    Extensions --> Modules
    Modules --> Foundation[appToolkitFoundationModules]
    Modules --> Settings[appToolkitSettingsModules]
    Modules --> Features[appToolkitFeatureModules]
    Foundation --> Core[Core repositories, LegalLinks and shared services]
    Settings --> SettingsVMs[Settings ViewModels and search entries]
    Features --> FeatureVMs[Feature repositories and ViewModels]
    Features --> Integrations[SDK-backed integrations]
    Host --> Graph["toolkitGraph { }"]
    Graph --> Pages[Toolkit pages, unless the app registered the key]
    Pages --> Screens[Toolkit screens in the page frame]
    Manifest[AppToolkit manifest and resources] -->|manifest/resource merge| Host
```

## Architectural decisions

- This module is a composition boundary, not an implementation layer: constructors, SDK behavior,
  and Koin bindings remain owned by their source modules; this module only assembles their public
  DI modules. The Ktor `HttpClient` is the one binding written here, because
  `:library:core:network` has no Koin dependency.
- The all-in-one `appToolkitModules` entry point includes every toolkit-owned binding. A host still
  supplies its required settings and onboarding extensions (`SettingsLocalDataSource`,
  `OnboardingPagesDataSource`) and may add or replace settings search rows with named
  `SettingsSearchDataSource` bindings; granular factories remain public for hosts intentionally building a
  partial graph.
- All production child modules are `api` dependencies so a host can configure their public types;
  this convenience intentionally trades away strict implementation hiding.
- Manifest and resource values are overridable defaults. Product identity and policy remain owned
  by the consuming application, which has higher merger priority.

## Public contracts

- `appToolkitModules`, the three DI module-list factories it composes, `toolkitGraph`, and
  `toolkitScreens`.
- Transitive APIs from all `api(project(...))` dependencies are also visible to consumers.

### Manifest and resource defaults

Depending on this module contributes the common `<application>` defaults needed by toolkit
activities, including `@style/AppTheme`, RTL support, resizable/window behavior, and the bundled
backup/data-extraction rules. It also supplies `AppTheme`, `SplashScreenTheme`, their splash assets,
the shared launcher/shortcut colors and shortcut artwork, `config_locales.xml`, plus `App Name`
placeholders for `app_name` and `app_full_name`, and the copyright resource. Integration modules
contribute the permissions and metadata they own; for example, ads owns network/ad-ID permissions
and Mobile Ads tuning metadata.

A module ships `src/main/AndroidManifest.xml` only when it contributes manifest entries. AGP takes
each module's namespace from Gradle, so modules with nothing to merge, such as
`:library:integration:consent` or `:library:core:datastore`, have no manifest. The
`ManifestContractTest` rejects an empty placeholder manifest in any `library` or `sample` module.

Android's manifest merger does not carry `android:localeConfig` from a library into the final
application manifest. A host using the bundled locale list therefore keeps the one-line
`android:localeConfig="@xml/config_locales"` application attribute while the XML list itself remains
owned here.

These are defaults, not locked policy. Android merges the consuming application's manifest and
resources at higher priority, so a host can override an attribute in its own `<application>` tag or
replace a same-named resource when its product requirements differ. A host should declare only its
identity and intentional overrides rather than copy the defaults. In particular, hosts customize
their product identity by defining `app_name`, `app_full_name`, and `copyright` with the same names.

## Internal implementations

- Koin module-list composition and qualifier wiring. Individual feature modules own their DI
  definitions.

## Publishing

App Toolkit is published through [JitPack](https://jitpack.io/#MihaiCristianCondrea/App-Toolkit-for-Android).

## Current risks

The module exports nearly the complete internal graph, so consumers can couple to implementation
modules transitively. Its module-list functions must stay synchronized with the feature
modules they compose.

## Navigation

`toolkitGraph { }` lives in `app.main.ui.navigation`. It runs the app's builder first and then
`toolkitScreens()`, which calls each feature's own registration. Every registration uses
`pageIfAbsent`, so a key the app registered itself keeps the app's page. None of them names a
`topBar`, so `toolkitGraph(defaults = ...)` sets the app bar of every Toolkit page along with the
app's own; see the shell README's [App defaults](../shell/README.md#app-defaults):

| Registration | Module | Keys | Pane role |
|---|---|---|---|
| `settingsScreen()` | settings | `SettingsScreen` | List |
| `displaySettingsScreen()` | display | `DisplaySettingsScreen` | Detail |
| `themeSettingsScreen()` | theme | `ThemeSettingsScreen` | None |
| `privacySettingsScreen()` | privacy | `PrivacySettingsScreen` | Detail |
| `diagnosticsSettingsScreen()` | diagnostics | `DiagnosticsSettingsScreen` | None |
| `permissionsScreen()` | permissions | `PermissionsScreen` | None |
| `adsSettingsScreen()` | integration:ads | `AdsSettingsScreen` | None |
| `advancedSettingsScreen()` | advanced | `AdvancedSettingsScreen` | Detail |
| `aboutScreen()` | about | `AboutScreen` | Detail |
| `licensesScreen()` | licenses | `LicensesScreen` | None |
| `helpScreen()` | faq | `HelpScreen` | None |
| `supportScreen()` | support | `SupportScreen` | None |
| `developerOptionsScreen()` | developer | `DeveloperOptionsScreen` | None |
| `startupScreen()` | startup | `StartupScreen`, as a start screen | None |
| `onboardingScreen()` | onboarding | `OnboardingScreen`, as a start screen | None |

The settings categories are details, so on a wide window they open beside the list. Pages opened
from a detail are `None`: a detail opened from a detail replaces it instead of stacking on it.

`toolkitScreens()` is the only place that names every feature. The features know nothing of each
other and open one another's pages by key, which `checkModuleBoundaries` enforces: no
`:library:feature` module may depend on another.

It registers pages only; the app decides where each is offered (`settings()` and `supportUs()` in
the drawer and overflow builders, links, or a screen's button). An app that needs to pass a
registration arguments calls it in its own builder first, such as `aboutScreen { ... }`. An app that
builds its graph with `ShellGraphBuilder` directly calls `toolkitScreens()` after its own
destinations.

### The drawer's footer

Every Toolkit app ends its drawer the same way: Settings, Help and feedback, Updates and Share, in
that order, pinned to the bottom. `toolkitFooter(onShowUpdates)` adds them to the drawer's footer,
which the graph always places after the app's own entries:

```kotlin
drawer {
    link(DownloadsRoute, R.string.downloads, IconSource.Vector(Icons.Outlined.Download))
    toolkitFooter(onShowUpdates = { showChangelog = true })
}
```

Pass `null` for `onShowUpdates` to leave Updates out. The developer options are not a drawer entry:
the advanced settings offer them once the About screen's version easter egg is found.

## Application preferences

To expose the app's settings from Android's App info page, add this separate intent filter to
the host's exported shell activity:

```xml
<intent-filter>
    <action android:name="android.intent.action.APPLICATION_PREFERENCES" />
    <category android:name="android.intent.category.DEFAULT" />
</intent-filter>
```

`toolkitGraph { }` maps the action to `SettingsScreen` by default. A host can supply its own
mapping with `deepLinks { action(Intent.ACTION_APPLICATION_PREFERENCES) { MySettingsKey } }`.
The host's mapping takes priority if its destination is registered. `ShellHost` handles cold
and warm launches through the existing intent handling. No separate settings activity or
permission is needed. The entry's availability and label depend on the Android Settings app.
Back follows the host's navigation stack, including any page that was open before the intent.
The action opens ordinary settings only; it is not proof that the caller is the system.

## Permission usage

Android's permission manager (from each permission's page) and its privacy dashboard show an
information icon beside an app that declares an activity for `VIEW_PERMISSION_USAGE` and
`VIEW_PERMISSION_USAGE_FOR_PERIOD`, protected by `START_VIEW_PERMISSION_USAGE`. This module's
manifest declares `PermissionUsageActivity` for both, so every app built on the Toolkit gets the
icon without declaring anything. Tapping it opens the privacy page.
The activity declares its own AppCompat window theme so a host can use a different app theme.

- **Only the system can open it.** `START_VIEW_PERMISSION_USAGE` is held by the permission
  controller alone, which is why the activity may be exported.
- **It opens over the system's settings.** It is a second activity on purpose: routing the intent
  to the app's own activity would bring the app's task forward (for a `singleTask` activity, push
  the page onto whatever the person had open) and back would stay in the app. Its empty
  `taskAffinity` keeps it out of the app's task even when the caller starts a new one.
- **It is a shell of its own.** It hosts `ShellHost` with `permissionUsageGraph()`, a graph of
  pages only: the privacy page as its start, and the permissions, ads and diagnostics pages it
  links to. Back from the privacy page, gesture or arrow, finishes it.
- **It uses the Toolkit's pages.** It cannot see the app's graph, so a page the app registered for
  one of these keys is not used here, though it uses the host's `LegalLinks` binding. An app that
  wants its own screen removes this one and declares its own:

```xml
<activity
    android:name="com.mihaicristiancondrea.android.libs.apptoolkit.app.privacy.ui.PermissionUsageActivity"
    tools:node="remove" />
```

`PermissionUsageActivityTest` launches it under Robolectric with both actions, and
`ManifestContractTest` checks its declaration.

## Architecture guards

`RepositoryConventionsTest` runs here rather than in any single feature module, because this is the
only module that depends on every library module. It scans active production sources in `library`
and `sample` and fails when a concrete repository uses the ambiguous `Impl` suffix. It also checks
production package/directory alignment and prevents Issue Reporter data sources from importing core
UI helpers. Where a repository lives (`data/repositories`) is checked by `checkModuleBoundaries`.

It replaces a hand-written list of interface/implementation pairs checked with `isAssignableFrom`,
which the compiler already guaranteed and which had fallen six repositories behind.

The test reads source files, not the classpath, so production Kotlin sources are declared as an
explicit input of this module's `Test` tasks in `build.gradle.kts`. Removing that declaration lets
Gradle treat the task as up to date after a file moves, which is precisely when the test needs to
run.

### Fixed: `Unable to start activity` from an unresolvable Koin definition

A definition that cannot be created does not fail when Koin starts, it fails the first time
something asks for it. In practice that is `MainActivity.onCreate` resolving `MainViewModel`, which
reports as `RuntimeException: Unable to start activity` caused by `InstanceCreationException`. The
trace names only the outermost ViewModel and the innermost definition, never the dependency that was
actually missing, and the app is dead before its first frame.

`HostKoinGraphTest` in `:sample:app` now resolves the sample's whole graph by reflection in a plain
unit test, so a missing constructor dependency fails the build instead of a launch. It checks two
things:

- every definition in the graph `initializeKoin` builds can be resolved;
- the sample adapter plus the accepted external/factory types can satisfy the toolkit graph.

This is not a complete generic-host contract test. Reflection verification sees constructor
dependencies, but it cannot discover `koinInject()` calls inside composables such as
`DisplaySettingsScreen`, which reads the host's `StartupDestinations`. The sample's feature modules
supply settings and onboarding extensions. `:sample:app` supplies startup permissions and destinations.
[`:sample:app`](../../sample/app/README.md) connects them and directly tests provider resolution.

Two mechanics are easy to get wrong when editing that test. Koin resolves a definition against its
own module plus that module's `includes`, so the graph must be wrapped as
`module { includes(allModules) }`, verifying a flat list makes every cross-module dependency read
as
missing. And `verify` reflects on the produced type's constructor regardless of how the definition
builds it, so types created by a factory function (`HttpClient`, `ColorPalette`) need their
constructor parameters listed as externally supplied rather than the check being skipped.

### Host integration: one entry point

`appToolkitModules(hostBuildConfig = hostBuildConfig)` assembles the Toolkit graph, including
Firebase, Billing and their startup binding. Hosts supply their settings and onboarding extensions.
Toolkit defaults include `LegalLinks` and the system clipboard, device information, and
installed-app repositories. Hosts replace defaults by binding their contracts after the Toolkit
modules. About also accepts a qualified device report formatter.

Before 3.0.0-pre2 a host assembled the graph from three module-list factories plus the loose
`firebaseModule` and `billingModule` values. Missing one produced no build error, only a
`NoDefinitionFoundException` the first time the app touched that dependency. Smart Cleaner shipped
without `billingModule` and died on first resume.

Hosts override toolkit defaults by load order. Koin's `allowOverride` defaults to true, so
definitions loaded after the toolkit replace it:

```kotlin
modules(
    buildList {
        addAll(appToolkitModules(hostBuildConfig = hostBuildConfig))
        add(hostSettingsModule)  // overrides the toolkit's defaults, such as a named search data source
        add(appModule)
    }
)
```

The granular factories stay public for hosts that need to compose a partial graph.

## Migration notes

Bindings were moved out of the sample app so other hosts can integrate the toolkit using explicit
host configuration and provider factories.
