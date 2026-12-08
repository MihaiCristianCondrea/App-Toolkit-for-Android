# `:sample:feature:tiles`

## Purpose

The native Quick Tools, Measure and Play & Decide workspaces, their tool sheets, and their Quick Settings services. The approved visual reference is `marketing/ui`.

## Ownership

- `ToolkitTilesRepository` publishes the source-neutral catalogue for all three workspaces and Quick Settings membership. The catalogue itself is `ToolkitTileCatalogue` in `data/constants`, `filterUnavailableTorchTools` in `data/transformers` drops the torch tools (`ToolkitTileIds.TORCH_TOOLS`) on a device without a torch, and the repository adds each tile's Quick Settings status. UI mappers own resources, shapes and artwork.
- Each repository is an interface beside its implementation: bell, breathing, counter, Morse, ruler, sensor, torch and water eject. A repository over a single platform source implements the interface itself instead of forwarding to a source class: `AndroidSensorRepository` owns the sensor listeners behind compass and level, and `SpeakerWaterEjectRepository` owns AudioTrack and audio focus for finite speaker playback. The bill splitter and unit converter hold no data, so they are `SplitBillUseCase` and `ConvertUnitUseCase` in `domain/usecases`. `ControlTorchUseCase` coordinates the torch and Morse repositories: every manual torch change (level, preset, cycle, off) stops Morse or SOS playback first. Morse depends on the torch repository, so the rule cannot live there. The Flash Dimmer ViewModel and tile service both use it.
- Each tool lives in `ui/features/<tool>/`: its sheet entry point and ViewModel, with `contracts`, `states`, `constants` (its `XOperationNames`), `models` and `views` packages as it needs them. Tools with operation reporting use `LoggedScreenViewModel`. Koin supplies repositories and `SavedStateHandle` where input restoration is needed. Independent tool subfeatures stay separate from workspace subfeatures, and no feature depends on another feature.
- A tool sheet takes its ViewModel as a defaulted parameter, which Compose reports as unstable. A sheet is composed once per open tool and never re-invoked with other arguments, so skipping would gain nothing, and the parameter is the tests' seam for a fake.
- The Quick Tools, Measure and Play workspaces live in their own subfeatures under `ui/features/quicktools/`, `ui/features/measure/` and `ui/features/play/`. Each owns its screen entry point (`QuickToolsScreen`, `MeasureScreen`, `PlayScreen`), previews, workspace-specific widgets, constants, models, styles, mappers and transformers, while composing the shared `ToolkitTilesViewModel` and the independent tool ViewModels. Shared catalog layout and typography primitives remain in `ui/views/catalog/`, shared native ad cards in `ui/views/ads/`, sheet chrome (including `TileIconBadge`) in `ui/views/`, and shared shapes, tool theme and label styles in `ui/styles/`. The compass and level clip to the same 8-sided and 16-sided brand SVG paths as the web kit.
- `:sample:core:navigation` owns the route keys (`QuickToolsScreen`, `MeasureScreen` and `PlayScreen`, named after the screens they open; the first two keep the `@SerialName` and `ROUTE_ID` values of their earlier names, `ToolkitTilesScreen` and `NumbersScreen`, so saved state restores) and the app module owns the shell graph. This feature exposes screens without importing route keys.
- The Quick Settings tile services in `services/` are entry points with stable component names (`CoinFlipTileService`, `CounterTileService`, `DiceRollTileService`, `FlashDimmerTileService`). `TileServiceRequests` in `services/constants` holds the single immutable registry of `TileServiceRequest` models (`Class<out TileService>`). `TrackedTileService` records membership through `ToolkitTilesRepository`, renders shared state while System UI listens, and reports recoverable `Flow` collection failures through `DiagnosticsReporter` while preserving `CancellationException`. Flash Dimmer and Counter delegate their actions to `ControlTorchUseCase` and `CounterRepository`, and Coin Flip and Dice Roll only pick a random face.
- `QuickSettingsTilesLocalDataSource` (`AndroidQuickSettingsTilesLocalDataSource`, using `QuickSettingsConstants`) owns `StatusBarManager.requestAddTileService`, API 33 checks, single-resume system callback handling, and serialized main-safe IO persistence for Quick Settings membership so writes stay ordered across `TileService.onDestroy`. `ToolkitTilesRepository.requestAddTile` returns a typed `TileRequestResult` and records confirmed membership. `ui/effects/RequestQuickSettingsTile.kt` validates Activity availability before prompting and guards duplicate or obsolete requests, while `ui/mappers/TileRequestResultMappers.kt` maps typed outcomes to localized Toast feedback and GA4 `TileRequestOutcome` values.
- Measure and Play report under `MEASURE_SCREEN` and `PLAY_SCREEN` in `ui/analytics/TilesAnalytics.kt`. Quick Tools reports under the shared `AppScreenTracking.Screens.QUICK_TOOLS`, because the apps feature's section on it does too. The Quick Tools and Measure constants keep reporting the earlier screen names, `ToolkitTiles` and `Numbers`, so analytics history stays continuous.

