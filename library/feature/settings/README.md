# `:library:feature:settings` Logic Graph

## Purpose

Draws the Toolkit's settings list and its search. The rows come from the app's
`SettingsLocalDataSource`, the searchable rows of every settings page come from the
`SettingsSearchDataSource`s registered in Koin, and one `SettingsRepository` reads both.

## Owns

- The screen's analytics identity in `ui/analytics`. The list and its search report nothing: the
  pages its rows open count their own visits, and a query is text the person typed.
- The data layer:
  - `SettingsLocalDataSource`, the contract an app implements to describe its root settings;
  - `SettingsSearchDataSource`, the contract a settings page implements to list its searchable rows;
  - `SettingsRepository` and `DefaultSettingsRepository`, which read the app's local data source and
    every registered search data source;
  - the models in `data/models`: `SettingsCatalog`, `SettingsCatalogCategory`,
    `SettingsCatalogEntry`, `SettingsText`, `SettingsSearchEntry` and `SettingsSearchContext`.
- `SettingsScreen`, `SettingsViewModel`, `SettingsUiState` (the `catalog` as a `Loadable`, the
  `query` and the search `results`), `SettingsEvent` (`Load`, `SetQuery`, `SetSearchEnvironment`),
  and the list's overflow menu (`SettingsMenuActions`, which opens Help and feedback).
- The UI models in `ui/models`: `SettingsConfig`, `SettingsCategory`, `SettingsPreference` and
  `SettingsPreferenceStyle`, with `ui/mappers/SettingsMappers.kt`, which resolves a catalog's text
  and pairs each row with the app's style and action handler.
- `SettingsScreenContent`, the stateless list with its loading, empty and failure states, and
  `SettingsList` in `ui/views`, the rows themselves.
