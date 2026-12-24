# `:sample:widget` Logic Graph

## Purpose

The sample's home screen widgets: App Icons, an adaptive scrollable catalog grid of the developer's apps, and Paint Chips, Android's dynamic colour palettes as a grid of labelled chips.

## Package structure

Code is grouped by widget first, then by layer inside each widget. A widget owns everything only it uses; `shared/` holds only infrastructure that applies to every widget in the app.

```text
widget/
├── appicons/                 App Icons (Glance)
│   ├── data/                 constants, local, remote, models, repositories
│   ├── di/                   appIconsWidgetModule
│   ├── receivers/            AppIconsWidgetReceiver
│   └── ui/                   AppIconsWidget, actions, constants, extensions, formatters, mappers, models, states, views/components
├── paintchips/               Paint Chips (RemoteViews)
│   ├── receivers/            PaintChipsWidgetReceiver
│   └── ui/                   responsive RemoteViews, pin requests, constants, models
└── shared/
    └── ui/                   Glance trampoline guard, its log tag and failure check
```

A widget may use `data/`, `domain/`, `di/`, `receivers/` and `ui/`, and `shared/` may use `data/`, `domain/`, `di/` and `ui/`, but a layer exists only once something in it has that responsibility: Paint Chips has no data, DI or domain, and neither widget has a use case. Widgets may depend on `shared/`; `shared/` never depends on a widget, and widgets never depend on each other.

## Owns

- App Icons: `AppIconsWidget`, its receiver, `RefreshAppIconsWidgetAction`, its repository and data sources, render models, states, strings, the loading and error layouts, the provider XML and its picker previews.
- Paint Chips: `PaintChipsWidgetReceiver`, its responsive `RemoteViews` and the sizes it grows through (`paintchips/ui/constants/PaintChipsConstants`), its layouts (`paint_chip`, `paint_chips_grid`, `paint_chips_widget_initial`, `paint_chips_widget_preview`), the chip background, the provider XML and the `paint_chips_widget_enabled` flag that limits it to Android 12 and later.
- `canRequestPaintChipsWidget`, `requestPaintChipsWidget` and `rememberPaintChipsWidgetRequest`, which the Material Colors tool's "Add Paint Chips widget" action uses to ask the launcher to pin one.
- `SampleInvisibleActionTrampolineActivity`, the guard around Glance's trampoline for every Glance widget in the app.
- The widgets' localized strings, receiver manifest entries and preview icons.

## Does not own

- The app catalogue App Icons renders, owned by [`:sample:core:catalog`](../core/catalog/README.md).
- The system palettes and widget link contracts: `SystemPalette`, `SystemShade`, `SystemColor`, `MaterialColorsLink`, and `MoreAppsLink`, owned by [`:sample:core:navigation`](../core/navigation/README.md). The Material Colors sheet is owned by `:sample:feature:tiles`, the More apps sheet is owned by `:sample:feature:apps`, and both are presented by `:sample:app`.

## Depends on

- `:library:core:system` for installed application launcher lookups.
- `:sample:core:catalog` for `DeveloperAppsRepository` and `AppSummary`. No public type of the widget names them, so the dependency is not exported.
- `:sample:core:navigation` for the system palettes Paint Chips draws and the `MaterialColorsLink` and `MoreAppsLink` intents each widget sends. Not exported either.
- [`:library:apptoolkit`](../../library/apptoolkit/README.md) for the shared Toolkit types.
- Glance, declared here and exported because the receiver and the widget extend Glance types.
- No sample feature module. The build rejects a dependency on one.

## Used by

- `:sample:app`, which loads `appIconsWidgetModule` and passes `rememberPaintChipsWidgetRequest()` to the Material Colors tool.

## Flow chart

### App Icons

