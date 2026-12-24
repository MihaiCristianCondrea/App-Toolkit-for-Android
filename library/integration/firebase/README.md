# `:library:integration:firebase` Logic Graph

## Purpose

Implements the toolkit's Firebase analytics/crash-reporting contract and provides Firebase messaging service wiring.

## Owns

- `data.repositories.FirebaseTelemetryRepository` for analytics events (with their `items` array), breadcrumbs, and crash reporting, with internal consent-status mapping in `data.mappers`.
- `data.local.SettingsTestLabLocalDataSource`, which recognises Firebase Test Lab and Play pre-launch devices by the `firebase.test.lab` system setting (`data/constants/TestLabConstants`). On those devices Analytics collection stays off and no event, screen view or user property is sent; Crashlytics, Performance and DebugView are unaffected.
- `data/constants/AnalyticsLimitConstants`, Google Analytics' name formats and collection limits, and `data/validators/AnalyticsNameValidator`, the event, parameter and user property name checks built on them. `FirebaseTelemetryRepository` applies both before logging.
- `firebaseModule` Koin bindings. Its `TelemetryRepository` is `FirebaseTelemetryRepository` inside an `ObservedTelemetryRepository`, so every event also reaches the app's bound `AnalyticsObserver`s.
- `startup.FirebaseStartup` initializes Firebase, turns Analytics collection off on Test Lab, and installs its Play Integrity App Check provider.
- `services.FirebaseNotificationsService`, the Firebase manifest metadata defaults and the Play Integrity license-check permission.

## Does not own

- The SDK-neutral `TelemetryRepository` contract, owned by `:library:core:telemetry`.
- User consent decisions and the stored consent and diagnostics choices, owned by [`:library:integration:consent`](../consent/README.md), which applies them through `TelemetryCollection`. [`:library:feature:diagnostics`](../../feature/diagnostics/README.md) is the settings page that edits them.

## Depends on

- [`:library:core:telemetry`](../../core/telemetry/README.md) for the `TelemetryRepository` contract and analytics values.
- [`:library:core:common`](../../core/common/README.md) for shared platform APIs.

Firebase Analytics, Crashlytics, Performance, and Messaging materially define this module.

## Used by

- `:sample` and `:library:apptoolkit` to install the production Firebase implementation.

## Flow chart

```mermaid
flowchart TD
    Features[Features and LoggedScreenViewModel] --> Contract[TelemetryRepository]
    Consent[Diagnostics and consent state] --> Contract
    Contract -->|Koin binding| Observed[ObservedTelemetryRepository]
    Observed --> Impl[FirebaseTelemetryRepository]
    Observed -->|on-device events| Observers[AnalyticsObserver bindings]
    Impl --> Analytics[Firebase Analytics]
    Impl --> Crash[Crashlytics breadcrumbs and non-fatals]
    Impl --> Performance[Firebase Performance enablement]
    FCM[Firebase Cloud Messaging] --> Service[services.FirebaseNotificationsService]
    Manifest[Manifest metadata and service declaration] --> Service
```

## Architectural decisions

- Features depend on the SDK-neutral contracts in `core.telemetry`; only this module imports concrete Firebase products for telemetry. `FirebaseTelemetryRepository` implements all of them as one `TelemetryRepository`, bound once, and `telemetryModule` hands the same instance out as `AnalyticsReporter`, `DiagnosticsReporter` and `TelemetryCollection`, so Firebase is set up once.
- Consent updates reach the SDKs through `TelemetryCollection`, applied by the consent owners only, so enablement policy does not leak into every feature.
- Manifest metadata defaults fail closed at cold start (`firebase_crashlytics_collection_enabled` and all four `google_analytics_default_allow_*` flags default to `false`) so debug builds and opted-out users do not collect data before `ConsentRepository.applyInitialConsent()` applies persisted choices. Automatic GA4 Activity screen reporting is disabled because `ScreenHost` logs Compose screens explicitly, and `firebase_performance_logcat_enabled` is omitted from the main manifest so release builds do not emit Performance URLs and traces to Logcat.
- `FirebaseTelemetryRepository` guards SDK lookups against uninitialized `FirebaseApp` instances so error reporting never masks the original failure, rejects overlong user property names instead of truncating them, drops blank screen names and non-finite doubles, and preserves canonical `view_model` and `action` keys in ViewModel error reports.
- This module is the deliberate exception to the rule that `data/` code reports no analytics: it is the transport that sends them. `checkModuleBoundaries` names it as such.
- Messaging remains a framework-created service in `services/` and is wired through the manifest rather than the Koin-created repository lifecycle. It logs non-identifying lifecycle state only and does not display notifications itself; hosts that handle custom data payloads can replace it.
- Lint reports `MissingFirebaseInstanceTokenRefresh` on `FirebaseNotificationsService`. Firebase Messaging 26 deprecates `onNewToken()` in favour of `onRegistered()`, which the service implements, and the check does not know the new callback yet.

## Public contracts

- `firebaseModule`, `FirebaseStartup`, and `services.FirebaseNotificationsService`.

The default Toolkit startup calls `FirebaseStartup.initialize`, installs the consent crash guard, and calls `FirebaseStartup.installAppCheck` before it starts billing or the host's background work. Hosts that select a different initialization sequence bind `ApplicationStartup`.

## Internal implementations

- Firebase SDK calls, consent status mapping, and default FCM service callbacks.

## Current risks

The module bundles several Firebase products, so hosts cannot currently select analytics, crash reporting, performance, and messaging independently at the module boundary. Because `firebase-messaging` is bundled, its merged manifest brings in `POST_NOTIFICATIONS` and `WAKE_LOCK`.
