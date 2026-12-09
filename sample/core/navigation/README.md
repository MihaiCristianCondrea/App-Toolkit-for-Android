# `:sample:core:navigation` Logic Graph

## Purpose

The sample's route keys: the Navigation3 keys of its tabs and pages, with the persisted identities the shell saves its back stacks under. It is the sample's counterpart of [`:library:navigation`](../../../library/navigation/README.md)'s keys.

## Owns

- `QuickToolsScreen`, `MeasureScreen` and `PlayScreen`, the three tabs, each with the `ROUTE_ID` the startup-page setting stores.
- `ComponentsScreen`, the debug components page, with its `ROUTE_ID`, and `ArticleDemoScreen`, the article app bar demo it opens.
- `MaterialColorsLink` in `ui/navigation`: the link contract a Paint Chips widget chip sends for a `SystemColor`. `intentFor` builds the intent whose data (`apptoolkit://system-color/A1/500`) names the colour, and `colorOf` reads it back in `MainActivity`.
- `MoreAppsLink` in `ui/navigation`: the link contract the App Icons widget's arrow sends to open Quick Tools at its More apps section in `MainActivity`. `intentFor` builds the `ACTION_OPEN_MORE_APPS` intent with `apptoolkit://more-apps` data, and `matches` validates it in `MainActivity`.
- `SystemPalette`, `SystemShade` and `SystemColor` in `ui/models`: Android 12's five dynamic palettes with the public `android.R.color.system_*` resource of each of their 13 tones. They are the link's payload, and the Paint Chips widget and the Material Colors tool both read the resources from here, so the 65 resources are listed once.

Each key is in its own file under `ui/navigation/keys` and keeps an explicit `@SerialName`. The names are the ones the keys had in `:sample:app`, so back stacks saved before the move restore.

## Does not own

- The graph that registers the keys, the start-page mapping, `AppDefaults` and the settings shortcut's deep link, owned by [`:sample:app`](../../app/README.md).
- The Paint Chips widget, owned by [`:sample:widget`](../../widget/README.md).
- The screens the keys open, owned by [`:sample:feature:tiles`](../../feature/tiles/README.md) and [`:sample:feature:components`](../../feature/components/README.md).

## Depends on

- [`:library:navigation`](../../../library/navigation/README.md), exported because the keys implement Navigation3's `NavKey` and are serialized with the runtime it carries.

## Used by

- `:sample:app`, whose `appGraph`, `startKeyFor`, `appModule` and `MainActivity` name the keys and handle `MaterialColorsLink` and `MoreAppsLink` intents.
- `:sample:widget`, whose Paint Chips chips draw the palettes and send `MaterialColorsLink` intents, and whose App Icons header sends `MoreAppsLink` intents.
- `:sample:feature:tiles`, whose Material Colors tool draws the palettes and marks a `SystemColor`.

## Flow chart

```mermaid
flowchart TD
    Keys[":sample:core:navigation keys"] --> Graph[":sample:app appGraph"]
    Palettes["SystemPalette resources"] --> Widget[":sample:widget Paint Chips"]
    Palettes --> Tiles[":sample:feature:tiles Material Colors"]
    Widget -->|MaterialColorsLink.intentFor| Activity[":sample:app MainActivity"]
    AppIcons[":sample:widget App Icons"] -->|MoreAppsLink.intentFor| Activity
    Keys --> Start["startKeyFor and StartupDestinations"]
    Graph --> Screens[":sample:feature:* screens"]
```

## Architectural decisions

- Keys only. The graph names every feature, so it stays in the app, the one module allowed to see them all; a core module that held it would depend on features.
- Features take callbacks rather than keys. The components screen opens the article demo through `onOpenArticleDemo`, which the graph wires to `ArticleDemoScreen`.
- The palettes are the payload of `MaterialColorsLink`, so they live alongside it. The widget and the tiles feature cannot depend on each other, and both need the same resources.
- A chip's colour travels in the intent's data, not an extra, so each chip's `PendingIntent` is distinct. `colorOf` rejects any action, scheme, host, palette or tone it does not know.
- The module applies the Kotlin serialization plugin. Without it the keys compile but have no generated serializer, and restoring a saved back stack fails at runtime.

## Public contracts

- The five keys and their `ROUTE_ID` constants in `ui/navigation/keys`.
- `MaterialColorsLink` (`ACTION_OPEN_SYSTEM_COLOR`, `SCHEME`, `HOST`, `intentFor`, `colorOf`) in `ui/navigation`.
- `MoreAppsLink` (`ACTION_OPEN_MORE_APPS`, `SCHEME`, `HOST`, `intentFor`, `matches`) in `ui/navigation`.
- `SystemPalette`, `SystemShade` and `SystemColor`.

## Internal implementations

None.

## Current risks

Renaming a key's `@SerialName` drops every back stack saved under the old name. The names still spell the former `app.navigation` package for that reason, and must stay as they are.
