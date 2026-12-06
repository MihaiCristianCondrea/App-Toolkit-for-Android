# `:sample:widget` Logic Graph

## Purpose

The home-screen app-icons widget.

## Owns

- `AppIconsWidget` and `AppIconsWidgetReceiver`.
- `RefreshWidgetAction`, which retries an unsuccessful catalogue load through Glance's action
  worker.
- The widget's localized strings, fallback layouts, provider XML, receiver manifest entry, and
  preview image shown by the widget picker.

## Does not own

- The app catalogue it renders, owned by [`:sample:core:catalog`](../core/catalog/README.md).

## Depends on

- `:library:core:system` for installed application launcher lookups.

- `:sample:core:catalog` for `DeveloperAppsRepository` and `AppSummary`. No public type of the
  widget names them, so the dependency is not exported.
- [`:library:apptoolkit`](../../library/apptoolkit/README.md) for the shared Toolkit types.
- Glance, declared here and exported because the receiver and the widget extend Glance types.
- No sample feature module. The build rejects a dependency on one.

## Used by

- `:sample:app`.

## Flow chart

```mermaid
flowchart TD
    System[AppWidgetManager / Glance] --> Receiver[AppIconsWidgetReceiver]
    Receiver --> Widget[AppIconsWidget]
    Widget -->|Koin boundary lookup| WidgetRepo[WidgetAppsRepository]
    WidgetRepo --> Repo[DeveloperAppsRepository]
    WidgetRepo --> Local[AndroidWidgetAppsDataSource]
    WidgetRepo --> Icons[CoilWidgetIconDataSource]
    Repo -->|savedDeveloperApps| Cache[Persistent catalog snapshot]
    Repo -->|fetchDeveloperApps| Remote[Apps metadata API]
    Cache -->|nothing saved| Loading[Loading content]
    Cache -->|saved apps| Grid[Bounded app-icon grid]
    Remote -->|apps| Grid
    Remote -->|no apps| Empty[Empty content]
    Remote -->|throws, saved apps shown| Grid
    Remote -->|throws, nothing saved| Error[Error and retry content]
    Grid --> Launch[Glance activity / store action]
    Error --> Retry[RefreshWidgetAction]
    Retry --> Widget
```

## Architectural decisions

- `DefaultWidgetAppsRepository` reuses the shared catalogue repository and coordinates package
  and icon sources. The widget maps loaded entries into render models; it performs no package lookups,
  image requests, or bitmap drawing. No second catalog store is introduced.
- Framework construction prevents constructor injection, so the repository lookup is isolated at
  the widget boundary and protected by host graph tests.
- Loading, empty, stale-success, and error states render independently; retry is a Glance action so
  it can run outside an activity.
- An update draws the last saved catalogue (`DeveloperAppsRepository.savedDeveloperApps`)
  straight away and replaces it once the network answers, so the widget does not wait on the
  network. It shows its loading content only when nothing has been saved yet. When
  `fetchDeveloperApps` throws, the saved catalogue stays; the error content shows only when there
  is none. An unreadable snapshot counts as nothing saved.
- Icon work is bounded to the visible widget capacity to avoid unbounded network/bitmap work during
  an update.
- Icons that are not installed load in parallel through the app's Coil image loader, the one the
  apps screen uses, so an icon the app has already shown comes from its disk cache. They are decoded
  as software bitmaps at the widget's size, as `RemoteViews` requires.

## Public contracts

- `AppIconsWidget`, `AppIconsWidgetReceiver`, `RefreshWidgetAction`.

## Internal implementations

- `data/local/AndroidWidgetAppsDataSource`: package icon lookups on IO and icon drawing on Default.
- `data/remote/CoilWidgetIconDataSource`: shared Coil cache/network loading and software bitmaps.
- `data/repositories/DefaultWidgetAppsRepository`: bounds icon loading to the requested capacity
  and reuses the Toolkit's `InstalledAppsRepository` for launcher lookup.
- `ui/mappers/WidgetAppMappers`: loaded data to render entries and launch/store destinations.
- Render models in `ui/models/`, state in `ui/states/`, receiver in `receivers/`.
- `Context.widgetStrings()` in `ui/formatters/`: the title and error text, resolved before Glance
  renders.
- Glance unit tests for standalone state content and retry presentation.

## Current risks

The widget resolves its repository through `GlobalContext` rather than constructor injection,
because
a Glance widget is instantiated by the framework. That hides the dependency from the type system:
the
widget compiles even if the binding is removed and fails at runtime instead.

The receiver and widget provider XML are owned by this module and contributed through manifest merging. Hosts must still supply the repository binding used by the framework-created widget.

### Malformed Glance launches

The sample replaces Glance 1.2.0's invisible trampoline manifest entry with a private alias to
`SampleInvisibleActionTrampolineActivity`. Existing widget PendingIntents retain their component
address. The subclass delegates valid actions to Glance and finishes only for its two specific
missing-action-envelope exceptions; errors from destinations are not swallowed. A standard launch
mode gives each click its own lifecycle instead of dropping a second intent in a reused activity.
Recheck the guard and alias whenever Glance is upgraded. This is sample-owned, not a library-wide fix.
