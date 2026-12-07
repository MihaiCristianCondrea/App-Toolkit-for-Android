# `:sample:core:analytics` Logic Graph

## Purpose

Defines the sample application's stable telemetry vocabulary without duplicating the toolkit's
Firebase transport or Compose tracking APIs.

## Owns

- `models.AppScreenTracking`, the screens more than one module reports under: the Quick Tools tab, which
  the tiles feature and the apps feature's "More apps" section share. A screen one module owns is a
  `TrackedScreen` in that module's `ui/analytics`: `MAIN_SCREEN` in `:sample:app`, `MEASURE_SCREEN`
  and `PLAY_SCREEN` in tiles, `COMPONENTS_SCREEN` and `ARTICLE_DEMO_SCREEN` in components.
- In its test fixtures, `contracts.AppGa4Contract`, the GA4 recommended event names, parameter
  names, required schemas, and forbidden parameter keys, and `contracts.AppGa4ContractValidator`,
  which checks events against them. Feature-specific schemas live with their feature analytics.
- Contract tests that reject invalid event names and unsafe required fields. `:sample:app`, the one
  module that sees every screen, checks that their names and classes are unique.

## Does not own

- Firebase initialization, event delivery, or screen-tracking composables. Those remain reusable
  library responsibilities.
- Feature interaction timing or payload values, which remain with the feature that emits them.

## Depends on

- [`:library:core:telemetry`](../../../library/core/telemetry/README.md) for `TrackedScreen`, the
  library's UI-free screen descriptor that `ScreenHost` reports.
- Compose runtime only because all sample library modules currently apply the shared Compose
  convention plugin.

## Used by

- `:sample:app` and sample feature modules for the screens they report.
- The unit tests of sample feature modules, through the test fixtures, when checking the events
  their builders produce.

## Architectural decisions

Identifiers are constants. Each module declares the screens it reports and only shared ones live
here, which keeps inline strings from drifting and the reusable library free of product-specific
event names.

`AppGa4Contract` lives in the test fixtures beside its validator because only tests read it: the
features build their events in their own `ui/analytics` packages, and the app ships no copy of the
shared schema.