## Workspaces

Material Colors uses a connected bento palette: one large primary swatch followed by the remaining scheme roles, with fewer columns on narrow screens and at larger font sizes. Each tile copies its ARGB value. Android 12+ system accent and neutral palettes remain real platform resources, arranged as horizontally scrollable tone strips. The header stays above the scrolling content, and the app's background and custom accent scheme are unchanged. The marketing sheet mirrors the app-role bento and copying; browser previews do not invent Android system palettes.

The tone strips read their resources from `SystemPalette` in `:sample:core:navigation`, the list the Paint Chips widget draws too. `MaterialColorsToolDialog` renders `MaterialColorsToolContent` both when opened from a workspace and when a Paint Chips widget chip opens it with a `selected` `SystemColor`: in that case the sheet opens expanded, scrolls to the chip's palette and tone, outlines its swatch so its hex value can be read and copied as usual, and reports `tool_opened` with `workspace` = `quick_tools` and `source` = `widget`. Updating `selected` while the sheet is already open moves the highlight and scrolls in place without stacking a second sheet. Where the launcher can pin widgets on Android 12 and later, the tool offers "Add Paint Chips widget"; the app passes the request in, and a refused request shows a short message. Elsewhere the action is absent.

| Destination   | Sections and tools                                                                                                                                                     |
|---------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Quick Tools   | Sensors: Compass, Bubble Level. Light & signals: Flash Dimmer, combined Morse & SOS. Hardware & sound: Water Eject. Wellbeing: Breathe. Colors, last: Material Colors. |
| Measure       | Length & angle: Surface Ruler, Protractor. Convert & split: Unit Converter, Tip & Bill Splitter. Count & time: Counter, Reaction Test.                                 |
| Play & Decide | Chance: Decision Wheel, Random Number, Coin Flip, Dice Roll. Toys: Bell.                                                                                               |

The widgets follow the marketing kit's (`marketing/ui`): `ui/features/quicktools/views/LiveWidget.kt` draws the Quick Tools live widget (a small uppercase label, the tool's face in its shape on the card's visual container, a bold value and a note).

### Morse & SOS

Morse & SOS is one tool, `ui/features/morse/`, opened by the `sos` tile (and by `morse`, which has no tile of its own). It has one message field, prefilled with SOS on a first launch, and one Start flashing / Stop button; there is no SOS/Morse switch. `MorseToolViewModel` keeps the typed text in `SavedStateHandle`, an emptied field included.

`MorseRepository.normalize` decides what the torch flashes. When the whole message spells SOS once case, whitespace and full stops are ignored (`sos`, `S.O.S.`, `S O S`), it plays `SOS_MESSAGE`, the SOS signal the tool always sent; `Send SOS` is an ordinary message. Otherwise it is the message upper-cased, with each run of whitespace read as one word gap. The ViewModel's validation and preview read the input through the same function, so they cannot disagree with the playback, and the field keeps what the user typed. Starting SOS reports `tool_used` for `sos`, and any other message for `morse`, as when they were separate modes.

`ui/views/SignalPanel.kt` draws the signal card: two segments 4 dp apart (`spacing.extraSmall`) with small facing corners, the title (SOS or Morse message) and status on the red container, and the code below. `ui/formatters/MorseCodeFormatter.kt` draws dots and dashes as `·` and `−`, joined within a character by a word joiner so a long message wraps only between characters. While a message flashes, the status shows the character flashing now and the field is locked. The field's supporting line holds the eye-safety guidance, or why the message cannot be sent, so the button below it does not move.

