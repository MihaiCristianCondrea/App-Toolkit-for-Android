# `:library:core:common` Logic Graph

## Purpose

Holds low-level contracts, domain result types, host configuration, dispatchers, constants, and
Android utility abstractions shared across the toolkit.

## Owns

- `data.models.BuildInfo`, the host's application ID, version and debug flag. `corePlatformModule` binds
  it once from `AppToolkitHostBuildConfig` and leaves out secrets such as the GitHub token.
- `InstalledAppsRepository` and its system-backed default own single/batch installation checks,
  `AppInstallInfo` with shared `AppVersionMetadata`, launcher intents, and API 33+ launch tokens.
  Every lookup is main-safe; the repository owns the IO switch and keeps cancellation intact.
  `Context.openInstalledApp` (in `ui/extensions`) launches another installed app using
  the API 33+ token first, then the launcher intent, and returns `AppLaunchResult` (`Launched`,
  `NotInstalled`, `Failed`) without showing UI itself.
- `AdMobAppIdDataSource` and `ManifestAdMobAppIdDataSource` in `data/local`: the shared host
  manifest contract and its cached, main-safe platform implementation. The manifest key and ID
  format are in `data/constants/AdMobAppIdConstants`, and `sanitizeAdMobAppId` in
  `data/transformers` trims and checks a raw value.
- `ApiHost` and `GithubConstants` in `data/constants`, and the URL builders in `data/transformers`:
  `appsUrl`, `appDetailsUrl` and `appChangelogUrl` for the metadata API, and `githubChangelogUrl`.
- Analytics and billing value models, and the application-facing theme preference model.
- `ui.adapters.ClipboardWriter` and its `SystemClipboardWriter`, the UI bridge to the system
  clipboard, so a ViewModel copies text without holding a `Context`. It holds no application data. It
  also says whether the system confirms copies itself. A host replaces it by binding its own
  `ClipboardWriter` after the Toolkit modules.
- The failures the data layer throws: `NetworkException` and `StorageException`, each with a
  `reason`. Translating into them belongs to `:library:core:network` and `:library:core:datastore`,
  and the text a screen shows for them to `:library:core:ui`.
- The vendor-neutral telemetry contracts in `core.common.telemetry`, split by responsibility:
  `AnalyticsReporter` (GA4 events, screen views, user properties), `DiagnosticsReporter`
  (breadcrumbs and non-fatal reports) and `TelemetryCollection` (the consent-driven collection
  switches). `TelemetryRepository` is all three, for the UI layer; `telemetryModule` binds the
  three to the app's one `TelemetryRepository`. The analytics models are in `telemetry.models`,
  with `TrackedScreen`, the stable name and class of a screen that `ScreenHost` reports.
- `AnalyticsObserver`, the app's on-device listener to its own analytics, and
  `ObservedTelemetryRepository`, which hands every event and screen view to the observers after the
  app's `TelemetryRepository` reports it. An app learns from it what the person does, such as which
  tools they open and finish, to order its own suggestions. Observers see events whatever the
  analytics consent, so what they receive must never leave the device.
- Dispatcher, build-info, clipboard, installed-apps, onboarding, permissions and
  AdMob application ID contracts.
- Host DI configuration (`AppToolkitHostBuildConfig`, qualifiers, and constants).
- `corePlatformModule(hostBuildConfig)` in `di.modules` (with `telemetryModule`), the Koin bindings for this module's defaults:
  `StandardDispatchers`, the installed-apps, AdMob application ID, clipboard and build-info
  sources, and the Android Apps metadata API host. `appToolkitFoundationModules` includes it. It
  is a function, so each call returns a fresh module for its Koin graph.
- Small platform and Kotlin extensions used across modules. An extension or constant that one
  module uses lives in that module instead: FAQ, changelog, issue reporter, billing, ads and review
  each own theirs.
