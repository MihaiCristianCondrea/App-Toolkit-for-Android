# `:sample:core:analytics` Logic Graph

## Purpose

Defines the sample application's stable telemetry vocabulary without duplicating the toolkit's
Firebase transport or Compose tracking APIs.

## Owns

- `models.AppScreenTracking`, the sample's screens as `TrackedScreen`s, passed to `ScreenHost`.
- In its test fixtures, `contracts.AppGa4Contract`, the GA4 recommended event names, parameter
  names, required schemas, and forbidden parameter keys, and `contracts.AppGa4ContractValidator`,
  which checks events against them. Feature-specific schemas live with their feature analytics.
- Contract tests that reject invalid event names, duplicate screens, and unsafe required fields.

## Does not own

- Firebase initialization, event delivery, or screen-tracking composables. Those remain reusable
  library responsibilities.
- Feature interaction timing or payload values, which remain with the feature that emits them.

## Depends on

- [`:library:core:common`](../../../library/core/common/README.md) for `TrackedScreen`, the
  library's UI-free screen descriptor that `ScreenHost` reports.
- Compose runtime only because all sample library modules currently apply the shared Compose
  convention plugin.

## Used by

- `:sample:app` and sample feature modules for the screens they report.
- The unit tests of sample feature modules, through the test fixtures, when checking the events
  their builders produce.

## Architectural decisions

Identifiers are app-owned constants. Features consume them directly, which avoids inline strings
drifting while keeping the reusable library free of product-specific event names.

`AppGa4Contract` lives in the test fixtures beside its validator because only tests read it: the
features build their events in their own `ui/analytics` packages, and the app ships no copy of the
shared schema.