- `settingsScreen(settings)`, the registration of the settings list as a list page.
- The search subfeature in `ui/features/search`: `SettingsSearchIndex`, its mappers, its models
  (`SettingsSearchResult`, `SettingsSearchEnvironment`) and the text transformer that ignores case
  and accents. See [Settings search](#settings-search).
- Localized labels and summaries for the rows most apps list (Notifications, Display, Security and
  privacy, Advanced and About), so every host names them identically.

## Does not own

- The generic preference composables (`SettingsPreferenceItem`, `PreferenceCategoryItem` and the
  rest), owned by [`:library:core:ui`](../../core/ui/README.md).
- The pages the rows open. Display, theme, privacy, advanced, diagnostics and about register their
  own keys; this module names them only through `:library:navigation`'s keys.
- Which rows an app lists, in what order, with which icons and actions: the app's local data
  source and settings screen decide.
- Each page's searchable rows: the page's own module declares them as a data source.
- Host identity strings, supplied as overridable defaults by `:library:core:common`.

## Depends on

- `:library:core:common`, `:library:core:ui`, and [`:library:navigation`](../../navigation/README.md)
  for shared state, Compose views, keys, the graph builder and `ShellCapabilities`.
- No other feature module. This module is a shared feature capability: other features depend on it
  to contribute search rows, and it depends on none of them.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `settingsScreen()` from
  `toolkitScreens()` and loads `settingsModule`, and through it every app built on the Toolkit.
- `:library:feature:about`, `:library:feature:advanced`, `:library:feature:display`,
  `:library:feature:privacy` and `:library:feature:theme`, which bind their search rows as
  `SettingsSearchDataSource`s, and `:library:feature:permissions`, which draws its catalogue with
  `SettingsConfig`.
- `:sample:feature:settings`, which provides the sample's `AppSettingsLocalDataSource` and its
  styled `AppSettingsScreen`.

## Flow chart

```mermaid
flowchart TD
    Local[App's SettingsLocalDataSource] --> Repo[SettingsRepository]
    Search["SettingsSearchDataSource (named, one per page)"] -->|getAll| Repo
    Repo --> VM[SettingsViewModel]
    VM -->|catalog, query, results| Screen[SettingsScreen]
    Screen -->|graph, capabilities, resources| VM
    Screen -->|styles and action handler| Config[SettingsConfig]
    Config --> Content[SettingsScreenContent]
    Screen -->|retry, logged as retry_load| VM
    Screen -->|row clicked| Action{onAction handled?}
    Action -->|yes| Done[App's own action]
    Action -->|no| Navigate[navigator.navigate: destination]
    Navigate --> Pages[Display, privacy, advanced, about... pages beside the list]
    Screen --> Menu[SettingsMenuActions] --> Help[HelpScreen]
```

## Using it

An app describes its root settings in a local data source, without icons or click handling:

```kotlin
class AppSettingsLocalDataSource : SettingsLocalDataSource {
    override suspend fun settingsCatalog() = SettingsCatalog(
        categories = listOf(
            SettingsCatalogCategory(
                entries = listOf(
                    SettingsCatalogEntry(
                        key = "notifications",
                        title = SettingsText.Resource(SettingsR.string.notifications),
                        destination = PrivacySettingsScreen,
                        action = "open_notification_settings",
                    ),
                    SettingsCatalogEntry(
                        key = "display",
                        title = SettingsText.Resource(SettingsR.string.display),
                        destination = DisplaySettingsScreen,
                    ),
                ),
            ),
        ),
    )
}

val appSettingsModule = module {
    single<SettingsLocalDataSource> { AppSettingsLocalDataSource() }
}
```

The screen reads the data source each time it is shown, so a summary built from current state,
`SettingsText.Plain("2 unread")` for example, stays current. `SettingsText.Resource` takes format
arguments for a summary built from a resource.

The icons, colors and actions belong to the UI. An app that wants them registers its own settings
screen before the Toolkit's pages are added:

```kotlin
toolkitGraph(appTitle = R.string.app_name) {
    settingsScreen { AppSettingsScreen() }
    // tabs and pages
}

@Composable
fun AppSettingsScreen() {
    val context = LocalContext.current
    SettingsScreen(
        preferenceStyles = mapOf(
            "notifications" to SettingsPreferenceStyle(icon = IconSource.Vector(Icons.Outlined.Notifications)),
        ),
        onAction = { action ->
            action == "open_notification_settings" && context.openAppNotificationSettings()
        },
    )
}
```

`onAction` returns whether it handled the click. When it did not, the row opens its destination,
so the notifications row falls back to the privacy page when the system page is missing.

## Settings search

The field above the rows searches two kinds of rows. Both come from `SettingsRepository`, and the
Toolkit indexes, matches, draws and opens them the same way.

### Rows of the root list: nothing to do

Every entry of the catalog your `SettingsLocalDataSource` returns is searchable by its title and
summary. A result reuses the root list's own row, with its style and action: the action runs
first, and the destination opens when the action does not handle the click.

### Rows of a page of your own: a data source

A row on a page the root list opens, or on a page it does not list at all, is only found when the
page declares it. Declare the page's rows in a `SettingsSearchDataSource` in the `data/local`
package of the feature that owns the page. The search never looks inside the page's Compose code.

```kotlin
internal class ReaderSettingsSearchDataSource : SettingsSearchDataSource {
    override fun searchEntries(context: SettingsSearchContext) = listOf(
        SettingsSearchEntry(R.string.font_size, R.string.reader_settings, ReaderSettingsScreen, R.string.font_size_summary),
        SettingsSearchEntry(R.string.line_spacing, R.string.reader_settings, ReaderSettingsScreen),
        SettingsSearchEntry(R.string.reader_theme, R.string.reader_settings, ReaderThemeScreen),
    )
}
```

- `title` is the row's own title.
- `section` is the page's title, shown under each result and searched with it.
- `destination` is where the result goes: the page that holds the row, or the page the row opens.
- `summary` is optional and searched with the title.
- Strings are resources, resolved in the locale the screen draws in. A language change rebuilds the
  index, so the search finds the new words.

The owning feature depends on `:library:feature:settings` with `implementation`. The settings
module is the one feature others may depend on; `checkModuleBoundaries` flags the dependency when
no source of the feature uses it.

### Binding it in Koin

Bind each data source as a `SettingsSearchDataSource` under a name of its own:

```kotlin
val readerModule = module {
    single<SettingsSearchDataSource>(named("reader")) { ReaderSettingsSearchDataSource() }
}
```

`settingsModule` builds `DefaultSettingsRepository` with `getAll<SettingsSearchDataSource>()`, so
every named binding is searched, in the order Koin lists them. Koin keeps only the last of two
bindings with the same name, or with no name, so two unnamed data sources would hide each other.
The Toolkit's pages bind theirs as `display`, `theme`, `privacy`, `about` and `advanced`; binding
one of those names in a module loaded after the Toolkit's replaces that page's rows. Rows with the
same title and destination appear once, the first data source's.

### Conditional rows

`searchEntries` receives a `SettingsSearchContext` whose `capabilities` are the app's
`ShellCapabilities`. The ViewModel maps the presentation model from `LocalShellCapabilities`
before it calls the repository. This gives search the same declared facts the page reads, such as `hasMultipleTabs`, `usesBottomNavigation` or
`hasAccessories`. Leave rows out with plain Kotlin, under the same conditions the page shows them:

```kotlin
override fun searchEntries(context: SettingsSearchContext) = buildList {
    add(SettingsSearchEntry(R.string.font_size, R.string.reader_settings, ReaderSettingsScreen))
    if (context.capabilities.hasMultipleTabs) {
        add(SettingsSearchEntry(R.string.start_tab, R.string.reader_settings, ReaderSettingsScreen))
    }
}
```

The best way to keep a page and its search rows the same is to derive both from one list, as the
display settings do: `displayRows(capabilities, startupDestinationCount)` in their data layer
decides the rows, the page draws them, and their data source lists them.

Capabilities describe the app as declared, not the window it is drawn in now and not the developer
options: an app whose policy shows a bottom bar on phones keeps its bottom bar rows on a tablet. A
condition that depends on state the page loads, such as an unlock, cannot be seen by the search;
leave such a row out, as the advanced page does with the developer options. The developer options
themselves are never searchable, since the page is reached only once unlocked.

### Destinations the graph does not register

Koin bindings are app-wide, while each activity builds its own graph, so a data source can name a
page an app leaves out of its graph. The data layer never sees the graph: the screen sends the
ViewModel `graph::contains` with its capabilities and resources, and the search never offers a
result that could only open such a page:

- a page's row whose destination the graph does not register is left out;
- a root row that only opens such a page is left out;
- a root row with an `action` keeps it, since the action may handle the click, but its result loses
  the unregistered fallback, so the click does nothing rather than fail when the action does not
  handle it. The root list itself is unchanged.

Each such row is logged as a warning under the `SettingsSearch` tag. To fail fast instead, check
your data sources in a unit test against the graph your app builds:

```kotlin
@Test
fun `every settings search result opens a registered page`() {
    val graph = appGraph()
    val context = SettingsSearchContext(capabilities = graph.toShellCapabilities(policy = appLayoutPolicy))
    val destinations = ReaderSettingsSearchDataSource().searchEntries(context).map { it.destination }
    assertEquals(emptyList(), destinations.filterNot(graph::contains))
}
```

## Architectural decisions

- **One repository for the list and its search.** `SettingsRepository` reads the app's root
  catalog and every page's search rows. There is no separate provider or repository for either:
  the app supplies root settings and pages contribute rows as local data sources, bound in Koin.
- **Metadata apart from UI.** The catalog says what a row says, where it goes and which action it
  names. Icons, colors, the action handler and navigation stay in the UI: `SettingsScreen` takes
  the app's styles and `onAction`, and maps the catalog to `SettingsConfig` in the locale it draws
  in.
- **A row carries a key, not a callback into another feature.** A destination is a `NavKey`; the
  list navigates to it, and the module that registers that key draws the page. The list therefore
  depends on no other feature, and an app can replace any page by registering the same key.
- **A list page.** `SettingsScreen` is registered with `PaneRole.List`, so on wide windows the
  category pages, registered as `PaneRole.Detail`, open beside it. Until one is, the detail side
  shows `SettingsDetailPlaceholder`: the settings illustration, the app's name and a Get help
  button that opens `HelpScreen`.
- **On `core.ui.screen`.** `SettingsViewModel` loads the catalog on each `Load`, which the screen
  sends each time the list is shown so a row's summary follows a change made on its page. Reloads
  while already `Loadable.Ready` refresh in place without flashing `Loadable.Loading`. A catalog
  with no category or no row is `Loadable.Empty` with "No settings found"; a data source that
  throws is `Loadable.Failed`, reported to telemetry. Categories with a non-blank title render a
  `PreferenceCategoryItem` heading; untitled categories render spacing.
- **The ViewModel owns the search.** The query lives in `SettingsUiState` and is saved in the
  ViewModel's `SavedStateHandle`. The index is built on the first non-blank query, not when the
  list opens, and is rebuilt when the catalog changes or the screen sends a new environment, such
  as after a locale change. `SettingsScreenContent` receives the query and the results and stays
  previewable; the index and its mappers are unit tested without Compose or Koin.
- **Pages declare their search rows.** The search does not read Compose UI and does not depend on
  any page: each page lists its rows as a data source, and the graph decides which of them can be
  opened. A result for an unregistered page is left out with a warning rather than a crash, the way
  `ShellGraph.keyFor` drops an intent's unregistered key.
- Layers follow ownership, as described in [the architecture rules](../../../.agents/skills/first-party/layered-tree-review/references/android-tree-rules.md).

## Public contracts

- `SettingsLocalDataSource`, `SettingsSearchDataSource`, `SettingsRepository`,
  `DefaultSettingsRepository` and the `data/models` types.
- `SettingsScreen(preferenceStyles, onAction)`, `SettingsList`, `SettingsViewModel`,
  `SettingsUiState`, `SettingsEvent`, `SettingsMenuActions`, `settingsScreen(settings)`,
  `settingsModule`, and the UI models `SettingsConfig`, `SettingsCategory`, `SettingsPreference`,
  `SettingsPreferenceStyle`, `SettingsSearchResult` and `SettingsSearchEnvironment`.
  `SettingsScreenContent`, the index and the mappers are internal.
- The label and summary strings listed under Owns.

## Current risks

- A row whose destination no module registers opens nothing visible from the list: the navigator
  keeps the key, but the graph has no page for it. The search leaves such a row out.
  `:sample:app`'s `AppGraphTest` checks the sample's rows.
