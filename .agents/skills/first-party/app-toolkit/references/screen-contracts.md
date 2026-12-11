# Screen contracts

A stateful `XScreen` (or sheet/dialog entry point) resolves the ViewModel at the destination, collects its state with lifecycle awareness, and passes current values and event callbacks to a stateless, previewable `XScreenContent` in the same file. Keep ViewModel lookup, navigation, tracking and side effects at the screen boundary. Content takes the data it displays and callbacks for what the person can do. A thin sheet can pass state and callbacks directly to an existing stateless renderer in `ui/views/` when the entry point has no separate content to own.

Apply the [screen placement rules](../../layered-tree-review/references/android-tree-rules.md#placement-table) to static and parent-owned destinations as well. Only the destination's entry point and its corresponding content form the screen pair. The entry point collects state, connects `ScreenHost` and handles navigation. The content renders the state with `ScreenStateHandler` where appropriate and calls child renderers in `ui/views/`. Keep a one-off `LaunchedEffect` where it runs. Use the host's existing `ShellHost` for shell composition.

In the Toolkit screen setup, `ScreenViewModel` owns observable state, typed events and queued `UiMessage` values. `LoggedScreenViewModel` adds operation reporting. `ScreenHost` connects screen visits, optional status and messages to the Toolkit shell. Use the existing message host when the surface owns its own snackbar. Never attach two hosts to the same queue. The host consumes messages and reports action presses back to the screen.

Give each independently loading section explicit status in the feature-owned state. In Toolkit screens use `Loadable` and `ScreenStateHandler` for loading, empty, failed and ready cases. Standalone screens can render those cases directly from their existing state and use Compose snackbar APIs for transient feedback. A failed first load belongs in the content area when there is no usable data. A failed mutation or a failed refresh with still usable content can use a snackbar. Map a content failure with `toFailed` and a failed action on usable content with `toErrorMessage`. Use localized feature text for a specific fallback. Reuse shared strings for actions such as Try again. Wire retry to the corresponding event.

The empty and failure content shows the no-data ad through `NoDataAdContent`, the slot in `core.ui.views.slots` that `adsIntegrationModule` binds. `showAd = false` shows no ad, and `adContent` replaces the default ad for one screen through `ScreenStateHandler`, `StateSlot`, `ScreenStates` and `NoDataScreen`. The binding still decides whether any ad may show, so a screen's own ad follows the ads preference, and without the ads integration no ad shows at all. A host needs no setup for the default.

Changelog shows initial loading, empty and retryable failure in the sheet. Theme waits for the stored selection before drawing the preference rows. Developer Options starts with the last known settings or host defaults and uses a snackbar action to retry a failed read. These are choices based on what each surface can still render.

## Example: add filtering to an existing screen

First identify the current owner of the query and the rows. Toolkit Settings keeps its query in `SettingsViewModel`, saved in its `SavedStateHandle`, and builds its search index lazily from one `SettingsRepository`. For a settings entry, check whether the resolved API already supports indexing it through the host's `SettingsLocalDataSource` or a page's `SettingsSearchDataSource`. For a local filter over loaded rows, keep the query near the rendering owner and derive visible rows from the existing data. Distinguish no matches from load failure. If the query drives repository requests, handle it as a typed event and apply latest-query behavior using the [ViewModel operation guidance](viewmodel-conventions.md). Test clearing the query, no matches and stale results where applicable.

## Starter templates

Use the [feature template](feature-template.md) to select compatible Toolkit starters, including the screen, reusable views and sibling previews. Use `android-ui-layer` for Android UI architecture.
