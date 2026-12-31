# `:library:feature:display` Logic Graph

## Purpose

Draws the display settings page: the person's own preferences. The dark theme and dynamic colors, bouncy buttons, the startup page, the navigation labels and the language, each only where it means something in the app. The shell's own variations are developer options, in [`:library:feature:developer`](../developer/README.md).

## Owns

- Feature event builders and their bounded keys in `ui/analytics`; the ViewModel reports them once a change is stored.
- `DisplaySettingsScreen`, `DisplaySettingsViewModel`, `DisplaySettingsUiState` (whose `settings` is a `Loadable` of `DisplaySettings`) and `DisplaySettingsEvent`.
- `DisplaySettingsScreenContent`, the stateless list with its loading and failure states.
- `DisplayRow`, `DisplayCategory` and `displayRows(capabilities, startup, sdkInt)`: which rows the page shows in this app, and under which heading.
- `StartupDestinations` and `StartupDestination` (`ui/models`), the typed list a host binds to say where the app can open: each route with its label.
- The language and startup selection dialogs, `SelectLanguageAlertDialog` and the internal `SelectStartupScreenAlertDialog`, which renders the host's destinations, with `DialogContentSizing` (`ui/models`) and `Modifier.dialogContentHeight` (`ui/views/modifiers`), which size the startup dialog's list.
- The page's rows, `DisplayRow` and `DisplayCategory` in `data/models`, and `displayRows` in `data/transformers`, which picks the rows that mean something in this app from its capabilities, its startup destination count and the Android version.
- Its rows in the settings search, `DisplaySettingsSearchDataSource` in `data/local`, a `SettingsSearchDataSource` bound as `display` that lists exactly `displayRows`. And `displaySettingsModule`.
- `AppLanguageStartup` in `startup`, which keeps the process in the language chosen in the app before Android 13. There an activity from a library, such as a full screen ad, sets it back to the phone's language, and file sizes and numbers follow. `ApplicationStartup` installs it.
- `displaySettingsScreen()`, the registration of `DisplaySettingsScreen` as a detail of the settings list.
- Localized display settings resources, including the language names and the language picker's entries and values.

## Does not own

- The stored preferences, owned by [`:library:core:datastore`](../../core/datastore/README.md) (`DisplayPreferencesRepository`, `ThemePreferencesRepository`).
- What the app's shell can show, `ShellCapabilities`, owned by [`:library:navigation`](../../navigation/README.md) and provided by `ShellHost`.
- The shell's overrides and their store, owned by [`:library:shell`](../../shell/README.md) and offered by [`:library:feature:developer`](../developer/README.md).
- The theme page the dark theme row opens, owned by [`:library:feature:theme`](../theme/README.md) and reached through `ThemeSettingsScreen`.
- Which startup pages exist, bound by the host as `StartupDestinations`, and how a stored route maps to its first screen.

## Depends on

- `:library:core:common`, `:library:core:datastore`, `:library:core:ui` and [`:library:navigation`](../../navigation/README.md) for the keys, the graph and the capabilities.
- `:library:feature:settings`, the shared settings capability, for `SettingsSearchDataSource`. No other feature module, and not `:library:shell`.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `displaySettingsScreen()` and includes `displaySettingsModule`.
- `:sample:app`, which binds the sample's `StartupDestinations`.

## Rows

| Heading      | Row                                | Shown when                                                                                                 |
|--------------|------------------------------------|------------------------------------------------------------------------------------------------------------|
| Appearance   | Dark theme, opening the theme page | always                                                                                                     |
|              | Dynamic colors                     | Android 12 or later                                                                                        |
| App behavior | Bounce buttons                     | always                                                                                                     |
| Navigation   | Startup page                       | the host binds `StartupDestinations` with more than one destination                                        |
|              | Show labels on bottom bar          | the app shows more than one tab in a bottom bar on some window (`hasMultipleTabs && usesBottomNavigation`) |
| Language     | Language                           | always                                                                                                     |

A heading without a row is left out, so an app without tabs shows Appearance, App behavior and Language only.

## Flow chart

```mermaid
flowchart TD
    Host[ShellHost: graph + ShellLayoutPolicy] --> Caps[LocalShellCapabilities]
    Caps -->|toShellCapabilities| Rows[displayRows]
    Destinations[StartupDestinations] --> Rows
    Rows --> Content[DisplaySettingsScreenContent]
    Rows --> Search[displaySettingsSearch]
    Page[displaySettingsScreen: DisplaySettingsScreen] --> Screen[DisplaySettingsScreen]
    Screen --> VM[DisplaySettingsViewModel]
    Screen --> Content
    VM --> Display[DisplayPreferencesRepository]
    VM --> Theme[ThemePreferencesRepository]
    Content -->|preference changed| VM
    Screen -->|dark theme row| ThemeRoute[navigate ThemeSettingsScreen]
    Destinations --> Dialog
    Screen -->|startup page row| Dialog[SelectStartupScreenAlertDialog]
    Screen -->|language row| Language[system language settings or SelectLanguageAlertDialog]
    VM -->|failed write| Messages[MessageHost snackbar]
```

## Architectural decisions

- **The person's preferences only.** A row belongs here when it changes the person's experience in a way they would choose: theme, colors, feedback, startup page, labels, language. Overrides that force or compare the shell's own variations (app bar style, navigation bar style, tint, content width, hiding the bars on scroll, transitions, back swipe) are developer options.
- **One list for the page and its search.** `displayRows` decides the rows from `ShellCapabilities`, the host's `StartupDestinations` and the Android version. The page maps the shell's presentation model to those facts, then draws them and `DisplaySettingsSearchDataSource` lists them, so a row can never show without being searchable, or be found without showing. Each `DisplayRow` carries its heading, title and searched summary.
- **Rows follow the app as declared.** Capabilities come from the graph and the layout policy, not the window drawn now or a forced layout: an app that uses a bottom bar on phones keeps its labels row on a tablet. The labels row needs more than one tab, since the bar always labels the selected tab.
- **On `core.ui.screen`.** `DisplaySettingsViewModel` follows the theme mode, dynamic colors, bouncy buttons, bottom bar labels, language and startup page with one `collectReport`. A failed read is `Loadable.Failed` with Retry; a failed write keeps the preferences on screen and shows an error message. Every write is its own `launchReport`, so one never cancels another.
- **The screen owns platform calls; the ViewModel reports changes.** Opening the theme page, the system language settings, the startup page dialog and the language dialog stay in `DisplaySettingsScreen` and report nothing. Each stored change (theme mode, dynamic colour, bouncy buttons, bottom bar labels, language, startup page) is reported by the ViewModel as `settings_change`, once the write has succeeded. `DisplaySettingsScreenContent` takes the rows as a value, so it renders in a preview.
- **The host lists the startup pages; the Toolkit renders them.** The host binds one `StartupDestinations`, so the rows, the search and the dialog read the same routes and labels. The dialog returns the confirmed route, and the ViewModel stores it through `DisplayPreferencesRepository`. The host owns no composable for it.

## Public contracts

- `DisplaySettingsScreen()`, `displaySettingsScreen()`, `DisplaySettingsViewModel`, `DisplaySettingsUiState`, `DisplaySettings`, `DisplaySettingsEvent`, `StartupDestinations`, `StartupDestination`, `SelectLanguageAlertDialog` and `displaySettingsModule`. `DisplaySettingsScreenContent`, `SelectStartupScreenAlertDialog`, `DisplayRow`, `DisplayCategory`, `displayRows` and `DisplaySettingsSearchDataSource` are internal.

## Current risks

- Hosts must map a stored route that is no longer among their destinations to a default screen.
