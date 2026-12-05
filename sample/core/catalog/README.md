# `:sample:core:catalog` Logic Graph

## Purpose

The developer's app catalogue: the list of apps and each app's details, downloaded from the apps
metadata API and saved for offline use. The apps feature and the widget both read it.

## Owns

- `DeveloperAppsRepository` and `DefaultDeveloperAppsRepository`, which download the catalogue and
  an app's details, and return the last saved catalogue without the network.
- `DeveloperAppsRemoteDataSource`, which owns the Ktor requests and DTO decoding, and throws a
  `NetworkException` for an error status.
- `DeveloperAppsLocalDataSource`, which keeps the last successfully downloaded compact catalogue
  as an atomic JSON file at `filesDir/developer_apps/catalogue.json`.
- The application models `AppSummary`, `AppDetails`, `AppCategory`, `AppScreenshot`,
  `AppDeviceType`, `AppLink` and `AppLatestVersion`.
- `catalogModule`, which binds the repository and its data sources. The remote data source reads
  the API base URL bound under `AppToolkitDiConstants.ANDROID_APPS_METADATA_API_BASE_URL`.

Wire DTOs and serialized cache records are internal to this module.

## Does not own

- The "More apps" section, favorites and install state, owned by
  [`:sample:feature:apps`](../../feature/apps/README.md).
- The home-screen widget, owned by [`:sample:widget`](../../widget/README.md).
- The HTTP client, the dispatchers and diagnostics, supplied by the Toolkit graph.

## Depends on

- [`:library:apptoolkit`](../../../library/apptoolkit/README.md), exported because the repository
  contract, its models and the data sources use Toolkit types: Ktor's `HttpClient`,
  `DispatcherProvider`, `DiagnosticsReporter`, `networkCall` and `storageCall`.
- No sample feature module.

## Used by

- `:sample:feature:apps` for the catalogue and an app's details.
- `:sample:widget` for the catalogue it draws.
- `:sample:app`, which registers `catalogModule`.

## Flow chart

```mermaid
flowchart TD
    Apps[":sample:feature:apps"] --> Repo[DeveloperAppsRepository]
    Widget[":sample:widget"] --> Repo
    Repo -->|fetchDeveloperApps / fetchAppDetails| Remote[DeveloperAppsRemoteDataSource]
    Remote --> Api[Apps metadata API]
    Api -->|successful compact catalogue| Cache[Atomic JSON snapshot]
    Repo -->|savedDeveloperApps| Cache
```

## Architectural decisions

- The feature and the widget need the same catalogue, and a feature cannot be a dependency of
  another product module, so the catalogue lives in a core module both can read.
- The remote catalogue is authoritative. The JSON snapshot exists for offline and stale fallback
  and is replaced only after a successful decode.
- Corrupt snapshots are deleted and treated as misses, so malformed cached data cannot create a
  permanent failure loop.
- Package names are unique identities, so both copies keep one entry per package.
- The repository returns data or throws: `NetworkException` through `networkCall`, and
  `StorageException` through `storageCall` for the saved catalogue. A failed cache write is
  reported to Crashlytics and does not fail the fetch.

## Public contracts

- `DeveloperAppsRepository`, the application models in `data/models`, and `catalogModule`.

## Internal implementations

- Remote DTO mapping in `data/remote/mappers`, cache records and their mapping in `data/local`,
  and `HttpResponse.requireSuccess` in `data/validators`.

## Current risks

The module applies the Kotlin serialization plugin because its DTOs and cache records are
`@Serializable`. Compiling without it succeeds and fails only at decode time, so the plugin has to
stay even though nothing about the source makes the dependency visible.