```mermaid
flowchart TD
    System[AppWidgetManager / Glance] --> Receiver[AppIconsWidgetReceiver]
    Receiver --> Widget[AppIconsWidget]
    Widget -->|Koin boundary lookup| WidgetRepo[WidgetAppsRepository]
    WidgetRepo --> Repo[DeveloperAppsRepository]
    WidgetRepo --> Local[AndroidWidgetAppsDataSource]
    WidgetRepo --> Budget[WidgetBitmapBudgetDataSource]
    WidgetRepo --> Icons[CoilWidgetIconDataSource]
    WidgetRepo -->|keeps apps with a launch intent| Installed[Installed apps only]
    Repo -->|savedDeveloperApps| Cache[Persistent catalog snapshot]
    Repo -->|fetchDeveloperApps| Remote[Apps metadata API]
    Cache -->|nothing saved| Loading[Loading content]
    Cache -->|saved apps| Grid[Scrollable adaptive LazyVerticalGrid]
    Remote -->|apps| Grid
    Remote -->|no installed apps| Empty[Empty content, icon-only refresh]
    Remote -->|throws, saved apps shown| Grid
    Remote -->|throws, nothing saved| Error[Error and retry content]
    Grid --> Launch[Glance activity action: launches the app]
    Widget -->|arrow: MoreAppsLink.intentFor| Activity[MainActivity: Quick Tools, scrolled to More apps]
    Widget --> Refresh[RefreshAppIconsWidgetAction]
    Error --> Refresh
    Refresh -->|Per-instance refresh token| Widget
    Glance[Glance trampoline alias] --> Guard[shared: SampleInvisibleActionTrampolineActivity]
```

### Paint Chips

```mermaid
flowchart TD
    Picker[Widget picker, Android 12+] --> Receiver[PaintChipsWidgetReceiver]
    Receiver -->|onUpdate, every instance| Views[paintChipsRemoteViews]
    Views -->|16 sizes| Grid[paintChipsGridRemoteViews]
    Grid --> Palettes[SystemPalette resources]
    Grid --> Chip[paint_chip, tinted with a resource]
    Chip -->|MaterialColorsLink.intentFor| Activity[MainActivity]
    Activity --> Sheet[MaterialColorsToolDialog, expanded on colour]
    Colors[Material Colors tool] -->|rememberPaintChipsWidgetRequest| Pin[requestPinAppWidget]
```

## Architectural decisions

### App Icons

- `DefaultWidgetAppsRepository` reuses the shared catalogue repository and coordinates package, bitmap-budget, and icon sources. The widget maps loaded entries into render models; it performs no package lookups, image requests, or bitmap drawing. No second catalog store is introduced.
- Framework construction prevents constructor injection, so the repository lookup is isolated at the widget boundary and protected by host graph tests.
- `AppIconsWidget` uses `SizeMode.Exact` and `PreferencesGlanceStateDefinition` so each widget instance adapts its column count (2 to 5), icon size, header title, and app label visibility to its exact dp dimensions while tracking refresh tokens independently per instance. Maximum resize restrictions are omitted so users can resize vertically and horizontally across launcher grids.
- The widget shows only the developer's apps installed on the device, in a vertically scrollable `LazyVerticalGrid` with stable positive item IDs derived from each package name. `DefaultWidgetAppsRepository` drops apps without a launch intent before loading any icon, so the bitmap budget is shared by the apps shown. A tile launches its app directly.
- The header holds the title (when there is room), an icon-only refresh button and a tonal arrow `CircleIconButton`. The arrow sends `MoreAppsLink.intentFor`: the app's graph opens Quick Tools for it and scrolls to the More apps section itself, so the destination holds if the screen's sections change. Refresh increments that instance's refresh token before triggering an update; the empty state's refresh is the same icon-only action. The text keeps Glance's default typography.
- Loading, empty, stale-success, and error states render independently; refresh and retry share `RefreshAppIconsWidgetAction` so they run outside an activity. `onCompositionError` falls back to the zero-bitmap error layout `R.layout.app_icons_widget_error`.
- An update draws the last saved catalogue (`DeveloperAppsRepository.savedDeveloperApps`) straight away and replaces it once the network answers, so the widget does not wait on the network. It shows its loading content only when nothing has been saved yet. When `fetchDeveloperApps` throws, the saved catalogue stays; the error content shows only when there is none. An unreadable snapshot counts as nothing saved. Resizing or scrolling reuses the in-session state and skips redundant network fetches within the freshness window unless the user taps Refresh. Refresh also picks up an app installed since the last update.
- Because the 9-app cap is removed, `WidgetBitmapBudgetDataSource` computes a per-icon pixel dimension that keeps total widget bitmap memory within half of Android's `6 * width * height` RemoteViews display cap (with a minimum readable floor and maximum cap). Concurrent icon loading is bounded with a semaphore of 4 permits, and missing icons share a single fallback bitmap instance.
- Icons the launcher cannot provide load through the app's Coil image loader, the one the apps screen uses, so an icon the app has already shown comes from its disk cache. They are decoded as software bitmaps at the budgeted pixel size, as `RemoteViews` requires.

