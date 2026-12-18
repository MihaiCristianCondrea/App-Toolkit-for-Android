# `:sample:core:telemetry` Logic Graph

## Purpose

Defines the sample application's stable telemetry vocabulary without duplicating the toolkit's Firebase transport or Compose tracking APIs.

## Owns

- The screen registry (`ui/analytics/`): `AppScreenTracking.Screens`, every screen the sample reports (`MAIN`, `QUICK_TOOLS`, `MEASURE`, `PLAY`, `COMPONENTS`, `ARTICLE_DEMO`) and the `all` list, plus a `TrackedScreen` typealias over the library's type so a module passes an entry straight to `ScreenHost`. `QUICK_TOOLS` and `MEASURE` keep reporting their earlier names, `ToolkitTiles` and `Numbers`, so analytics history stays one series.
- The GA4 contract (`contracts/`): `AppGa4Contract`, the recommended event names, parameter names, required schemas and forbidden parameter keys. Feature-specific schemas live with their feature analytics.
- The validator (`data/validators/`): `AppGa4ContractValidator`, which checks event names and parameters against the contract.
- Contract tests (`contracts/AppAnalyticsContractTest`) that reject invalid event names and unsafe required fields, and keep screen names and classes unique and unchanged.

## Does not own

- Firebase initialization, event delivery, or screen-tracking composables. Those remain reusable library responsibilities.
- Feature interaction timing or payload values, which remain with the feature that emits them.

## Depends on

- [`:library:core:telemetry`](../../../library/core/telemetry/README.md) for `TrackedScreen`, the library's UI-free screen descriptor that `ScreenHost` reports.
- Compose runtime only because all sample library modules currently apply the shared Compose convention plugin.

## Used by

- `:sample:app` and sample feature modules for the screens they report.
- The unit tests of sample feature modules, through `AppGa4ContractValidator`, when checking the events their builders produce.

## Architectural decisions

Identifiers are constants in one registry, so inline strings cannot drift, one test sees every screen, and the reusable library stays free of product-specific names. The layout matches Smart Cleaner's `:core:telemetry`.

`AppGa4Contract` and its validator are main sources, so features can name contract events and parameters in their builders as well as check them in tests.
