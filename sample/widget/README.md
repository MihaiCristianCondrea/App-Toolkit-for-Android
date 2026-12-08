# `:sample:widget` Logic Graph

## Purpose

The sample's home screen widgets: the app-icons widget, and Paint Chips, Android's dynamic colour
palettes as a grid of labelled chips.

## Owns

- `AppIconsWidget` and `AppIconsWidgetReceiver`.
- `RefreshWidgetAction`, which retries an unsuccessful catalogue load through Glance's action
  worker.
- The widget's localized strings, fallback layouts, provider XML, receiver manifest entry, and
  preview image shown by the widget picker.
- Paint Chips, in `paintchips/`: the `PaintChipsWidget` provider, its responsive `RemoteViews` in
  `paintchips/ui`, the sizes it grows through in `paintchips/constants/PaintChipsConstants`, its
  layouts (`paint_chip`, `paint_chips_grid`, `paint_chips_widget_preview`), the chip background,
  the provider XML, the receiver entry and the `paint_chips_widget_enabled` flag that limits it to
  Android 12 and later.
- `canRequestPaintChipsWidget`, `requestPaintChipsWidget` and `rememberPaintChipsWidgetRequest`,
  which the Material Colors tool's "Add Paint Chips widget" action uses to ask the launcher to pin
  one.

## Does not own

- The app catalogue it renders, owned by [`:sample:core:catalog`](../core/catalog/README.md).
- The system palettes and link contract a chip uses: `SystemPalette`, `SystemShade`,
  `SystemColor` and `MaterialColorsLink`, owned by
  [`:sample:core:navigation`](../core/navigation/README.md). The Material Colors sheet itself is
  owned by `:sample:feature:tiles` and presented by `:sample:app`.

## Depends on

- `:library:core:system` for installed application launcher lookups.

- `:sample:core:catalog` for `DeveloperAppsRepository` and `AppSummary`. No public type of the
  widget names them, so the dependency is not exported.
- `:sample:core:navigation` for the system palettes Paint Chips draws and the link each chip sends.
  Not exported either.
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

### Paint Chips

```mermaid
flowchart TD
    Picker[Widget picker, Android 12+] --> PaintChips[PaintChipsWidget]
    PaintChips -->|onUpdate, every instance| Views[paintChipsRemoteViews]
    Views -->|16 sizes| Grid[paintChipsGridRemoteViews]
    Grid --> Palettes[SystemPalette resources]
    Grid --> Chip[paint_chip, tinted with a resource]
    Chip -->|MaterialColorsLink.intentFor| Activity[MainActivity]
    Activity --> Sheet[MaterialColorsToolDialog, expanded on colour]
    Colors[Material Colors tool] -->|rememberPaintChipsWidgetRequest| Pin[requestPinAppWidget]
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

### Paint Chips

- It is a plain `AppWidgetProvider` with `RemoteViews`, not Glance, because Android 12's widget
  is: a `GridLayout` with weighted cells and one layout per size, which Glance does not offer.
- All 16 sizes go to the launcher in one responsive `RemoteViews`, so resizing switches layouts
  without the app running. The provider updates no instance on a resize, and its
  `updatePeriodMillis` is `0`.
- Chips are tinted, and their labels coloured, with `android.R.color.system_*` resources rather
  than resolved colours. The launcher resolves them when it draws the widget, so the chips follow
  wallpaper, theme colour and light or dark changes with no update from the app.
- `android:enabled="@bool/paint_chips_widget_enabled"` is `false` by default and `true` in
  `values-v31`, so the component is enabled from installation on Android 12 and later, without the
  app having run, and the picker never lists it on Android 11 or earlier.
- Each chip opens `MaterialColorsLink.intentFor` its colour. The colour is the intent's data, so
  every chip has its own `PendingIntent` and instances share the ones for the same colour.

#### Relationship with Android 12's Paint Chips

The widget restores the Paint Chips widget of Android 12's Easter egg (`android-12.0.0_r1`,
`frameworks/base/packages/EasterEgg`, `com.android.egg.widget`), which is licensed under the Apache
License 2.0. It follows that widget's design: transparent background, chips with 12 dp corners and
2 dp margins, centred single-line labels such as `A1-500`, the order and growth of palettes and
tones, and the same sixteen size steps. The code here was written for this module rather than
copied from AOSP, so it carries this project's licence header. The differences:

- It is always available from the widget picker on Android 12 and later; Android's was disabled
  until the Easter egg was found.
- A chip opens the Material Colors sheet on its colour instead of Android's full-screen chips
  activity, which is not included.
- Palettes and tones are immutable enums shared with the Material Colors tool, instead of mutable
  global arrays.
- Label colours are resources too, so they follow palette changes, and labels shrink to fit
  instead of clipping in small cells.
- It does not update daily or on resize. Its picker entry has a description in every supported
  language and keeps the name Paint Chips in all of them.

## Public contracts

- `AppIconsWidget`, `AppIconsWidgetReceiver`, `RefreshWidgetAction`.
- `PaintChipsWidget`, `canRequestPaintChipsWidget`, `requestPaintChipsWidget`,
  `rememberPaintChipsWidgetRequest`.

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
- Paint Chips Robolectric tests: the size steps, the chips each size draws and their order,
  distinct `PendingIntent`s per colour, every instance updated, the API 30 and API 31 enabled flag,
  and pin requests on launchers that can and cannot pin widgets.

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