### Tool colours

A tool's colour is separate from its icon. `toolAccentOf(toolId)` in `ui/mappers/ToolAccentMappers.kt` gives each tool a `ToolAccent`: teal for Compass and Bubble Level, blue for Water Eject, a warm brown for Breathe, red for SOS and Morse, pink for Unit Converter and Tip & Bill Splitter, and gold for the rest. `sectionAccentOf(toolIds)` gives a section header icon that same accent whenever every tool in the section shares one palette, and gold otherwise. `ToolCardDefaults.colors(accent)` in `ui/styles` turns an accent into `ToolCardColors`, light or dark as the host's surface is:

| Role                        | Used for                                                                 |
|-----------------------------|--------------------------------------------------------------------------|
| `container`, `onContainer`  | the card and its text                                                    |
| `supporting`                | labels and secondary lines on the card                                   |
| `visualContainer`           | the inner shape: a live face, an icon badge, the counter                 |
| `accent`, `accentContainer` | readings, notes, section icons and glyphs; the tool sheet's accent roles |

Every Quick Tools, Measure and Play card, the badges and the tool sheets read these roles, so one tool has one colour wherever it appears. The values are fixed, as the tool theme's accents are, and they match the marketing kit's `--tk-card-*` tokens; `npm run qa` in `marketing/ui` fails when the two differ. Feedback colours stay out of the palette: the reaction test's green signal and error-red false start are in `ui/features/reactiontest/styles`. `RedesignVisualTest` renders the three tabs, light and dark, to `build/outputs/redesign/` for side-by-side review with the kit.

Tool headings and individual overview cards join the shared screen entrance cascade. Sections do not animate as a second enclosing layer. Motion settings and reduced motion remain owned by the library. `ToolDesignTheme` supplies fixed light and dark product accent colours to the workspaces and their tool sheets. The app theme retains ownership of the screen background and neutral surfaces. ToolWorkspace reserves the shell padding outside its clipped scrolling viewport, so cards and their animations cannot draw under the navigation bars. The marketing preview uses the same roles in `src/theme/toolkit.css`.

`QuickToolsScreen(footer = ...)` takes a host slot drawn after the Quick Tools sections and hidden while searching. The app passes the apps feature's "More apps" carousel there, since sibling features may not depend on each other.

All three workspaces read the localized query from `LocalShellSearch`. A non-blank query shows shared results from the available catalogue. Search matches localized tool names, summaries and section names. Morse matches the combined Morse & SOS tool when the device has a torch. Results open the existing tool sheet or dialog in the current workspace and dismiss the keyboard. Material Colors offers the same widget action from every workspace. Clearing search restores the overview's scroll position, interactive tool state, ads and footer. Quick Tools retains its original sections and its old expansion preference for compatibility.

The overview and sheet use the same entry-owned tool ViewModels. Currency, tip selection, converter values, counter updates and chance results therefore stay in sync. Dice and coin visuals are directly interactive; the surrounding card opens their sheet. Reaction Test Start both opens the sheet and starts a round.

Counter in Measure and Random Number in Play use the shared `AnimatedDigit` for their overview values. Place values stay keyed from the right across carries, signed results keep their reading order, and accessibility receives the complete value once. Random Number retains its `?` placeholder and rolls that slot into the first result. The marketing widgets mirror changed-digit motion and respect reduced motion; initial rendering remains still.

