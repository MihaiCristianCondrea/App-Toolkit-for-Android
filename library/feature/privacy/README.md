# `:library:feature:privacy` Logic Graph

## Purpose

Owns the privacy and legal preference surface: policy links, the host destinations reached from it,
and the strings that name them.

## Owns

- Feature event builders and their bounded keys in `ui/analytics`; screens only report events.
- `PrivacyScreen`, the data-driven privacy and legal preference list, which opens each row's link
  or page, and `PrivacyScreenContent`, the stateless list with its loading and failure states.
- Its rows in the settings search, `PrivacySettingsSearchDataSource` in `data/local`, a
  `SettingsSearchDataSource` bound as `privacy`: permissions, ads and usage and diagnostics, each
  naming the page it opens instead of the privacy page.
- `PrivacyViewModel`, `PrivacyUiState` (whose `items` is a `Loadable`), `PrivacyEvent` and
  `PrivacyItem`.
- `privacySettingsScreen()`, the registration of `PrivacySettingsScreen` as a detail of the settings
  list.
- Being the page Android's permission manager and privacy dashboard open from the information icon
  beside the app. `PermissionUsageActivity` in [`:library:apptoolkit`](../../apptoolkit/README.md)
  shows it on its own, with the pages it links to, over the system's settings.
- Privacy, legal, ads, permissions, and usage-and-diagnostics strings.

## Does not own

- The ads, permissions, and usage-and-diagnostics pages, owned by `:library:integration:ads`,
  [`:library:feature:permissions`](../permissions/README.md) and
  [`:library:feature:diagnostics`](../diagnostics/README.md). This list opens them by key.
- The settings list whose row opens this page, owned by
  [`:library:feature:settings`](../settings/README.md).
- Consent collection, owned by `:library:integration:consent`.
- `LegalLinks` in [`:library:core:ui`](../../core/ui/README.md), shared with startup,
  diagnostics, and FAQ.

## Depends on

- `:library:core:common` and `:library:core:ui` for shared state, platform helpers, Compose and,
  through `:library:core:ui`, the keys and graph builder of `:library:navigation`.
- `:library:feature:settings`, the shared settings capability, for `SettingsSearchDataSource`.
- No other feature or integration module.

## Used by

- [`:library:apptoolkit`](../../apptoolkit/README.md), which calls `privacySettingsScreen()` from
  `toolkitScreens()` and binds the default legal links.

## Flow chart

```mermaid
flowchart TD
    Page[privacySettingsScreen: PrivacySettingsScreen] --> Screen[PrivacyScreen]
    Screen --> VM[PrivacyViewModel]
    VM --> Links[LegalLinks]
    VM --> Mapper[PrivacyMappers to PrivacyItem list]
    Mapper --> State[Loadable: Loading / Ready / Failed]
    State --> Content[PrivacyScreenContent]
    Content -->|PrivacyItemAction| Screen
    Screen -->|PrivacyEvent.ItemClicked, reported| VM
    Screen -->|link row| OpenUrl[Device browser]
    Screen -->|page row| Navigate[navigator.navigate: Permissions / ads / diagnostics keys]
```

## Architectural decisions

- The list is data-driven: `PrivacyViewModel` maps the graph's `LegalLinks` into
  an ordered list of `PrivacyItem` models with pre-computed card positions, so the composable stays
  declarative and the entries are testable without Compose.
- The page is on `core.ui.screen`. `PrivacyUiState.items` is a `Loadable`: the rows are `Ready`
  once built. A failure during row construction is reported and can be retried.
- `PrivacyScreenContent` forwards the tapped row's `PrivacyItemAction` and the failure state's
  retry. `PrivacyScreen` handles the action through `ScreenActionHandler`: it sends
  `PrivacyEvent.ItemClicked`, which the ViewModel records as the `openPrivacyItem` operation
  breadcrumb, then opens the link with a `Context` or the page with the shell's
  navigator. The ViewModel does not navigate.
- The permissions, ads and diagnostics rows open their Toolkit keys, and a host replaces one of those pages by registering its key.
- `LegalLinks` defaults to `AppLinks`. A host can override individual URLs by binding an instance
  after loading the Toolkit modules.

## Public contracts

- `PrivacyScreen`, `PrivacyViewModel`, `PrivacyUiState`,
  `PrivacyItem`, `PrivacyItemKey`, `PrivacyItemAction`, `PrivacyEvent`, `privacySettingsScreen()`
  and `privacyModule`. `PrivacyScreenContent` is internal.

## Internal implementations

- Privacy item assembly with grouped card position calculation (`PrivacyMappers`), operation
  identifiers (`PrivacyOperationNames`), the `external_link_open` event of rows that open a link (`PrivacyAnalytics`), and
  Compose previews (`PrivacyScreenPreview`).

## Current risks

The permissions, ads and diagnostics rows are always listed. An app without one of those pages has
to register its own page for the key, or the row opens nothing.