### Paint Chips

- It is a plain `AppWidgetProvider` with `RemoteViews`, not Glance, because Android 12's widget is: a `GridLayout` with weighted cells and one layout per size, which Glance does not offer.
- All 16 sizes go to the launcher in one responsive `RemoteViews`, so resizing switches layouts without the app running. The provider updates no instance on a resize, and its `updatePeriodMillis` is `0`.
- Chips are tinted, and their labels coloured, with `android.R.color.system_*` resources rather than resolved colours. The launcher resolves them when it draws the widget, so the chips follow wallpaper, theme colour and light or dark changes with no update from the app.
- `android:enabled="@bool/paint_chips_widget_enabled"` is `false` by default and `true` in `values-v31`, so the component is enabled from installation on Android 12 and later, without the app having run, and the picker never lists it on Android 11 or earlier.
- Each chip opens `MaterialColorsLink.intentFor` its colour. The colour is the intent's data, so every chip has its own `PendingIntent` and instances share the ones for the same colour.
- It is placed at 3 x 2 cells by default (`targetCellWidth`, `targetCellHeight`) and still resizes down to one cell (`minResizeWidth`, `minResizeHeight` of 50 dp). At one cell Android 12's single chip is all there is to see; at 3 x 2, which is usually about 200 x 120 dp, the widget shows twelve chips with readable labels.

### Widget picker previews

- App Icons shows the real widget, not a logo. On Android 12 and later `app_icons_widget_preview` is a `previewLayout`: the compact header ("More apps" with the refresh icon and the tonal arrow button), expressive rounded surface container, and 3 x 3 grid of rounded tiles with app icons and app names that `AppIconsWidget` draws at its 3 x 3 default size, in the wallpaper's colours. Before Android 12 the picker takes an image, so `drawable/app_icons_widget_preview` draws the same header and 3 x 3 grid in the theme's baseline colours. Both use the colours of Glance's default theme (`app_icons_widget_preview_*`, light and dark, dynamic from Android 12), defined here because Glance's own colour resources are private.
- The nine icons are the first nine apps of the catalogue, bundled in `drawable-nodpi`, so the preview is the same every time and needs no network or catalogue.
- Paint Chips' `paint_chips_widget_preview` is the grid the widget draws at its 3 x 2 default: N1, N2, A1 and A2 in columns, tones 300, 500 and 700 in rows, in the wallpaper's colours on a transparent background. On launchers whose three cells are 250 dp or wider the widget shows a fifth palette.
- Paint Chips' initial layout is separate: `paint_chips_widget_initial` is a single A1-500 chip, Android 12's starting layout, so it fits any size, from one cell to a widget a launcher restores at full size after a restart.
- Glance 1.2 can also generate previews from the widget's own composable, but only from Android 15, and only once the app has run and published them. The static previews work from installation on every version, so the module uses them alone.

### Relationship with Android 12's Paint Chips

The widget restores the Paint Chips widget of Android 12's Easter egg (`android-12.0.0_r1`, `frameworks/base/packages/EasterEgg`, `com.android.egg.widget`), which is licensed under the Apache License 2.0. It follows that widget's design: transparent background, chips with 12 dp corners and 2 dp margins, centred single-line labels such as `A1-500`, the order and growth of palettes and tones, and the same sixteen size steps. The code here was written for this module rather than copied from AOSP, so it carries this project's licence header. The differences:

