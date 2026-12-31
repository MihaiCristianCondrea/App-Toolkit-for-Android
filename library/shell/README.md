# `:library:shell` Logic Graph

## Purpose

Hosts an app's `ShellGraph` in its one activity: `ShellHost` draws every tab, page, bar, rail, drawer and transition the graph describes. It is the chrome around the navigation core of [`:library:navigation`](../navigation/README.md), drawn with the Toolkit's own components.

## Owns

- `ShellHost`: the settings store, layout, motion, navigator and the outer display.
- Deciding the start: the developer override, then the app's `resolveStart` or `start`, then the graph's own, awaited together with the settings before anything is drawn (`onReady`).
- Delivering intents: the launch intent once, and every later one from `onNewIntent`, through the graph's deep links to the navigator.
- Reporting the destination on top (`onDestinationChanged`).
- The analytics every app gets, in `ui/analytics` (`ShellAnalytics`): `app_entry` with the `entry_point` of each intent whose origin is certain (launcher, notification, a deep link's own entry point; a notification by the extra in `ui/constants/AppEntryConstants`), and the appearance user properties (`theme_mode`, `dynamic_color`, `amoled_mode`, `palette`, `app_language`), set again whenever they change. A drawer entry's `analyticsEvent` is sent when it is tapped. See [the analytics reference](../../docs/analytics/app-toolkit-analytics.md).
- The snackbars: the tabs' scaffold draws them above the bottom bar, the banner, the player and the floating action buttons, and gives the tab screens `rememberScaffoldSnackbars()`. The host is the one passed as `ShellHost(snackbarHostState)`, so the app can show its own messages there.
- The floating action buttons: above the bottom bar, the banner and the mini player on tabs and children, in the page frame on pages. A destination's `fab` slot and its `fabs` list come from the graph; a screen adds its own with `ScaffoldFabs`, through a `FabHost` the shell keeps per tab screen. The described ones are drawn as one `ToolkitFabColumn`.
- The article app bar of the tabs: a tab screen declares one with `ScaffoldArticleTopBar` through an `ArticleTopBarHost` the shell keeps per tab screen entry, dropped with the entry, and the tabs' app bar draws the host of the screen on top. Beside its list, that is the detail, as for the title. See [Article app bar](../navigation/README.md#article-app-bar).
- The frame (`ShellFrame`): beside a rail, an expanded rail or a permanent drawer, the navigation is drawn around the displays, so pages open next to it. See [Pages beside the navigation](#pages-beside-the-navigation).
- The chrome, in `ui/views/chrome`: app bar (with the search field of searchable tabs and the overflow menu), navigation bar, rail, expanded rail, modal and permanent drawers with the app's header, banner slot, docked on the bottom navigation bar and nowhere else, docked player, and the inner display. `ShellChromeController` (in `ui.models`) and `LocalShellChrome` (in `ui.compositions`) let a page's own frame open the navigation: a screen reads `LocalShellChrome.current`, shows a menu button when `showsMenuButton` is true and calls `openNavigation()` from it. The shell creates the controller; an app cannot construct one.
- Shared `CompositionLocal` contracts, in `ui.compositions` (one file each): `LocalShellChrome`, `LocalShellFrame`, `LocalShellSnackbarHost`, `LocalShellPreferences`, and `LocalShellSettings`.
- The shell's developer overrides: `ShellSettings` and its enums in `ui/models`, repositories in `data/repositories`, `ShellPreferencesDataSource`, `DefaultShellPreferencesDataSource`, and the DataStore delegate in `data/local`, and the persisted store name and preference keys in `data/constants`.
- An app's defaults for the Toolkit: `AppToolkitDefaults` and `appToolkitDefaults { }` in `ui/models`, `AppToolkitDefaultsBuilder`, `ShellDefaultsBuilder`, and `NavigationDefaultsBuilder` in `ui/builders`, and `AppToolkitDefaultsDsl` in `ui/dsl`.
- The strings the chrome adds: open, expand and collapse navigation, and dismiss player.

## Does not own

- The navigation model, scenes and motion, owned by [`:library:navigation`](../navigation/README.md).
- The page frame, app bar, content padding and width, owned by [`:library:core:ui`](../core/ui/README.md).
- The theme. The app wraps `ShellHost` in `AppTheme`; theme mode and dynamic colour stay in [`:library:feature:theme`](../feature/theme/README.md).
- The screens that change its settings. Every override is offered by the developer options page of [`:library:feature:developer`](../feature/developer/README.md). The person's own preferences that reach the shell, the bottom bar labels and the startup page, are display settings of [`:library:feature:display`](../feature/display/README.md), kept in the common store and read through `LocalShowBottomBarLabels` and the app's `resolveStart`.
- The Toolkit's pages and `toolkitGraph { }`, owned by [`:library:apptoolkit`](../apptoolkit/README.md).

## Depends on

- [`:library:navigation`](../navigation/README.md) and [`:library:core:ui`](../core/ui/README.md), both as `api`: an app writes its graph and pages against them.
- [`:library:core:datastore`](../core/datastore/README.md) and [`:library:core:common`](../core/common/README.md), as `implementation`, for `storageCall`, `asStorageFlow` and `StorageException` in the settings store.
- DataStore Preferences, for the shell's settings store.
- `LocalShowBottomBarLabels`, read for the navigation bar's labels. It is owned by [`:library:core:designsystem`](../core/designsystem/README.md) and provided by `AppTheme`.
- `AppToolkitDefaultsBuilder`, in `ui/builders`, is the receiver of `appToolkitDefaults { }`; the shell owns it and the app calls it.

## Used by

- [`:library:feature:developer`](../feature/developer/README.md), which reads and writes the settings.
- [`:library:apptoolkit`](../apptoolkit/README.md), which exposes it as `api`, and through it every app built on the Toolkit.

## Flow chart

```mermaid
flowchart TD
    App[Activity: setContent] --> Theme[AppTheme]
    Theme --> Host[ShellHost]
    Host --> Prefs[ShellPreferencesRepository]
    Prefs --> Store[DefaultShellPreferencesRepository]
    Store --> DataSource[DefaultShellPreferencesDataSource]
    Host --> Start[resolveStart, then onReady]
    Host --> Links[New intents buffered, then DeepLinks]
    Links --> Outer
    Host --> Outer[Outer ShellNavDisplay: shell and pages]
    Outer -->|ShellHomeScreen| Chrome[ShellChrome]
    Chrome --> Layout{Window width}
    Layout --> Bar[Bottom bar + modal drawer]
    Layout --> Rail[Rail, modal when opened]
    Layout --> Expanded[Expanded rail]
    Layout --> Drawer[Permanent drawer]
    Chrome --> Inner[Inner ShellNavDisplay: tabs]
    Chrome --> Bottom[Banner, player and FAB, above the system bar]
```

## Using it

```kotlin
setContent {
    AppTheme {
        ShellHost(
            graph = graph,                // from toolkitGraph { } or shellGraph { }
            resolveStart = { startKeyFor(dataStore.startupPage.first()) },
            onReady = { keepSplashVisible = false },
            onDestinationChanged = { key -> analytics.screen(key) },
        )
    }
}
```

### App defaults

An app declares how it behaves out of the box once, and gives each half to the place that uses it:

```kotlin
val defaults = appToolkitDefaults {
    shell {
        backEdgeStyle = BackEdgeStyle.FollowFinger
        navigationTint = NavigationTint.OnScroll
    }
    navigation {
        pageTopBarStyle = TopBarStyle.LargeCollapsed
        layoutPolicy = ShellLayoutPolicy(permanentDrawerFrom = 1200.dp)
    }
}

val graph = toolkitGraph(appTitle = R.string.app_name, defaults = defaults.navigation) { ... }
ShellHost(graph = graph, defaults = defaults.shell)
```

Each shell setting resolves as the saved developer option, then the app's default, then the Toolkit's. A destination's own `topBar` wins over `NavigationDefaults`; only the developer options' top bar override replaces it. With a custom `preferences`, the store's own `defaults` apply and `ShellHost`'s are not used.

The activity is declared `launchMode="singleTop"` or `singleTask`, so intents that arrive while it runs reach `onNewIntent` and the shell instead of a second activity.

### Apps with one main screen

Keep the main screen registered as a tab, then opt in at the host:

```kotlin
ShellHost(
    graph = graph,
    layoutPolicy = ShellLayoutPolicy(hideSingleTabBottomBar = true),
)
```

With exactly one tab, the phone keeps its app bar, menu and modal drawer but omits the bottom navigation bar and its docked banner. The tab still appears in the rail, expanded rail and permanent drawer. Floating action buttons, snackbars, pages, back navigation and the player keep their existing hosts. Adding a second tab restores the bar and banner automatically.

The flag defaults to `false`, preserving existing hosts. It counts tabs, not settings, child pages or onboarding screens, and still applies when developer options force the bottom bar layout or select the short bar. Bottom bar developer options are omitted while the single tab bar is hidden.

## Destination app bar scrolling

A destination's `topBarScrollMode` changes how the shell's own bar answers scrolling, without replacing its scaffold or putting a bar inside the destination's content. `TopBarScrollMode.Default` keeps the collapse, tint and hide settings. `TopBarScrollMode.Static` keeps the bar expanded and visible and the navigation's frame untinted by scrolling; the bottom bar and the content keep their own scrolling. The mode reaches pages the shell frames, pages with a `PageScaffold` of their own and each pane of a list-detail scene.

## App bar transitions between tabs

The shell keeps one app bar across tab switches. `ShellTopAppBar` lives in [`:library:core:ui`](../core/ui/README.md#app-bar-transitions-between-tabs), together with the rules that keep a style change under it invisible and the `ShellTopAppBarTest` that covers them. Keep the bar's slots, its search and title swap, and the held-to-the-end actions row of `ShellChrome` in step with those rules.

## Pages beside the navigation

Below the rail's width the chrome is part of the shell's own screen: a bottom bar and a modal drawer, which a page covers like an activity would. From the rail's width up, the navigation stays on screen, and `ShellHost` draws it itself, around the displays:

- **A page opens in the space next to the navigation**, and moves, and answers the back gesture, there. The rail or drawer never moves, and no page is drawn over it. During the gesture the page underneath waits in its own place instead of beside the window; see [Predictive back beside the navigation](../navigation/README.md#beside-a-rail-or-a-permanent-drawer).
- **The navigation shows where you are.** The drawer entry whose page is open is marked, and so is it while pages opened from that page stack above it; no tab is marked while a page is open. A page with an entry of its own is marked however it was opened, so Help opened from Settings moves the mark to Help. In a window too short for every entry, the rail or drawer scrolls to the marked one.
- **The navigation replaces, it does not stack.** A tab closes the open pages and shows the tab; another entry swaps the open pages for its own. Its page already open alone, an entry does nothing.
- **The page it opened looks like a tab.** The page an entry opened stands in for a tab, so it gets the tab's small app bar with no back button and, when the navigation and the app bar share a colour, the tab's rounded content card over that colour. A page opened from it looks the same when the navigation has an entry for it: Help opened from Settings gets the tab's bar and no back button, as from the rail, and system back returns to Settings. Any other page keeps its back button, and so does every page on a phone held upright, where there is no navigation beside it. `ShellNavigator.takesTabPlace` and `pageInTabPlace` hold this rule. `ShellFrame` provides `LocalBesideNavigation` for this, and `PageScaffold` and the list-detail scene read it through `isTopLevelPage`. A page keeps that look while another entry replaces it and it animates out, so it never grows a back button on the way.
- **The tabs and those pages swap in place.** Nothing moves between them (`TabTransitions.inPlace()`), whatever the tab transition: the navigation and the app bar's place are already on screen, so the page does not slide in like a new window. Only the one on top fades, over one that stays opaque: an opening page fades in over the old, a closing one fades out over the tabs, so the display's backdrop never shows between them. Other pages opened from them still slide in, and back from it keeps the system's gesture.
- **Its start corners are square.** A page clips to the display's rounded corners, as a window does, but beside the navigation its start edge meets the rail or drawer rather than the screen's corners, so only its end corners follow the display.
- **The expanded rail starts collapsed,** and collapses again whenever the layout changes, as a rotation does. Within one layout it keeps what its button left it at.
- **Start screens stay whole-window.** Before the shell is entered there is no navigation, so a welcome or onboarding page covers the window at every width.

Every page over the shell opens this way, not only the drawer's, so moving between them is always one tap. The navigation keeps clear of the start edge's cutout and bars, and the space beside it consumes that inset, so a page does not pad it twice.

## Screenshot tests

`ShellScreenshotTest` draws the chrome under Robolectric and compares it with the reference images in `src/test/screenshots`: the phone, rail, expanded rail, landscape and desktop layouts, the modal drawer, the overflow menu, list-detail, edge to edge, the app bar's buttons mid-move, and frames of the predictive back gesture from either edge, over the whole window and beside the rail. They run with the unit tests.

```shell
./gradlew :library:shell:verifyRoborazziDebug   # fails when the chrome no longer matches
./gradlew :library:shell:recordRoborazziDebug   # rewrites the reference images after an intended change
```

The tests are JUnit 4, so this module adds the JUnit vintage engine beside JUnit 5. They start Koin with the theme and display repositories `AppTheme` reads, over `FakePreferencesDataStore`.

## Architectural decisions

- **Two displays.** The outer display holds the shell and its pages, the inner one the tabs, so each level has its own transition and its own predictive back while the chrome stays still. Beside a rail or permanent drawer both sit inside `ShellFrame`, next to the navigation, which therefore belongs to no entry and never moves with a page.
- **Toolkit components throughout.** Tab, rail and drawer icons are `AnimatedIcon`s with `bounceClick`, Compose's click sound and a haptic, so an animated vector plays on each click; the drawer header sizes the app's `IconSource` to the title's line height; the app bar's buttons are `AnimatedIconButtonDirection`s.
- **The app bar's buttons move, not pop.** The navigation button is one `AnimatedIconButtonDirection` whose glyph crossfades between the menu and the back arrow as a child opens and closes; the overflow button slides out to the end while a child covers its tab and back in after, turning a quarter while its menu is open. The menu has Material 3 Expressive's `largeIncreased` corners.
- **The player sits under the navigation.** In the bottom bar layout it lives inside the modal drawer's content, and in the rail layouts it is drawn before the modal rail, so opening either covers it. On a permanent drawer it docks beside the drawer. Swiping up or tapping the collapsed pill expands it, swiping down or pressing back on the expanded surface only collapses it to the dock, and when `ShellPlayer.onDismiss` is provided, swiping down on the collapsed pill (or invoking its accessibility dismiss action) translates and fades the pill without disturbing `PlayerExpansion` or the shell's bars before requesting the host to stop playback and clear its active player state.
- **The bottom bar's colour reaches the edge of the window.** With three-button navigation Android lays a pale layer under its buttons, which showed as a strip under the bar. The shell turns it off with `TransparentNavigationBarEffect` from `:library:core:ui` while the bar is on screen, and gives it back when the bar hides on scroll, the player covers it or a page opens.
- **Insets are cutout-safe.** App bars, content and the rail keep clear of the display cutout as well as the system bars, on whichever side it is.
- **Search lives in the app bar.** A tab declared with `TabSearch` gets a field in the app bar's title slot, which crossfades with the title in place. The query is kept per tab and cleared by back. Between two tabs that both search, the field stays and only its hint and query change.
- **Content keeps a readable width.** Tabs, children and pages are centred in a column no wider than `ShellLayoutPolicy.contentMaxWidth`, unless they declare `ContentWidth.Full`.
- **The app is named once.** Where the navigation shows the app's name (the permanent drawer's header or the expanded rail's), the app bar names the tab instead. Where it does not, the app bar names the app.
- **Content passes under the bottom chrome.** Tabs reach the bottom of the window, behind the bottom bar, the banner, the mini player and the system bar; their total height reaches the tabs as `LocalContentPadding`.
- **The bars can hide on scroll, the whole chrome together.** The bottom bar slides away as content scrolls down (`hideBottomBarOnScroll`), and so, with `hideTopBarOnScroll`, does the app bar, whatever its style: a large bar collapses first. Both return as soon as content scrolls up, and the floating action buttons fold. Material's `Scaffold` places the buttons above the bottom bar as it is laid out, and the hiding bar takes the navigation bar's inset with it, so the buttons rise by whatever part of that inset the bar no longer covers, rather than sitting over the gesture bar.
- **Both scaffolds are Material's.** The tabs' scaffold here and `PageScaffold` are Material 3 `Scaffold`s; the Toolkit supplies what goes in their slots.
- **Wide windows can frame the content.** Beside a rail or a permanent drawer, the navigation and the app bar can share one colour with the content in a card (`NavigationTint.Always`, the default), take it only once content scrolls (`OnScroll`), or keep Material's own behaviour (`None`). With `OnScroll`, the app bar on top drives the colour: the tab's, or that of the page the navigation opened beside it, list-detail pages included. Each joins through `FollowScrollWithFrameTint` in `:library:navigation`, and the tab's bar takes over again when the page leaves.
- **The banner shows on the bottom navigation bar only.** It docks there as a strip joined to the bar, and is absent unless the host registers `banner { }` in its graph. Beside a rail or a drawer there is no bar to dock on, so the app shows no banner. Native ads next to navigation can cause accidental clicks. The sample keeps its native ad in this slot disabled; hosts should review the [native ad placement warning and Google links](../integration/ads/README.md#placement-warning-and-explicit-opt-in) before placing an ad here.
- **Navigating recomposes what changed.** The chrome keeps its callbacks and the `LocalShellChrome` controller across recompositions: that local is static, so a new controller would recompose every tab screen under it on each navigation. Animated values (the frame tint, the player's expansion) are read where they are drawn or through `derivedStateOf`, so an animation does not recompose the chrome on each frame.
- **The shell stands down under a page.** While a page is open, even one still opening, the tabs' display, the drawer and the search field leave back to the page.
- **One activity.** The launch intent and every later one are turned into keys by the graph's deep links, so app shortcuts, notifications, widgets and system entry points open destinations. The launch intent is handled once, not again after rotation or process death, since the restored stacks already hold it. Work that needs the activity (a permission request, a consent form, a review or update flow, a purchase) is done from the page, through `LocalActivity.current`. The exception is a screen another app opens over itself, where back must return to that app: that activity draws its one page without the shell, as `PermissionsActivity` in `:library:feature:permissions` does for Android's permission manager.
- **The start is decided before the first frame.** `resolveStart` may read stored state and is awaited with the settings; `onReady` then tells the activity it can drop its splash screen. The decision is saved, so a recreated activity draws at once instead of deciding again; its navigator restores its own stack. New intents received while the settings or the start load are kept and opened once the navigator exists.
- **The shell keeps its own store.** Its settings are developer overrides of the shell, so they live in a DataStore of their own rather than in `:library:core:datastore`; that also keeps the datastore module free of navigation types. Every value is a developer option, and `resetDeveloperOptions()` removes all of them, leaving the shell as the app declares it. The person's preferences, such as the navigation labels, live in the common store and are not touched. `ShellHost(preferences = ...)` takes any `ShellPreferencesRepository`, and tests pass an `InMemoryShellPreferencesRepository`.
- Shell settings reads, writes, updates and resets translate storage failures to `StorageException`. `ShellHost` falls back to `lastKnown` or `defaults` on storage read failures so launch still succeeds, and `resolveStart` falls back to `start` (or the graph's start) on `IOException` (including `StorageException`). Developer options reports read and write failures through the shared UI error messages.
- **The store keeps choices, not values.** A setting someone chose is saved even when it equals the current default, and a setting nobody chose is not saved at all. A later release that changes the app's defaults therefore reaches the people who never chose, and leaves alone the ones who did. Before 3.0.0-pre25 a choice equal to the Toolkit's default was not saved, so those people follow the app's defaults now.
- **Capabilities are computed once.** `ShellHost` builds `ShellCapabilities` from the graph and `layoutPolicy`, maps them to `ShellCapabilitiesUiModel`, and provides that model through `LocalShellCapabilities`.
- **A tab is selected only while it shows.** No navigation item is highlighted while a child covers its tab.
- **Short windows get small bars.** A large app bar becomes a small one below `ShellLayoutPolicy.largeTopBarFrom`, such as a phone in landscape.

## Public contracts

- `ShellHost(graph, modifier, start, resolveStart, preferences, defaults, onReady, onDestinationChanged, layoutPolicy, snackbarHostState)`. `layoutPolicy` defaults to the graph's `NavigationDefaults.layoutPolicy`. `modifier` applies to the root of the shell, around the frame, the pages and the snackbars. `preferences` should be a remembered instance. `snackbarHostState` is where the tabs' scaffold shows snackbars; pass one to show the app's own messages there. `onReady` is called once for each activity instance, so again after a recreation.
- `AppToolkitDefaults` and `appToolkitDefaults { }` (`ui/models`), `AppToolkitDefaultsBuilder`, `ShellDefaultsBuilder`, and `NavigationDefaultsBuilder` (`ui/builders`), and `AppToolkitDefaultsDsl` (`ui/dsl`).
- `ShellChromeController` and `LocalShellChrome`.
- `ShellSettings` and its enums (`ui/models`), `ShellPreferencesRepository` and its `defaults`, `ShellPreferencesRepository(context, defaults)` (which reuses one `DefaultShellPreferencesRepository` backed by `DefaultShellPreferencesDataSource` for the same store and defaults), `InMemoryShellPreferencesRepository`, `LocalShellPreferences` and `LocalShellSettings`. The DataStore's filename (`ShellDataStoreNames`) and key names (`ShellPreferenceKeys`) are persisted: renaming one resets that option on update.

## Current risks

- The inner display is inside a `Scaffold`, so anything that must handle back ahead of it has to use `ShellBackHandler`, not the activity's `BackHandler`.
- A deep link is the app's own parsing of outside input: `keyFor` drops keys the graph does not register, but a matcher must still validate the ids it reads before building a key from them.
- `resolveStart` runs before the first frame: it should read, not compute, or the splash screen stays up for as long as it takes.

## Baseline Profiles

The AAR ships a saved fallback profile for shell chrome and navigation. See the [generator runbook](../../sample/baselineprofile/README.md) for ownership checks and release verification.
