# `:library:core:telemetry` Logic Graph

## Purpose

Defines App Toolkit's vendor-neutral telemetry contracts and the Koin bindings behind them.

## Owns

- `AnalyticsReporter`, `DiagnosticsReporter` and `TelemetryCollection` in `contracts`.
- `TelemetryRepository` in `data.repositories`, its no-op implementation, and
  `ObservedTelemetryRepository`. The latter reports through its delegate first, then passes
  events and screen visits to the app's on-device `AnalyticsObserver` bindings.
- `AnalyticsEvent`, `AnalyticsItem` (an entry of GA4's `items` array), `AnalyticsValue` and
  `TrackedScreen` in `models`. What the Toolkit reports with them is in
  [the analytics reference](../../../docs/analytics/app-toolkit-analytics.md).
- `telemetryModule` in `di`. Its three narrow contract bindings resolve the same
  `TelemetryRepository` instance.

## Depends on

Compose runtime for stability annotations and Koin for the graph. The production module has
no dependencies on other Toolkit modules.

## Used by

The assembled Toolkit graph installs `telemetryModule`. The Firebase integration binds the
production repository. Compose consumers read `LocalTelemetry` in `:library:core:ui`.

```mermaid
flowchart TD
    Calls[Screen and diagnostics calls] --> Contracts[Telemetry contracts]
    Contracts --> Repo[TelemetryRepository binding]
    Repo --> Observed[ObservedTelemetryRepository]
    Observed --> Delegate[Host transport]
    Observed --> Observers[On-device observers]
```

Observers see app events independently of analytics consent and keep their data on device.
Analytics transport and collection settings stay in the host integration. Data code uses
`DiagnosticsReporter` for operational failures and `TelemetryCollection` to apply consent.