- It is always available from the widget picker on Android 12 and later; Android's was disabled until the Easter egg was found.
- A chip opens the Material Colors sheet on its colour instead of Android's full-screen chips activity, which is not included.
- Palettes and tones are immutable enums shared with the Material Colors tool, instead of mutable global arrays.
- Label colours are resources too, so they follow palette changes, and labels shrink to fit inside a 4 dp margin instead of clipping in small cells.
- It is placed at 3 x 2 cells by default instead of one, with a picker preview of that size.
- It does not update daily or on resize. Its picker entry has a description in every supported language and keeps the name Paint Chips in all of them.

## Public contracts

- `AppIconsWidget`, `AppIconsWidgetReceiver`, `RefreshAppIconsWidgetAction`, `appIconsWidgetModule`.
- `PaintChipsWidgetReceiver`, `canRequestPaintChipsWidget`, `requestPaintChipsWidget`, `rememberPaintChipsWidgetRequest`.
- `SampleInvisibleActionTrampolineActivity`.

## Internal implementations

- `appicons/data/constants/AppIconsWidgetBitmapConstants` and `appicons/data/local/WidgetBitmapBudgetDataSource`: display-derived RemoteViews bitmap memory budgeting and icon pixel sizing.
- `appicons/data/local/AndroidWidgetAppsDataSource`: package icon lookups on IO and icon drawing on Default.
- `appicons/data/remote/CoilWidgetIconDataSource`: shared Coil cache/network loading and software bitmaps.
- `appicons/data/repositories/DefaultWidgetAppsRepository`: loads the full developer catalogue with bounded concurrent icon decoding, shared fallback bitmaps, and Toolkit `InstalledAppsRepository` launcher lookups.
- `appicons/ui/constants/AppIconsWidgetConstants` (preference keys and freshness window), `appicons/ui/models/AppIconsWidgetLayoutSpec`, and `appicons/ui/mappers/AppIconsWidgetLayoutMapper`: dp-driven adaptive layout tokens, column and label breakpoints, and icon size clamping.
- `appicons/ui/views/components/`: `AppIconsWidgetHeader`, `AppIconsWidgetGrid`, `AppIconsWidgetItem`, `AppIconsWidgetLoading`, `AppIconsWidgetEmpty`, and `AppIconsWidgetError`.
- `appicons/ui/mappers/WidgetAppMappers`: loaded data to render entries, install state, and launch/store destinations.
- `appicons/ui/extensions/GlanceModifierExtensions`: the icon's launch action.
- `Context.appIconsWidgetStrings()` in `appicons/ui/formatters/`: header, accessibility, empty, and error strings resolved before Glance renders.
- `shared/ui/extensions/GlanceTrampolineExtensions` and `shared/ui/constants/WidgetLogTags`: the trampoline guard's failure check and log tag.
- Tests mirror the packages: Glance tests for adaptive layout states, header actions, and retry; bitmap budget and layout mapper unit tests; receiver and manifest registration checks; trampoline guard and alias tests; Robolectric tests for Paint Chips; and preview tests that inflate both widgets' previews and write their renders to `build/outputs/widget-previews/`.

## Current risks

App Icons resolves its repository through `GlobalContext` rather than constructor injection, because a Glance widget is instantiated by the framework. That hides the dependency from the type system: the widget compiles even if the binding is removed and fails at runtime instead.

The receivers and widget provider XML are owned by this module and contributed through manifest merging. Hosts must still supply the repository binding used by the framework-created App Icons widget.

The previews were checked as Robolectric renders, not in a launcher's widget picker. Launchers scale and clip previews in their own way.

### Malformed Glance launches

The sample replaces Glance 1.2.0's invisible trampoline manifest entry with a private alias to `SampleInvisibleActionTrampolineActivity`. Existing widget PendingIntents retain their component address. The subclass delegates valid actions to Glance and finishes only for its two specific missing-action-envelope exceptions; errors from destinations are not swallowed. A standard launch mode gives each click its own lifecycle instead of dropping a second intent in a reused activity. Recheck the guard and alias whenever Glance is upgraded. This is sample-owned, not a library-wide fix.
