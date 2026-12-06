# `:sample:core:navigation` Logic Graph

## Purpose

The sample's route keys: the Navigation3 keys of its tabs and pages, with the persisted identities
the shell saves its back stacks under. It is the sample's counterpart of
[`:library:navigation`](../../../library/navigation/README.md)'s keys.

## Owns

- `ToolkitTilesScreen`, `NumbersScreen` and `PlayScreen`, the three tabs, each with the `ROUTE_ID`
  the startup-page setting stores.
- `ComponentsScreen`, the debug components page, with its `ROUTE_ID`, and `ArticleDemoScreen`, the
  article app bar demo it opens.

Each key is in its own file under `ui/navigation/keys` and keeps an explicit `@SerialName`. The
names are the ones the keys had in `:sample:app`, so back stacks saved before the move restore.

## Does not own

- The graph that registers the keys, the start-page mapping, `AppDefaults` and the settings
  shortcut's deep link, owned by [`:sample:app`](../../app/README.md).
- The screens the keys open, owned by [`:sample:feature:tiles`](../../feature/tiles/README.md) and
  [`:sample:feature:components`](../../feature/components/README.md).

## Depends on

- [`:library:navigation`](../../../library/navigation/README.md), exported because the keys
  implement Navigation3's `NavKey` and are serialized with the runtime it carries.

## Used by

- `:sample:app`, whose `appGraph`, `startKeyFor`, `appModule` and `MainActivity` name the keys.

## Flow chart

```mermaid
flowchart TD
    Keys[":sample:core:navigation keys"] --> Graph[":sample:app appGraph"]
    Keys --> Start["startKeyFor and StartupDestinations"]
    Graph --> Screens[":sample:feature:* screens"]
```

## Architectural decisions

- Keys only. The graph names every feature, so it stays in the app, the one module allowed to see
  them all; a core module that held it would depend on features.
- Features take callbacks rather than keys. The components screen opens the article demo through
  `onOpenArticleDemo`, which the graph wires to `ArticleDemoScreen`.
- The module applies the Kotlin serialization plugin. Without it the keys compile but have no
  generated serializer, and restoring a saved back stack fails at runtime.

## Public contracts

- The five keys and their `ROUTE_ID` constants in `ui/navigation/keys`.

## Internal implementations

None.

## Current risks

Renaming a key's `@SerialName` drops every back stack saved under the old name. The names still
spell the former `app.navigation` package for that reason, and must stay as they are.