- `ApplicationStartup`, the synchronous integration startup contract called by `AppToolkitApplication`.
- The `App Name` placeholders for `app_name` and `app_full_name`, plus the default copyright
  resource used by toolkit UI. A host replaces the name resources with its application identity.

## Does not own

- DataStore implementations, owned by [`:library:core:datastore`](../datastore/README.md).
- HTTP clients and network error mapping, owned by [`:library:core:network`](../network/README.md).
- Compose state and components, owned by [`:library:core:ui`](../ui/README.md).
- Firebase and Billing SDK implementations, owned by their integration modules.

## Depends on

No internal Gradle modules. This is the bottom shared runtime dependency for most toolkit modules.

## Used by

- `:sample` and `:library:apptoolkit` for host and toolkit contracts.
- `:library:core:datastore`, `:library:core:network`, `:library:core:ui`, and
  `:library:core:designsystem`.
- `:library:feature:about`, `:library:feature:faq`, `:library:feature:issuereporter`,
  `:library:feature:onboarding`, `:library:feature:permissions`, `:library:feature:settings`,
  `:library:feature:startup`, and `:library:feature:support`.
- `:library:integration:ads`, `:library:integration:billing`, `:library:integration:consent`,
  `:library:integration:firebase`, `:library:integration:review`, and `:library:integration:update`.

The implicit `:library:core` parent has no dependencies.

## Flow chart

```mermaid
flowchart TD
    Host[Host application] --> Config[AppToolkitHostBuildConfig]
    Android[Android platform] --> Helpers[App / permission / text helpers]
    Config --> Contracts[SDK-neutral contracts and qualifiers]
    Helpers --> Contracts
    Dispatchers[DispatcherProvider] --> Consumers[Core, feature, integration, and navigation modules]
    Contracts --> Consumers
    Models[Theme / analytics / billing values] --> Consumers
    Consumers --> Implementations[Datastore, Firebase, Billing, UI implementations]
    Implementations -. implement .-> Contracts
```

## Architectural decisions

- **Analytics belong to the UI layer; diagnostics belong everywhere.** Code under `data/` and
  `domain/` takes `DiagnosticsReporter`, and `TelemetryCollection` where it applies consent, never
  `AnalyticsReporter` or `TelemetryRepository`. A repository returns its outcome, and the screen or
  ViewModel that asked reports the product event. Breadcrumbs and non-fatal reports stay in
  repositories, because a background failure that never reaches a screen still has to be seen.
  `checkModuleBoundaries` enforces this, with `:library:integration:firebase` as the one module
  allowed to name analytics from its data layer, because it implements them.

- `common` is the lowest shared production boundary, so it defines narrow SDK-neutral contracts
  while concrete Firebase, Billing, persistence, and UI implementations live above it.
- Android helpers remain behind small interfaces when tests or host substitution need a boundary;
  pure constants and extensions stay concrete.
- Shared models are added only when two layers genuinely exchange the same value. Persistence and
  presentation-specific representations remain in their owning modules.
- The manifest AdMob ID is the only ads identity source; a library fallback would silently bind a
  host to the wrong publisher account.

## Package version metadata

AppVersionMetadata and PackageManager.getVersionMetadata expose nullable version names and long
version codes without a UI model. Issue Reporter and the sample installed-app source share this
lookup. Unavailable, hidden, or unreadable packages return null. `getVersionMetadata` is a
blocking `PackageManager` call, so data-layer callers switch to `dispatchers.io` around it.

`PackageManager.getPackageInfoCompat(packageName, flags)` and
`PackageManager.getApplicationInfoCompat(packageName, flags)` read through the `*InfoFlags`
overloads on API 33 and later. Below API 33 they call the integer overloads, the only ones those
versions have. They are the only places in the Toolkit that call those deprecated overloads:
`getVersionMetadata`, the AdMob app id data source, the Google Play services version lookup and the
startup permission check go through them. Both throw `PackageManager.NameNotFoundException` for a
missing or hidden package. `PackageInfo.toAppVersionMetadata()` (`data/mappers`) reads the version
name and the long version code with `PackageInfoCompat.getLongVersionCode`. `getVersionMetadata`
and the Google Play services lookup both use it; the Play services lookup catches only
`NameNotFoundException`, so a denied lookup is not reported as a missing package.

