# `:sample:feature:apps` Logic Graph

## Purpose

The developer's app catalogue as "More apps", the last section of Quick Tools: the apps, their details, favorites and install state.

## Owns

- App interaction event names, parameters, schemas and builders in `ui/analytics`: the carousel's `view_item_list` with every app as an item, `select_item` when an app's details open, `app_card_interaction` for favourites and opening an app, `share`, and `external_link_open` for View all. Apps are identified by package name; names and category labels that change with the language are not sent. `MoreAppsSection` reports the details sheet's actions through the sheet's callbacks; the sheet itself reports nothing. See [the sample's analytics reference](../../../docs/analytics/sample-analytics.md#more-apps).
- App launching and feature-specific fallbacks in `ui/effects/RememberOpenAppAction.kt`, reusing the Toolkit's `Context.openInstalledApp`, `Context.openPlayStoreForApp`, and `Context.openAppInfoSettings`. Carousel cards fall back to Google Play, while the details sheet falls back to App info.
- Localized Play Store listing sharing in `ui/extensions/ShareAppExtensions.kt` and package-name copying with its fallback toast in `ui/extensions/PackageNameClipboardExtensions.kt`.
- Per-package Settings actions reuse `:library:core:system`'s `Context.openAppNotificationSettings` and `Context.openAppInfoSettings`, and package-name validation reuses `String.isValidPackageName()`.
- `FavoritesRepository` and its `Default` implementation. Installed-package queries use the Toolkit's `InstalledAppsRepository`, whose local data source owns PackageManager access.
- `FavoritesPreferencesDataSource`, the favorited package names under the `favorite_apps` key of the shared settings file.
- `MoreAppsViewModel`, `MoreAppsUiState`, `MoreAppsEvent`, `MoreAppsSection` (with its stateless `MoreAppsSectionContent`), and `MoreAppsBottomSheet` in `ui/views`, which wraps `MoreAppsSection(hideWhenUnavailable = false)` inside a Material 3 modal bottom sheet for host entry points such as the App Icons widget header.
- A card tap always opens its details sheet. The card's Open button launches an installed app; otherwise Open details opens the sheet. The sheet provides the Play Store action, and "View all" opens the developer's page on Google Play.
- Localized strings, and `ui/mappers/MoreAppsErrorMappers.kt`, which gives each failure the shared `toUiText` text or the feature's fallback.
- `MoreAppsIcon`, the Material Symbols Rounded "apps" icon of the section's title.
- The Get it on Google Play badge the detail sheet shows. The promotional journey has no ads.

## Does not own

- The catalogue, `DeveloperAppsRepository` with its data sources and the `AppSummary` and `AppDetails` models, owned by [`:sample:core:catalog`](../../core/catalog/README.md).
- Where the section sits: `:sample:app` passes `MoreAppsSection` as Quick Tools' `footer`, since `:sample:feature:tiles` may not depend on this module.
- The carousel and cards, `AppShowcase` in [`:library:core:ui`](../../../library/core/ui/README.md), which owns no data and opens nothing.
- Widget rendering, owned by [`:sample:widget`](../../widget/README.md), which reads the catalogue from `:sample:core:catalog`.

## Depends on

- `:library:core:system` for installed-app metadata, launcher queries, and clipboard writes.

- [`:sample:core:catalog`](../../core/catalog/README.md) for `DeveloperAppsRepository`, `AppSummary` and `AppDetails`, exported because the ViewModel and UI state name them.
- `:sample:core:analytics`.
- [`:library:apptoolkit`](../../../library/apptoolkit/README.md) for `core.ui.screen`, `storageCall` and the settings DataStore.

## Used by

- `:sample:app`, which registers the module and places `MoreAppsSection` at the end of Quick Tools.

## Flow chart

```mermaid
flowchart TD
    QuickTools[Quick Tools footer] --> Section[MoreAppsSection]
    Section -->|MoreAppsEvent| VM[MoreAppsViewModel]
    VM -->|fetchDeveloperApps| Developer[":sample:core:catalog DeveloperAppsRepository"]
    Developer -->|NetworkException| Fallback{savedDeveloperApps}
    Fallback -->|saved apps| Stale["Loadable.Ready(stale), silently"]
    Fallback -->|nothing saved| Failed[Loadable.Failed with Retry]
    VM --> Installed[InstalledAppsRepository]
    Installed --> Packages[PackageManager local source]
    VM --> Favorites[FavoritesRepository]
    Favorites --> Store[FavoritesPreferencesDataSource]
    VM -->|MoreAppsUiState| Section
    Section --> Showcase[AppShowcase: heading, cards, states]
    Section --> Sheet[AppDetailsBottomSheet]
    Showcase --> Actions[Open installed app / details sheet / Google Play / developer page]
```

## Architectural decisions

- Installed state and favorites have separate repositories because PackageManager and preferences are independent sources with different lifetimes.
- Action and chip models are presentation transformations and remain outside the source-neutral repositories.
- Neither the section nor its details sheet requests an ad or triggers an app-open ad.
- Package-name copying uses the Toolkit's `ClipboardRepository`, as About does. The Apps toast is shown only when the system does not confirm copies itself, on Android 12L and earlier. Android 13 and later use only the system confirmation.
- The repositories return data or throw: the catalogue throws `NetworkException` and `StorageException`, and `FavoritesRepository` throws `StorageException` through `storageCall`. The feature throws no exceptions of its own.
- The ViewModel, not the repository, falls back to the saved catalogue. The section is a footer, so it shows the saved copy without a message of its own. A failed favorite update keeps the section and shows a message.
- Opening an app needs a `Context`, so `MoreAppsSection` wires `rememberOpenAppAction` with a Google Play fallback for carousel taps and an App info fallback for the details sheet.
- It reports as part of Quick Tools: `app_card_interaction` from the `more_apps` source, the sheet's actions from `app_details`, and `select_content` for the developer page.

## Installed-package metadata

The Toolkit's `InstalledAppsRepository` supplies batch installation checks and `AppInstallInfo`. The ViewModel keeps the installed status and version name in `InstalledAppUiInfo` for Compose. Version details stay in the existing `AppVersionMetadata` form, with no sample-only copy or mapper. Both carousel and details-sheet launches use this repository through `Context.openInstalledApp` on the UI coroutine. A missing or denied lookup keeps the carousel's Play Store fallback and the details sheet's App info fallback.

## Public contracts

- `FavoritesRepository`, `MoreAppsViewModel`, `MoreAppsSection`, `MoreAppsBottomSheet`.

## Internal implementations

- Favorites storage, UI mappers, `ui/effects/RememberOpenAppAction.kt`, `ui/extensions/ShareAppExtensions.kt`, `ui/extensions/PackageNameClipboardExtensions.kt`, `moreAppsLabels` in `ui/formatters` (the section's words for the library's `AppShowcase`) and `String.toDisplayRatio` in `ui/transformers` (a screenshot's `width:height` text as a ratio).

## Source of truth and failure behavior

`:sample:core:catalog` keeps the remote endpoint authoritative and its JSON snapshot for offline use. `fetchDeveloperApps` throws when the download fails, and `savedDeveloperApps` reads the snapshot without the network, so the section and the widget both stay useful offline.

## Migration notes

The catalogue data layer moved to `:sample:core:catalog`, so the widget no longer depends on this feature. `DeveloperAppsRepository`, its data sources and the `AppSummary` and `AppDetails` models moved from `feature.apps.data` to `core.catalog.data`, and their bindings from `appsModule` to `catalogModule`. The cache file path and its serialized names are unchanged.

The Apps page and its drawer link are gone: the catalogue is "More apps" at the end of Quick Tools. `AppsListScreen`, `AppsListViewModel`, `AppListUiState`, `HomeEvent`, `AppsListFilter`, `AppsListRoute`, the grid with its filter chips, search and random-app button, the list's native ads (`AppAdsQualifiers.APPS_LIST_NATIVE_AD`, `AdsConstants.APPS_LIST_NATIVE_AD_UNIT_ID` and `APPS_LIST_AD_FREQUENCY`) and sharing from a card were removed. The repositories, the cache, favorites and the widget's dependencies are unchanged. An install whose startup page was the Apps page (`apps_list`) opens Quick Tools.

`AppsListViewModel` used to take six pass-through use cases wrapping these three repositories. It now takes the repositories; the use cases added a duplicated breadcrumb and nothing else.

The screen moved from `core.ui.base` to `core.ui.screen`. `DeveloperAppsRepository` no longer returns `DataState`: its calls are `suspend` and throw, and `AppErrors` and `HomeAction` are gone. `AppsListScreen()` takes no parameters; it pads by `contentPadding()` and reads the window size class itself. The ViewModel no longer takes a `DispatcherProvider`.

Navigation keys live in `:sample:core:navigation`, and the complete graph lives in `:sample:app` under `app/navigation`. Features expose callbacks rather than importing app-owned route keys.


## Foreground state and exposure

ON_RESUME sends RefreshInstalled. Only PackageManager is queried; the catalogue and its remote details are not downloaded again. Batch installation results update the cards, and a separate guarded lookup refreshes the selected app's installed version and available actions. Repeated refreshes cancel the preceding lookup; results cannot replace a newer details selection.

The optional footer (`hideWhenUnavailable = true`) renders only a non-empty Ready catalogue, including stale cached data. Loading, Empty, Failed without cached data and Ready(emptyList) contribute no layout node or message of their own. When presented explicitly inside `MoreAppsBottomSheet` (`hideWhenUnavailable = false`), loading, empty, and retryable error states render so the sheet never opens blank. The ViewModel retains the failure for diagnostics; the next explicit Load or a new instance can retry. Quick Tools loading and tool state are independent.

The library reports geometric visibility of the cards row. The stateful section requires at least 50% visibility and one continuous foreground second before CarouselExposed. The ViewModel deduplicates a continuous exposure; data refresh does not create an impression. Hidden, background and an open details sheet end it. Another qualifying exposure can report again. No app values, package inventory outside the catalogue or search queries are added to the impression payload.
