# `:library:core:common` Logic Graph

## Purpose

Holds low-level contracts, domain result types, host configuration, dispatchers, constants, and Android platform services shared across the toolkit.

## Owns

- `data.models.BuildInfo`, the host's application ID, version and debug flag. `corePlatformModule` binds it once from `AppToolkitHostBuildConfig` and leaves out secrets such as the GitHub token.
- `AdMobAppIdDataSource` and `ManifestAdMobAppIdDataSource` in `data/local`: the shared host manifest contract and its cached, main-safe platform implementation. The manifest key and ID format are in `data/constants/AdMobAppIdConstants`, and `sanitizeAdMobAppId` in `data/transformers` trims and checks a raw value.
- `ApiHost` and `GithubConstants` in `data/constants`, and the URL builders in `data/transformers`: `appsUrl`, `appDetailsUrl` and `appChangelogUrl` for the metadata API, and `githubChangelogUrl`.
- Billing value models and the application-facing theme preference model.
- The failures the data layer throws: `NetworkException` and `StorageException`, each with a `reason`. Translating into them belongs to `:library:core:network` and `:library:core:datastore`, and the text a screen shows for them to `:library:core:ui`.
- Dispatcher, build-info, onboarding, permissions and AdMob application ID contracts.
- Host DI configuration (`AppToolkitHostBuildConfig`, qualifiers, and constants).
- `corePlatformModule(hostBuildConfig)` binds `StandardDispatchers`, the AdMob application ID data source, `BuildInfo`, and the Android Apps metadata API host.
- Shared `Activity` availability extensions in `data/extensions` (`ActivityAvailabilityExtensions.kt`): `Activity.isAvailable` and `Activity.isAvailableAt(minimumState)` for checking whether a host activity can safely start or resume SDK work and UI flows across integration and feature modules.
- Small platform and Kotlin extensions used across modules. An extension or constant that one module uses lives in that module instead: FAQ, changelog, issue reporter, billing, ads and review each own theirs.
- `SafeTileService` in `services`, the base for a Quick Settings tile. A plain `TileService` crashes the app when Android's system bar restarts while it connects to the tile; this one is bound again later. Change the tile with `updateTile { }` and read text from `localizedContext`.
- `formatPercent` and `formatShare` in `ui/formatters`, percentages with the digits, sign and spacing of a language. Give them the language of the text around them, `configuration.locales[0]`. Before Android 13, `Locale.getDefault()` goes back to the phone's language when a screen from outside the app opens, such as an ad. In Compose, use the ones in `:library:core:ui`.
- The activity starters in `ui/extensions/ContextIntentExtensions.kt`. `startActivitySafely` reports a failed start, and `startActivityOrNotify` says it in a toast.
- `ApplicationStartup` in `contracts`, the synchronous integration startup contract that `AppToolkitApplication` calls. `FirebaseStartup` and `ConsentSessionStartup` stay in their integration modules; `:library:apptoolkit` binds the sequence that calls them.
- The `App Name` placeholders for `app_name` and `app_full_name`, plus the default copyright resource used by toolkit UI. A host replaces the name resources with its application identity.

## Does not own

- Device information, installed packages, clipboard and installed app launching, owned by [`:library:core:system`](../system/README.md).

- DataStore implementations, owned by [`:library:core:datastore`](../datastore/README.md).
- HTTP clients and network error mapping, owned by [`:library:core:network`](../network/README.md).
- Compose state and components, owned by [`:library:core:ui`](../ui/README.md).
- Telemetry contracts, owned by [`:library:core:telemetry`](../telemetry/README.md).
- Firebase and Billing SDK implementations, owned by their integration modules.

## Depends on

[`:library:core:telemetry`](../telemetry/README.md) for startup diagnostics.

## Used by

- `:sample` and `:library:apptoolkit` for host and toolkit contracts.
- `:library:core:datastore`, `:library:core:network`, `:library:core:ui`, and `:library:core:designsystem`.
- `:library:feature:about`, `:library:feature:faq`, `:library:feature:issuereporter`, `:library:feature:onboarding`, `:library:feature:permissions`, `:library:feature:settings`, `:library:feature:startup`, and `:library:feature:support`.
- `:library:integration:ads`, `:library:integration:billing`, `:library:integration:consent`, `:library:integration:firebase`, `:library:integration:review`, and `:library:integration:update`.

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
    Models[Theme and billing values] --> Consumers
    Consumers --> Implementations[Datastore, Firebase, Billing, UI implementations]
    Implementations -. implement .-> Contracts