## Public contracts

- `TelemetryRepository`, `AnalyticsReporter`, `DiagnosticsReporter`, `TelemetryCollection`,
  `AnalyticsObserver`, `ObservedTelemetryRepository`, `telemetryModule`, `corePlatformModule`,
  `ApplicationStartup`, `DispatcherProvider`, and provider/helper interfaces.
- `AppToolkitHostBuildConfig`, `data.models.BuildInfo`, `ui.adapters.ClipboardWriter`, DI qualifiers, common
  result/value models, and stable constants.
- `core.common.data.models.ThemePreferencesState`, the immutable application-facing
  representation shared by persistence and theme UI.

## Implementations

- Public: `StandardDispatchers`, the production `DispatcherProvider`, and `AppToolkitApplication`,
  the base class a host application extends.
- Internal or small: Android adapters and extensions.

## Current risks

The module has a broad surface spanning domain values, Android helpers, DI metadata, ads, billing,
and Firebase contracts. That breadth makes it easy for unrelated concerns to accumulate in the
lowest-level dependency.

## Migration notes

The commented DataStore dependency in the Gradle file records that `common -> datastore` was removed
to break a circular dependency. Keep persistence implementations above the contracts defined here.

### Host AdMob ID and UMP crash guard

The toolkit once shipped a demo `R.string.ad_mob_app_id`. A host using a differently named resource
did not override it, so consent and Mobile Ads initialization could silently target the demo
publisher account. The current contract deliberately prevents that regression:

- `com.google.android.gms.ads.APPLICATION_ID` in the host application's manifest is the single
  source of truth. The referenced resource may have any name.
- `ManifestAdMobAppIdDataSource` reads application metadata through `PackageManager`, accepts only
  `ca-app-pub-[0-9]{16}~[0-9]{10}`, and returns `null` for missing or malformed values.
- There must be no library fallback AdMob application ID. The sample/demo ID belongs only to the
  sample application.
- Hosts should let the `:library:integration:ads` `AppOpenAdController` initialize Mobile Ads; separate initialization with another ID
  can recreate the mismatch.

The consent integration owns its SDK crash guard. See the [consent integration](../../integration/consent/README.md) for its installation and opt-out policy.

### Ads helpers moved to `:library:integration:ads`

`utils.ads.AdsSdkState`, `utils.constants.ads.DebugAdsConstants`, the `bannerAdUnitId` and
`nativeAdUnitId` selectors, and `AdsQualifiers` moved to `:library:integration:ads`. This module no
longer declares the Mobile Ads SDK; a module that compiles against SDK types depends on
`:library:integration:ads` or declares the SDK itself. The AdMob application ID contracts stay
here; `AdsSettingsRepository` moved to `:library:integration:ads` with its implementation.

## Data API migration

`BuildInfoProvider` is replaced by the `config.BuildInfo` value; its properties still represent the
host's fixed build values, with no platform I/O. The Toolkit graph supplies the default.

`AdMobAppIdProvider` and its manifest implementation are replaced by `data.local.AdMobAppIdDataSource`
and `ManifestAdMobAppIdDataSource`. Reading the ID is now suspending so the source can own the IO
switch. Hosts providing a replacement update their binding directly.

`AppInfoHelper` and `core.ui.utils.AppLauncher` are removed. Use `InstalledAppsRepository` for
data queries and `Context.openInstalledApp` (`ui.extensions`) to launch another app and
handle `AppLaunchResult` in the caller.

`AppToolkitApplication` sets `ComposeUiFlags.isMediaQueryIntegrationEnabled = true` in `onCreate()`
so root Compose views provide `LocalUiMediaScope`. Hosts may opt out by overriding
`enablesMediaQueryIntegration` with `false`.
