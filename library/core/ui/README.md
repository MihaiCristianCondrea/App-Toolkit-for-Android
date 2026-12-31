# `:library:core:ui` Logic Graph

## Purpose

Provides the reusable Compose presentation foundation: screen/ViewModel contracts, the shell's page frame, state handling, analytics hooks, and shared components.

## Owns

- Adaptive window queries in `effects/WindowMediaQueries` (`rememberWindowSizeClass`, `rememberWindowWidthSizeClass`) built on Compose 1.13 `derivedMediaQuery`, backed by `WindowSizeClassMappers` (`WindowSizeClass`, `Dp`, and `UiMediaScope` mappers in `mappers`) and `AppWindowWidthSizeClass` (in `models/window`).
- `UiText` (in `models`), the text a state holder supplies without retaining a `Context`, and the SDK-free analytics helpers in `analytics`: `SettingsAnalytics` (`settings_change` and `external_link_open`), the GA4 recommended events on `AnalyticsReporter` (`RecommendedAnalyticsEvents`), and `ItemListExposure` with `Modifier.trackExposure` (in `views.modifiers`), which reports the items of a list people actually saw as `view_item_list`, once per item per screen visit. Every event is listed in [the analytics reference](../../../docs/analytics/app-toolkit-analytics.md).
- `Color.darken` (in `transformers`), the color step the preference rows use for their icon tint.
- The screen contracts, in `screen`: `ScreenViewModel`, `LoggedScreenViewModel`, `Loadable`, `TrackedStatus`, `StateSlot`, `ScreenHost`, `ScreenStateHandler`, `ScreenStates` and `StateContent`. Three subpackages hold the parts of that contract with one job each:
  - `screen.messages`: `UiMessage`, `MessageHost` and `MessageToastHost`, which presents the same queue above modal sheets when a snackbar would be obscured. Toasts have no actions; errors default to a long duration.
  - `screen.entrance`: `EntranceCue`, `EntranceReplay` and the internal `ScreenEntrance`.
  - `screen.visits`: the internal `ScreenVisitTracker`, `ScreenVisits` and `OpenedScreens`, which decide when a visit starts and what it reports.

  See [Screen state](#screen-state) and [Screen visits](#screen-visits).
- `ScreenActionHandler` gives content an action callback. The screen handles UI actions and sends ViewModel events through the supplied dispatcher. `rememberTapThreshold` saves a cumulative tap count and invokes a callback on each threshold multiple.
- Shared `CompositionLocal` contracts, in `compositions`: `LocalTelemetry` (`ProvideTelemetry`, `rememberTelemetry`), `LocalContentPadding`, `LocalPageSnackbarHostState`, `LocalScaffoldSnackbars`, `LocalTopBarStyleOverride`, `LocalTopBarTint`, `LocalHideTopBarOnScroll`, `LocalFabHost`, `LocalScreenStates`, `LocalScreenEntrance`, `LocalScreenOpening`, `LocalEntranceCue`, `LocalEntranceReplay`, `LocalEntranceStyle`, and `LocalInsideEntrance`.
- The shell's page frame, in `views/shell`: `PageScaffold`, `ShellTopAppBar` and `rememberTopBarScrollBehavior`, the app bar's search field, `contentPadding`, `ContentWidthBox`, the pane placeholders, and `rememberPageSnackbarHostState`. See [Page frame](#page-frame).
- The generic preference composables, in `views/preferences`. The settings models and the settings search contracts belong to [`:library:feature:settings`](../../feature/settings/README.md).
- Cross-feature contracts, such as `IssueReporterSheet` (in `views/sheets`): one feature binds it in Koin and another resolves it, so neither depends on the other. `NoDataAdContent` (in `views/slots`) works the same way for the ad in `NoDataScreen`: `:library:integration:ads` binds it.
- `LegalLinks` (in `config`) holds the app's legal URLs, with defaults from `AppLinks`. The privacy, startup, diagnostics and FAQ screens share the host graph's binding.
- The floating action button column, in `views/buttons/fab`: `ToolkitFabColumn` and `ToolkitFloatingActionButton` draw the `ToolkitFab`s of `:library:core:designsystem`, and `ScaffoldFabs` with `FabHost` (in `states`) and `LocalFabHost` (in `compositions`) let a screen put its own buttons in the scaffold around it. See [Floating action buttons](#floating-action-buttons).
- The theme choices, in `views/theme`: `ThemeModePicker` (light, dark and follow system cards) and `ThemePalettePicker` (wallpaper color variants and static palettes on two tabs, or the static palettes alone without wallpaper colors), with `ThemePalettePager` and the mode previews under them. The theme settings page and the onboarding theme page both use them, so the two cannot drift apart; neither feature may depend on the other.
- The reusable state screens, in `views/screens`: `LoadingScreen` and `NoDataScreen`, the defaults `ScreenStates` draws while a screen loads, is empty or fails. The screen contracts stay in `screen`, and `views/layouts` keeps the containers and sections (`RootContentContainer`, `layouts/sections`).
- The page that says how something stands, such as "Nothing to clean" or a missing permission: `StatusPage` (`views/screens`) with `StatusHero` (`views/layouts/sections`) at its top. The hero, the cards (`Modifier.statusCardEntrance`) and the button enter one after another, once. `FadedActionArea` (`views/layouts`) is the button area on its own, for a list that ends under a button.
- `NothingFoundPage` (`views/screens`), the `StatusPage` of a search that finds nothing: the app's own picture, the message, groups of suggestions, and a slot for an ad. Its "Clear search" button shows only while there is nothing to suggest. `SuggestionsSection` (`views/layouts/sections`) draws one `SuggestionGroup` (`models/suggestions`), two tiles in a row, or one while the text is large.
- `PageBottomBar` (`views/navigation`), the bar with the actions of a whole page. Material's `BottomAppBar` leaves out the insets the page frame consumed, so its buttons would sit on the system navigation bar.
- `PreferenceSection` and `PreferenceColumns` (`views/preferences`), groups of settings rows for a page that is not a lazy list. The section rounds the group, and every row takes `PreferenceItemDefaults.sectionShapes()`.
- `ChoicePreferenceItem`, the settings row that shows the chosen option and opens a radio-list dialog to change it. Its `icon` is optional; the Toolkit's settings rows go without one, while their dialogs keep an icon on top through `dialogIcon`.
- The settings rows that hold a value, in `views/preferences`: `SliderPreference` for a range, `ConnectedChoicePreference` for a few short options that are all visible, `DayPicker` for days of the week and `TimePreference` for a time of day, which opens `TimePickerDialog`. They take `shapes` and `colors` like the other rows, so they can share a group. `PreferenceSurface` with `PreferenceCopy` is the same row for your own content. The app keeps the value, its rules and its texts. `formatClock` (`formatters`) and `Locale.weekDays` (`extensions`) write a time and order the days the way these rows do.
- `formatPercent`, `formatShare`, `formatNumber` and `formatRelativeDate` (`formatters`), percentages, numbers and dates in the app's language.
- `AnimatedNumberText` (`views/digits`), an amount whose digits roll when they change, and `splitAmount` (`transformers`), which takes such an amount apart around its number.
- `ExpandChevron` (`views/icons`), the arrow of a section that opens. `Modifier.tallestCellHeight` (`views/modifiers`) makes the cards of a row equally tall, and `Modifier.inert` keeps an element visible but out of reach.
- `ConnectedChoiceGroup` (`views/buttons`) lets the user pick one of two to five short options that share a row: Material's replacement of segmented buttons. `ConnectedChoicePreference` is the same group as a settings row.
- `ConnectedButtonPair` (`views/buttons`) puts two buttons in one row, and stacks them when a translation or larger text no longer fits.
- `rememberPermissionRequest` and `rememberSettingsAccessRequest` (`effects`), the requests for an access a screen cannot work without: permissions Android asks for in a dialog, and an access that only the settings grant. Both return an `AccessRequest` (`states`). After Android stops showing its dialog, the first opens the app's settings page.
- `rememberDocumentExport` and `rememberDocumentImport` (`effects`), Android's pickers for a file to save or open. `DocumentRepository` in [`:library:core:system`](../system/README.md) reads and writes it.
- `rememberNotificationPermissionRequest` (`effects`) asks for permission to post notifications when a feature needs it, and reports whether the app may post.
- `TransparentNavigationBarEffect` (`effects`) lets a bar at the bottom of the window show its own colour behind the system's back, home and recents buttons, instead of the pale layer Android adds with three-button navigation. The shell and onboarding use it. Call it next to any other bar that reaches the bottom edge, with `enabled = false` while the bar is scrolled away. Several bars can ask at once; the layer returns when the last one leaves.
- `CelebrationConfetti` (`effects`), the shared particle overlay for About and onboarding. Each feature controls when it mounts and removes the overlay.
- Reusable buttons, fields, preferences, layouts, grids, dialogs, snackbars, effects, and adaptive-window helpers.
- `MainTopAppBar`, the host main-screen app bar, its optional centre-aligned title, and its host-supplied Support overflow action.
- `SearchFilterAction`, the filter toggle that sits inside a search field.
- `GeneralTextField` and the Markdown authoring behind it: the length-preserving highlighter, the formatting bar, and the source edits it applies.
- The shared theme-mode preview composables used by both the onboarding and settings theme UI.
- The single adaptive `GeneralButton` and FAB icon slots accept `IconSource`, including bundled Lottie icons. FAB ImageVector/custom-content overloads remain compatible; rendering and playback are delegated to `core:designsystem`, while buttons retain feedback and analytics ownership.

## Does not own

- Business rules, repositories, DTOs, persistence, or HTTP behavior.
- Color palette and root theme construction, owned by [ `:library:core:designsystem`](../designsystem/README.md).
- Feature screens.

## Depends on

- [`:library:core:common`](../common/README.md) for common models, Firebase contracts, and platform helpers.
- [`:library:core:system`](../system/README.md) for the settings page a refused permission opens.
- No DataStore dependency: reusable modifiers consume design-system-provided values rather than DataStore. Modules that need `:library:core:datastore` declare it themselves.
- [`:library:core:designsystem`](../designsystem/README.md) for theme primitives and the `IconSource` slot the buttons render.
- [`:library:navigation`](../../navigation/README.md) for the navigator, the page key and pane role, and the layout the page frame reads.

## Used by

- `:sample` and `:library:apptoolkit`.
- Every `:library:feature` module.
- `:library:integration:ads` for its settings screen and ad views, and to bind `NoDataAdContent`.

## Flow chart

```mermaid
flowchart TD
    User[User interaction] --> Screen[Feature composable]
    Screen --> Event[Feature event]
    Event --> VM[ScreenViewModel]
    VM -->|setState| State[StateFlow of the feature's state]
    VM -->|showMessage| Messages[StateFlow of queued UiMessages]
    State --> Handler[ScreenStateHandler per Loadable field]
    Handler --> Loading[Loading / empty / failed / ready]
    Loading --> Screen
    Messages --> Host[MessageHost: snackbars in order]
    Theme[AppTheme CompositionLocals] --> Components[Reusable components]
    Components --> Screen
    Frame[PageScaffold page frame] --> Screen
```

## Architectural decisions

- This module has no ads dependency. `NoDataScreen` resolves `NoDataAdContent` with `getKoin().getOrNull()` when `showAd` is true and shows no ad when nothing is bound.
- `ScreenViewModel` owns unidirectional event-to-state processing; feature composables render data and forward user intent rather than reaching repositories.
- A screen's state is the feature's own type. The Toolkit puts the status on each piece of content that loads (`Loadable`), not on the whole screen, so a screen that loads several things gives each its own status and a screen that starts with its content has none. A screen whose cases differ declares a sealed type of its own.
- Messages are queued state, not one-off events, so a configuration change cannot lose one, and every screen shows them the same way through `MessageHost`.
- `ScreenStateHandler` draws every case but the content with the app's `ScreenStates`, so a failure always shows something. A screen passes only what differs: `icon`, `retryWhenEmpty`, `showAd`, or a case of its own for that one section. An app draws its own cases, or its own transition, once with `LocalScreenStates`; without one, cases cross-fade on the app's motion scheme. `StateContent` switches on any other state, such as a flow's phases, the same way.
- Global UI preferences arrive through the design-system root. Reusable components must not start their own persistence collectors; a screen's ViewModel collects the preferences the screen shows.
- Prefer native Material and Compose defaults (`MaterialTheme.shapes`, `ButtonDefaults`, `SwitchDefaults`, `DividerDefaults`, `ListItemDefaults`) and `MaterialTheme.spacing` (from `:library:core:designsystem`) or explicit `dp` dimensions for layout spacing. Introduce a custom dimension object only when it defines a meaningful, reusable component contract. Use the pre-built vertical and horizontal spacers in `views/spacers/` for theme-based gaps and a parent arrangement for repeated gaps. The system bar spacers use `WindowInsets`.

## Public contracts

- `GeneralButton` is the action-button entry point for all five styles and labelled/icon-only content. See the [3.0 button contract and migration](../designsystem/README.md#generalbutton-30).
- `GeneralTextField` is the text-input entry point; see [GeneralTextField](#generaltextfield).
- `AppShowcase` (`views.showcase`) is a stateless "more apps" carousel: a titled row of filled app cards with a "View all" action, snapping horizontally. It takes `ShowcaseApp` items, an `AppShowcaseState` (`Loading`, `Ready`, `Empty`, `Failed`) and `AppShowcaseLabels` (all in `models.showcase`, with `appShowcaseLabels(...)` in `views.showcase`); the host fetches the apps and handles `onAppClick`, `onAppAction` (open when `installed`, store otherwise), `onViewAll` and `onRetry`. Its GeneralButton actions use Tonal style without colour overrides. Optional `onCardsVisibilityChanged` reports whether at least half the cards row is visible; hosts own lifecycle, dwell time and telemetry. Cards are `min(86%, 360dp)` wide on compact widths and fill whole columns of at least 260dp above 600dp.
- `MainTopAppBar` is the app bar for a host that draws its own; see [Top app bars](#top-app-bars). Pages of the shell get `ShellTopAppBar` from the page frame instead, which also carries the search field.
- `PageScaffold`, `ShellTopAppBar`, `LocalContentPadding` and `contentPadding`, `ContentWidthBox`, `PanePlaceholder`, `ListPlaceholder`, `LocalPageSnackbarHostState` and `rememberPageSnackbarHostState`; see [Page frame](#page-frame).
- `PreferenceItem` and `SettingsPreferenceItem` take an `IconSource` or an `ImageVector`, so a row can show an animated, Lottie or drawable icon as the navigation does. Wrap an `ImageVector` in `IconSource.Vector`. Preference rows (`SettingsPreferenceItem`, `SwitchPreferenceItem`, `CheckBoxPreferenceItem`, `RadioButtonPreferenceItem`, `SwitchPreferenceItemWithDivider`) render through Material 3 `SegmentedListItem` with `PreferenceItemDefaults.segmentedShapes(index, count, outerShape, innerShape)` and `PreferenceItemDefaults.colors()`. The shapes are cut from `MaterialTheme.shapes` tokens (`largeIncreased` outside, `extraSmall` at the seams by default); a selected or checked row rounds every corner with the outer shape, and the other interaction states keep the resting corners. The colors keep a checked or selected row on its resting container. Rows pad their content by `MaterialTheme.spacing.large` on every side.
- `IssueReporterSheet`, a `fun interface` whose `Show(onDismissRequest)` draws the issue reporter. Resolve it with `getKoin().getOrNull()`: it is absent when the issue reporter is not installed.
- `NoDataAdContent` in `views/slots`, a `fun interface` whose `Content(modifier, adContent)` draws the ad of `NoDataScreen`: the default ad, or the screen's own `adContent` in its place. `adsIntegrationModule` binds it to a native ad card and applies the ads preference to both; without that binding the screen shows no ad, not even its own.
- `adContent: (@Composable () -> Unit)?` on `NoDataScreen`, `ScreenStateHandler`, `StateSlot` and the default `ScreenStates`, for a screen that shows its own ad in the empty and failure content. `showAd = false` shows none, whatever `adContent` holds.
- `AnimatedIconButtonDirection` slides, fades and scales in and out from its edge, and crossfades its glyph and button treatment (`style`, `containerColor`, `contentColor`) when they change, so one button can turn from a text menu button into an expressive tonal back button.
- `GroupedGrid` is the grouped category/action block: `GroupedGridItem` cells, `GroupedGridDefaults.colors()` for its colors, and `GroupedGridMeasurements` for the size class. The corner rules are `groupedGridRows`, which is unit tested; the composable renders the plan it returns.
- `Modifier.placeholder` covers an element with a shimmering shape of the same size while its content loads, and hides it from screen readers. Wrap a screen or a list in `ProvidePlaceholderState(visible)` to switch every placeholder inside at once and sweep them together; the content keeps its state when loading ends. `Modifier.shimmerEffect` is the bare shimmer, drawn behind an element.
- `Modifier.animateVisibility` brings an element in as its screen is shown, in a cascade. Inside a `ScreenHost` the screen owns the cascade: elements wait until the screen settles, then arrive one after another from the top of what is shown, each `staggerDelay` (50 ms) after the one before. An item scrolled in later starts at once. The entrance starts when the element is first placed, so items a lazy list composes ahead of time still enter on screen. The motion is `MaterialTheme.motionScheme`'s springs in the style of `LocalEntranceStyle` (`Slide`, `Scale`, `Fade` or `None`), which the shell provides from `appToolkitDefaults { shell { entranceStyle = ... } }` or the developer options. `animateVisibility(visible)` animates an element in and out as it comes and goes. Both run in a `Modifier.Node`, without recomposing per frame; the cascade is `VisibilityCascade`, unit tested.
- **Toolkit components enter on their own.** Preference rows, switch cards, grouped action lists, info messages, filter chips, `NoDataScreen` and native ad slots join their screen's cascade without a modifier. A component skips its own entrance outside a `ScreenHost`, inside a dialog, sheet or popup (another window), inside an item that already enters, or when its modifier already holds an entrance, so nothing enters twice. Do not wrap them in `animateVisibility`.
- `animatedItems`, `animatedItemsIndexed` and `animatedItem` on `LazyListScope` and `LazyGridScope` are `items` with the entrance and `animateItem()` built in, ordered by their index. Use them for an app's own rows and cards; a Toolkit component inside one does not enter again. Items move on `MaterialTheme.motionScheme` too, and an item's children stack as a plain item's do. The one exception is an item holding only filter chips or a native ad slot: keep it a plain `item`, so the chips cascade one by one and the ad enters when it loads.
- `EntranceAnimation` is what an element looks like on its way in. `EntranceStyle` holds the ones App Toolkit draws, and an app can draw its own with everything a graphics layer has: `EntranceAnimation { progress, layoutDirection -> rotationZ = (1f - progress) * 8f }`. It goes wherever a style goes: `appToolkitDefaults { shell { entranceStyle = ... } }` for the whole app, or `animateVisibility(style = ...)` for one element. The order, the springs and the fade stay the Toolkit's, and the developer options offer the app's own animation beside the four.
- Rows a scroll or fling brings into view still enter, but at once and on the fast springs, outside the screen's cascade. `ScreenHost` watches its content's nested scrolling to tell them from the rows the screen opens with, so a fast fling no longer leaves the list half-faded.
- A sheet or a dialog draws in a window of its own, so the screen under it cannot see its scrolls. Put `Modifier.stillWhileScrolling()` on a list there: the elements it opens with enter, and the ones a scroll brings in, along the list or along a row in it, are already in place.
- `EntranceReplay` and `LocalEntranceReplay` decide when a screen's entrance plays: `OnOpen`, the default, each time a screen is opened or its tab is picked from the navigation, but not on going back to it; `EveryVisit` on every return as well; `FirstVisit` only for the first copy of each screen while the app runs. A host that opens a screen again while keeping it in its back stack, as the shell does for a tab picked again, raises `LocalScreenOpening` around it. Returning from the background, rotating or scrolling back within a visit never replays it. An app picks its own default with `appToolkitDefaults { shell { entranceReplay = ... } }`, and the developer options override it.
- `HorizontalWavyDivider` and `VerticalWavyDivider` draw the design system's `il_wavy_line` as a divider. The wave is drawn rather than tiled from the drawable, so it scales with the divider's band and fits a whole number of half-waves into any length; the fitting is `wavyLineGeometry`, which is unit tested.
- `AospPageIndicator` in `views/carousel` draws an Android 10-inspired page indicator whose active dot stretches into a rounded capsule across page transitions. The `PagerState` overload reads continuous scroll offset during drawing so swipe and programmatic page transitions never queue stale targets; the `(pageCount, selectedIndex)` overload animates single-step changes and snaps across multi-page jumps. Long carousels use a continuous sliding window (`pageIndicatorWindowStart`), which is unit tested alongside `pageIndicatorPosition`.


- New ViewModels extend `core.ui.screen.ScreenViewModel`, or `core.ui.screen.LoggedScreenViewModel` when Firebase breadcrumbs and error reporting are required.
- ViewModels receive events through `onEvent`, change their state only through `setState`, and queue messages with `showMessage`. Operations run through `launchReport` (a suspend call), `collectReport` (a flow whose values go into state, for the ViewModel's lifetime), `observeReport` (an expensive stream, collected only while the screen collects `state`, as `WhileSubscribed(5_000)` does) or `catchReport` (a flow that keeps going), which report failures and pass cancellation through. ViewModels take repositories, use cases and `TelemetryRepository`, never a `Context`. Product analytics are reported here, in the UI layer; repositories report only diagnostics.
- Composables report through `LocalTelemetry` (`core.ui.compositions`), never a `TelemetryRepository` parameter. `ScreenHost` and every component with a `ga4Event` read it themselves; a screen that logs its own interactions reads it once as `val telemetry = LocalTelemetry.current`. `ShellHost` provides it. A composition started outside `ShellHost`, such as a sheet in its own window, wraps itself in `ProvideTelemetry { }`. Where nothing provides it, as in a preview, it is `NoOpTelemetryRepository` and events are dropped.
- Initialization is represented by an event sent from `init`; long-running work is owned and cancelled by the ViewModel.
- State/render models, reusable composables, lifecycle effects, and analytics APIs are intentional cross-module contracts.
- Every button takes its icon as a single `IconSource`, so a button can carry a Compose icon, a drawable resource, or an animated vector that plays on each click. See [the design system README](../designsystem/README.md#icon-source-api).

## GeneralTextField

One field component, `views/fields/GeneralTextField.kt`, with the same shape as `GeneralButton`: the defaults render exactly the Material filled field, and every variation is a parameter rather than another component. Two overloads, `String` and `TextFieldValue`; take the second when the caret is part of the state a screen owns.

`GeneralTextFieldStyle` picks the treatment:

| Style              | Renders                                                                            |
|--------------------|------------------------------------------------------------------------------------|
| `Filled` (default) | The Material `TextField`                                                           |
| `Outlined`         | The Material `OutlinedTextField`                                                   |
| `Grouped`          | A filled field with no indicator line, shaped to match a grouped block via `shape` |
| `Search`           | The Material search input, pill-shaped, leading with a search icon                 |
| `SearchOutlined`   | The outlined field, fully rounded, leading with a search icon                      |

`Grouped` is the form treatment: a column of fields spaced by `ListItemDefaults.SegmentedGap` reads as one card, so the indicator line is dropped (it would cut the block into strips) and `shape` rounds the outer corners. Such a field usually carries no `label` either, because a floating label reserves height whether or not it is showing; `placeholder` and a described `leadingIcon` name it instead.

`Search` is the odd one out, and deliberately so: it is `SearchBarDefaults.InputField` rather than a rounded text field, for a box that filters the content behind it as it is typed, such as a top app bar that swaps its title for a search field, say. It is used on its own rather than inside a `SearchBar` because the collapsed bar intercepts the soft keyboard and only accepts typing once it expands into a surface that reserves 240dp for results this kind of field does not have. The parameters that describe a form field (label, supportingText, errorText, minLines, markdown, shape) do not apply to it, and the `TextFieldValue` overload rejects it outright, because the Material input owns its text state and has no caret to hand over. `onSearch` reports the keyboard's search action; focus is dropped first either way.

`SearchOutlined` is the search box drawn as an ordinary outlined field instead, fully rounded. Take it where a filled pill would disappear into the surface behind it, or where the rest of the screen is outlined; every parameter applies to it, and the `TextFieldValue` overload accepts it.

`trailingContent` replaces the whole trailing slot with a row, for the field that ends in more than one action, such as a search box carrying a filter and a clear button. `errorText` marks the error state and replaces `supportingText` in one parameter, so a message and the state it describes cannot drift apart. `trailingIcon` with `onTrailingIconClick` becomes a `GeneralButton`, so a clear or reveal action keeps the toolkit's feedback. `ga4Event` is logged when the field gains focus, since a field is not a button, and a per-keystroke event is not an interaction.

`GeneralTextFieldMarkdown` turns the field into a Markdown editor:

- `Highlight` styles the syntax as it is typed. The transformation is length-preserving, so offsets stay identity-mapped and the markers stay visible, selectable and editable. A Markdown *renderer* cannot do this job, because the field is an editor.
- `Editor` adds the formatting bar underneath (bold, italic, inline code, code fences, bulleted and numbered lists, quotes and links) which edits the Markdown source and places the caret between the markers it inserts. The bar is cut and filled to match the style above it, so field and bar read as one block; a grouped field hands the bottom corners of its `shape` to the bar.

Either mode replaces `visualTransformation`, since the field draws the source itself. `onMarkdownFormat` reports which action was used, as a `MarkdownFormatAction` (in `models/markdown`) whose `analyticsName` is a stable identity for hosts that log them. `MarkdownFormattingTransformer` (in `transformers`), the source edits behind the bar, is plain string transformation and unit tested without a Compose runtime.

## Top app bars

`MainTopAppBar` holds a title that crossfades when the destination changes, a navigation icon, the host-supplied Support overflow and the destination's `actions` slot. `centerTitle` picks the Material bar underneath it. Off, the default, keeps the small top app bar the toolkit has always rendered; on, it becomes a centre-aligned one. It is a parameter rather than a second composable because nothing else about the bar changes with it. `title` falls back to the app name.

A screen of the shell searches in `ShellTopAppBar`, whose title slot takes a `TopBarSearch`. `SearchFilterAction` is the ready-made toggle for a filter inside a search field: tonal while the filter is applied, text while it is not, so an applied sort reads as applied without a second surface announcing it. A filter that only applies to some of a screen's content passes `visible`, and the toggle animates itself in and out.

`MoreOptionsMenu`, in `views/dropdowns`, is the "More options" button every app bar of the Toolkit uses, with the menu it opens.

### App bar transitions between tabs

The shell (see [`:library:shell`](../../shell/README.md)) moves between tabs with one `ShellTopAppBar`, but its style can change under it: a tab with a `TabSearch` is always drawn as a small bar, and `ShellTopAppBar` draws each style with a different Material composable. These rules keep that change invisible. Each has regressed before, so keep them when changing the bar.

- **The bar's slots move, they are not rebuilt.** `ShellTopAppBar` passes its title, menu button and actions through `movableContentOf`, so a style change carries them into the new Material bar with their state. Rebuilt, the menu button and actions replayed their `AnimatedIconButtonDirection` entrance and slid out and back in on every tab switch (System monitor to Dashboard). `ShellTopAppBarTest` covers this.
- **A search field and a title swap at once.** The field fills the bar while a centred title's slot shrinks around its text, so an animated exit drew the field cut in half as the slot narrowed (App Manager to System monitor). The newcomer fades in and the outgoing one leaves at once. Between two tabs with search, the field is kept, not swapped, so its text and focus stay.
- **A destination's actions are held to the end of the row, centred vertically.** They cross-fade in an `AnimatedContent` whose size follows them. At the default top start alignment, an action entering an empty row grew from the corner and slid right and down into place (the App Manager sort toggle).

## Page frame

`views/shell` holds what a page of the shell is drawn in. `ShellHost` in `:library:shell` wraps every page registered with a title in `PageScaffold`: a `ShellTopAppBar` with a back button that closes the page through the navigator, and a body under it. Pages that need something under their app bar, such as tabs, call `PageScaffold` themselves.

- **The style is the page's, the size the window's.** A page declares its `TopBarStyle`; a large bar becomes a small one on a window too short for it, and inside a list-detail pane the frame draws no bar at all, because the scene draws one across both panes. `LocalTopBarStyleOverride` lets the developer options try one style across the app.
- **What sits under the bar changes colour with it.** A tab row flush under the app bar passes `containerColor = topBarContainerColor()`, so the bar and the tabs tint together as content scrolls under them, blending as a large bar collapses. `PageScaffold` and the shell's tabs provide the bar's tint through `LocalTopBarTint`; elsewhere, and beside a tinted rail, where the bar is see-through, it is the bar's resting colour.
- **A bar can stay static.** `PageScaffold(topBarScrollMode = TopBarScrollMode.Static)` keeps the bar expanded and visible, without scroll tint or frame tint, whatever the hide-on-scroll setting. The default follows `LocalTopBarScrollMode`, which the destination sets; the content, the buttons and an article's reading progress still follow the scroll.
- **Extended buttons fold on scroll,** including the scroll a collapsing or hiding bar takes before the content moves, so they fold on a page too short to scroll far. A scaffold of its own attaches its bar's connection through `FabScrollBehavior.observing`.
- **The bar can hide on scroll.** With `LocalHideTopBarOnScroll`, which the shell sets from its settings, the bar slides away as content scrolls down and returns as soon as it scrolls up, whatever its style; a large bar collapses first. `HideOnScrollTopBar` lays the bar out less the part `TopBarHideState` has slid away, which reaches all of it, from under the status bar too, and a scaffold of your own attaches the state's `nestedScrollConnection` after the bar's own scroll behaviour.
- **A screen can turn the bar into an article bar.** `PageScaffold` holds an `ArticleTopBarHost` that the screen inside declares into with `ScaffoldArticleTopBar` from `:library:navigation`; inside a list-detail pane it passes the scene's host through instead. `ShellTopAppBar` takes the host as `article`: while one is declared it draws a large style small, shows the article's compact title instead of the page's, and draws the reading progress over its bottom edge. `TopBarStyle.forArticle(host)` gives the style it draws, for a scaffold of your own. See [Article app bar](../../navigation/README.md#article-app-bar).
- **Beside a rail or permanent drawer, the page it opened is a tab.** When `isTopLevelPage` says the navigation opened this page, the frame draws a small bar without a back button and, over a tinted frame, the tab's content card. Back still closes it.
- **The content colour is set.** The frame provides `onBackground` as `LocalContentColor`, so text in a page follows the theme even where no Material `Surface` sets it.
- **Content is edge to edge at the bottom.** The body reaches behind the system navigation bar and, on tabs, the bottom bar, banner and player. What covers it arrives as `LocalContentPadding`, so a list adds `contentPadding()` to its own padding and scrolls under the bars instead of stopping above them.
- **Top app bar back and dialog close buttons use `GeneralButtonStyle.Tonal` with `ButtonMeasurements.Small`,** rendered through `GeneralButton` (or `AnimatedIconButtonDirection` where directional visibility or icon crossfading is needed) using native Material 3 Expressive small filled tonal icon button proportions (`40 dp` visible circle and `24 dp` icon inside a `48 dp` interactive touch target) with `MaterialTheme.colorScheme.surfaceContainerHighest` containers (paired with `onSurface` icons by `GeneralButton`). Drawer menu buttons and trailing top app bar action buttons default to standard icon buttons (`GeneralButtonStyle.Text`) with `ButtonMeasurements.Small`, while callers can pass `GeneralButtonStyle.Tonal` or another style override when needed. Large collapsing bars render through Material 3 `TwoRowsTopAppBar` with `displaySmallEmphasized` expanded titles and `titleLargeEmphasized` collapsed titles.
- **The scaffolds show the snackbars.** `PageScaffold` and the shell's tab scaffold each draw one host above their bars, buttons and the system bars, and provide it to the screen inside as `LocalScaffoldSnackbars` (a `ScaffoldSnackbars`) and `LocalPageSnackbarHostState`. A screen shows a message with `rememberScaffoldSnackbars()`: `post(...)` from a click handler, or `show(...)` from a coroutine, with the `MessageSnackbarStyle.Normal` or `Error` look, an action (`actionLabel`, `onAction`), a close button, an icon, its own `MessageSnackbarColors`, or its own drawing through `content`. A view model's messages go through `MessageHost(viewModel)`, which uses the scaffold's host by default and calls `onAction` when a message's action is performed. It draws a host of its own only when given a different one, so a screen never shows two (`drawHost` overrides that). An app's own messages, such as those of its activity's view model, go to the host it hands `ShellHost(snackbarHostState)`, shown by the tabs' scaffold. `DefaultSnackbarHost` draws every snackbar with `MessageSnackbar` unless its visuals supply `content`. `MessageSnackbarDefaults.colors(style)` in `ui.styles.snackbar` exposes the Material colors used by each style.
- `ContentWidthBox` centres content no wider than the layout policy's maximum width, and `PanePlaceholder` and `ListPlaceholder` fill a detail pane nothing is open in.

## Floating action buttons

A screen's floating action buttons are described, and the Toolkit's scaffolds draw them: a column at the bottom end, the last button in the corner, each with the Toolkit's click sound, haptic, press bounce and animated icon, scaling in and out on its own.

A screen hands its buttons to the scaffold around it, so a screen that draws its own `PageScaffold` declares them inside it: `PageScaffold { ScreenHost(fabs = ...) { ... } }`. A `ScreenHost` wrapped around the page sends its buttons and messages past it, and they never show.

```kotlin
ScaffoldFabs(
    listOf(
        ToolkitFab(IconSource.Vector(Icons.Outlined.Search), onClick = ::search, contentDescription = searchLabel, size = FabSize.Small, color = FabColor.Secondary),
        ToolkitFab(IconSource.Vector(Icons.Outlined.Add), onClick = ::add, label = newLabel),
    ),
)
```

- `ToolkitFab` takes an icon, an action and, for an extended button, a label; a `FabSize` (small, regular, medium, large, for plain and extended buttons alike), a `FabColor` (the primary, secondary or tertiary container, or a raised surface), and `expanded` and `visible`.
- **From the graph:** `fabs = { listOf(...) }` on a tab, child or page, read in composition.
- **From the screen:** `ScaffoldFabs(listOf(...))`, for buttons that depend on the screen's own state. They leave with the screen. `PageScaffold` and the shell's tab scaffold each keep a `FabHost` for the screen inside; outside a Toolkit scaffold `ScaffoldFabs` draws nothing.
- **Directly:** `PageScaffold(fabs = ...)`, or `ToolkitFabColumn` in a scaffold of your own.
- **They fold while the content scrolls.** The Toolkit's scaffolds attach a `FabScrollBehavior` to their content: extended buttons fold to their icon while it scrolls down and unfold as soon as it scrolls back, and a new tab or page starts unfolded. A button's own `expanded` still applies. In a scaffold of your own, attach `rememberFabScrollBehavior().nestedScrollConnection` and pass its `expanded` to `ToolkitFabColumn`.

## Screen state

The `screen` package is how a screen holds and shows its state. `:library:feature:about` is the first feature on it and the reference for the rest.

```kotlin
data class AboutUiState(val items: Loadable<ImmutableList<AboutItem>> = Loadable.Loading)

class AboutViewModel(/* ... */) : LoggedScreenViewModel<AboutUiState, AboutEvent>(
    initialState = AboutUiState(), telemetryRepository = telemetryRepository,
    screenName = "About", viewModelName = "AboutViewModel",
) {
    override fun handleEvent(event: AboutEvent) { /* ... */ }

    private fun load() = launchReport(
        action = "loadAboutInfo",
        onError = { setState { copy(items = Loadable.Failed(failedText)) } },
    ) {
        setState { copy(items = Loadable.Ready(repository.getAboutInfo().toAboutItems())) }
    }
}

// AboutScreen, stateful: ViewModel, the screen's boundary, navigation.
val state by viewModel.state.collectAsStateWithLifecycle()
ScreenHost(screen = ABOUT_SCREEN, status = state.items, viewModel = viewModel) {
    AboutScreenContent(state, onEvent = viewModel::onEvent, onOpenLicenses = { navigator.navigate(LicensesScreen) })
}

// AboutScreenContent, stateless and previewable: renders the state, reports through callbacks.
ScreenStateHandler(state.items, contentPadding = padding, onRetry = { onEvent(AboutEvent.Load) }) { ready ->
    AboutList(ready.value)
}
```

The file tree, templates and migration guidance are in the [App Toolkit skill](../../../.agents/skills/first-party/app-toolkit/SKILL.md).

- **The state is the feature's own type.** Content that is there from the start needs no status. Content that loads gets a `Loadable` field, and nothing makes it start at `Loading`: a screen that shows nothing until its content arrives starts at `Empty` and goes straight to `Ready`.
- **`Loadable.Ready` can be `refreshing` or `stale`,** for a newer copy loading behind the shown one or a saved copy shown offline, without a case of its own.
- **Other statuses** are a sealed type the feature declares. Implementing `TrackedStatus` gives them a `trackingLabel` like `Loadable`'s `loading`, `success`, `no_data` and `error`. `ScreenHost` sends `screen_state` only for the labels worth counting, `error` and `no_data`, once per visit until the state changes; a status of its own opts in by overriding `isReported`.
- **Messages** go through `showMessage(UiMessage(...))` and `MessageHost`, which shows them one at a time and removes each once it has left. A screen needs no dismiss event.
- **Job helpers** pair with launches such as `launchReport`. Assign the result back to the stored job. `ifIsActive { ... }` keeps the active job and launches only when the job is absent or inactive. `restart { ... }` cancels the previous job and starts new work.
- **`LoggedScreenViewModel`** logs `vm_init` and `vm_event` breadcrumbs itself; `launchReport`, `collectReport` and `observeReport` take the same arguments and log a `vm_op_start` breadcrumb and, on failure, a `vm_op_error` breadcrumb and a Crashlytics report before calling `onError`. These are crash diagnostics: none of them is a GA4 event. `observeReport` logs a start each time the screen comes back after five seconds away, and its tests subscribe first with `collectInBackground(viewModel.state)` from `:library:core:testing`. `catchReport` reports a failure of a flow that keeps going, and hands it to a block that can emit a fallback. The messages, keys and events are fixed, because dashboards and Crashlytics filters read them.
- **Failures are mapped in `mappers` and `constants`.** The data layer throws `NetworkException`, `StorageException` or a feature's own exception. In `onError`, `toFailed(fallback)` builds the `Loadable.Failed` and `toErrorMessage(fallback)` the error `UiMessage`. Both use `toUiText`, which gives every screen the same text for the failures a user can act on (offline, timeout, busy server, full storage) and the screen's own `fallback` for the rest, bugs included. A screen with failures of its own maps them first and passes the rest on.
- **A retry in a snackbar** comes from `toErrorMessage(fallback, retryable = error.isRetryable)`, which labels the action with `R.string.try_again`. The screen's `onMessageAction` checks `message.isRetry` and sends the event that runs the operation again, so the ViewModel and the screen share one definition of the retry action.
- **Floating action buttons follow the state** through `ScreenHost(fabs = ...)`, declared once for the screen rather than inside the cases of a `StateContent`.
- **There is no action stream.** One-off effects such as navigation are added with the first screen that needs them; messages, the common case, are state.

## Screen visits

`ScreenHost(screen, status, viewModel, onMessageAction) { content }` is every screen's boundary, the only screen tracking a screen calls. It reports visits, reports the status, and hosts the ViewModel's messages. It adds no layout, renders no `Loadable` (each section goes through `ScreenStateHandler` inside `content`), owns no navigation and injects nothing. A static screen passes no `status` and no `viewModel`; a screen with several loading sections passes the one that says how the screen is doing, or a `TrackedStatus` of its own. `TrackedScreen`, the stable name and class, is in `:library:core:common`'s `telemetry.models`, so an analytics contract module needs no UI dependency.

- **A visit starts when the screen is visible and active,** when its `LocalLifecycleOwner` reaches `RESUMED`. Navigation 3 caps each scene's lifecycle at `STARTED` until its transition settles and while an overlay covers it, and the shell's tabs inherit the pages' cap, so a screen that only animates, is kept for a back gesture or sits under an overlay is not reported. A cancelled back gesture or a dismissed overlay returns to the same visit.
- **A visit ends when the screen leaves composition or the app is stopped.** Switching tabs, a page over the shell, popping and backgrounding all end it; the next `RESUMED` is a new visit. Both panes of a list-detail scene are separate destinations and report separately.
- **A configuration change keeps the visit; process death does not.** The visit lives in a small holder in the destination's `ViewModelStoreOwner`, which survives rotation and not process death. Outside a destination it falls back to the activity's store, and in a preview to the composition.
- **The visit also times the screen's entrance.** Elements with `animateVisibility`, Toolkit components and `animatedItems` wait until the screen settles, then cascade in. It settles when it is `RESUMED`, or before that, while it is `STARTED`, once its `LocalEntranceCue` is reached: the shell reaches it 60% into the transition bringing a page or tab in, so content arrives as the screen lands instead of after a blank half-second. After its first resume only resuming settles it, so nothing starts entering under an overlay.
- **The loading content hands over to the entrance.** A `ScreenStateHandler` showing its loading case keeps it while the screen has not settled, so a result that arrives during the transition waits behind it and the loading fades as the result's elements enter. A slow result replaces it as soon as it arrives. Put a screen's loading in `onLoading` or the app's `ScreenStates`, not beside the handler, to get this. A screen opened anew enters again; going back to it does not, unless `LocalEntranceReplay` is `EveryVisit`. `FirstVisit` remembers each screen opened while the app runs, by its `TrackedScreen`, and plays only its first copy. A configuration change keeps the current entrance.
- **`screen_state`** is reported at the start of each visit and when the label changes, never twice in a row for the same label. The event and its `screen` and `state` parameters are unchanged.

## Internal implementations

- Component rendering, animation, snackbar orchestration, and default state-handler behavior.

## Current risks

The theme pickers and theme-mode previews serve two features (theme settings and onboarding), so they live in this generic core module.

Ad rendering moved to [`:library:integration:ads`](../../integration/ads/README.md). Do not add ad code back here: a screen in this module that needs an ad takes it through a contract such as `NoDataAdContent`.

## Migration notes

### Ad code moved to `:library:integration:ads`

The ad views, models, exceptions and helpers left this module, and `NoDataScreen` shows its ad through `NoDataAdContent`. `GroupedGrid` lost its unused `adUnitId` parameter and its ad row. The ad surface safeguards are recorded in [`:library:integration:ads`](../../integration/ads/README.md#ad-surfaces-must-fail-closed-and-remain-host-styleable).

## Baseline Profiles

The AAR ships a saved fallback profile for the reusable screen contracts and shell components. See the [generator runbook](../../../sample/baselineprofile/README.md) for ownership checks and release verification.