Bell uses a mono edit of [Bell Ring by Universfield](https://pixabay.com/sound-effects/film-special-effects-bell-ring-123742/) under the [Pixabay Content License](https://pixabay.com/service/license-summary/). The sample matches the approved marketing preview.

## State and lifecycle

- Bell observes motion and loads its recording while the sheet is in the foreground. Closing or backgrounding it unregisters the sensor and releases its sound pool, and an audio load failure stops the motion sensor as well. Shake-to-report is suppressed while the Bell sheet is open so shaking rings the bell instead of opening the issue reporter. The button also rings the bell on devices without a motion sensor. The large bell and arcs follow the recording's impacts. Reduced motion keeps the bell still and shows static arcs.

- Counter remains DataStore-backed and shared with its Quick Settings service. Accepted writes survive the caller disappearing; storage failures are reported.
- Bill, converter, random-range, ruler draft calibration/reading/range, protractor, Morse input, dice/coin outcomes and wheel choices use `SavedStateHandle`. Dismissing a sheet retains inputs and results. A new process never resumes audio or flashing automatically.
- Compass and level overview instances have distinct keys from sheet instances. Each starts sampling only while its lifecycle is started and stops on stop or disposal. The sheet retains its existing foreground sensor handling.
- Torch strength writes cancel superseded UI requests. Leaving the foreground or disposing the tool stops its in-app torch work. Morse and SOS share the existing serialized playback owner, so replacement waits for the previous final torch-off command.
- Water Eject starts only from an explicit action. It requests transient audio focus and plays a finite 30-second 165 Hz cycle at a conservative track gain, suppressing shake-to-report while active. Stop, focus loss, dismissal, backgrounding and ViewModel cancellation release playback and audio focus. It never changes system volume or requests a foreground service, microphone access or a wake lock. The UI does not promise waterproofing or repair.
- Wheel choices accept 2–12 non-blank lines. A spin selects one index uniformly, locks editing and resolves that segment under the fixed pointer. Dismissal settles the selected result rather than drawing again. Motion and haptic feedback belong to the Compose view, and animation follows the system motion scale.
- Reaction Test cancels its pending signal when the app stops. Foreground return does not manufacture a reaction result.

## Numeric tools

Bill splitting uses decimal arithmetic and rounds each share up to cover the total. USD, EUR, GBP, RON and INR use two fractional digits; JPY uses whole yen. Currency changes formatting and precision, not exchange rates. Turning off the tip preserves the chosen rate but applies zero until re-enabled.

Unit Converter retains bidirectional conversion and physical validation. Swap exchanges units and values while keeping the active quantity. Native menus and focus behavior replace the web controls.

Surface Ruler and Protractor use full-screen native dialogs. The ruler covers the whole display, cutout included, with the system bars hidden, so its scales start at the physical edge. Its scales run down the long side: in portrait with the vertical DPI, in landscape with the horizontal DPI, times the persisted calibration. Simple shows the scales and a reading dragged from zero; advanced adds the measurement range and the settings in `RulerSettings` (units, edge, zero end, inch steps), which `RulerRepository` saves as they change. Calibration keeps room for its reference line at maximum scale so its controls do not move. Protractor places its baseline on the left in portrait and on the bottom with a right control dock in wide windows. Its touch mapping shares geometry with drawing and retains an accessible slider and angle presets.

## Ads and Quick Settings

The existing Quick Tools native placement follows Light & signals (or Sensors when torch tools are unavailable) and is suppressed during search. Its `ToolNativeAdCard` is composed in place and draws nothing until an ad is bound, and a screen-owned `NativeAdCache` keeps that ad while a search hides the slot. One request fills it: the hidden preloader that loaded an ad and then requested a second one for the visible card is gone. `ToolNativeAdViewFactory` lays it out as the marketing kit's `.qt-ad`: the disclosure label drawn as a "Sponsored content" section title inside the `NativeAdView`, then a card with the icon in a nine-sided cookie and a full-width filled action. The card takes `ToolCardDefaults.sponsoredColors()`, a muted rosewood that no tool uses and that is not Material's error colour, so an ad never looks like a tool card or like SOS. Quick Tools, Measure and Play place the same card. Measure adds one native placement between Convert & split and Count & time. Play & Decide adds one below the complete Chance group. Both use the existing general native ad unit, with separate screen-owned caches and placement keys. The shared ad state loads before exposing the slot, so loading or unavailable ads leave no gap and rendering reuses the loaded ad. Search suppresses both the request and placement. Tool sheets and full-screen tools add no placements. Native ad rendering and ownership remain in core UI.

Quick Settings service names, request keys and the released application ID remain unchanged. Android 13+ uses the existing system add-tile request. Older releases retain manual setup instructions. The catalogue still hides torch tools on devices without a torch. No new manifest permission is introduced by this redesign.

## Product analytics

Tool event names, parameters, outcomes and required schemas live in `ui/analytics` beside their builders. Feature tests check the schemas using the shared validation rules. Every event, with its GA4 setup and BigQuery queries, is in [the sample's analytics reference](../../../docs/analytics/sample-analytics.md).

| Event                         | Parameters                                                                           | Meaning                                                                                           |
|-------------------------------|--------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|
| `view_item_list`              | `item_list_id` = workspace, `items[]` (tool, workspace, catalogue section, position) | Cards people actually saw: half on screen for a second, once per card per visit of the workspace. |
| `tool_opened`                 | `tool_id`, `workspace`, `source` (`card`, `search`, `widget`)                        | A tool's sheet opened.                                                                            |
| `tool_used`                   | `tool_id`, `workspace`, `surface` (`card`, `sheet`)                                  | First meaningful use within the tool's use-session.                                               |
| `tool_cycle_finished`         | `tool_id`, `workspace`, `outcome`                                                    | Water Eject cycle completed, cancelled or failed.                                                 |
| `post_score`                  | `score`, `character` = `reaction_test`                                               | A Reaction Test round's time in milliseconds.                                                     |
| `quick_settings_tile_request` | `tile_id`, `outcome`                                                                 | How Android answered a request to add a tile.                                                     |

It also sets the `qs_tiles_added` user property: how many of the app's tiles are in the Quick Settings panel, set again only when the number changes.

- **Exposure** comes from the Toolkit's `rememberItemListExposure`. Each workspace provides `rememberToolExposure(workspace, toolOrder)` through `LocalToolExposure`, and each card takes `Modifier.trackToolExposure(LocalToolExposure.current, toolId)`. Recomposition, scrolling back, rotation and the entrance animation never report a card again; coming back to the workspace does.
- **Opening** is reported by `ToolSheetVisit`, which every tool sheet composes. It reports once per opening: rotation and recreation keep the opening, closing and reopening is a new one. It also registers the sheet in `OpenToolSheets` while it is shown.
- **Use** is reported by `ToolUsageTracker`, once per use-session. Its `surface` is `sheet` when `OpenToolSheets` has the tool's sheet open, otherwise `card`, as for Play's coin and dice or the counter used on its card. A tool's ViewModel is shared by its card and its sheet, which is why the sheet itself says where the use happened. SOS and Morse share one sheet.
- Bell reports `tool_used` on its first successful strike per open session. Watched tools (the compass, the bubble level) count once they have stayed open for `WATCHED_USE_DELAY_MS`.
- Water Eject counts use only when playback publishes its first countdown. Stop, background or dismissal resets its use-session. Each accepted playback job reports `tool_cycle_finished` with `completed`, `cancelled` or `failed`, including failures before playback. Completion means the audio cycle returned, not that water was removed.

No audio, inputs, readings, wheel labels, winners, bill amounts, Morse messages or search text are attached to these events. `vm_op_start` and `vm_op_error` are Crashlytics breadcrumbs, not GA4 events. Consent, transport, screen views and ad impressions remain library-owned.

Validate each workspace in Firebase DebugView on a development device: scroll (one `view_item_list` per card), rotate and scroll back (nothing new), open a tool from a card and from search, and use one on its card and one in its sheet. Enable with `adb shell setprop debug.firebase.analytics.app PACKAGE_NAME` using the installed variant's ID; disable with `adb shell setprop debug.firebase.analytics.app .none.`.

References: [Firebase DebugView](https://firebase.google.com/docs/analytics/debugview) and [custom event parameters](https://developers.google.com/analytics/devguides/collection/ga4/event-parameters).

## Validation

Run the tiles unit and Compose tests, app navigation/DI tests, module-boundary verification and Android lint. `RedesignStateTest` covers currency/tip restoration, converter swaps, wheel locking and selection, protractor geometry and audio cancellation/retry. `RedesignVisualTest` renders native overview captures under Robolectric for comparison with marketing. Hardware behavior still needs a device check, especially sensor calibration, torch strength and speaker output.

The Material colors tool copies text through `ClipboardRepository` from `:library:core:system`.