```

## Architectural decisions

- `common` defines narrow SDK-neutral contracts while concrete Firebase, Billing, persistence, and UI implementations live above it.
- Android helpers remain behind small interfaces when tests or host substitution need a boundary; pure constants and extensions stay concrete.
- Shared models are added only when two layers genuinely exchange the same value. Persistence and presentation-specific representations remain in their owning modules.
- The manifest AdMob ID is the only ads identity source; a library fallback would silently bind a host to the wrong publisher account.

## Public contracts

- `corePlatformModule`, `ApplicationStartup`, `DispatcherProvider`, and provider interfaces.
- `AppToolkitHostBuildConfig`, `data.models.BuildInfo`, DI qualifiers, common result/value models, and stable constants.
- `core.common.data.models.ThemePreferencesState`, the immutable application-facing representation shared by persistence and theme UI.
- `Activity.isAvailable` and `Activity.isAvailableAt(minimumState)` in `core.common.data.extensions`.

## Implementations

- Public: `StandardDispatchers`, the production `DispatcherProvider`, and `AppToolkitApplication`, the base class a host application extends.
- Internal or small: Android adapters and extensions.

## Current risks

The module has a broad surface spanning domain values, Android helpers, DI metadata, ads, billing, and platform services. That breadth makes it easy for unrelated concerns to accumulate in the lowest-level dependency.

## Migration notes

The commented DataStore dependency in the Gradle file records that `common -> datastore` was removed to break a circular dependency. Keep persistence implementations above the contracts defined here.

### Host AdMob ID and UMP crash guard

The toolkit once shipped a demo `R.string.ad_mob_app_id`. A host using a differently named resource did not override it, so consent and Mobile Ads initialization could silently target the demo publisher account. The current contract deliberately prevents that regression:

- `com.google.android.gms.ads.APPLICATION_ID` in the host application's manifest is the single source of truth. The referenced resource may have any name.
- `ManifestAdMobAppIdDataSource` reads application metadata through `PackageManager`, accepts only `ca-app-pub-[0-9]{16}~[0-9]{10}`, and returns `null` for missing or malformed values.
- There must be no library fallback AdMob application ID. The sample/demo ID belongs only to the sample application.
- Hosts should let the `:library:integration:ads` `AppOpenAdController` initialize Mobile Ads; separate initialization with another ID can recreate the mismatch.

The consent integration owns its SDK crash guard. See the [consent integration](../../integration/consent/README.md) for its installation and opt-out policy.

### Ads helpers moved to `:library:integration:ads`

`utils.ads.AdsSdkState`, `utils.constants.ads.DebugAdsConstants`, the `bannerAdUnitId` and `nativeAdUnitId` selectors, and `AdsQualifiers` moved to `:library:integration:ads`. This module no longer declares the Mobile Ads SDK; a module that compiles against SDK types depends on `:library:integration:ads` or declares the SDK itself. The AdMob application ID contracts stay here; `AdsSettingsRepository` moved to `:library:integration:ads` with its implementation.

## Data API migration

`BuildInfoProvider` is replaced by the `config.BuildInfo` value; its properties still represent the host's fixed build values, with no platform I/O. The Toolkit graph supplies the default.

`AdMobAppIdProvider` and its manifest implementation are replaced by `data.local.AdMobAppIdDataSource` and `ManifestAdMobAppIdDataSource`. Reading the ID is now suspending so the source can own the IO switch. Hosts providing a replacement update their binding directly.

`AppInfoHelper` and `core.ui.utils.AppLauncher` are removed. Use `InstalledAppsRepository` for data queries and `Context.openInstalledApp` to launch another app and handle `AppLaunchResult`. These APIs now live in [`:library:core:system`](../system/README.md).

`AppToolkitApplication` sets `ComposeUiFlags.isMediaQueryIntegrationEnabled = true` in `onCreate()` so root Compose views provide `LocalUiMediaScope`. Hosts may opt out by overriding `enablesMediaQueryIntegration` with `false`.
